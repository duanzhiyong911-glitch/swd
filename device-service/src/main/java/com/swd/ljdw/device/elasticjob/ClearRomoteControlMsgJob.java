package com.swd.ljdw.device.elasticjob;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.dangdang.ddframe.job.api.ShardingContext;
import com.swd.ljdw.base.core.service.BaseSimpleJob;
import com.swd.ljdw.commons.constant.JobStrategy;
import com.swd.ljdw.commons.constant.MachineTypeID;
import com.swd.ljdw.commons.constant.MqMsgIdConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.base.core.annotation.CustomJob;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.constant.*;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.mid.VoiceMessageDto;
import com.swd.ljdw.device.entity.pojo.MqMsg;
import com.swd.ljdw.device.entity.dto.RemoteControl;
import com.swd.ljdw.device.entity.pojo.gateway.TerControl;
import com.swd.ljdw.device.service.*;
import com.swd.ljdw.device.service.mq.MQProducer;
import com.swd.ljdw.device.util.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @Description 清除无效的远程控制指令或转离线
 * @Author ZCone
 * @Since 2023/8/7 17:51
 */
@Slf4j
@Component
@CustomJob(cron = "0/5 * * * * ?",
        jobStrategy = JobStrategy.SIMPLE)
public class ClearRomoteControlMsgJob extends BaseSimpleJob {

    @Value("${maintain.offline-command-threshold}")
    private Long offlineCommandThreshold;

    @Autowired
    private RemoteControlService remoteControlService;
    @Autowired
    private OrderLogService orderLogService;
    @Autowired
    private VoiceMessageService voiceMessageService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private MQProducer mqProducer;

    @Override
    protected void doExecute(ShardingContext shardingContext) {
        long start = System.currentTimeMillis();
        clearRemoteControlMsg();
        long end = System.currentTimeMillis();
        log.info("清除无效的远程控制指令或转离线！分片数量：{}，耗时：{}ms", shardingContext.getShardingTotalCount(), end-start);
    }

    /**
     * 清除无效的远程控制指令或转离线
     */
    public void clearRemoteControlMsg() {
        long currentTime = System.currentTimeMillis();
        long offlineTime = currentTime - offlineCommandThreshold;
        int transerCnt = 0;

        Set<String> allCmdMqMsgCacheSerNo = remoteControlService.getAllCmdMqMsgCacheSerNo();

        log.info("转离线指令加载总数量={}", allCmdMqMsgCacheSerNo.size());

        for (String serNo : allCmdMqMsgCacheSerNo) {
            MqMsg<TerControl> mqMsgCache = null;
            RemoteControl remoteControlCache = null;
            boolean notReachThreshold = false;
            try {
                mqMsgCache = remoteControlService.getCmdMqMsgCache(serNo);
                if (Objects.isNull(mqMsgCache)) {
                    continue;
                }

                remoteControlCache = remoteControlService.getCmdCache(serNo);

                if(offlineTime <= mqMsgCache.getSendTime()) {
                    notReachThreshold = true;
                    continue;
                }

                Integer state = mqMsgCache.getState();
                Boolean reissue = Optional.of(mqMsgCache)
                        .map(MqMsg::getData)
                        .map(TerControl::getReissueInstructions)
                        .orElse(Boolean.FALSE);
                String imei = remoteControlCache.getImei();
                Integer controlType = remoteControlCache.getControlType();

                boolean cmdOver = Objects.equals(state, RemoteControlConstant.STATE_CONTROL_RESP_SUCC)
                        || Objects.equals(state, RemoteControlConstant.STATE_CONTROL_RESP_FAIL);
                //终端执行指令成功或失败，正常结束
                if(cmdOver) {
                    //实时成功，离线成功；
                    remoteControlService.delOfflineCmdMqMsg(imei);

                    handleVoiceOrderRecord(controlType, serNo, state);
                } else if(supportOffline(reissue, controlType)) {
                    //转离线
                    remoteControlService.addOfflineCmdMqMsg(imei, mqMsgCache);
                    //离线，未发送
                    orderLogService.updateToOffline(serNo, state);

                    // todo RocketMQ改造，这里的ter.[imei] gate对应的value值上线时需要修改
                    String queueKey = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_GATE_QUEUE);
                    MqMsg<CarDto> mqMsg = new MqMsg<>();
                    CarDto carDto = new CarDto();
                    carDto.setImei(imei);
                    mqMsg.setMsgId(MqMsgIdConstant.MQ_MSG_ID_OFFLINE_CMD_TER);
                    mqMsg.setData(carDto);
                    mqProducer.sendDataToGatewayMsgQueue(queueKey, JSONArray.toJSONString(mqMsg));

                    transerCnt++;
                    log.info("离线指令[未下发]imei={},value={}", imei, JSON.toJSONString(mqMsgCache));
                } else {
                    //离线指令，已失效
                    orderLogService.updateToOffline(serNo, RemoteControlConstant.STATE_CONTROL_INVALID);

                    handleVoiceOrderRecord(controlType, serNo, RemoteControlConstant.STATE_CONTROL_INVALID);
                }
            } catch (Exception e) {
                log.error("定时任务clearRemoteControlMsg异常;当前时间="+currentTime+";消息内容="+JSON.toJSONString(mqMsgCache), e);
                if (Objects.nonNull(remoteControlCache)) {
                    remoteControlService.delOfflineCmdMqMsg(remoteControlCache.getImei());
                }
            } finally {
                if (!notReachThreshold) {
                    // 删除缓存及离线数据
                    remoteControlService.delCmdAndMsgCache(serNo);
                }
            }
        }

