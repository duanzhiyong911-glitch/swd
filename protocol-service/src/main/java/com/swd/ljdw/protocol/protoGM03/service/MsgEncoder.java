package com.swd.ljdw.protocol.protoGM03.service;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;

import org.springframework.stereotype.Component;

import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.protoGM03.common.PacketConstant;
import com.swd.ljdw.protocol.protoGM03.entity.PackageData;
//import com.swd.ljdw.protocol.protoJT794.common.ResponseConstant;
//import com.swd.ljdw.protocol.protoJT794.entity.request.TerminalRegisterMsg;
//import com.swd.ljdw.protocol.protoJT794.entity.response.ServerCommonRespMsgBody;
//import com.swd.ljdw.protocol.protoJT794.entity.response.TerminalRegisterMsgRespBody;
import com.swd.ljdw.protocol.util.BitOperator;

@Component("msgEncoderGM03")
public class MsgEncoder {

	public byte[] encodeServerCommonRespMsg(PackageData pkg) throws Exception {
		// 消息头
		byte[] msgHeader = generateMsgHeader(pkg.getMsgHeader().getMsgId(), 2, pkg.getMsgHeader().getFlowId());
		return doEncode(msgHeader);
	}
	
	public byte[] encodeSyncTimeRespMsg(PackageData pkg, Integer currentTimeSecond) throws Exception {
		byte[] msgBody = BitOperator.integerTo4Bytes(currentTimeSecond);
		// 消息头
		byte[] msgHeader = generateMsgHeader(pkg.getMsgHeader().getMsgId(), 4+2, pkg.getMsgHeader().getFlowId());//内容4字节； 序列号2字节
		byte[] headerAndBody = BitOperator.concatAll(msgHeader, msgBody);
		return doEncode(headerAndBody);
	}
	
	public byte[] encodeTerControlMsg(TerControl terControl, int flowId) throws Exception {
		byte[] content = terControl.getControlName().getBytes(PacketShare.STRING_UTF8);
		byte[] 	msgBody = BitOperator.concatAll(Arrays.asList(
								BitOperator.integerTo1Bytes(content.length+4),//指令长度
								BitOperator.integerTo4Bytes(flowId),//服务器标识位
								content));//指令文本
		// 消息头
		byte[] msgHeader = generateMsgHeader(PacketConstant.CMD_ORDER, msgBody.length+2, flowId);
		byte[] headerAndBody = BitOperator.concatAll(msgHeader, msgBody);
		return doEncode(headerAndBody);
	}
	
	public byte[] doEncode(byte[] headerAndBody) throws Exception {
		byte[] noEscapedBytes = BitOperator.concatAll(Arrays.asList(//
				PacketConstant.START_CODE,
				headerAndBody // 消息头+ 消息体
		));
		return noEscapedBytes;
	}
	
	public static byte[] generateMsgHeader(int msgId, int len, int flowId) throws Exception {
		ByteArrayOutputStream baos = null;
		try {
			baos = new ByteArrayOutputStream();
			// 1. 消息ID
			baos.write(BitOperator.integerTo1Bytes(msgId));
			// 2.消息包长度，固定值2
			baos.write(BitOperator.integerTo2Bytes(len));
			// 3. 消息流水号
			baos.write(BitOperator.integerTo2Bytes(flowId));
			return baos.toByteArray();
		} finally {
			if (baos != null) {
				baos.close();
			}
		}
	}
	
}
