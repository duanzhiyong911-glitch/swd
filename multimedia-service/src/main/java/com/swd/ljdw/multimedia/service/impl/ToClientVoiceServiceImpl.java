package com.swd.ljdw.multimedia.service.impl;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.lang.UUID;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceMessageDto;
import com.swd.ljdw.api.pojo.multimedia.RemoteVoiceMessageRelevancyDto;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.multimedia.constant.*;
import com.swd.ljdw.multimedia.entity.dto.*;
import com.swd.ljdw.multimedia.entity.dto.gateway.MqMsg;
import com.swd.ljdw.multimedia.entity.dto.gateway.TerControl;
import com.swd.ljdw.multimedia.entity.po.VoicePo;
import com.swd.ljdw.multimedia.entity.pojo.*;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.multimedia.service.*;
import com.swd.ljdw.multimedia.service.feign.CarService;
import com.swd.ljdw.multimedia.service.feign.ClientFunctionOverlayService;
import com.swd.ljdw.multimedia.service.feign.OrderLogService;
import com.swd.ljdw.multimedia.rocketmq.MQProducer;
import com.swd.ljdw.multimedia.util.BeanUtil;
import com.swd.ljdw.multimedia.util.RedisUtil;
import com.swd.ljdw.multimedia.util.StringUtil;
import com.swd.ljdw.multimedia.util.VoiceUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.data.redis.core.RedisCallback;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @Description C端APP-录音
 * @Author ZCone
 * @Since 2022/11/12 11:14
 */
@Slf4j
@Service
public class ToClientVoiceServiceImpl implements ToClientVoiceService {

    @Autowired
    private RedisService redisService;
    @Autowired
    private MQProducer mQProducer;
    @Autowired
    private OrderLogService orderLogService;
    @Autowired
    private CarService carService;
    @Autowired
    private VoiceMessageService voiceMessageService;
    @Autowired
    private RemoteControlService remoteControlService;
    @Autowired
    private VoiceMessageRelevancyService voiceMessageRelevancyService;
    @Autowired
    private ClientFunctionOverlayService clientFunctionOverlayService;
    @Autowired
    private VoiceService voiceService;
    @Autowired
    private ClientUserCarBoundService clientUserCarBoundService;
    @Autowired
    private ClientUserService clientUserService;
    @Autowired
    private RedisTemplate<String, String> redisTemplate;
    @Autowired(required = false)
    @Qualifier("voiceRedisTemplate")
    private RedisTemplate<String, String> voiceRedisTemplate;

    /**
     * 录音指令 记录执行及回复过程
     *
     * @return
     * @author: saiuna
     * @Date: 2020/11/18  17:39
     */
    @Override
    public String voiceControl(ToClientRemoteControlDto remoteControl) {

        Integer userType = remoteControl.getUserType();
        Long userId = remoteControl.getUserId();
        String lang = remoteControl.getLang();
        Long carId = remoteControl.getCarId();
        Integer voiceType = remoteControl.getVoiceType();
        Integer voiceQuality = Objects.isNull(remoteControl.getVoiceQuality()) ? VoiceConstant.GENERAL_QUALITY_VOICE : remoteControl.getVoiceQuality();
        Long durationTime = Objects.isNull(remoteControl.getDurationTime()) ? VoiceConstant.DEFAULT_VOICE_TIME : remoteControl.getDurationTime();

        CarDto car = carService.getCarDtoByCarId(carId);
        String imei = car.getImei();
        if (car == null || StringUtil.isBlank(imei)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        //车辆未激活时 不发送指令
        if (car.getActiveTime() == null) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }

        /**生成流水号*/
        String serNO = StringUtil.getUUID();

        UserCarVo userCarVo = new UserCarVo();
        userCarVo.setCarId(carId);
        userCarVo.setUserId(userId);
        userCarVo.setUserType(userType);
        userCarVo.setMachineName(car.getMachineName());
        userCarVo.setImei(imei);
        userCarVo.setSerNO(serNO);
        userCarVo.setVoiceType(remoteControl.getVoiceType());

        //是否在线 录音暂不支持离线指令
        RemoteControl remoteControl1 = new RemoteControl();
        BeanUtils.copyProperties(remoteControl, remoteControl1);
        VoiceCheckOnlineVo checkOnlineVo = remoteControlService.checkOnLine(remoteControl1, car, userCarVo);
        if (Objects.nonNull(checkOnlineVo) && Objects.equals(checkOnlineVo.getOnline(), Boolean.FALSE)) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }

