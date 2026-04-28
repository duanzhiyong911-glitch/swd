package com.swd.ljdw.protocol.service;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.pojo.*;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.AttachDataMsg;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.FtpUploadMsg;

import java.util.List;

/**
 * App推送service
 * @author Leon
 * 2017年2月24日 下午4:09:17
 */
public interface MQProducer {
	void sendMergeVoiceEvent(Voice voice);

	/**
	 * 发送消息到消息队列
	 * @param queueKey
	 * @param msg
	 */
	void sendPositionMsg(Position position);


	void sendBluetoothPositionMsg(Position position);

	void sendPictureMsg(Multimedia multimedia);

	void sendActiveMsg(Terminal terminal);
	
	void sendOnlineMsg(Terminal terminal);
	
	void sendCmdDownResult(JSONObject data, String serNo, Integer messageId);

	void sendVoiceMsg(Voice voice);

	void sendVoiceChunkMsg(Voice voice);

	void sendVoiceChunkUploadFinishedMsg(Voice voice);

	void sendOfflineMsg(Terminal terminal);

	void sendStatusMsg(TerminalStatus terStatus);

	void sendCmdReplyMsg(JSONObject data, String serNo);
	
	void sendScannerMsg(Scanner scannerMsg);

	void sendGatewayTransferMsg(Terminal terminal, String oldCmdQueue);

	void sendBatchPositionMsg(List<Position> positionList);

	void sendFileBatchMsg(AttachBatchInfoMsg attachBatchMsg);

	void sendFileDataMsg(AttachDataMsg attachDataMsg);

	void sendFileUploadFinishedMsg(AttachFileUploadFinishedMsg attachFileInfoMsg);

	void sendCmdToGatewayProtocol(TerControl terControl, String queueKey);

	void sendFileChunkMsg(AttachFileChunkMsg attachFileChunkMsg);

	void sendFileChunkUploadFinishedMsg(AttachFileChunkUploadFinishedMsg attachFileInfoMsg);

	void sendCarInfoMsg(CarInfoMsg carInfoMsg);

	void sendDelayCmd(MqMsg mqMsg, String routingKey);

	void sendPunchMsg(PunchMsg punchMsg);

	void sendMergeVoiceMsg(Voice voice);
    
    void sendVideoUploadFinishedMsg(FtpUploadMsg msg);
}