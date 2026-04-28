package com.swd.ljdw.protocol.protoBSJS401910.service;

import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.protoBSJS401910.common.PacketConstant;
import com.swd.ljdw.protocol.protoBSJS401910.entity.PackageData;
import com.swd.ljdw.protocol.util.BCD8421Operater;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.DateTimeUtil;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;

@Component("msgEncoderBSJS401910")
public class MsgEncoder {

	public byte[] encodeServerCommonRespMsg(PackageData pkg) throws Exception {
		//消息内容前占用9个字节，子ID为第10位
		byte[] body = pkg.getMsgBodyBytes();
		int oriSubMsgId = 0;
		if(body.length>0) {
			oriSubMsgId = BitOperator.oneByteToInteger(body[0]);
		}
		// 消息体+消息头
		byte[] msgBody = BitOperator.concatAll(Arrays.asList(
									BitOperator.integerTo1Bytes(pkg.getCheckSum()),// 1.收到的校验值
									BitOperator.integerTo1Bytes(pkg.getMsgHeader().getMsgId()),// 2.收到的消息ID
									BitOperator.integerTo1Bytes(oriSubMsgId)));// 3.收到的消息子ID
		byte[] msgHeader = generateMsgHeader(PacketConstant.CMD_RSP, 5, null);
		byte[] headerAndBody = BitOperator.concatAll(msgHeader, msgBody);
		// 校验码
		int checkSum = BitOperator.getChecksumXOR(headerAndBody, 0, headerAndBody.length - 1);
		
		return doEncode(headerAndBody, checkSum);
	}
	
	public byte[] encodeSyncTimeRespMsg(PackageData pkg) throws Exception {
		// 消息体+消息头
		byte[] msgBody = BCD8421Operater.stringBcd(DateTimeUtil.getBcdUTCNowTime());// 时间
		byte[] msgHeader = generateMsgHeader(PacketConstant.CMD_GET_TIME_RSP, 6, pkg.getMsgHeader().getIpBytes());
		byte[] headerAndBody = BitOperator.concatAll(msgHeader, msgBody);
		// 校验码
		int checkSum = BitOperator.getChecksumXOR(headerAndBody, 0, headerAndBody.length - 1);
		
		return doEncode(headerAndBody, checkSum);
	}
	
	public byte[] doEncode(byte[] headerAndBody, int checkSum) throws Exception {
		byte[] noEscapedBytes = BitOperator.concatAll(Arrays.asList(
				PacketConstant.START_CODE,
				headerAndBody, // 消息头+ 消息体
				BitOperator.integerTo1Bytes(checkSum), // 校验码
				new byte[] {PacketConstant.END_CODE}
		));
		return noEscapedBytes;
	}
	
	public byte[] encodeTerControlMsg(TerControl terControl) throws Exception {
		// 消息头+消息体
		byte[] msgBody = BitOperator.concatAll(Arrays.asList(
									terControl.getControlName().getBytes(PacketShare.STRING_GBK)));// 指令文本
		byte[] msgHeader = generateMsgHeader(PacketConstant.CMD_SMS_ORDER, msgBody.length+6,
										PacketConstant.getIpBytes(terControl.getImei()));//ip4字节 校验1字节 结尾1字节
		byte[] headerAndBody = BitOperator.concatAll(msgHeader, msgBody);
		// 校验码
		int checkSum = BitOperator.getChecksumXOR(headerAndBody, 0, headerAndBody.length - 1);
		return doEncode(headerAndBody, checkSum);
	}
	
	public static byte[] generateMsgHeader(int msgId, int len, byte[] ipBytes) throws Exception {
		ByteArrayOutputStream baos = null;
		try {
			baos = new ByteArrayOutputStream();
			// 1. 消息ID
			baos.write(BitOperator.integerTo1Bytes(msgId));
			// 2.消息包长度，固定值5
			baos.write(BitOperator.integerTo2Bytes(len));
			if(ipBytes!=null&&ipBytes.length>0) {
				baos.write(ipBytes);
			}
			return baos.toByteArray();
		} finally {
			if (baos != null) {
				baos.close();
			}
		}
	}
}
