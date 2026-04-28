/**
 * 
 */
package com.swd.ljdw.protocol.protoS288.service;

import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.protoS288.common.PacketConstant;
import com.swd.ljdw.protocol.protoS288.entity.PackageData;
import com.swd.ljdw.protocol.util.BitOperator;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.util.ReferenceCountUtil;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;
import java.util.List;

/**
 *  @author gsb
 *
 * @date 2020年4月16日  
 */
@Component("msgEncoderS288")
public class MsgEncoder {

	public byte[] encodeRifdBatchPhoneMsg(int currentPage, List<Long> phoneNumber,String imei) throws Exception {
		ByteBuf phoneNumberByte = Unpooled.buffer();
		try {
			for (int i = 0 ; i < phoneNumber.size(); i++){
				phoneNumberByte.writeBytes(BitOperator.integerTo4Bytes(phoneNumber.get(i)));
			}

			int length = phoneNumberByte.readableBytes();
			byte[] bytes = new byte[length];
			phoneNumberByte.getBytes(phoneNumberByte.readerIndex(), bytes);
			// 消息体+消息头
			byte[] msgBody = BitOperator.concatAll(Arrays.asList(
				BitOperator.integerTo1Bytes(0x04),// 1.刷卡数据上报应答子id
				BitOperator.integerTo1Bytes(currentPage),// 2.当前包
					bytes
			));
			byte[] msgHeader = generateMsgHeader(PacketConstant.CMD_A1,length  + 8, PacketConstant.getIpBytes(imei));
			byte[] headerAndBody = BitOperator.concatAll(msgHeader, msgBody);
			// 校验码
			int checkSum = BitOperator.getChecksumXOR(headerAndBody, 0, headerAndBody.length-1);

			return doEncode(headerAndBody, checkSum);
		}finally {
			ReferenceCountUtil.release(phoneNumberByte);
		}
	}


	public byte[] encodeRifdRespMsg(Long replyPhone,String imei) throws Exception {
		// 消息体+消息头
		byte[] msgBody = BitOperator.concatAll(Arrays.asList(
				BitOperator.integerTo1Bytes(0x05)// 1.刷卡数据上报应答子id
		));
		byte[] msgHeader = generateMsgHeader(PacketConstant.CMD_A1, 27, PacketConstant.getIpBytes(imei));
		byte[] headerAndBody = BitOperator.concatAll(msgHeader, msgBody);
		// 校验码
		int checkSum = BitOperator.getChecksumXOR(headerAndBody, 0, headerAndBody.length-1);

		return doEncode(headerAndBody, checkSum);
	}
	
	public byte[] encodeServerCommonRespMsg(PackageData pkg) throws Exception {
		return encodeServerCommonRespMsg(pkg, (byte) 0x00);
	}

	public byte[] encodeServerCommonRespMsg(PackageData pkg, byte subMsgId) throws Exception {
		// 消息体+消息头
		byte[] msgBody = BitOperator.concatAll(Arrays.asList(
				BitOperator.integerTo1Bytes(pkg.getCheckSum()),// 1.收到的校验值
				BitOperator.integerTo1Bytes(pkg.getMsgHeader().getMsgId()),// 2.收到的消息ID
				new byte[]{subMsgId}));// 3.收到的消息子ID
		byte[] msgHeader = generateMsgHeader(PacketConstant.CMD_COMM_RSP, 5, null);
		byte[] headerAndBody = BitOperator.concatAll(msgHeader, msgBody);
		// 校验码
		int checkSum = BitOperator.getChecksumXOR(headerAndBody, 0, headerAndBody.length-1);

		return doEncode(headerAndBody, checkSum);
	}
	
	//拼接
	public byte[] doEncode(byte[] headerAndBody,int checkSum) throws Exception{		
		byte[] noEscapedBytes = BitOperator.concatAll(Arrays.asList(
				PacketConstant.START_CODE,
				headerAndBody, // 消息头+ 消息体
				BitOperator.integerTo1Bytes(checkSum), // 校验码
				new byte[] {PacketConstant.END_CODE}
		));
		return noEscapedBytes;
	}
	
	public byte[] encodeTerControlMsg(TerControl terControl, int msgId,byte[] data) throws Exception{
		//消息头+消息体
		byte[] msgHeader = generateMsgHeader(msgId, data.length+6, PacketConstant.getIpBytes(terControl.getImei()));
		byte[] headerAndBoby = BitOperator.concatAll(msgHeader, data);
		int checkSum = BitOperator.getChecksumXOR(headerAndBoby, 0, headerAndBoby.length-1);
		return doEncode(headerAndBoby, checkSum); 
	}
	
	public static byte[] generateMsgHeader(int msgId,int len,byte[] ipBytes) throws Exception{
		ByteArrayOutputStream baos = null;
		try {
			baos = new ByteArrayOutputStream();
			//消息ID
			baos.write(BitOperator.integerTo1Bytes(msgId));
			//包长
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
