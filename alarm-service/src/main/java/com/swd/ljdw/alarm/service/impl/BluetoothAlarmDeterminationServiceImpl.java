package com.swd.ljdw.alarm.service.impl;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.alarm.config.ConsumerConfig;
import com.swd.ljdw.alarm.entity.dto.cache.Terminal;
import com.swd.ljdw.alarm.entity.dto.mid.AlarmDto;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.service.AlarmHandler;
import com.swd.ljdw.alarm.service.BluetoothAlarmDeterminationService;
import com.swd.ljdw.alarm.service.DeviceService;
import com.swd.ljdw.alarm.service.MQProducer;
import com.swd.ljdw.alarm.service.PlatformAlarmProducer;
import com.swd.ljdw.alarm.service.PositionRedisService;
import com.swd.ljdw.alarm.service.RedisService;
import com.swd.ljdw.alarm.service.TerminalCacheService;
import com.swd.ljdw.alarm.util.DateTimeUtil;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.CarAlarmSwitchConstant;
import com.swd.ljdw.commons.constant.PositionEumDef;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.StringJoiner;

@Slf4j
@Service
public class BluetoothAlarmDeterminationServiceImpl implements BluetoothAlarmDeterminationService {

    @Autowired
    private PositionRedisService positionRedisService;
    @Autowired
    private TerminalCacheService terminalCacheService;
    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private List<AlarmHandler> alarmHandlerList;
    @Autowired
    private RedisService redisService;
    @Autowired
    private List<PlatformAlarmProducer> platformAlarmProducerList;
    @Autowired
    private ConsumerConfig consumerConfig;
    @Autowired
    private ThreadPoolTaskExecutor alarmAsyncExecutor;
    @Value("${spring.profiles.active}")
    private String environment;

    /**
     * 告警处理器
     * 通过{@link BluetoothAlarmDeterminationServiceImpl#postConstruct()}初始化
     */
    private Map<Integer, AlarmHandler> alarmHandlerMap;

    @PostConstruct
    private void postConstruct() {
        initAlarmHandlerMap();
    }

    private void initAlarmHandlerMap() {
        if (CollectionUtils.isEmpty(alarmHandlerList)) {
            alarmHandlerMap = Collections.emptyMap();
            return;
        }

        Map<Integer, AlarmHandler> tempMap = new HashMap<>(alarmHandlerList.size());
        for (AlarmHandler alarmHandler : alarmHandlerList) {
            int alarmId = alarmHandler.handleAlarmId();
            AlarmHandler usedAlarmHandler = tempMap.putIfAbsent(alarmId, alarmHandler);
            if (Objects.nonNull(usedAlarmHandler)) {
                log.warn("告警{}处理器存在不同处理：已使用{}，未使用{}", alarmId, usedAlarmHandler, alarmHandler);
            }
        }
        alarmHandlerMap = Collections.unmodifiableMap(tempMap);
    }

    //同一设备,避免数据的并发处理产生异常
    @Override
    public void alarmDetermination(PositionDto position) {
        String imei = position.getImei();
        if (StringUtils.isBlank(imei)) {
            log.error("imei为空，数据{}", position);
            return;
        }
        try {
            //处理当前数据
            alarmDeterminationProcess(position);
        } catch (Exception e) {
            log.error("positionHandle异常", e);
        }
    }

    @Override
    public void alarmDeterminationProcess(PositionDto position) {
        String mac = position.getExDataMap().get("mac");
        String bizType = position.getExDataMap().get(PositionEumDef.BLUETOOTH_BIZ_TYPE);
        PositionDto prePosition = positionRedisService.getBluetoothPrePosition(position.getImei(), RedisConstant.getRedisTerBluetoothLastPos(mac, bizType));
        machineAlarmHandle(prePosition, position);
        positionRedisService.modifyBluetoothLatestPosition(position, mac, bizType);
        // 批量入库处理
        if (!position.getTerStatusFlag()) {
            mqProducer.sendInsertBluetoothPosition(JSON.toJSONString(position), position.getImei());
        }
    }