        if (transerCnt > 0) {
            log.info("转离线指令数量[{}]", transerCnt);
        }
    }

    /**
     * 仅非补发录音指令和抓拍指令不支持离线指令
     * @param reissue 是否补发
     * @param controlType 控制类型
     * @return true支持离线指令，false不支持
     */
    private static boolean supportOffline(Boolean reissue, Integer controlType) {
        boolean notReissueVoice = !reissue && Objects.equals(controlType, ControlTypeConstant.CONTROL_TYPE_VOICE);
        boolean capture = Objects.equals(controlType, ControlTypeConstant.CONTROL_TYPE_CAPTURE);
        boolean videoControl = Objects.equals(controlType, ControlTypeConstant.CONTROL_TYPE_VIDEO);
        return !(notReissueVoice || capture || videoControl);
    }

    /**
     * 删除过期的离线指令
     * */
    public void handleOfflineCmd() {
        List<MqMsg<TerControl>> mqMsgs = remoteControlService.getAllOfflineCmdMqMsg();

        log.info("加载离线指令数量="+mqMsgs.size());

        Long timeoutMillis = 30*24*60*60*1000L;//超时阀值30天
        Long currentTime = System.currentTimeMillis();
        int timeoutSize = 0;
        for(MqMsg<TerControl> mqMsg:mqMsgs) {
            long intervalMillis = currentTime - mqMsg.getSendTime();
            //离线指令过期处理
            if(intervalMillis>timeoutMillis){
                String serNo = mqMsg.getSerNo();
                TerControl terControl = mqMsg.getData();
                remoteControlService.delCmdAndMsgCache(serNo);
                remoteControlService.delOfflineCmdMqMsg(terControl.getImei());
                orderLogService.updateToOffline(serNo, RemoteControlConstant.STATE_CONTROL_INVALID);//离线指令，已失效
                timeoutSize++;
            }
        }
        if(timeoutSize>0) {
            log.info("删除过期离线指令数量="+timeoutSize);
        }
    }


    /**
     * 记录录音状态
     * @author: saiuna
     * @Date: 2020/11/30  14:48
     */
    private void handleVoiceOrderRecord(Integer controlType, String serNO, Integer OrderState) {

        if (!ControlTypeConstant.CONTROL_TYPE_VOICE.equals(controlType) || OrderState == VoiceConstant.StateEnum.SEND_OUT.getCode()) {
            return;
        }

        try {
            //更新录音msgType为5的是否成功
            VoiceMessageDto reordResult = voiceMessageService.getVoiceRecordResultByMap(serNO);
            if (reordResult == null) {
                return;
            }
            //更新为执行结果 ,且赋予指令的执行结果
            reordResult.setState(OrderState);
            reordResult.setUpdateTime(DateTimeUtil.getUTCNowTime());
            reordResult.setMsgType(VoiceConstant.ExpireMsgTypeEnum.EXECUT_RESULT.getCode());
            voiceMessageService.updateById(reordResult);
            log.info("更新录音指令，serNo为 {}, 状态为：{}", serNO, OrderState);

            if (reordResult.getVoiceType() == VoiceConstant.VoiceTypeEnum.CLOSE_RECORD.getCode()) {
                //unlock when  close record success
                if (OrderState == VoiceConstant.StateEnum.SUCCESS.getCode()) {
                    voiceMessageService.unLockDevice(reordResult.getImei());
                }
            }else if (OrderState == VoiceConstant.StateEnum.FAIL.getCode() || OrderState == VoiceConstant.StateEnum.UNSEND.getCode()
                    || OrderState == VoiceConstant.StateEnum.EXPIRED.getCode()) {
                if (checkMachineTypeTr11(reordResult.getImei()) && OrderState == VoiceConstant.StateEnum.EXPIRED.getCode()) {
                    VoiceMessageDto lastAnswerVoiceMessage = voiceMessageService.getLastMessage(reordResult.getImei(),
                            VoiceConstant.ExpireMsgTypeEnum.EXECUT_RESULT.getCode());
                    // 如果最后一条录音指令执行成功，则不释放录音锁（为了避免指令失效后提前释放后面录音指令的录音锁）
                    if (lastAnswerVoiceMessage.getState().equals(VoiceConstant.StateEnum.SUCCESS.getCode())) {
                        log.info("设备：{},serNo为 {},最后一条指令执行成功，【录音锁】 不做释放", reordResult.getImei(), serNO);
                        return;
                    }
                }
                //unlock when execute order fail or unsend
                voiceMessageService.unLockDevice(reordResult.getImei());
            }

        } catch (Exception e1) {
            log.warn("更新录音指令下发消息异常,serNo为 {}", serNO);
        }
    }

    /**
     * 判断是否是合并录音设备指令
     * @param imei
     * @return
     */
    private boolean checkMachineTypeTr11(String imei) {
        String typeStr = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_TYPE);
        String[] typeSplit = typeStr.split(",");
        if (typeSplit.length > 0){
            Integer machineType = Integer.valueOf(typeSplit[0]);
            return machineType.equals(MachineTypeID.TR11);
        }
        return false;
    }
}
