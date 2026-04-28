package com.swd.ljdw.multimedia.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.feign.device.RemoteCarFunctionService;
import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionReqDto;
import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceMessageDto;
import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceMessageRelevancyDto;
import com.swd.ljdw.api.pojo.user.userdto.InformationCard;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.commons.constant.MachineTypeID;
import com.swd.ljdw.commons.constant.MqConstant;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.multimedia.constant.ExperienceInfo;
import com.swd.ljdw.multimedia.constant.MachineTypeNameConstant;
import com.swd.ljdw.multimedia.constant.OrderMatchConstant;
import com.swd.ljdw.multimedia.constant.RemoteControlConstant;
import com.swd.ljdw.multimedia.constant.VoiceConstant;
import com.swd.ljdw.multimedia.constant.VoiceStatusConstant;
import com.swd.ljdw.multimedia.entity.dto.CarDto;
import com.swd.ljdw.multimedia.entity.dto.MergeVoiceAddConfigVo;
import com.swd.ljdw.multimedia.entity.dto.OrderLog;
import com.swd.ljdw.multimedia.entity.dto.RemoteControl;
import com.swd.ljdw.multimedia.entity.dto.UserCarVo;
import com.swd.ljdw.multimedia.entity.dto.VoiceCheckOnlineVo;
import com.swd.ljdw.multimedia.entity.dto.VoiceControlDto;
import com.swd.ljdw.multimedia.entity.dto.VoiceStatusVo;
import com.swd.ljdw.multimedia.entity.dto.gateway.MqMsg;
import com.swd.ljdw.multimedia.entity.dto.gateway.TerControl;
import com.swd.ljdw.multimedia.entity.dto.res.VideoList;
import com.swd.ljdw.multimedia.entity.dto.res.VideoResourceList;
import com.swd.ljdw.multimedia.mapper.core.VoiceMessageRelevancyDao;
import com.swd.ljdw.multimedia.rocketmq.MQProducer;
import com.swd.ljdw.multimedia.service.AuthService;
import com.swd.ljdw.multimedia.service.MergeVoiceService;
import com.swd.ljdw.multimedia.service.RedisService;
import com.swd.ljdw.multimedia.service.RemoteControlService;
import com.swd.ljdw.multimedia.service.VoiceMessageService;
import com.swd.ljdw.multimedia.service.feign.CarService;
import com.swd.ljdw.multimedia.service.feign.OrderLogService;
import com.swd.ljdw.multimedia.util.RedisUtil;
import com.swd.ljdw.multimedia.util.StringUtil;
import com.swd.ljdw.multimedia.util.VoiceUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * @author admin
 */
@Slf4j
@Service
public class RemoteControlServiceImpl implements RemoteControlService {

    @Autowired
    private VoiceMessageService voiceMessageService;
    @Autowired
    private RedisService redisService;
    @Autowired(required = false)
    private VoiceMessageRelevancyDao voiceMessageRelevancyDao;
    @Autowired
    private RemoteCarService remoteCarService;
    @Autowired
    private CarService carService;
    @Autowired
    private OrderLogService orderLogService;
    @Autowired
    private AuthService authService;
    @Autowired
    private RemoteCarFunctionService remoteCarFunctionService;
    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;
    @Autowired
    private MergeVoiceService mergeVoiceService;
    @Autowired
    private MQProducer mQProducer;