    private void machineAlarmHandle(PositionDto prePosition, PositionDto position) {
        String imei = position.getImei();
        Terminal ter = terminalCacheService.getTypeByImei(position.getImei());
        if (ter == null) {
            return;
        }
        Map<Integer, CarAlarmSwitch> carAlarmSwitchMap = terminalCacheService.getCarAlarmSwitch(imei);
        //单车总开关
        boolean carAlarmAllOpen = carAlarmSwitchMap.get(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_ALL).getIsOpen();
        if (!carAlarmAllOpen) {
            return;
        }
        //长期静止设备，状态数据产生报警，定位时间复用的旧时间可能是数天前的
        //报警时间，如果是心跳包，则用当前时间；若为定位包，则用定位时间
        String alarmTime = position.getTerStatusFlag() ? DateTimeUtil.getUTCNowTime() : DateTimeUtil.getUTCTime(position.getLongTime());
        Map<String, String> lastAlarmsTime = terminalCacheService.getPreAlarmsTime(imei);


        //优化  2025年7月1日15:01:09
        List<String> results = new ArrayList<>();
        for (PlatformAlarmProducer producer : platformAlarmProducerList) {
            try {
                String result = producer.produce(prePosition, position, carAlarmSwitchMap, alarmTime, lastAlarmsTime);
                if (!Objects.equals(result, PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE)) {
                    results.add(result);
                }
            } catch (Exception e) {
                log.error("{}告警处理异常", JSON.toJSONString(position), e);
            }
        }

        StringJoiner stringJoiner = new StringJoiner(":");
        stringJoiner.add(position.getAlarm());
        results.forEach(stringJoiner::add);

        position.setAlarm(stringJoiner.toString());

        String alarms = position.getAlarm();
        //控制在100字符以内，不然入库会报错
        if (position.getAlarm().length() > 100) {
            String tmpAlarm = position.getAlarm().substring(0, 100);
            alarms = tmpAlarm.substring(0, tmpAlarm.lastIndexOf(":"));
        }
        List<AlarmDto> alarmDtoList = alarmExString2AlarmDto(alarms);
        Collections.sort(alarmDtoList);


        if (alarmDtoList.size() > 10) {
            log.warn("报警数量={}，截取10个，原始数据={}", alarmDtoList.size(), position);
            alarmDtoList = alarmDtoList.subList(0, 10);
            alarms = alarmDto2AlarmExString(alarmDtoList);
        } else {
            alarms = alarmDto2AlarmExString(alarmDtoList);
        }
        log.info("imei:{},产生的告警:{}",position.getImei(),alarmDtoList);
        // 告警触发的业务处理
        for (AlarmDto alarmDto : alarmDtoList) {
            alarmHandlerMap.getOrDefault(Integer.valueOf(alarmDto.getAlarmId()), AlarmHandler.DEFAULT)
                    .handle(prePosition, position, alarmDto);
        }
        List<AlarmDto> validAlarms = new ArrayList<>();
        List<AlarmDto> invalidAlarms = new ArrayList<>();
        //alarmsTime记录最后一次报警的时间，当前alarm里相同ID有多个报警不影响，因为报警时间是一样的，取一个就行，当前代码即取了最后一个
        Map<String, String> alarmsTime = new HashMap<>();
        for (AlarmDto dto : alarmDtoList) {
            String alarmId = dto.getAlarmId();
            String lastTime = lastAlarmsTime.get(alarmId);
            int alarmIdInt = Integer.parseInt(alarmId);
            if (StringUtils.isBlank(lastTime)) {
                validAlarms.add(dto);
                alarmsTime.put(alarmId, alarmTime);
                continue;
            }

            // 无需校验报警时间的，直接加入
            if (AlarmTypeConstant.NO_CHECK_TIME_ALARM_LIST.contains(alarmIdInt)) {
                validAlarms.add(dto);
                continue;
            }

            //上一次报警时间~当前报警时间的时间间隔，单位：秒
            int interval = DateTimeUtil.diffSeconds(alarmTime, lastTime);
            if (interval > consumerConfig.getAlarmIntervalSecond()) {
                validAlarms.add(dto);
                alarmsTime.put(alarmId, alarmTime);
            } else {
                invalidAlarms.add(dto);
            }
        }
        if (invalidAlarms.size() > 0) {
            log.debug("报警时间限制alarms={},定位数据=【{}】", alarmDto2AlarmExString(invalidAlarms), position);
        }
        if (validAlarms.size() > 0){
            log.info("imei:{},有效告警:{}",position.getImei(),validAlarms);
        }
        if (alarmsTime.size() > 0) {
            lastAlarmsTime.putAll(alarmsTime);
            terminalCacheService.updateAlarmTime(imei, lastAlarmsTime);
        }
        /*
         * alarms和filterValidAlarm区别：
         * alarms的通过设备告警开关判定的就会进machineAlarm表
         * 但在此基础上，在filterValidAlarm中的才会触发告警推送
         */
        position.setAlarm(alarms);
        position.setFilterValidAlarm(alarmDto2AlarmExString(validAlarms));
        if (StringUtils.isNotBlank(alarms)) {
            //兼容旧格式，alarm接收的pointDt是时间戳
            PositionDto pos = new PositionDto();
            BeanUtils.copyProperties(position, pos);
            pos.setPointDt(position.getLongTime().toString());

            // 使用线程池执行异步任务
            alarmAsyncExecutor.execute(() -> {
                try {
                    mqProducer.sendAlarm(pos);
                } catch (Exception e) {
                    log.error("异步发送告警消息失败，position={}", JSON.toJSONString(pos), e);
                }
            });
        }
    }


