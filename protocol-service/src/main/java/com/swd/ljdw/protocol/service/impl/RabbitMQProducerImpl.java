package com.swd.ljdw.protocol.service.impl;

import com.alibaba.csp.sentinel.Entry;
import com.alibaba.csp.sentinel.SphU;
import com.alibaba.csp.sentinel.Tracer;
import com.alibaba.csp.sentinel.slots.block.BlockException;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.config.rabbitmq.RabbitBindingConfig;
import com.swd.ljdw.protocol.constant.AlarmTypeConstant;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.MQConstant;
import com.swd.ljdw.protocol.pojo.*;
import com.swd.ljdw.protocol.pojo.Scanner;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.AttachDataMsg;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.FtpUploadMsg;
import com.swd.ljdw.protocol.service.*;
import com.swd.ljdw.protocol.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingDeque;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * @author LSY
 * @since 2024/12/19
 */
@Slf4j
@Service(RabbitMQProducerImpl.RESOURCE)
public class RabbitMQProducerImpl implements MQProducer {

    public static final String RESOURCE = "rabbitMQProducer";

    @Autowired
    private AmqpTemplate gatewayPosition;
    @Autowired
    private AmqpTemplate gatewayVoice;
    @Autowired
    private AmqpTemplate gatewayPicture;
    @Autowired
    private AmqpTemplate gatewayStatus;
    @Autowired
    private AmqpTemplate gatewayTer;//发送maintain模块处理
    @Autowired
    private AmqpTemplate gatewayCmd;//发送web模块处理
    @Autowired
    private AmqpTemplate amqpTemplateDown;
    @Autowired
    private AmqpTemplate gatewayScanner; //发送扫码枪信息
    @Autowired
    private AmqpTemplate gatewayFile;
    @Autowired
    private AmqpTemplate gatewayDelay;
    @Autowired
    private AmqpTemplate gatewayDelayFileChunkFinished;
    @Autowired
    private AmqpTemplate gatewayDelayVoiceChunkFinished;
    @Autowired
    private AmqpTemplate gatewayPunch;
    @Autowired
    private AmqpTemplate mergeGatewayVoice;

    @Autowired
    private ConsistentHashingService consistentHashingService;

    @Autowired
    private PositionRedisService positionRedisService;

    @Autowired
    private TerminalCacheService terminalCacheService;

    @Autowired
    private List<PositionTransferService> positionTransferServiceList;

    @Autowired
    private AdaptiveTimeZonesServices adaptiveTimeZonesServices;

    /**
     * 定位信息转换map
     */
    private Map<Integer,PositionTransferService> positionTransferServiceMap;

    /**
     * 单独线程池处理定位消息发送
     */
    private static final ExecutorService EXECUTOR_SERVICE = new ThreadPoolExecutor(
            8,
            32,
            60,
            TimeUnit.SECONDS,
            new LinkedBlockingDeque<>(100000),
            new ThreadPoolExecutor.AbortPolicy());

    @PostConstruct
    private void postConstruct() {
        initPositionTransferServiceMap();
    }


    private void initPositionTransferServiceMap() {
        if (CollectionUtils.isEmpty(positionTransferServiceList)) {
            positionTransferServiceMap = Collections.emptyMap();
            return;
        }

        Map<Integer,PositionTransferService> tempMap = new HashMap<>(positionTransferServiceList.size());
        for (PositionTransferService positionTransferService : positionTransferServiceList) {
            int supportPointType = positionTransferService.supportPointType();
            PositionTransferService usedPositionTransferService = tempMap.putIfAbsent(supportPointType, positionTransferService);
            if (Objects.nonNull(usedPositionTransferService)) {
                log.warn("定位类型{}转换存在不同转换处理：已使用{}，未使用{}", supportPointType, usedPositionTransferService, positionTransferService);
            }
        }
        positionTransferServiceMap = Collections.unmodifiableMap(tempMap);
    }

