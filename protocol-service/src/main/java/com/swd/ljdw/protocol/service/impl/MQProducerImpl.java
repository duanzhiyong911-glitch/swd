package com.swd.ljdw.protocol.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.constant.PlatformFlag;
import com.swd.ljdw.protocol.pojo.*;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.AttachDataMsg;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.FtpUploadMsg;
import com.swd.ljdw.protocol.service.MQProducer;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2024/12/19
 */
@Slf4j
@Service
@Primary
public class MQProducerImpl implements MQProducer {
    @Autowired
    @Qualifier(RabbitMQProducerImpl.RESOURCE)
    private MQProducer rabbitMQProducer;
    @Autowired
    @Qualifier(RocketMQProducerImpl.RESOURCE)
    private MQProducer rocketMQProducer;

    @Override
    public void sendPositionMsg(Position position) {
        getMQProducer().sendPositionMsg(position);
    }



    @Override
    public void sendBluetoothPositionMsg(Position position) {
        getMQProducer().sendBluetoothPositionMsg(position);
    }

    @Override
    public void sendPictureMsg(Multimedia multimedia) {
        getMQProducer().sendPictureMsg(multimedia);
    }

    @Override
    public void sendActiveMsg(Terminal terminal) {
        getMQProducer().sendActiveMsg(terminal);
    }

    @Override
    public void sendOnlineMsg(Terminal terminal) {
        getMQProducer().sendOnlineMsg(terminal);
    }

    @Override
    public void sendCmdDownResult(JSONObject data, String serNo, Integer messageId) {
        getMQProducer().sendCmdDownResult(data, serNo, messageId);
    }

    @Override
    public void sendVoiceMsg(Voice voice) {
        getMQProducer().sendVoiceMsg(voice);
    }

    @Override
    public void sendVoiceChunkMsg(Voice voice) {
        getMQProducer().sendVoiceChunkMsg(voice);
    }

    @Override
    public void sendVoiceChunkUploadFinishedMsg(Voice voice) {
        getMQProducer().sendVoiceChunkUploadFinishedMsg(voice);
    }

    @Override
    public void sendOfflineMsg(Terminal terminal) {
        getMQProducer().sendOfflineMsg(terminal);
    }

    @Override
    public void sendStatusMsg(TerminalStatus terStatus) {
        getMQProducer().sendStatusMsg(terStatus);
    }

    @Override
    public void sendCmdReplyMsg(JSONObject data, String serNo) {
        getMQProducer().sendCmdReplyMsg(data, serNo);
    }

    @Override
    public void sendScannerMsg(Scanner scannerMsg) {
        getMQProducer().sendScannerMsg(scannerMsg);
    }

    @Override
    public void sendGatewayTransferMsg(Terminal terminal, String oldCmdQueue) {
        getMQProducer().sendGatewayTransferMsg(terminal, oldCmdQueue);
    }

    @Override
    public void sendBatchPositionMsg(List<Position> positionList) {
        getMQProducer().sendBatchPositionMsg(positionList);
    }

    @Override
    public void sendFileBatchMsg(AttachBatchInfoMsg attachBatchMsg) {
        getMQProducer().sendFileBatchMsg(attachBatchMsg);
    }

    @Override
    public void sendFileDataMsg(AttachDataMsg attachDataMsg) {
        getMQProducer().sendFileDataMsg(attachDataMsg);
    }

    @Override
    public void sendFileUploadFinishedMsg(AttachFileUploadFinishedMsg attachFileInfoMsg) {
        getMQProducer().sendFileUploadFinishedMsg(attachFileInfoMsg);
    }

    @Override
    public void sendCmdToGatewayProtocol(TerControl terControl, String queueKey) {
        getMQProducer().sendCmdToGatewayProtocol(terControl, queueKey);
    }

    @Override
    public void sendFileChunkMsg(AttachFileChunkMsg attachFileChunkMsg) {
        getMQProducer().sendFileChunkMsg(attachFileChunkMsg);
    }

    @Override
    public void sendFileChunkUploadFinishedMsg(AttachFileChunkUploadFinishedMsg attachFileInfoMsg) {
        getMQProducer().sendFileChunkUploadFinishedMsg(attachFileInfoMsg);
    }

    @Override
    public void sendCarInfoMsg(CarInfoMsg carInfoMsg) {
        getMQProducer().sendCarInfoMsg(carInfoMsg);
    }

    @Override
    public void sendDelayCmd(MqMsg mqMsg, String routingKey) {
        getMQProducer().sendDelayCmd(mqMsg, routingKey);
    }

    @Override
    public void sendPunchMsg(PunchMsg punchMsg) {
        getMQProducer().sendPunchMsg(punchMsg);
    }

    @Override
    public void sendMergeVoiceMsg(Voice voice) {
        getMQProducer().sendMergeVoiceMsg(voice);
    }

    @Override
    public void sendVideoUploadFinishedMsg(FtpUploadMsg msg) {
        getMQProducer().sendVideoUploadFinishedMsg(msg);
    }

    @Override
    public void sendMergeVoiceEvent(Voice voice) {
        getMQProducer().sendMergeVoiceEvent(voice);
    }

    private MQProducer getMQProducer() {
        Integer platformFlag = PlatformFlagContext.get();
        if (Objects.equals(platformFlag, PlatformFlag.SAAS)) {
            return rocketMQProducer;
        }
        if (Objects.equals(platformFlag, PlatformFlag.TO_C)) {
            return rabbitMQProducer;
        }
        throw new UnsupportedOperationException(String.format("暂不支持PlatformFlag[%s]相关操作", platformFlag));
    }
}