    private List<AlarmDto> alarmExString2AlarmDto(String alarm) {
        List<AlarmDto> alarmDtoList = new ArrayList<>();
        if (StringUtils.isBlank(alarm)) {
            return alarmDtoList;
        }
        String[] pairs = alarm.split(":");
        for (String keyValue : pairs) {
            if (StringUtils.isBlank(keyValue)) {
                continue;
            }
            String[] kv = keyValue.split(",");
            if (kv.length >= 2) {
                alarmDtoList.add(new AlarmDto(kv[0], kv[1]));
            } else {
                alarmDtoList.add(new AlarmDto(kv[0], ""));
            }
        }
        return alarmDtoList;
    }

    private String alarmDto2AlarmExString(List<AlarmDto> alarmDtoList) {
        if (alarmDtoList == null || alarmDtoList.size() <= 0) {
            return "";
        }
        StringBuilder alarm = new StringBuilder();
        for (AlarmDto dto : alarmDtoList) {
            alarm.append(":").append(dto.getAlarmId());
            if (StringUtils.isNotBlank(dto.getAlarmValue())) {
                alarm.append(",").append(dto.getAlarmValue());
            }
        }
        return alarm.toString();
    }


    private static boolean isCarFenceAlarm(int alarmIdInt) {
        return alarmIdInt == AlarmTypeConstant.ALARM_TYPE_CARRFENCE_IN
                || alarmIdInt == AlarmTypeConstant.ALARM_TYPE_CARRFENCE_OUT
                || alarmIdInt == AlarmTypeConstant.ALARM_TYPE_TYPE_DANGER_IN
                || alarmIdInt == AlarmTypeConstant.ALARM_TYPE_SAFE_OUT;
    }

    private static boolean isAcAlarmOrDoorAlarm(int alarmIdInt) {
        return alarmIdInt == AlarmTypeConstant.ALARM_TYPE_AC_ON
                || alarmIdInt == AlarmTypeConstant.ALARM_TYPE_AC_OFF
                || alarmIdInt == AlarmTypeConstant.ALARM_TYPE_DOOR_OPEN
                || alarmIdInt == AlarmTypeConstant.ALARM_TYPE_DOOR_CLOSE;
    }

    private boolean isAdsAndDsmAlarmId(Integer i) {
        if (AlarmTypeConstant.ATTACH_ALARM_LIST.contains(i)) {
            return true;
        }
        return false;
    }

}
