package com.swd.ljdw.alarm.service.impl;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.alarm.config.CheVipProperties;
import com.swd.ljdw.alarm.config.OpenSourceSpecialConfig;
import com.swd.ljdw.alarm.constant.EhcacheConstant;
import com.swd.ljdw.alarm.constant.OpenSourceAlarmCompensation;
import com.swd.ljdw.alarm.constant.OpenSourcePushStatusEnum;
import com.swd.ljdw.alarm.entity.dto.mid.OpenSourceAlarmDto;
import com.swd.ljdw.alarm.entity.dto.mid.ResponseVo;
import com.swd.ljdw.alarm.entity.dto.mq.CarInfoChangeMsg;
import com.swd.ljdw.alarm.entity.dto.mq.MqMsgOpenSourceAlarmDto;
import com.swd.ljdw.alarm.entity.dto.mq.OpenSourcePosVo;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.entity.dto.res.CarVo;
import com.swd.ljdw.alarm.entity.po.MachineAlarm;
import com.swd.ljdw.alarm.entity.po.OpenSourcePushRecord;
import com.swd.ljdw.alarm.entity.po.PushSetting;
import com.swd.ljdw.alarm.feign.UserService;
import com.swd.ljdw.alarm.mapper.core.OpenSourcePushRecordMapper;
import com.swd.ljdw.alarm.mapper.core.PushSettingMapper;
import com.swd.ljdw.alarm.service.*;
import com.swd.ljdw.alarm.util.DateTimeUtil;
import com.swd.ljdw.alarm.util.HttpClientUtil;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEntResDto;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.FkIdType;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.Header;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.util.Pair;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class OpenSourceServiceImpl implements OpenSourceService {

    @Value("#{${alarm-translate.type-map}}")
    private Map<String, String> alarmTranslateTypeMap;

    @Autowired
    private PushSettingMapper pushSettingMapper;

    @Autowired
    private OpenSourcePushRecordMapper openSourcePushRecordMapper;

    @Autowired
    private MapService mapService;

    @Autowired
    private DeviceService deviceService;

    @Autowired
    private MQProducer mqProducer;

    @Autowired
    private Executor openSourceAsyncExecutor;

    @Autowired
    private EhcacheService ehcacheService;

    @Autowired(required = false)
    private List<OpenSourceSpecialConfig.Config<?,?>> openSourceSpecialConfigList;

    private Map<String, OpenSourceSpecialConfig.Config<?,?>> openSourceSpecialConfigMap;

    @Autowired
    private CheVipProperties cheVipProperties;
    @Autowired
    private UserService userService;

    @PostConstruct
    public void initOpenSourceSpecialConfigMap() {
        if (CollectionUtils.isEmpty(openSourceSpecialConfigList)) {
            openSourceSpecialConfigMap = Collections.emptyMap();
            return;
        }
        Map<String, OpenSourceSpecialConfig.Config<?,?>> temp = new HashMap<>(openSourceSpecialConfigList.size());
        for (OpenSourceSpecialConfig.Config<?,?> openSourceSpecialConfig : openSourceSpecialConfigList) {
            temp.put(getFkIdKey(openSourceSpecialConfig.getFkId(), openSourceSpecialConfig.getFkIdType()), openSourceSpecialConfig);
        }
        openSourceSpecialConfigMap = Collections.unmodifiableMap(temp);

        initAlarmTypeConstant(alarmTranslateTypeMap);
    }

    private void initAlarmTypeConstant(Map<String, String> alarmTypeTransMap) {
        AlarmTypeConstant.init(alarmTypeTransMap);
    }

    @Override
    public void pushAlarmToSpecifyPlatform(MachineAlarm machineAlarm) {
        // 参数校验
        if (Objects.isNull(machineAlarm)) {
            log.debug("平台未产生告警消息，不进行推送至客户平台的操作！");
            return;
        }

        // 获取需要推送告警消息的用户和其平台的推送地址url
        PushSetting pushSetting = getPushSetting(machineAlarm);
        if (Objects.isNull(pushSetting)) {
            log.debug("不存在需要推送至客户平台的告警！");
            return;
        } else {
            log.info("open_source_alarm_queue开始处理:{}", JSON.toJSONString(machineAlarm));
        }

        // 生成第三方推送实体参数
        OpenSourceAlarmDto openSourceAlarmDto = getOpenSourceAlarmDto(machineAlarm, pushSetting);

        // 将推送的记录入库
        Long/* 推送第三方消息id */ id = saveOpenSourcePushRecord(openSourceAlarmDto, pushSetting);

        // 获取客户平台的url
        String url = Optional.ofNullable(pushSetting)
                .map(PushSetting::getAlarmUrl)
                .orElse(null);
        if (Objects.isNull(url)) {
            log.info("fkId:{}, fkIdType:{}, alarmUrl is null", pushSetting.getFkId(), pushSetting.getFkIdType());
            return;
        }
        // 异步通过http请求将告警消息推送至第三方平台
        CompletableFuture.runAsync(
                () -> pushAlarmMsgByHttp(pushSetting.getFkId(), pushSetting.getFkIdType(), openSourceAlarmDto, url, id),
                openSourceAsyncExecutor
        );
    }

    private PushSetting getPushSetting(MachineAlarm machineAlarm) {
        CarVo car = deviceService.getByCarId(machineAlarm.getCarId());
        return pushSettingMapper.findAlarmSettingByFkId(FkIdType.ENT, car.getEntId());
    }

    private OpenSourceAlarmDto getOpenSourceAlarmDto(MachineAlarm machineAlarm, PushSetting pushSetting) {
        // 通过设备id查询设备imei号信息
        Long carId = machineAlarm.getCarId();
        CarVo car = deviceService.getByCarId(carId);
        if (Objects.isNull(car)) {
            return null;
        }
        String imei = car.getImei();

        // 获取客户平台的url
        String url = Optional.ofNullable(pushSetting)
                .map(PushSetting::getAlarmUrl)
                .orElse(null);
        if (Objects.isNull(url)) {
            log.info("fkId {}, fkIdType {}, alarmUrl is null", pushSetting.getFkId(), pushSetting.getFkIdType());
            return null;
        }
        // 逆向解析地址
        Boolean parseAddr = Optional.ofNullable(pushSetting)
                .map(PushSetting::getAlarmParseAddrSwitch)
                .orElse(Boolean.FALSE);
        String address = parseAddr ? mapService.getAddress(machineAlarm.getLon(), machineAlarm.getLat()) : null;

        return getOpenSourceAlarmDto(machineAlarm, imei, address);
    }

    private OpenSourceAlarmDto getOpenSourceAlarmDto(MachineAlarm machineAlarm, String imei, String address) {
        OpenSourceAlarmDto dto = new OpenSourceAlarmDto();
        BeanUtils.copyProperties(machineAlarm, dto);
        dto.setAddress(address);
        dto.setImei(imei);
        return dto;
    }

    private Long saveOpenSourcePushRecord(OpenSourceAlarmDto openSourceAlarmDto, PushSetting pushSetting) {
        String alarmMsg = JSON.toJSONString(openSourceAlarmDto);
        String url = Optional.ofNullable(pushSetting)
                .map(PushSetting::getAlarmUrl)
                .orElse(null);
        if (Objects.isNull(url)) {
            log.info("fkId:{}, fkIdType:{}, alarmUrl is null", pushSetting.getFkId(), pushSetting.getFkIdType());
            return null;
        }
        OpenSourcePushRecord pushRecord = new OpenSourcePushRecord(pushSetting.getFkId(), pushSetting.getFkIdType(), alarmMsg, url, OpenSourcePushStatusEnum.PENDING.getStatus(), 0, DateTimeUtil.getUTCNowTimeDate());
        saveOpenSourcePushRecordList(pushRecord);
        return pushRecord.getId();
    }

    public void pushAlarmMsgByHttp(Long fkId, Integer fkIdType, OpenSourceAlarmDto openSourceAlarmDto, String url, Long pushRecordId) {
        OpenSourceSpecialConfig.Config<?, ?> config = Optional.ofNullable(openSourceSpecialConfigMap)
                .map(map -> map.getOrDefault(getFkIdKey(fkId, fkIdType), OpenSourceSpecialConfig.Config.DEFAULT))
                .orElseThrow(() -> new IllegalArgumentException(String.format("(never reach)第三方特殊配置缺失, fkId[%s], fkIdType[%s]", fkId, fkIdType)));
        Function<List<OpenSourceAlarmDto>, ?> openSourceAlarmVoFunction = Optional.ofNullable(config)
                .map(OpenSourceSpecialConfig.Config::getAlarmFunc)
                .orElseThrow(() -> new IllegalArgumentException(String.format("(never reach)第三方特殊配置缺失, fkId[%s], fkIdType[%s]", fkId, fkIdType)));
        Object param = openSourceAlarmVoFunction.apply(Collections.singletonList(openSourceAlarmDto));
        List<Header> headers = Optional.ofNullable(config)
                .map(OpenSourceSpecialConfig.Config::getHeader)
                .orElse(Collections.emptyList());
        ResponseVo responseVo = HttpClientUtil.postJsonWithSign(url, param, ResponseVo.class, headers);

        Integer pushStatus = OpenSourcePushStatusEnum.SUCCESS.getStatus();
        // 请求失败
        if (Objects.isNull(responseVo) || !Objects.equals(1, responseVo.getRet())) {
            pushStatus = OpenSourcePushStatusEnum.PENDING.getStatus();
            // 引入补偿推送机制
            MqMsgOpenSourceAlarmDto mqMsg = new MqMsgOpenSourceAlarmDto(String.valueOf(pushRecordId), fkId, fkIdType, url, JSON.toJSONString(param), OpenSourceAlarmCompensation.WITHDRAW_1MIN, headers);
            mqProducer.sendOpenSourceAlarmCompensation(JSON.toJSONString(mqMsg), OpenSourceAlarmCompensation.WITHDRAW_1MIN);
        }
        OpenSourcePushRecord pushRecord = new OpenSourcePushRecord(pushRecordId, pushStatus, 1, JSON.toJSONString(responseVo), DateTimeUtil.getUTCNowTimeDate());
        openSourcePushRecordMapper.update(pushRecord);
    }

    @Override
    public void saveOpenSourcePushRecordList(OpenSourcePushRecord record) {
        if (Objects.isNull(record)) {
            return;
        }
        openSourcePushRecordMapper.insert(record);
    }

    @Override
    public int update(OpenSourcePushRecord openSourcePushRecord) {
        if (Objects.isNull(openSourcePushRecord) || Objects.isNull(openSourcePushRecord.getId())) {
            return 0;
        }
        return openSourcePushRecordMapper.update(openSourcePushRecord);
    }

    @Override
    public void pushAlarmMsgByHttp(MqMsgOpenSourceAlarmDto mqMsg, OpenSourceAlarmCompensation nextRoutingKey, Integer frequency) {
        // 获取客户平台的url
        String url = mqMsg.getUrl();
        // TODO 第三方调用对接
        ResponseVo responseVo = HttpClientUtil.postJsonWithSign(url, mqMsg.getMqMsg(), ResponseVo.class, mqMsg.getHeaderList());
        Integer pushStatus;
        // 请求失败
        if (Objects.isNull(responseVo) || !Objects.equals(1, responseVo.getRet())) {
            pushStatus = OpenSourcePushStatusEnum.FAIL.getStatus();
            if (Objects.nonNull(nextRoutingKey)) {
                pushStatus = OpenSourcePushStatusEnum.PENDING.getStatus();
                mqMsg.setRoutingKey(nextRoutingKey);
                mqProducer.sendOpenSourceAlarmCompensation(JSON.toJSONString(mqMsg), nextRoutingKey);
            }
        } else {
            pushStatus = OpenSourcePushStatusEnum.SUCCESS.getStatus();
        }
        OpenSourcePushRecord pushRecord = new OpenSourcePushRecord(Long.parseLong(mqMsg.getSerNo()), pushStatus, frequency, JSON.toJSONString(responseVo), DateTimeUtil.getUTCNowTimeDate());
        update(pushRecord);
    }

    @Override
    public void processCarInfoChangeMsg(CarInfoChangeMsg carInfoChangeMsg) {
        pushToThirdParty(carInfoChangeMsg);
    }

    private void pushToThirdParty(CarInfoChangeMsg carInfoChangeMsg) {
        String imei = carInfoChangeMsg.getImei();
        RemoteCarResDto carResDto = deviceService.getByImei(imei);
        if (Objects.isNull(carResDto)) {
            return;
        }
        List<RemoteEntResDto> allParentEnt = userService.getAllParentEnt(carResDto.getEntId());
        List<Long> entIdList = allParentEnt.stream().map(RemoteEntResDto::getEntId)
                .collect(Collectors.toList());
        if (entIdList.contains(cheVipProperties.getEntId())) {
            ResponseVo responseVo = HttpClientUtil.postJsonWithSign(cheVipProperties.getUrl(), carInfoChangeMsg, ResponseVo.class);
            log.info("唯普汽车推送结果 {}", JSON.toJSONString(responseVo));
        }
    }

    @Override
    public void pushLocationToSpecifyPlatform(PositionDto position) {
        PushSetting pushSetting = ehcacheService.getOrDefault(
                EhcacheConstant.PUSH_SETTING_CACHE,
                position.getImei(),
                this::getPosConfig,
                EhcacheConstant.PUSH_SETTING_TIME_TO_IDLE_SECONDS,
                EhcacheConstant.PUSH_SETTING_TIME_TO_LIVE_SECONDS);
        if (Objects.isNull(pushSetting)) {
            log.debug("不存在需要推送至客户平台的定位！");
            return;
        }
        OpenSourcePosVo openSourcePosVo = calcOpenSourcePosVo(position, pushSetting);

        OpenSourceSpecialConfig.Config<?, ?> config = Optional.ofNullable(openSourceSpecialConfigMap)
                .map(map -> map.getOrDefault(getFkIdKey(pushSetting.getFkId(), pushSetting.getFkIdType()), OpenSourceSpecialConfig.Config.DEFAULT))
                .orElseThrow(() -> new IllegalArgumentException(String.format("(never reach)第三方特殊配置缺失, fkId[%s], fkIdType[%s]", pushSetting.getFkId(), pushSetting.getFkIdType())));
        Function<OpenSourcePosVo, ?> openSourcePosVoFunction = Optional.ofNullable(config)
                .map(OpenSourceSpecialConfig.Config::getPosFunc)
                .orElseThrow(() -> new IllegalArgumentException(String.format("(never reach)第三方特殊配置缺失, fkId[%s], fkIdType[%s]", pushSetting.getFkId(), pushSetting.getFkIdType())));
        List<Header> headers = Optional.ofNullable(config)
                .map(OpenSourceSpecialConfig.Config::getHeader)
                .orElse(Collections.emptyList());
        HttpClientUtil.postJsonWithSign(pushSetting.getPosUrl(), openSourcePosVoFunction.apply(openSourcePosVo), ResponseVo.class, headers);
    }

    private OpenSourcePosVo calcOpenSourcePosVo(PositionDto position, PushSetting pushSetting) {
        OpenSourcePosVo openSourcePosVo = new OpenSourcePosVo();
        BeanUtils.copyProperties(position, openSourcePosVo);
        // 逆向解析地址
        Boolean parseAddr = Optional.ofNullable(pushSetting)
                .map(PushSetting::getPosParseAddrSwitch)
                .orElse(Boolean.FALSE);
        String address = parseAddr ? mapService.getAddress(position.getLon(), position.getLat()) : null;
        openSourcePosVo.setAddress(address);
        return openSourcePosVo;
    }

    private PushSetting getPosConfig(String imei) {
        RemoteCarResDto car = deviceService.getByImei(imei);
        if (Objects.isNull(car)) {
            log.error("imei{}对应设备不存在", imei);
            return null;
        }
        return pushSettingMapper.findPosSettingByEntId(car.getEntId());
    }

    private static String getFkIdKey(Long fkId, Integer fkIdType) {
        return fkId + "_" + fkIdType;
    }

    private static Pair<Integer, Long> getFkId(String fkIdKey) {
        String[] split = fkIdKey.split("_");
        return Pair.of(Integer.valueOf(split[1]), Long.valueOf(split[0]));
    }
}