        if (VoiceConstant.VoiceTypeEnum.CLOSE_RECORD.getCode() == voiceType) {
            //unlock device 30s
            voiceMessageService.updateDeviceLockTime(imei, 30);
            //先直接10秒后解锁
//			remoteVoiceMessageService.updateDeviceLockTime(imei, 10);
            //update the last time auto-record order updateTime ,which the updateTime is null
            RemoteVoiceMessageDto message = voiceMessageService.getLastTimeAutoRecordByCarId(carId);
            if (message != null && StringUtil.isBlank(message.getUpdateTime())) {
                message.setUpdateTime(DateTimeUtil.getUTCNowTime());
//				remoteVoiceMessageService.updateById(message);
                voiceMessageService.syncUpdateById(message);
            }
        } else {
            //设备是否录音中
            //不需要做’设备是否录音中‘的状态判定，让硬件处理
           /* Boolean isRecording = remoteVoiceMessageService.checkDeviceIsRecording(imei);
            if (isRecording) {
                throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
            }*/
            //校验录音余额，区分高清录音和普通录音(已购买无限畅享录音套餐的普通录音不需要校验余额)
            validVoiceSurplus(carId, voiceQuality, durationTime, lang);
            //添加录音锁（手动录音10分钟，自动/智能录音一直上锁）
            this.lockDeviceByVoiceType(voiceType, imei, durationTime.intValue());
            //添加完录音锁之后，查询状态值
            redisService.add(RedisConstant.REDIS_VOICE_LOCK + "_status_" + imei ,imei,60);
            //手动未完成切成自动，也要更新上一次的手动的结束时间
            RemoteVoiceMessageDto message = voiceMessageService.getLastTimeManualRecordByCarId(carId);
            if (message != null && StringUtil.isBlank(message.getUpdateTime())) {
                message.setUpdateTime(DateTimeUtil.getUTCNowTime());
                voiceMessageService.updateById(message);
                //释放手动记录时间
                redisService.del(RedisConstant.REDIS_VOICE_MANUAL_RECORD_TIME + imei);
            }
        }

//		//上锁 modified by saiuna , 自动录音才上锁
//		if (VoiceConstant.VoiceTypeEnum.AUTO_RECORD.getCode() == voiceType) {
//			voiceMessageService.lockDeviceByVoiceType(voiceType, imei);
//		}
//
//		//update the previous manual record
//		if (VoiceConstant.VoiceTypeEnum.MANUAL_RECORD.getCode() == voiceType) {
//			//锁10秒
//			voiceMessageService.updateDeviceLockTime(imei, 10);
//		}
        String time = DateTimeUtil.getUTCNowTime();
        //1.start record voice message
        //1.1 record the order value
        RemoteVoiceMessageDto first = new RemoteVoiceMessageDto();
        VoiceUtil.setCommomVoiceMessage(first, userCarVo);
        first.setMsg(remoteControl.getParamName());
        first.setSender(VoiceConstant.SENDER_USER);
        first.setCreateTime(time);
        voiceMessageService.saveIndependent(first);

        //2 record the order Success or not
        RemoteVoiceMessageDto sencod = new RemoteVoiceMessageDto();
        VoiceUtil.setCommomVoiceMessage(sencod, userCarVo);
        //2.1 deal order （开/关 自动录音....）
        sencod.setMsg("Order Execute");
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

        /**设置IMEI 及流水号*/
        remoteControl.setSerNO(serNO);
        remoteControl.setImei(car.getImei());
        String queueKey = redisService.get(RedisConstant.getTerHashId(car.getImei()), RedisConstant.REDIS_TER_GATE_QUEUE);

        if (queueKey == null) {
            throw new BaseException(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS);
        }

        /**发送消息到对应的队列*/
        TerControl terControl = new TerControl();
        terControl.setControlType(remoteControl.getControlType());
        terControl.setImei(car.getImei());
        terControl.setControlName(remoteControl.getParamName());
        terControl.setControlParam(remoteControl.getParamValue());
        terControl.setReissueInstructions(true);

        MqMsg mqMsg = new MqMsg();
        mqMsg.setData(terControl);
        /**发送消息到队列*/
        mQProducer.sendDataToQueue(RocketMQConstant.TOPIC_ORDER_RESPONSE, JSONObject.toJSONString(mqMsg));

        //删除录音中的状态
        redisService.del(VoiceStatusConstant.voice_status + car.getImei());

        //缓存 好让maintain 定期5s更新
        RemoteControl control = new RemoteControl();
        BeanUtils.copyProperties(remoteControl, control);
        redisService.set(RedisConstant.REMOTE_CONTROL, serNO, JSONObject.toJSONString(control));
        mqMsg.setState(RemoteControlConstant.STATE_CONTROL_SEND_NO);
        //去掉feign调用的方式，本地添加缓存
        redisService.set(RedisConstant.REMOTE_CONTROL_MQMSG, serNO, JSONObject.toJSONString(mqMsg));

        /**持久化发送日志*/
        VoiceControlDto controlDto = new VoiceControlDto();
        BeanUtils.copyProperties(remoteControl, controlDto);
        controlDto.setCarNO(car.getCarNO());
        controlDto.setMachineName(car.getMachineName());
        orderLogService.insertOnlineByRemote(controlDto);

        //设置录音消息列表
        RemoteVoiceMessageRelevancyDto voiceMessageRelevancy = new RemoteVoiceMessageRelevancyDto();
        voiceMessageRelevancy.setImei(car.getImei());
        voiceMessageRelevancy.setFkId(userId);
        voiceMessageRelevancy.setFkIdType(userType);
        RemoteVoiceMessageRelevancyDto voiceMessageRelevancy1 = voiceMessageRelevancyService.findByImei(voiceMessageRelevancy);
        if (voiceMessageRelevancy1 == null) {
            String id = UUID.randomUUID().toString().replace("-", "").toLowerCase();
            String nowTime = DateTimeUtil.getNowTime();
            voiceMessageRelevancy.setId(id);
            voiceMessageRelevancy.setCreateTime(nowTime);
            voiceMessageRelevancyService.insertVoiceMessageRelevancy(voiceMessageRelevancy);
        }

