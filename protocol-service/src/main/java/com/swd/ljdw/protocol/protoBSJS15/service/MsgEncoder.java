package com.swd.ljdw.protocol.protoBSJS15.service;

import org.springframework.stereotype.Component;

import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.protoBSJS15.common.PacketConstant;
import com.swd.ljdw.protocol.protoBSJS15.entity.PackageData;
import com.swd.ljdw.protocol.util.BitOperator;

@Component("msgEncoderBSJ")
public class MsgEncoder {
	
	public byte[] encodeServerCommonRespMsg(PackageData pkg) throws Exception {
		byte[] headerAndBody = BitOperator.concatAll(
									BitOperator.integerTo1Bytes(5),
									BitOperator.integerTo1Bytes(pkg.getMsgHeader().getMsgId()), 
									BitOperator.integerTo2Bytes(pkg.getMsgHeader().getFlowId()));
		// 校验码
		int checkSum = BitOperator.getChecksumCRC16(headerAndBody, 0, headerAndBody.length - 1);
		
		return doEncode(PacketConstant.START_CODE, headerAndBody, checkSum);
	}
	
	public byte[] encodeVoiceRespMsg(PackageData pkg) throws Exception {
		byte[] headerAndBody = BitOperator.concatAll(
									BitOperator.integerTo2Bytes(5),
									BitOperator.integerTo1Bytes(pkg.getMsgHeader().getMsgId()), 
									BitOperator.integerTo2Bytes(pkg.getMsgHeader().getFlowId()));
		// 校验码
		int checkSum = BitOperator.getChecksumCRC16(headerAndBody, 0, headerAndBody.length - 1);
		
		return doEncode(PacketConstant.START_CODE_EX, headerAndBody, checkSum);
	}
	
	public byte[] encodeTerControlMsg(TerControl terControl, int flowId) throws Exception {
		byte[] cmdBytes = terControl.getControlName().getBytes(PacketShare.STRING_ASCII);
		
		byte[] 	msgBody = BitOperator.concatAll(
								BitOperator.integerTo1Bytes(4+cmdBytes.length),//指令长度
								BitOperator.integerTo4Bytes(flowId),//服务器标识位
								cmdBytes,//指令文本
								BitOperator.integerTo2Bytes(0));//语言
		
		byte[] headerAndBody = BitOperator.concatAll(
									BitOperator.integerTo1Bytes(msgBody.length+5),
									BitOperator.integerTo1Bytes(PacketConstant.CMD_ORDER), 
									msgBody,
									BitOperator.integerTo2Bytes(0));//序列号
		// 校验码
		int checkSum = BitOperator.getChecksumCRC16(headerAndBody, 0, headerAndBody.length - 1);
		return doEncode(PacketConstant.START_CODE, headerAndBody, checkSum);
	}
	
	public byte[] doEncode(byte[] startCode, byte[] headerAndBody, int checkSum) throws Exception {
		byte[] noEscapedBytes = BitOperator.concatAll(
									startCode,
									headerAndBody, // 消息头+ 消息体
									BitOperator.integerTo2Bytes(checkSum), // 校验码
									PacketConstant.END_CODE);
		return noEscapedBytes;
	}
	
}