    @Override
    public JsonResult voiceControl(TokenUser tokenUser, RemoteControl remoteControl) {

        Integer fkIdType = remoteControl.getFkIdType();
        Long fkId = remoteControl.getFkId();
        String lang = remoteControl.getLang();
        Long carId = remoteControl.getCarId();
        Integer voiceType = remoteControl.getVoiceType();

        //判断用户是否有操作的权限
        authService.checkDeviceAuth(tokenUser, remoteControl.getCarId());
        JsonResult<RemoteCarResDto> byCarIdFeign = remoteCarService.getByCarIdFeign(carId);
        CarDto car = new CarDto();
        if (byCarIdFeign.getData() != null){
            car = BeanUtil.copyProperties(byCarIdFeign.getData(), CarDto.class);
        }
        String imei = car.getImei();
        if (car == null || StringUtil.isBlank(imei)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        //车辆未激活时 不发送指令
        if (car.getActiveTime() == null) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
        String requestId = null;
        // tr11 合并录音指令时间转换
        if (MachineTypeID.mergeVoiceMachineType.contains(car.getMachineType())){
            requestId = IdUtil.getSnowflake(0L, 0L).nextIdStr();
            MergeVoiceAddConfigVo subVoiceConfig = mergeVoiceService.getSubVoiceConfig(car.getCarId());
            Long mergeVoiceTime = subVoiceConfig.getMergeVoiceTimeConfig();
            Long count = mergeVoiceTime / 60L;
            String paramName = remoteControl.getParamName();
            String paramNameRes = String.format(paramName, count);
            remoteControl.setParamName(paramNameRes);
        }
        //生成流水号
        String serNO = StringUtil.getUUID();

        UserCarVo userCarVo = new UserCarVo();
        userCarVo.setCarId(carId);
        userCarVo.setFkId(fkId);
        userCarVo.setFkIdType(fkIdType);
        userCarVo.setMachineName(car.getMachineName());
        userCarVo.setImei(imei);
        userCarVo.setSerNO(serNO);
        userCarVo.setVoiceType(remoteControl.getVoiceType());

        //是否在线 录音暂不支持离线指令
        VoiceCheckOnlineVo checkOnlineVo = checkOnLine(remoteControl, car, userCarVo);
        if (Objects.nonNull(checkOnlineVo) && Objects.equals(checkOnlineVo.getOnline(), Boolean.FALSE)) {
            throw new BaseException(ErrorTranslateCode.DEVICE_OFFLINE);
        }

        if (VoiceConstant.VoiceTypeEnum.CLOSE_RECORD.getCode() == voiceType) {
            //unlock device 30s
//            voiceMessageService.updateDeviceLockTime(imei, 30);
            //先直接10秒后解锁
            //update the last time auto-record order updateTime ,which the updateTime is null
            RemoteVoiceMessageDto message = voiceMessageService.getLastTimeAutoRecordByCarId(carId);
            if (message != null && StringUtil.isBlank(message.getUpdateTime())) {
                message.setUpdateTime(DateTimeUtil.getUTCNowTime());
                voiceMessageService.syncUpdateById(message);
            }
        } else {
            //设备是否录音中
            Boolean isRecording = voiceMessageService.checkDeviceIsRecording(imei);
            if (Boolean.TRUE.equals(isRecording)) {
                throw new BaseException(ErrorTranslateCode.DEVICE_RECORDING);
            }
            // 默认为空，也就是十秒钟自动释放锁
            Integer durationTime = null;
            if (Objects.equals(car.getMachineType(), MachineTypeID.TR11)) {
                MergeVoiceAddConfigVo subVoiceConfig = mergeVoiceService.getSubVoiceConfig(car.getCarId());
                // 此处-100s的原因是因为lockDeviceByVoiceType默认会加上200s
                Long mergeVoiceTimeConfigTime = subVoiceConfig.getMergeVoiceTimeConfig() - 100L;
                durationTime = Integer.parseInt(mergeVoiceTimeConfigTime.toString());
            }
            voiceMessageService.lockDeviceByVoiceType(voiceType, imei, durationTime);
            //手动未完成切成自动，也要更新上一次的手动的结束时间
            RemoteVoiceMessageDto message = voiceMessageService.getLastTimeManualRecordByCarId(carId);
            if (message != null && StringUtil.isBlank(message.getUpdateTime())) {
                message.setUpdateTime(DateTimeUtil.getUTCNowTime());
                voiceMessageService.updateById(message);
            }
        }

        String time = DateTimeUtil.getUTCNowTime();
        //1.start record voice message
        //1.1 record the order value
        RemoteVoiceMessageDto first = new RemoteVoiceMessageDto();
        VoiceUtil.setCommomVoiceMessage(first, userCarVo);
        first.setRequestId(requestId);
        first.setMsg(remoteControl.getParamName());
        first.setSender(VoiceConstant.SENDER_USER);
        first.setCreateTime(time);
        voiceMessageService.saveIndependent(first);

        //2 record the order Success or not
        RemoteVoiceMessageDto sencod = new RemoteVoiceMessageDto();
        VoiceUtil.setCommomVoiceMessage(sencod, userCarVo);
        //2.1 deal order （开/关 自动录音....）
        sencod.setMsg("Order Execute");
        sencod.setRequestId(requestId);
        //让maintain每五秒检查 执行回复2 的状态  (check the order succ or not )
        sencod.setMsgType(VoiceConstant.ExpireMsgTypeEnum.EXECUTE_ANSWER.getCode());
        sencod.setState(VoiceConstant.StateEnum.SEND_OUT.getCode());
        sencod.setCreateTime(DateTimeUtil.add(time, 1, Calendar.SECOND));
        voiceMessageService.saveIndependent(sencod);

        //3. 手动录音补执行结果数据  3分钟后检测是否录音成功，后续修改该状态（定时任务检测）若成功则设置为 EXECUT_RESULT 执行结果成功
        if (VoiceConstant.VoiceTypeEnum.MANUAL_RECORD.getCode() == voiceType) {
            sencod.setMsg("Manual Recording");
            sencod.setMsgType(VoiceConstant.ExpireMsgTypeEnum.WAIT_CHECK.getCode());
            sencod.setCreateTime(time);
            voiceMessageService.saveIndependent(sencod);
        } else if (VoiceConstant.VoiceTypeEnum.AUTO_RECORD.getCode() == voiceType) {
            sencod.setMsg("Auto Recording");
            sencod.setMsgType(VoiceConstant.ExpireMsgTypeEnum.VOICE_FILE.getCode());
            sencod.setCreateTime(time);
            voiceMessageService.saveIndependent(sencod);
        }

        //设置IMEI 及流水号
        remoteControl.setSerNO(serNO);
        remoteControl.setImei(car.getImei());
        String queueKey = redisService.get(RedisUtil.getTerHashId(car.getImei()), RedisConstant.REDIS_TER_GATE_QUEUE);

        if (queueKey == null) {
            throw new BaseException(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS);
        }

        // tr11 录音指令添加唯一标识
        if (MachineTypeID.mergeVoiceMachineType.contains(car.getMachineType())){
            String doParamNameRes = remoteControl.getParamName().replace("#", "," + requestId + "#");
            remoteControl.setParamName(doParamNameRes);
        }

        /**发送消息到对应的队列*/
        TerControl terControl=new TerControl();
        terControl.setControlType(remoteControl.getControlType());
        terControl.setImei(car.getImei());
        terControl.setControlName(remoteControl.getParamName());
        terControl.setControlParam(remoteControl.getParamValue());

        MqMsg mqMsg=new MqMsg(MqMsgIdConstant.MQ_MSG_ID_CONTROL_TER,serNO,MqConstant.EXCHANGE_UP_ORDER,MqConstant.ROUTING_KEY_SWD_LJDW_WEB_CLIENT_01,terControl,0);
        /**发送消息到队列*/
        mQProducer.sendDataToQueue(queueKey, JSONObject.toJSONString(mqMsg));

        //调用设备服务下发指令
//        RemoteRemoteControlReqDto remoteRemoteControlReqDto = BeanUtil.copyProperties(remoteControl, RemoteRemoteControlReqDto.class);
//        carService.remoteControl(remoteRemoteControlReqDto);

        //缓存 好让maintain 定期5s更新
        editCmdCache(serNO, remoteControl);
        mqMsg.setState(RemoteControlConstant.STATE_CONTROL_SEND_NO);
        editCmdMqMsgCache(serNO, mqMsg);

        //持久化发送日志
        VoiceControlDto controlDto = new VoiceControlDto();
        BeanUtils.copyProperties(remoteControl, controlDto);
        controlDto.setCarNO(car.getCarNO());
        controlDto.setMachineName(car.getMachineName());
        controlDto.setVoiceType(voiceType);
        orderLogService.insertOnlineByRemote(controlDto);

        //设置录音消息列表
        RemoteVoiceMessageRelevancyDto voiceMessageRelevancy = new RemoteVoiceMessageRelevancyDto();
        voiceMessageRelevancy.setImei(car.getImei());
        voiceMessageRelevancy.setFkId(fkId);
        voiceMessageRelevancy.setFkIdType(fkIdType);
        RemoteVoiceMessageRelevancyDto voiceMessageRelevancy1 = voiceMessageRelevancyDao.findByImei(voiceMessageRelevancy);
        if (voiceMessageRelevancy1 == null) {
            String id = UUID.randomUUID().toString().replace("-", "").toLowerCase();
            String nowTime = DateTimeUtil.getNowTime();
            voiceMessageRelevancy.setId(id);
            voiceMessageRelevancy.setCreateTime(nowTime);
            voiceMessageRelevancyDao.insertVoiceMessageRelevancy(voiceMessageRelevancy);
        }

        return JsonResponseUtil.succ(serNO);
    }

    @Override
    public VoiceCheckOnlineVo checkOnLine(RemoteControl remoteControl, CarDto car, UserCarVo userCarVo) {
        String onLine = redisService.get(RedisUtil.getTerHashId(car.getImei()), RedisConstant.REDIS_TER_ONLINE);
        if (StringUtil.isBlank(onLine) || onLine.equals("0")) {
            String time = DateTimeUtil.getUTCNowTime();
            RemoteVoiceMessageDto first = new RemoteVoiceMessageDto();
            VoiceUtil.setCommomVoiceMessage(first, userCarVo);
            first.setMsg(remoteControl.getParamName());
            first.setSender(VoiceConstant.SENDER_USER);
            first.setCreateTime(time);
            voiceMessageService.saveIndependent(first);

            //设备离线
            RemoteVoiceMessageDto offline = new RemoteVoiceMessageDto();
            BeanUtils.copyProperties(first, offline);
            offline.setState(VoiceConstant.StateEnum.FAIL.getCode());
            offline.setMsg(VoiceConstant.MSG_CAR_OFFLINE);
            offline.setMsgType(VoiceConstant.ExpireMsgTypeEnum.OFFICE.getCode());
            offline.setCreateTime(time);
            voiceMessageService.saveIndependent(offline);
            return new VoiceCheckOnlineVo(Boolean.FALSE);
        }
        return new VoiceCheckOnlineVo(Boolean.TRUE);
    }

    @Override
    public VoiceStatusVo getVoiceStatus(Long carId, Integer voiceQuality, Integer retryCount) {
        voiceQuality = Objects.isNull(voiceQuality) ? VoiceConstant.GENERAL_QUALITY_VOICE : voiceQuality;
        JsonResult<RemoteCarResDto> byCarIdFeign = remoteCarService.getByCarIdFeign(carId);
        CarDto car = new CarDto();
        if(byCarIdFeign.getData() != null){
            car = BeanUtil.copyProperties(byCarIdFeign.getData(), CarDto.class);
        }
        if (Objects.isNull(car)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        String imei = car.getImei();
        String voiceLockKey = RedisUtil.getVoiceLockKey(imei);
        Integer machineType = car.getMachineType();
        VoiceStatusVo voiceStatusVo = new VoiceStatusVo();
        voiceStatusVo.setVoiceStatus(VoiceStatusConstant.VOICE_CLOSE);
        OrderLog voiceLastLog = orderLogService.getVoiceLastLog(carId, VoiceConstant.ExpireMsgTypeEnum.EXECUT_RESULT.getCode());
        if (Objects.isNull(voiceLastLog)) {
            // 第一个条指令在执行过程中保持录音状态
            voiceLastLog = orderLogService.getVoiceLastLog(carId, null);
            if (Objects.isNull(voiceLastLog)) {
                return voiceStatusVo;
            }
        }
        int voiceType = Objects.isNull(voiceLastLog.getVoiceType()) ? VoiceConstant.VoiceTypeEnum.DEFAULT.getCode() : voiceLastLog.getVoiceType();
        Boolean voiceIsLock = voiceMessageService.checkDeviceIsRecording(imei);
        if (!voiceIsLock) {
            return voiceStatusVo;
        }
        if (VoiceConstant.VoiceTypeEnum.MANUAL_RECORD.getCode() == voiceType) {
            //属于永久锁则删除，不属于则更新录音状态
            long expire = redisService.getExpire(voiceLockKey);
            if (expire == 0) {
                redisService.del(voiceLockKey);
            } else {
                voiceStatusVo.setVoiceStatus(VoiceStatusConstant.MANUAL_VOICE_RECORDING);
            }
        } else if (VoiceConstant.VoiceTypeEnum.AUTO_RECORD.getCode() == voiceType) {
            //有录音锁且开启指令->更新录音状态：1.智能录音开启 2.自动录音开启
            Map<Integer, String> orderMap = OrderMatchConstant.getVoiceOpenOrder(machineType, voiceQuality);
            for (Map.Entry<Integer, String> entry : orderMap.entrySet()) {
                if (voiceLastLog.getOrderValue().contains(entry.getValue())) {
                    voiceStatusVo.setVoiceStatus(entry.getKey());
                }
            }
        } else if (VoiceConstant.VoiceTypeEnum.CLOSE_RECORD.getCode() == voiceType) {
            Map<Integer, String> voiceCloseOrderMap = OrderMatchConstant.getVoiceCloseOrder(machineType, voiceQuality);
            //有录音锁且关闭指令->删掉录音锁&允许录音
            String smartVoiceCloseOrder = voiceCloseOrderMap.get(VoiceStatusConstant.SMART_VOICE_CLOSE);
            if (StringUtil.isNotBlank(smartVoiceCloseOrder) && voiceLastLog.getOrderValue().contains(smartVoiceCloseOrder)) {
                OrderLog sendingOrderLog = orderLogService.getVoiceLastLog(carId, VoiceConstant.ExpireMsgTypeEnum.EXECUTE_ANSWER.getCode());
                if (Objects.isNull(sendingOrderLog)) {
                    redisService.del(voiceLockKey);
                    return voiceStatusVo;
                }
                //如果存在还没执行完的开启指令，则让app端的5s轮询过渡，并重新获取状态
                String smartVoiceOpenOrder = OrderMatchConstant.getVoiceOpenOrder(machineType, voiceQuality).get(VoiceStatusConstant.SMART_VOICE_OPEN);
                if (sendingOrderLog.getOrderValue().contains(smartVoiceOpenOrder) && retryCount > 0) {
                    retryCount--;
                    try {
                        TimeUnit.SECONDS.sleep(3);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    return getVoiceStatus(carId, voiceQuality, retryCount);
                }
            }
            String autoVoiceCloseOrder = voiceCloseOrderMap.get(VoiceStatusConstant.AUTO_VOICE_CLOSE);
            if (StringUtil.isNotBlank(autoVoiceCloseOrder) && voiceLastLog.getOrderValue().contains(autoVoiceCloseOrder)) {
                OrderLog sendingOrderLog = orderLogService.getVoiceLastLog(carId, VoiceConstant.ExpireMsgTypeEnum.EXECUTE_ANSWER.getCode());
                if (Objects.isNull(sendingOrderLog)) {
                    redisService.del(voiceLockKey);
                    return voiceStatusVo;
                }
                //如果存在还没执行完的开启指令，则让app端的5s轮询过渡，并重新获取状态
                String autoVoiceOpenOrder = OrderMatchConstant.getVoiceOpenOrder(machineType, voiceQuality).get(VoiceStatusConstant.AUTO_VOICE_OPEN);
                if (sendingOrderLog.getOrderValue().contains(autoVoiceOpenOrder) && retryCount > 0) {
                    retryCount--;
                    try {
                        TimeUnit.SECONDS.sleep(3);
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                    return getVoiceStatus(carId, voiceQuality, retryCount);
                }
            }
        }
        return voiceStatusVo;
    }

    @Override
    public VideoList getVideoListRes(String serNO, String startTime, String endTimeReq, Integer timeZoneSecond) {
        VideoList videoList = carService.getVideoListRes(serNO);
        if (Objects.isNull(videoList)){
            log.warn("getVideoListRes is null, serNO:{}, startTime:{}, endTimeReq:{}", serNO, startTime, endTimeReq);
            return null;
        }
        CarDto carDto = carService.getByImei(videoList.getImei());
        RemoteValidCarVersionReqDto remoteValidCarVersionReqDto = new RemoteValidCarVersionReqDto();
        remoteValidCarVersionReqDto.setCarIds(Lists.newArrayList(carDto.getCarId()));
        remoteValidCarVersionReqDto.setFunctionId(1022L);
        JsonResult<List<Long>> listJsonResult = remoteCarFunctionService.filterCarVersion(remoteValidCarVersionReqDto);
        List<Long> carIdList = Optional.ofNullable(listJsonResult).map(JsonResult::getData).orElse(Collections.emptyList());
        if (CollectionUtils.isEmpty(carIdList)){
            TokenUser tokenUser = UserContextHolder.getCurrentUser().get();
            InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                    tokenUser.getEntId(),
                    ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                    ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
            ).getData();
            throw new BaseException("10070", "40005", "版本管控", informationCard);
        }
        String imei = videoList.getImei();
        String typeStr = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, "type");
        String[] type = typeStr.split(",");
        Integer machineType = Integer.parseInt(type[0]);
        List<VideoResourceList> result = getVideoResourceLists(startTime, endTimeReq, timeZoneSecond, videoList, machineType);
        videoList.setVideoResourceLists(result);
        return videoList;
    }

    @Override
    public List<VideoResourceList> getVideoResourceLists(String startTime, String endTimeReq, Integer timeZoneSecond,
                                                         VideoList videoList, Integer machineType) {
        String videoStartTime = startTime;
        String videoEndTime = endTimeReq;
        if (MachineTypeNameConstant.V6_MACHINE_TYPE.equals(machineType)) {
            // 只针对V6型号，协议固定是UTC+8，前端startTime和endTime传的是当地时区时间，故转成UTC+8
            videoStartTime = DateTimeUtil.convertLocalTimeToUTC0(startTime, timeZoneSecond);
            videoStartTime = DateTimeUtil.converUtC0ToLoaclTime(videoStartTime, 28800);
            videoEndTime = DateTimeUtil.convertLocalTimeToUTC0(endTimeReq, timeZoneSecond);
            videoEndTime = DateTimeUtil.converUtC0ToLoaclTime(videoEndTime, 28800);
        }
        //取音视频资源列表整合相邻的时间片断
        ArrayList<VideoResourceList> result = new ArrayList<>();
        int resultPointer = 0;
        List<VideoResourceList> videoResourceLists = videoList.getVideoResourceLists();
        //整合视频资源时间列表
        for (int i = 0; i < videoResourceLists.size(); i++) {
            //音视频资源列表的时间
            DateTime listBeginTime = DateUtil.parse(videoResourceLists.get(i).getBeginTime());
            DateTime listEndTime = DateUtil.parse(videoResourceLists.get(i).getEndTime());
            if(i == 0){
                DateTime beginDate = DateUtil.parse(videoStartTime);
                if(listBeginTime.getTime() < beginDate.getTime()){
                    videoResourceLists.get(i).setBeginTime(startTime);
                }
                result.add(videoResourceLists.get(i));
                continue;
            }
            //结果列表末尾的结束时间
            DateTime endTime = DateUtil.parse(result.get(resultPointer).getEndTime());
            if(i == videoResourceLists.size() - 1){
                DateTime endDate = DateUtil.parse(videoEndTime);
                if(listEndTime.getTime() > endDate.getTime()){
                    videoResourceLists.get(i).setEndTime(endTimeReq);
                }
                result.add(videoResourceLists.get(i));
                break;
            }
            //判断上一段的结束时间是否和下一段的开始时间相等或相差1s;
            if(endTime.equals(listBeginTime) || DateUtil.between(endTime, listBeginTime, DateUnit.SECOND) <= 1){
                result.get(resultPointer).setEndTime(videoResourceLists.get(i).getEndTime());
            }else {
                result.add(videoResourceLists.get(i));
                resultPointer++;
            }
        }
        if (MachineTypeNameConstant.V6_MACHINE_TYPE.equals(machineType)) {
            result.forEach(val -> {
                String convertBeginTime = val.getBeginTime();
                convertBeginTime = DateTimeUtil.convertLocalTimeToUTC0(convertBeginTime, 28800);
                convertBeginTime = DateTimeUtil.converUtC0ToLoaclTime(convertBeginTime, timeZoneSecond);
                val.setBeginTime(convertBeginTime);
                String convertEndTime = val.getEndTime();
                convertEndTime = DateTimeUtil.convertLocalTimeToUTC0(convertEndTime, 28800);
                convertEndTime = DateTimeUtil.converUtC0ToLoaclTime(convertEndTime, timeZoneSecond);
                val.setEndTime(convertEndTime);
            });
        }
        return result;
    }

    @Override
    public VideoList createExperienceVideoList(String serNO, String startTime, String endTime) {
        String carJson = redisService.get(RedisConstant.REDIS_EXPERIENCE_SERIAL_NUMBER + serNO);
        if (carJson == null) {
            log.debug("Redis中不存在改serNo的设备信息");
            return null;
        }
        CarDto car = JSON.parseObject(carJson, CarDto.class);
        VideoList videoList = new VideoList();
        videoList.setSerialNo(serNO);
        videoList.setImei(car.getImei());
        videoList.setMachineSerialNo(car.getMachineType() + 6000);// 随便定的流水号
        videoList.setResourceTotal(48);
        videoList.setSerialNum(2);
        videoList.setTotalPackage(2);
        videoList.setVideoResourceLists(this.createVideoResourceList(startTime));
        return videoList;
    }

    private void editCmdCache(String serNo, RemoteControl remoteControlCache) {
        redisService.set(RedisConstant.REMOTE_CONTROL, serNo, JSONObject.toJSONString(remoteControlCache));
    }

    @Override
    public List<VideoResourceList> createVideoResourceList(String startTime) {
        String videoListJson = ExperienceInfo.VIDEO_LIST_JSON;
        List<VideoResourceList> list = JSONUtil.toList(videoListJson, VideoResourceList.class);
        String date = startTime.substring(0, 10);
        list.forEach(videoResource -> {
            String beginTime = videoResource.getBeginTime().substring(10);
            String endTime = videoResource.getEndTime().substring(10);
            videoResource.setBeginTime(date + beginTime);
            videoResource.setEndTime(date + endTime);
        });
        return list;
    }

    private void editCmdMqMsgCache(String serNO, MqMsg mqMsgCache) {
        redisService.set(RedisConstant.REMOTE_CONTROL_MQMSG, serNO, JSONObject.toJSONString(mqMsgCache));
    }

}