        return serNO;
    }

    /**
     * 根据录音类型上锁
     * @param voiceType 录音类型
     * @param imei imei号
     * @param durationTime 录音包时长
     */
    private void lockDeviceByVoiceType(Integer voiceType, String imei, Integer durationTime) {
        if (VoiceConstant.VoiceTypeEnum.MANUAL_RECORD.getCode() == voiceType) {
            if (durationTime != null) {
                //锁的时间
                int lockTime = durationTime + RedisConstant.REDIS_VOICE_EXPIRE_TIME_TO_CLIENT;
                redisService.add(RedisConstant.REDIS_VOICE_MANUAL_RECORD_TIME + imei, durationTime.toString(), lockTime);
                this.lockDevice(imei, lockTime);
            } else {
                this.lockDevice(imei, RedisConstant.REDIS_VOICE_EXPIRE_TIME);
            }
        }
        if (VoiceConstant.VoiceTypeEnum.AUTO_RECORD.getCode() == voiceType) {
            this.lockDevice(imei, -1);
        }
    }

    /**
     * 上录音锁
     * @param imei imei号
     * @param lockTime 锁时长
     */
    public void lockDevice(String imei, Integer lockTime) {
        if (lockTime >= 0) {
            redisService.setNx(RedisUtil.getVoiceLockKey(imei), imei, lockTime, TimeUnit.SECONDS);
        } else {
            redisService.setIfAbsent(RedisUtil.getVoiceLockKey(imei), imei);
        }
    }

    /**
     * 校验录音余额，区分高清录音和普通录音(已购买无限畅享录音套餐的普通录音不需要校验余额)
     *
     * @param carId        车辆id
     * @param voiceQuality 录音品质：0.普通录音 1.高清录音
     * @param durationTime 录音包时长（s）
     * @param lang         语言
     */
    private void validVoiceSurplus(Long carId, Integer voiceQuality, Long durationTime, String lang) {
        long surplus;
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        if (voiceQuality.equals(VoiceConstant.HD_QUALITY_VOICE)) {
            // 无限录音不需要校验录音余额
            Boolean voiceUnlimited = clientFunctionOverlayService.validVoiceUnlimited(carId, FunctionIdConstant.func_voice_hd_balance, utcNowTime);
            if (Objects.equals(voiceUnlimited, Boolean.TRUE)) {
                return;
            }
            ClientVoiceBalanceVo voiceBalanceVo = clientFunctionOverlayService.getVoiceBalance(carId, FunctionIdConstant.func_voice_hd_balance, utcNowTime);
            surplus = Objects.nonNull(voiceBalanceVo) ? Optional.ofNullable(voiceBalanceVo.getVoiceBalance()).orElse(0L) : 0L;
        } else {
            // 无限录音不需要校验录音余额
            Boolean voiceUnlimited = clientFunctionOverlayService.validVoiceUnlimited(carId, FunctionIdConstant.func_voice_balance, utcNowTime);
            if (Objects.equals(voiceUnlimited, Boolean.TRUE)) {
                return;
            }
            ClientVoiceBalanceVo voiceBalanceVo = clientFunctionOverlayService.getVoiceBalance(carId, FunctionIdConstant.func_voice_balance, utcNowTime);
            surplus = Objects.nonNull(voiceBalanceVo) ? Optional.ofNullable(voiceBalanceVo.getVoiceBalance()).orElse(0L) : 0L;
        }
        //录音余额时长不足
        if ((durationTime * 1000L) > surplus) {
            throw new BaseException(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
        }
    }

    @Override
    public void gatewayGeneralVoiceUsedTime(Voice voice) {
        String carIdString = redisService.get(RedisConstant.getTerHashId(voice.getImei()), RedisConstant.REDIS_TER_ID);
        if (StrUtil.isBlank(carIdString)) {
            log.info("车辆不存在,carId={}", carIdString);
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        //扣除普通录音时长
        generalVoiceHandle(Long.valueOf(carIdString), voice.getDuration().intValue());
        //判断手动录音，释放手动录音锁
        handleManualRecordLock(voice);
    }

    @Override
    public void gatewayHDVoiceUsedTime(Voice voice) {
        String carIdString = redisService.get(RedisConstant.getTerHashId(voice.getImei()), RedisConstant.REDIS_TER_ID);
        if (StrUtil.isBlank(carIdString)) {
            log.info("车辆不存在,carId={}", carIdString);
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        //扣除高清录音时长
        hdVoiceHandle(Long.valueOf(carIdString), voice.getDuration().intValue());
        //判断手动录音，释放手动录音锁
        handleManualRecordLock(voice);
    }

    //处理手动录音锁，提前释放
    private void handleManualRecordLock(Voice voice){
        if (voice != null){
            //手动录音锁时长
            String durationTime = redisService.get(RedisConstant.REDIS_VOICE_MANUAL_RECORD_TIME + voice.getImei());
            if (StringUtil.isNotBlank(durationTime) && voice.getDuration() != null){
                Long durationTimeInt = Long.parseLong(durationTime) * 1000;//秒
                //时间差
                long timeTemp = durationTimeInt - voice.getDuration();

                //过期时间
                long expire = redisService.getExpire(RedisConstant.REDIS_VOICE_MANUAL_RECORD_TIME + voice.getImei());

                long expireTemp = (expire * 1000 - voice.getDuration())/1000;//过期时间变成秒

                //时间差秒数
                long timeTempUpdate = timeTemp / 1000;
                log.info("释放手动录音锁{}---->{}---->{}", JSON.toJSONString(voice),durationTime,timeTemp);
                //更新录音锁时间
                redisService.add(RedisConstant.REDIS_VOICE_MANUAL_RECORD_TIME + voice.getImei(),String.valueOf(timeTempUpdate),(int)expireTemp);
                if (timeTemp <= 0){
                    //释放录音锁
                    redisService.del(RedisUtil.getVoiceLockKey(voice.getImei()));
                    //释放手动录音时长
                    redisService.del(RedisConstant.REDIS_VOICE_MANUAL_RECORD_TIME + voice.getImei());
                }
            }
        }
    }

    /**
     * 扣除普通录音时长
     *
     * @param carId    车辆id
     * @param duration 录音时长
     */
    private void generalVoiceHandle(Long carId, Integer duration) {
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        Boolean voiceUnlimited = clientFunctionOverlayService.validVoiceUnlimited(carId, FunctionIdConstant.func_voice_balance, utcNowTime);
        //无限畅享录音套餐，不需要扣余额
        if (Objects.equals(voiceUnlimited, Boolean.TRUE)) {
            log.info("该设备={}拥有无限畅享录音套餐，无需扣录音时长", carId);
            return;
        }
        List<ClientVoiceBalanceVo> availableVoices = clientFunctionOverlayService.getAvailableVoices(carId, FunctionIdConstant.func_voice_balance, utcNowTime);
        if (CollUtil.isEmpty(availableVoices)) {
            return;
        }
        //按照优先级获取录音套餐数据
        ClientVoiceBalanceVo generalVoiceBalanceVo = getPriorityVoice(availableVoices);
        if (Objects.isNull(generalVoiceBalanceVo) || generalVoiceBalanceVo.getVoiceBalance() <= 0) {
            log.info("该设备={}没有对应录音套餐数据，无法扣除录音时长", carId);
            //下发关闭录音指令
            sendCloseVoiceControl(carId, VoiceConstant.GENERAL_QUALITY_VOICE);
            return;
        }
        //录音余额
        Long voiceBalance = generalVoiceBalanceVo.getVoiceBalance();
        //录音总时长
        Long voiceTotalTime = generalVoiceBalanceVo.getVoiceTotalTime();
        //录音已用时长
        Long voiceUsedTime = generalVoiceBalanceVo.getVoiceUsedTime();
        //叠加型功能id
        Long functionOverlayId = generalVoiceBalanceVo.getId();
        //是否需要找下一条录音来扣除不够扣的录音时长
        boolean needNextVoiceSubtraction = false;
        if(duration == null){
            duration = 0;
        }
        long surplus = voiceBalance - duration;
        if (surplus <= 0) {
            //录音时长不能为负数
            surplus = voiceTotalTime;
            //寻找下一条扣除录音时长
            needNextVoiceSubtraction = true;
        } else {
            surplus = voiceUsedTime + duration;
        }
        //减录音时长
        clientFunctionOverlayService.updateVoiceTime(surplus, DateTimeUtil.getUTCDate(), functionOverlayId);
        log.info("减录音时长成功,carId={}，functionOverlayId={}，录音总时长={}，录音已时长={}",
                carId, functionOverlayId, voiceTotalTime, surplus);
        //不够扣除的录音时长就寻找下一条扣除
        if (needNextVoiceSubtraction) {
            long nextVoiceBalance = duration - voiceBalance;
            generalVoiceHandle(carId, (int) nextVoiceBalance);
        }
    }

    /**
     * 扣除高清录音时长
     */
    private void hdVoiceHandle(Long carId, Integer duration) {
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        Boolean hdVoiceUnlimited = clientFunctionOverlayService.validVoiceUnlimited(carId, FunctionIdConstant.func_voice_hd_balance, utcNowTime);
        //无限畅享高清录音套餐，不需要扣余额
        if (Objects.equals(hdVoiceUnlimited, Boolean.TRUE)) {
            log.info("该设备={}拥有无限畅享高清录音套餐，无需扣高清录音时长", carId);
            return;
        }
        List<ClientVoiceBalanceVo> availableVoices = clientFunctionOverlayService.getAvailableVoices(carId, FunctionIdConstant.func_voice_hd_balance, utcNowTime);
        if (CollUtil.isEmpty(availableVoices)) {
            return;
        }
        //按照优先级获取高清录音套餐数据
        ClientVoiceBalanceVo hdVoiceBalanceVo = getPriorityVoice(availableVoices);
        if (Objects.isNull(hdVoiceBalanceVo) || hdVoiceBalanceVo.getVoiceBalance() <= 0) {
            log.info("该设备={}没有对应高清录音套餐数据，无法扣除高清录音时长", carId);
            //下发关闭录音指令
            sendCloseVoiceControl(carId, VoiceConstant.HD_QUALITY_VOICE);
            return;
        }
        //高清录音余额
        Long hdVoiceBalance = hdVoiceBalanceVo.getVoiceBalance();
        //高清录音总时长
        Long hdVoiceTotalTime = hdVoiceBalanceVo.getVoiceTotalTime();
        //高清录音已用时长
        Long hdVoiceUsedTime = hdVoiceBalanceVo.getVoiceUsedTime();
        //叠加型功能id
        Long functionOverlayId = hdVoiceBalanceVo.getId();
        //是否需要找下一条录音来扣除不够扣的录音时长
        boolean needNextHdVoiceSubtraction = false;
        long surplus = hdVoiceBalance - duration;
        if (surplus <= 0) {
            //高清录音时长不能为负数
            surplus = hdVoiceTotalTime;
            //寻找下一条扣除录音时长
            needNextHdVoiceSubtraction = true;
        } else {
            surplus = hdVoiceUsedTime + duration;
        }
        //减高清录音时长
        clientFunctionOverlayService.updateVoiceTime(surplus, DateTimeUtil.getUTCDate(), functionOverlayId);
        log.info("减高清录音时长成功,carId={}，functionOverlayId={}，高清录音总时长={}，高清录音已时长={}",
                carId, functionOverlayId, hdVoiceTotalTime, surplus);
        //不够扣除的录音时长就寻找下一条扣除
        if (needNextHdVoiceSubtraction) {
            long nextHdVoiceBalance = duration - hdVoiceBalance;
            hdVoiceHandle(carId, (int) nextHdVoiceBalance);
        }
    }

    /**
     * 录音获取优先级：先套餐后叠加，先过期的
     * @param voices ClientVoiceBalanceVo集合
     * @return ClientVoiceBalanceVo
     */
    private static ClientVoiceBalanceVo getPriorityVoice(List<ClientVoiceBalanceVo> voices) {
        Map<Integer, List<ClientVoiceBalanceVo>> groupMap = voices.stream()
                .sorted(Comparator.comparing(ClientVoiceBalanceVo::getExpireTime))
                .collect(Collectors.groupingBy(ClientVoiceBalanceVo::getVoicePackType, HashMap::new, Collectors.toList()));
        for (Map.Entry<Integer, List<ClientVoiceBalanceVo>> entry : groupMap.entrySet()) {
            for (ClientVoiceBalanceVo voiceFunction : entry.getValue()) {
                Long voiceBalance = voiceFunction.getVoiceBalance();
                if (voiceBalance <= 0) {
                    continue;
                }
                return voiceFunction;
            }
        }
        return null;
    }

    /**
     * 下发关闭录音指令
     * @param carId        车辆id
     * @param voiceQuality 录音品质
     */
    private void sendCloseVoiceControl(Long carId, Integer voiceQuality) {
        CarDto car = carService.getCarDtoByCarId(carId);
        if (Objects.isNull(car)) {
            return;
        }
        Integer machineType = car.getMachineType();
        //获取录音状态
        ToClientOrderLogVo toClientOrderLogVo = getVoiceStatus(carId, voiceQuality, 2);
        //是否智能录音
        if (Objects.equals(toClientOrderLogVo.getVioceState(), VoiceStatusConstant.SMART_VOICE_OPEN)) {
            String smartVoiceCloseOrder = OrderMatchConstant.getVoiceCloseOrder(machineType, voiceQuality)
                    .get(VoiceStatusConstant.SMART_VOICE_CLOSE);
            log.info("录音时长不足,下发关闭智能录音指令,carId={},machineType={},paramName={}", carId, machineType, smartVoiceCloseOrder);
            //构造指令
            ToClientRemoteControlDto remoteControl = voiceControlStructure(carId, smartVoiceCloseOrder, voiceQuality);
            //下发关闭智能录音指令
            voiceControl(remoteControl);
        } else if (Objects.equals(toClientOrderLogVo.getVioceState(), VoiceStatusConstant.AUTO_VOICE_OPEN)) {
            String autoVoiceCloseOrder = OrderMatchConstant.getVoiceCloseOrder(machineType, voiceQuality)
                    .get(VoiceStatusConstant.AUTO_VOICE_CLOSE);
            log.info("录音时长不足,下发关闭自动录音指令,carId={},machineType={},paramName={}", carId, machineType, autoVoiceCloseOrder);
            //构造指令
            ToClientRemoteControlDto remoteControl = voiceControlStructure(carId, autoVoiceCloseOrder, voiceQuality);
            //下发关闭自动录音指令
            voiceControl(remoteControl);
        }

    }

    /**
     * 录音指令构造
     * @param carId        车辆id
     * @param paramName    指令内容
     * @param voiceQuality 录音品质
     * @return ToClientRemoteControlDto
     */
    private ToClientRemoteControlDto voiceControlStructure(Long carId, String paramName, Integer voiceQuality) {
        ToClientRemoteControlDto remoteControl = new ToClientRemoteControlDto();
        remoteControl.setControlType(3);
        remoteControl.setUserType(5);
        remoteControl.setUserId(carId);
        remoteControl.setLang("zh_CN");
        remoteControl.setCarId(carId);
        remoteControl.setParamName(paramName);
        remoteControl.setResCode(-1);
        remoteControl.setVoiceType(2);
        remoteControl.setVoiceQuality(voiceQuality);
        return remoteControl;
    }

    @Override
    public ToClientOrderLogVo getVoiceStatus(Long carId, Integer voiceQuality, Integer retryCount) {
        voiceQuality = Objects.isNull(voiceQuality) ? VoiceConstant.GENERAL_QUALITY_VOICE : voiceQuality;
        CarDto car = carService.getCarDtoByCarId(carId);
        if (Objects.isNull(car)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        String imei = car.getImei();
        String voiceLockKey = RedisUtil.getVoiceLockKey(imei);
        Integer machineType = car.getMachineType();
        ToClientOrderLogVo toClientOrderLogVo = new ToClientOrderLogVo();
        toClientOrderLogVo.setVioceState(VoiceStatusConstant.VOICE_CLOSE);

        OrderLog voiceLastLog = null;
        String voiceLogCache = redisService.get(RedisConstant.ORDER_VOICE + carId);
        if (StringUtil.isNotBlank(voiceLogCache)) {
            voiceLastLog = JSON.parseObject(voiceLogCache, OrderLog.class);
        } else {
            voiceLastLog = orderLogService.getVoiceLastLog(carId, VoiceConstant.StateEnum.SUCCESS.getCode());
            redisService.add(RedisConstant.ORDER_VOICE + carId, JSON.toJSONString(voiceLastLog), 600);
        }
        if (Objects.isNull(voiceLastLog)) {
            return toClientOrderLogVo;
        }
        int voiceType = Objects.isNull(voiceLastLog.getVoiceType()) ? VoiceConstant.VoiceTypeEnum.DEFAULT.getCode() : voiceLastLog.getVoiceType();
        Boolean voiceIsLock = this.checkDeviceIsRecording(imei);
        if (Objects.equals(voiceIsLock, Boolean.FALSE)) {
            return toClientOrderLogVo;
        }
        Boolean voiceCheckStatus = this.voiceCheckStatus(imei);
        if (VoiceConstant.VoiceTypeEnum.MANUAL_RECORD.getCode() == voiceType) {
            //属于永久锁则删除，不属于则更新录音状态
            long expire = redisService.getExpire(voiceLockKey);
            if (expire == 0) {
                redisService.del(voiceLockKey);
            } else {
                //有上报录音包则认为处于手动录音中，其余都是手动录音请求中
                toClientOrderLogVo.setVioceState(Objects.equals(voiceCheckStatus, Boolean.TRUE) ?
                        VoiceStatusConstant.MANUAL_VOICE_RECORDING : VoiceStatusConstant.MANUAL_VOICE_REQUESTING);
            }
        } else if (VoiceConstant.VoiceTypeEnum.AUTO_RECORD.getCode() == voiceType) {
            //有录音锁且开启指令->更新录音状态：1.智能录音开启 2.自动录音开启
            Map<Integer, String> orderMap = OrderMatchConstant.getVoiceOpenOrder(machineType, voiceQuality);
            for (Map.Entry<Integer, String> entry : orderMap.entrySet()) {
                if (voiceLastLog.getOrderValue().contains(entry.getValue())) {
                    Integer status = entry.getKey();
                    Integer requestingVoiceStatus = Objects.equals(status, VoiceStatusConstant.SMART_VOICE_OPEN) ?
                            VoiceStatusConstant.SMART_VOICE_REQUESTING : VoiceStatusConstant.AUTO_VOICE_REQUESTING;
                    toClientOrderLogVo.setVioceState(Objects.equals(voiceCheckStatus, Boolean.TRUE) ? status : requestingVoiceStatus);
                }
            }
        } else if (VoiceConstant.VoiceTypeEnum.CLOSE_RECORD.getCode() == voiceType) {
            Map<Integer, String> voiceCloseOrderMap = OrderMatchConstant.getVoiceCloseOrder(machineType, voiceQuality);
            //有录音锁且关闭指令->删掉录音锁&允许录音
            String smartVoiceCloseOrder = voiceCloseOrderMap.get(VoiceStatusConstant.SMART_VOICE_CLOSE);
            //录音自动锁状态
            String voiceStatus = redisService.get(RedisConstant.REDIS_VOICE_LOCK + "_status_" + imei);
            if (StringUtil.isNotBlank(smartVoiceCloseOrder) && voiceLastLog.getOrderValue().contains(smartVoiceCloseOrder)) {
                OrderLog sendingOrderLog = orderLogService.getVoiceLastLog(carId, VoiceConstant.StateEnum.SEND_OUT.getCode());
                if (Objects.isNull(sendingOrderLog) && StringUtil.isBlank(voiceStatus)) {
                    log.info("设备处于关闭智能录音状态，释放录音锁,imei={},最后一条指令记录内容={}", imei, voiceLastLog);
                    redisService.del(voiceLockKey);
                    return toClientOrderLogVo;
                }
                if (Objects.nonNull(sendingOrderLog)) {
                    //如果存在还没执行完的开启指令，则让app端的5s轮询过渡，并重新获取状态
                    String smartVoiceOpenOrder = OrderMatchConstant.getVoiceOpenOrder(machineType, voiceQuality).get(VoiceStatusConstant.SMART_VOICE_OPEN);
                    if (sendingOrderLog.getOrderValue().contains(smartVoiceOpenOrder) && retryCount > 0) {
                        retryCount--;
                        try {
                            TimeUnit.SECONDS.sleep(3);
                        } catch (InterruptedException e) {
                            log.error("线程睡眠异常，" + e);
                        }
                        return getVoiceStatus(carId, voiceQuality, retryCount);
                    }
                }
            }
            String autoVoiceCloseOrder = voiceCloseOrderMap.get(VoiceStatusConstant.AUTO_VOICE_CLOSE);
            if (StringUtil.isNotBlank(autoVoiceCloseOrder) && voiceLastLog.getOrderValue().contains(autoVoiceCloseOrder)) {
                OrderLog sendingOrderLog = orderLogService.getVoiceLastLog(carId, VoiceConstant.StateEnum.SEND_OUT.getCode());
                if (Objects.isNull(sendingOrderLog)  && StringUtil.isBlank(voiceStatus)) {
                    log.info("设备处于关闭自动录音状态，释放录音锁,imei={},最后一条指令记录内容={}", imei, voiceLastLog);
                    redisService.del(voiceLockKey);
                    return toClientOrderLogVo;
                }
                if (Objects.nonNull(sendingOrderLog)) {
                    //如果存在还没执行完的开启指令，则让app端的5s轮询过渡，并重新获取状态
                    String autoVoiceOpenOrder = OrderMatchConstant.getVoiceOpenOrder(machineType, voiceQuality).get(VoiceStatusConstant.AUTO_VOICE_OPEN);
                    if (sendingOrderLog.getOrderValue().contains(autoVoiceOpenOrder) && retryCount > 0) {
                        retryCount--;
                        try {
                            TimeUnit.SECONDS.sleep(3);
                        } catch (InterruptedException e) {
                            log.error("线程睡眠异常，" + e);
                        }
                        return getVoiceStatus(carId, voiceQuality, retryCount);
                    }
                }
            }
        }
        return toClientOrderLogVo;
    }

    /**
     * 检查上一个指令为自动录音且未结束时 或上一个手动录音指令未结束时不能执行
     */
    private Boolean checkDeviceIsRecording(String imei) {
        String s = redisService.get(RedisUtil.getVoiceLockKey(imei));
        return StringUtil.isNotBlank(s);
    }

    /**
     * 检查录音是否是请求中状态
     * @param imei imei号
     * @return Boolean
     */
    private Boolean voiceCheckStatus(String imei) {
        String voiceStatusCheck = redisService.get(VoiceStatusConstant.voice_status + imei);
        return StringUtil.isNotBlank(voiceStatusCheck);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void del(ToClientUser toClientUser, ToClientVoiceDelDto toClientVoiceDelDto) {
        List<String> voiceIds = Arrays.asList(toClientVoiceDelDto.getVoiceIds().split(","));
        if (CollUtil.isEmpty(voiceIds)) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        Date utcDate = DateTimeUtil.getUTCDate();
        String userName = toClientUser.getUserName();
        if (Objects.equals(toClientUser.getUserType(), UserConstant.ACCOUNT_CAR)) {
            ToClientUser boundUser = this.getBoundUserByCarId(toClientUser.getUserId());
            if (Objects.nonNull(boundUser)) {
                userName = boundUser.getUserName();
            }
        }
        String redisImei = "";
        for (String voiceId : voiceIds) {
            VoicePo voice = voiceService.getBaseVoiceById(voiceId);
            if (Objects.isNull(voice)) {
                continue;
            }
            CarDto car = carService.getByImei(voice.getImei());
            // 这里目前能够保证imei是一样的
            redisImei = voice.getImei();
            ClientVoiceLog clientVoiceLog = ClientVoiceLog.builder()
                    .voiceId(voiceId)
                    .imei(voice.getImei())
                    .machineName(car.getMachineName())
                    .phone(userName)
                    .recTime(DateTimeUtil.stringToDateTime(voice.getRecTime()))
                    // 目前只有1
                    .operaType(1)
                    .operaUserId(toClientUser.getUserId())
                    .operaName(toClientUser.getName())
                    .operaTime(utcDate)
                    .createTime(utcDate)
                    .build();
            // 记录录音删除操作日志
            mQProducer.sendVoiceLogToQueue(MqConstant.ROUTING_KEY_VOICE_LOG, JSON.toJSONString(clientVoiceLog));
            // 逻辑删除
            voiceService.logicalDelete(voiceId);
        }
        if (StringUtil.isNotBlank(redisImei)) {
            // 删除录音列表缓存
            redisService.delVoice(RedisConstant.VOICE_LIST + redisImei);
        }
    }

    private ToClientUser getBoundUserByCarId(Long carId) {
        Long boundUserId = clientUserCarBoundService.getBoundUserIdByCarId(carId);
        return clientUserService.getByUserId(boundUserId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delAll(ToClientUser toClientUser, ToClientVoiceDto toClientVoiceDto) {
        Long carId = toClientVoiceDto.getCarId();
        Integer voiceQuality = toClientVoiceDto.getVoiceQuality();
        CarDto car = carService.getCarDtoByCarId(carId);
        if (Objects.isNull(car)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        Date utcDate = DateTimeUtil.getUTCDate();
        String userName = toClientUser.getUserName();
        if (Objects.equals(toClientUser.getUserType(), UserConstant.ACCOUNT_CAR)) {
            ToClientUser boundUser = this.getBoundUserByCarId(toClientUser.getUserId());
            if (Objects.nonNull(boundUser)) {
                userName = boundUser.getUserName();
            }
        }
        List<Voice> voices = voiceService.getByImeiAndQuality(car.getImei(), voiceQuality);
        for (Voice voice : voices) {
            ClientVoiceLog clientVoiceLog = ClientVoiceLog.builder()
                    .voiceId(voice.getVoiceId())
                    .imei(voice.getImei())
                    .machineName(car.getMachineName())
                    .phone(userName)
                    .recTime(DateTimeUtil.stringToDateTime(voice.getRecTime()))
                    // 目前只有1
                    .operaType(1)
                    .operaUserId(toClientUser.getUserId())
                    .operaName(toClientUser.getName())
                    .operaTime(utcDate)
                    .createTime(utcDate)
                    .build();
            // 记录录音删除操作日志
            mQProducer.sendVoiceLogToQueue(RocketMQConstant.TOPIC_CLIENT_VOICE_LOG, JSON.toJSONString(clientVoiceLog));
        }
        // 逻辑删除
        voiceService.delByImeiAndQuality(car.getImei(), voiceQuality);
        // 删除录音列表缓存
        redisService.delVoice(RedisConstant.VOICE_LIST + car.getImei());
    }

    @Override
    public List<ClientVoiceDeletedVo> getDeletedVoiceList(ClientVoiceDeletedDto clientVoiceDeletedDto) {
        Date utcDate = DateTimeUtil.getUTCDate();
        Long carId = clientVoiceDeletedDto.getCarId();
        if (Objects.nonNull(carId)) {
            CarDto car = carService.getCarDtoByCarId(carId);
            clientVoiceDeletedDto.setImei(car.getImei());
        }
        DateTime threeMonthsAgo = DateUtil.offsetDay(utcDate, -90);
        clientVoiceDeletedDto.setStartTime(DateTimeUtil.dateTimeToString(threeMonthsAgo));
        clientVoiceDeletedDto.setEndTime(DateTimeUtil.dateTimeToString(utcDate));
        VoiceDeletedDto voiceDeletedDto = BeanUtil.copyToEntity(clientVoiceDeletedDto, VoiceDeletedDto.class);
        List<Voice> voiceList = voiceService.getDeletedVoiceList(voiceDeletedDto);

        List<ClientVoiceDeletedVo> clientVoiceDeletedVos = new ArrayList<>();
        for (Voice voice : voiceList) {
            ClientVoiceDeletedVo voiceDeletedVo = BeanUtil.copyToEntity(voice, ClientVoiceDeletedVo.class);
            long deleteDay = DateUtil.betweenDay(threeMonthsAgo, DateTimeUtil.stringToDateTime(voice.getRecTime()), Boolean.TRUE);
            voiceDeletedVo.setDeleteDay((int) deleteDay);
            int duration = Objects.nonNull(voiceDeletedVo.getDuration()) ? voiceDeletedVo.getDuration() : 0;
            BigDecimal bd = new BigDecimal(duration / 1000F);
            duration = bd.setScale(0, BigDecimal.ROUND_HALF_UP).intValue();
            voiceDeletedVo.setDuration(duration);
            clientVoiceDeletedVos.add(voiceDeletedVo);
        }
        return clientVoiceDeletedVos;
    }


    @Override
    public List<VoiceShareVo> voiceShare(List<String> voices) {
        return voiceService.voiceShare(voices);
    }

    @SuppressWarnings("unchecked")
    @Override
    public void updateVoiceRedisState(String voiceId, Integer state) {
        VoicePo voice = voiceService.getBaseVoiceById(voiceId);
        if (Objects.isNull(voice)) {
            return;
        }
        String key = "voice:list:" + voice.getImei();
        Map<Integer, String> updateVoiceMap = new HashMap<>();
        List<String> redisList = redisService.getVoiceList(key);
        if (CollUtil.isEmpty(redisList)) {
            return;
        }
        for (int i = 0; i < redisList.size(); i++) {
            String redisString = redisList.get(i);
            Voice redisVoice = JSON.parseObject(redisString, Voice.class);
            if (Objects.equals(redisVoice.getVoiceId(), voiceId)) {
                redisVoice.setState(state);
                updateVoiceMap.put(i, JSON.toJSONString(redisVoice));
            }
        }
        if (CollUtil.isNotEmpty(updateVoiceMap)) {
            RedisTemplate<String, String> template = Objects.isNull(voiceRedisTemplate) ? redisTemplate : voiceRedisTemplate;
            RedisSerializer<String> keySerializer = (RedisSerializer<String>) template.getKeySerializer();
            RedisSerializer<String> valueSerializer = (RedisSerializer<String>) template.getValueSerializer();
            template.executePipelined((RedisCallback<?>) connection -> {
                byte[] keySerialize = keySerializer.serialize(key);
                for (Map.Entry<Integer, String> map : updateVoiceMap.entrySet()) {
                    connection.lSet(keySerialize, map.getKey(), valueSerializer.serialize(map.getValue()));
                }
                return null;
            });
        }
    }

}