    private void warp(Runnable runnable) {
        Entry entry = null;
        try {
            entry = SphU.entry(RESOURCE);
            runnable.run();
        } catch (Throwable t) {
            if (!BlockException.isBlockException(t)) {
                Tracer.trace(t);
                log.error("RabbitMQ发送异常{}", t.getMessage());
            }
            throw new RuntimeException(t);
        } finally {
            if (entry != null) {
                entry.exit();
            }
        }
    }

    @Override
    public void sendMergeVoiceMsg(Voice voice) {
        MqMsg mqMsg = new MqMsg();
        mqMsg.setMsgId(MQConstant.QUEUE_MERGE_VOICE_ID);
        mqMsg.setData(voice);
        String msg = JSONObject.toJSONString(mqMsg);
        log.info("录音合并队列,消息内容={}", getVoiceLogMsg(mqMsg));
        warp(() -> mergeGatewayVoice.send(getRoutingKey(RabbitBindingConfig.MERGE_GATEWAY_VOICE_PATTERN, voice.getImei()), new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties())));
    }

    @Override
    public void sendMergeVoiceEvent(Voice voice) {
        MqMsg mqMsg = new MqMsg();
        mqMsg.setMsgId(MQConstant.QUEUE_MERGE_VOICE_EVENT_ID);
        mqMsg.setData(voice);
        String msg = JSONObject.toJSONString(mqMsg);
        String routingKey = getRoutingKey(RabbitBindingConfig.MERGE_GATEWAY_VOICE_PATTERN, voice.getImei());
        log.info("录音合并事件={},消息内容={}", routingKey, msg);
        warp(() -> mergeGatewayVoice.convertAndSend(routingKey, new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties())));
    }

    @Override
    public void sendPositionMsg(Position position) {
        //上一个定位点
        PositionLatitude positionLatitude = positionRedisService.getPrePositionLatitude(position.getImei());
        //校验  不符合的点过滤
        boolean b = positionValidate(position);
        if (!b){
            return;
        }
        Boolean aBoolean = transferAndValidate(positionLatitude, position);
        // G11L包含防干扰报警时，不返回
        if (!aBoolean && !position.getAlarmSet().contains(AlarmTypeConstant.ALARM_TYPE_JAMMER_SIGNAL_ALERT)){
            return;
        }
        position.setPositionLatitude(positionLatitude);
        MqMsg mqMsg = new MqMsg();
        mqMsg.setMsgId(MQConstant.QUEUE_POSITION_MSGID);
        mqMsg.setData(position);
        String msg = JSONObject.toJSONString(mqMsg);
        log.info("定位队列,消息内容={}", msg);
        byte[] bytes = msg.getBytes(StandardCharsets.UTF_8);
        Message message = new Message(bytes, new MessageProperties());
        EXECUTOR_SERVICE.execute(() -> warp(() -> gatewayPosition.send(getRoutingKey(RabbitBindingConfig.GATEWAY_POSITION_PATTERN, position.getImei()), message)));
        this.updatePosition(positionLatitude,position);
    }

    @Override
    public void sendBluetoothPositionMsg(Position position) {
        log.warn("发送蓝牙mq消息失败!!!!");
    }

    @Override
    public void sendStatusMsg(TerminalStatus terStatus) {
        MqMsg mqMsg = new MqMsg();
        PositionLatitude positionLatitude = positionRedisService.getPrePositionLatitude(terStatus.getImei());
        terStatus.setPositionLatitude(positionLatitude);
        mqMsg.setMsgId(MQConstant.QUEUE_STATUS_ID);
        mqMsg.setData(terStatus);
        String msg = JSONObject.toJSONString(mqMsg);
        if (StringUtil.isNotBlank(terStatus.getIccid())) {
            log.info("状态队列，包含ICCID，消息内容={}", msg);
        } else {
            log.info("状态队列，消息内容={}", msg);
        }
        byte[] bytes = msg.getBytes(StandardCharsets.UTF_8);
        Message message = new Message(bytes, new MessageProperties());
        warp(() -> gatewayPosition.send(getRoutingKey(RabbitBindingConfig.GATEWAY_POSITION_PATTERN, terStatus.getImei()), message));
        if(StringUtil.isNotBlank(terStatus.getIccid())) {
            warp(() -> gatewayStatus.send(getRoutingKey(RabbitBindingConfig.GATEWAY_STATUS_PATTERN, terStatus.getImei()), message));
        }
    }

    @Override
    public void sendVoiceMsg(Voice voice) {
        MqMsg mqMsg = new MqMsg();
        mqMsg.setMsgId(MQConstant.QUEUE_VOICE_ID);
        mqMsg.setData(voice);
        String msg = JSONObject.toJSONString(mqMsg);
        log.info("录音队列,消息内容={}", getVoiceLogMsg(mqMsg));
        warp(() -> gatewayVoice.send(getRoutingKey(RabbitBindingConfig.GATEWAY_VOICE_PATTERN, voice.getImei()), new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties())));
    }

    @Override
    public void sendPictureMsg(Multimedia multimedia) {
        MqMsg mqMsg = new MqMsg();
        mqMsg.setMsgId(MQConstant.QUEUE_PICTURE_ID);
        mqMsg.setData(multimedia);
        String msg = JSONObject.toJSONString(mqMsg);
        log.info("多媒体队列,消息内容={}", msg);
        warp(() -> gatewayPicture.send(getRoutingKey(RabbitBindingConfig.GATEWAY_PICTURE_PATTERN, multimedia.getImei()), new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties())));
    }

    @Override
    public void sendActiveMsg(Terminal terminal) {
        MqMsg mqMsg = new MqMsg();
        mqMsg.setMsgId(MQConstant.QUEUE_ACTIVE_MSGID);
        mqMsg.setData(terminal);
        String msg = JSONObject.toJSONString(mqMsg);
        log.info("激活队列，消息内容={}", msg);
        warp(() -> gatewayTer.send(RabbitBindingConfig.TER_MSG_PATTERN, new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties())));
    }

    @Override
    public void sendOnlineMsg(Terminal terminal) {
        MqMsg mqMsg = new MqMsg();
        mqMsg.setMsgId(MQConstant.QUEUE_ONLINE_MSGID);
        mqMsg.setData(terminal);
        String msg = JSONObject.toJSONString(mqMsg);
        log.info("上线队列,消息内容={}", msg);
        warp(() -> gatewayTer.send(RabbitBindingConfig.TER_MSG_PATTERN, new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties())));
    }


    @Override
    public void sendGatewayTransferMsg(Terminal terminal, String oldCmdQueue) {
        MqMsg mqMsg = new MqMsg();
        mqMsg.setMsgId(MQConstant.MQ_MSG_ID_GATEWAY_TRANSFER);
        mqMsg.setData(terminal);
        String msg = JSONObject.toJSONString(mqMsg);
        log.info("网关转移通知,消息内容={}", msg);
        warp(() -> amqpTemplateDown.send(oldCmdQueue, new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties())));
    }

    @Override
    public void sendOfflineMsg(Terminal terminal) {
        MqMsg mqMsg = new MqMsg();
        mqMsg.setMsgId(MQConstant.QUEUE_OFFLINE_MSGID);
        mqMsg.setData(terminal);
        String msg = JSONObject.toJSONString(mqMsg);
        log.info("注销离线队列,消息内容={}", msg);
        warp(() -> gatewayTer.send(RabbitBindingConfig.TER_MSG_PATTERN, new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties())));
    }

    @Override
    public void sendCmdDownResult(JSONObject data, String serNo, Integer messageId) {
        MqMsg mqMsgResp = new MqMsg();
        mqMsgResp.setMsgId(messageId);
        mqMsgResp.setSerNo(serNo);
        mqMsgResp.setData(data);
        String msg = JSONObject.toJSONString(mqMsgResp);
        log.info("指令下发结果,消息内容={}", msg);
        warp(() -> gatewayCmd.send(RabbitBindingConfig.UP_ORDER_PATTERN, new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties())));
    }

    @Override
    public void sendCmdReplyMsg(JSONObject data, String serNo) {
        MqMsg mqMsgResp = new MqMsg();
        mqMsgResp.setMsgId(MQConstant.MQ_MSG_ID_CONTROL_DOWN_RSP);
        mqMsgResp.setSerNo(serNo);
        mqMsgResp.setData(data);
        String msg = JSONObject.toJSONString(mqMsgResp);
        log.info("终端回复指令,消息内容={}", msg);
        warp(() -> gatewayCmd.send(RabbitBindingConfig.UP_ORDER_PATTERN, new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties())));
    }

    @Override
    public void sendScannerMsg(Scanner scannerMsg) {
        MqMsg mqMsg = new MqMsg();
        mqMsg.setMsgId(MQConstant.QUEUE_SCANNER_ID);
        mqMsg.setData(scannerMsg);
        String msg = JSONObject.toJSONString(mqMsg);
        log.info("扫描枪队列，消息内容={}", msg);
        warp(() -> gatewayScanner.send(getRoutingKey(RabbitBindingConfig.GATEWAY_SCANNER_PATTERN, scannerMsg.getImei()), new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties())));
    }


    @Override
    public void sendBatchPositionMsg(List<Position> positionList) {
        MqMsg mqMsg = new MqMsg();
        mqMsg.setMsgId(MQConstant.QUEUE_BATCH_POSITION_MSGID);
        List<Position> sendPositionList = new ArrayList<>();
        for (Position position : positionList) {
            PositionLatitude positionLatitude = positionRedisService.getPrePositionLatitude(position.getImei());
            //校验  不符合的点过滤
            boolean b = positionValidate(position);
            if (!b){
                continue;
            }
            Boolean aBoolean = transferAndValidate(positionLatitude, position);
            if (!aBoolean){
                continue;
            }
            position.setPositionLatitude(positionLatitude);
            updatePosition(positionLatitude,position);
            sendPositionList.add(position);
        }
        if (sendPositionList.size() == 0){
            log.info("批量微信信息数据过滤后为0,返回");
            return;
        }
        String imei = Optional.ofNullable(sendPositionList)
                .map(list -> list.get(0))
                .map(Position::getImei)
                .orElseThrow(() -> new IllegalArgumentException("批量位置信息缺失imei"));
        mqMsg.setData(sendPositionList);
        String msg = JSONObject.toJSONString(mqMsg);
        log.info("定位队列,消息内容={}", msg);
        byte[] bytes = msg.getBytes(StandardCharsets.UTF_8);
        Message message = new Message(bytes, new MessageProperties());
        warp(() -> gatewayPosition.send(getRoutingKey(RabbitBindingConfig.GATEWAY_POSITION_PATTERN, imei), message));
    }

    @Override
    public void sendFileBatchMsg(AttachBatchInfoMsg attachBatchMsg) {
        MqMsg mqMsg = new MqMsg();
        mqMsg.setMsgId(MQConstant.MQ_MSG_ID_FILE_BATCH);
        mqMsg.setData(attachBatchMsg);
        String msg = JSONObject.toJSONString(mqMsg);
        log.info("文件批次信息,消息内容={}", msg);
        warp(() -> gatewayFile.send(RabbitBindingConfig.GATEWAY_QUEUE_FILE_PATTERN, new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties())));
    }

    @Override
    public void sendFileDataMsg(AttachDataMsg attachDataMsg) {
        MqMsg mqMsg = new MqMsg();
        mqMsg.setMsgId(MQConstant.MQ_MSG_ID_FILE_DATA);
        mqMsg.setData(attachDataMsg);
        String msg = JSONObject.toJSONString(mqMsg);
        log.info("文件数据信息,消息内容={}", msg);
        warp(() -> gatewayFile.send(RabbitBindingConfig.GATEWAY_QUEUE_FILE_PATTERN, new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties())));
    }

    @Override
    public void sendFileUploadFinishedMsg(AttachFileUploadFinishedMsg attachFileInfoMsg) {
        MqMsg mqMsg = new MqMsg();
        mqMsg.setMsgId(MQConstant.MQ_MSG_ID_FILE_UPLOAD_FINISHED);
        mqMsg.setData(attachFileInfoMsg);
        String msg = JSONObject.toJSONString(mqMsg);
        log.info("文件上传完成信息,消息内容={}", msg);
        warp(() -> gatewayDelayFileChunkFinished.send(RabbitBindingConfig.GATEWAY_QUEUE_FILE_PATTERN, new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties())));
    }

    @Override
    public void sendCmdToGatewayProtocol(TerControl terControl, String queueKey) {
        MqMsg mqMsg = new MqMsg();
        mqMsg.setMsgId(MQConstant.MQ_MSG_ID_CONTROL_TER);
        mqMsg.setData(terControl);
        String msg = JSONObject.toJSONString(mqMsg);
        log.info("发送指令至协议解析模块,消息内容={}",msg);
        warp(() -> amqpTemplateDown.send(queueKey, new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties())));
    }

    @Override
    public void sendFileChunkMsg(AttachFileChunkMsg attachFileChunkMsg) {
        MqMsg mqMsg = new MqMsg();
        mqMsg.setMsgId(MQConstant.MQ_MSG_ID_FILE_CHUNK);
        mqMsg.setData(attachFileChunkMsg);
        String msg = JSONObject.toJSONString(mqMsg);
        log.info("文件数据信息,消息内容={}", msg);
        warp(() -> gatewayFile.send(RabbitBindingConfig.GATEWAY_QUEUE_FILE_PATTERN, new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties())));
    }

    @Override
    public void sendFileChunkUploadFinishedMsg(AttachFileChunkUploadFinishedMsg attachFileInfoMsg) {
        MqMsg mqMsg = new MqMsg();
        mqMsg.setMsgId(MQConstant.MQ_MSG_ID_FILE_CHUNK_UPLOAD_FINISHED);
        mqMsg.setData(attachFileInfoMsg);
        String msg = JSONObject.toJSONString(mqMsg);
        log.info("文件上传完成信息,消息内容={}", msg);
        warp(() -> gatewayDelayFileChunkFinished.send(RabbitBindingConfig.GATEWAY_QUEUE_FILE_PATTERN, new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties())));
    }

    @Override
    public void sendVoiceChunkMsg(Voice voice) {
        MqMsg mqMsg = new MqMsg();
        mqMsg.setMsgId(MQConstant.QUEUE_VOICE_CHUNK_ID);
        mqMsg.setData(voice);
        String msg = JSONObject.toJSONString(mqMsg);
        log.info("录音数据队列,消息内容={}", getVoiceLogMsg(mqMsg));
        warp(() -> gatewayVoice.send(getRoutingKey(RabbitBindingConfig.GATEWAY_VOICE_PATTERN, voice.getImei()), new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties())));
    }

    @Override
    public void sendVoiceChunkUploadFinishedMsg(Voice voice) {
        MqMsg mqMsg = new MqMsg();
        mqMsg.setMsgId(MQConstant.QUEUE_VOICE_CHUNK_UPLOAD_FINISHED_ID);
        mqMsg.setData(voice);
        String msg = JSONObject.toJSONString(mqMsg);
        log.info("录音数据上传完成队列,消息内容={}", getVoiceLogMsg(mqMsg));
        warp(() -> gatewayDelayVoiceChunkFinished.send(getRoutingKey(RabbitBindingConfig.GATEWAY_VOICE_PATTERN, voice.getImei()), new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties())));
    }

    private String getVoiceLogMsg(MqMsg mqMsg) {
        ((Voice) mqMsg.getData()).setVoiceContent(null);
        return JSON.toJSONString(mqMsg);
    }

    @Override
    public void sendCarInfoMsg(CarInfoMsg carInfoMsg) {
        MqMsg mqMsg = new MqMsg();
        mqMsg.setMsgId(MQConstant.QUEUE_CAR_INFO_ID);
        mqMsg.setData(carInfoMsg);
        String msg = JSONObject.toJSONString(mqMsg);
        log.info("车辆信息,消息内容={}", msg);
        warp(() -> gatewayStatus.send(getRoutingKey(RabbitBindingConfig.GATEWAY_STATUS_PATTERN, carInfoMsg.getImei()), new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties())));
    }

    private String getRoutingKey(String oriRoutingKey, String id) {
        return oriRoutingKey + consistentHashingService.getPartitionById(id);
    }

    @Override
    public void sendDelayCmd(MqMsg mqMsg, String routingKey) {
        String msg = JSONObject.toJSONString(mqMsg);
        log.info("发送延迟指令,消息内容={}",msg);
        warp(() -> gatewayDelay.send(routingKey, new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties())));
    }

    @Override
    public void sendPunchMsg(PunchMsg punchMsg) {
        String msg = JSONObject.toJSONString(punchMsg);
        log.info("发送打卡信息,消息内容={}",msg);
        warp(() -> gatewayPunch.send(RabbitBindingConfig.GATEWAY_RFID_PUNCH_PATTERN, new Message(msg.getBytes(StandardCharsets.UTF_8), new MessageProperties())));
    }

    @Override
    public void sendVideoUploadFinishedMsg(FtpUploadMsg msg) {
        if (msg == null) {
            log.debug("视频上传完成信息,消息内容为空");
            return;
        }
        log.debug("视频上传完成信息,消息内容={}", msg);
        MqMsg mqMsg = new MqMsg();
        mqMsg.setData(msg);
        mqMsg.setMsgId(MQConstant.MQ_MSG_ID_FILE_VIDEO_UPLOAD_FINISHED);
        mqMsg.setSendTime(System.currentTimeMillis());
        warp(() -> gatewayFile.send(RabbitBindingConfig.GATEWAY_QUEUE_FILE_PATTERN, new Message(JSONObject.toJSONString(mqMsg).getBytes(StandardCharsets.UTF_8), new MessageProperties())));
    }

    private void updatePosition(PositionLatitude positionLatitude, Position position) {
        if (positionLatitude == null){
            positionRedisService.modifyLatestPosition(position);
            return;
        }
        //当前定位时间小于前一次定位时间，补传数据
        Long intervalSec = (position.getLongTime() - positionLatitude.getLongTime()) / 1000;
        if (intervalSec >= 0){
            positionRedisService.modifyLatestPosition(position);
        }
    }

    private boolean positionValidate(Position position) {
        try {
            if (position != null && position.getPointType() != null && position.getPointType().equals(LocationEumDef.POINT_TYPE_GPS) && position.getLon() != null && position.getLat() != null) {
                if (position.getLon() == 0 || position.getLat() == 0) {
                    log.warn("数据校验经纬度异常=【{}】", position);
                    return false;
                }
            }

			// 自适应时区
			if (adaptiveTimeZonesServices.isFilterPos(position)){
				return true;
			}
            long currentTime = System.currentTimeMillis();
            //时间有效性的校验，向后、向前偏移超出设定则丢弃
            long intervalMin = (currentTime - position.getLongTime()) / 60000;
            if (intervalMin > LocationEumDef.POSITION_BACK_OFFSET_MIN || intervalMin * -1 > LocationEumDef.POSITION_FOREWORD_OFFSET_MIN) {
                log.warn("数据校验时间异常currentTime：{},intervalMin:{},position:【{}】", currentTime,intervalMin, position);
                return false;
            }
            // 新设备才有此redis值，旧设备没有也不影响此需求
            Date activeTime = terminalCacheService.getActiveTimeByImei(position.getImei());
            if (Objects.nonNull(activeTime)) {
                Long activeLongTime = activeTime.getTime();
                if (activeLongTime - position.getLongTime() > LocationEumDef.FIRST_POSITION_DELAY_MIN * 60 * 1000) {
                    log.warn("丢弃补传激活前的数据【{}】", position);
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            log.warn("校验异常", e);
            return false;
        }
    }

    private Boolean transferAndValidate(PositionLatitude positionLatitude, Position pos) {
        Position position = transfer(positionLatitude, pos);
        if (Objects.isNull(position)) {
            return false;
        }
        return true;
    }

    private Position transfer(PositionLatitude positionLatitude, Position position) {
        PositionTransferService positionTransferService = positionTransferServiceMap.get(position.getPointType());
        if (Objects.isNull(positionTransferService)) {
            log.warn("imei={},暂不处理的定位类型={}，原始数据={}", position.getImei(), position.getPointType(), position);
            return null;
        }
        return positionTransferService.transfer(positionLatitude, position);
    }
}
