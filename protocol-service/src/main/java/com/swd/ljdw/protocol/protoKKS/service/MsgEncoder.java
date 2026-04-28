/**
 * 
 */
package com.swd.ljdw.protocol.protoKKS.service;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;

import com.swd.ljdw.protocol.protoKKS.entity.request.IpMsg;
import org.springframework.stereotype.Component;

import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.protoKKS.common.PacketConstant;
import com.swd.ljdw.protocol.protoKKS.entity.PackageData;
import com.swd.ljdw.protocol.util.BitOperator;

/**
 *  @author gsb
 *
 * @date 2020年4月1日  
 */
@Component("msgEncoderKKS")
public class MsgEncoder {
	
	/*通用应答*/
	public byte[] encodeServerCommonRespMsg(PackageData pkg,int msgId) throws Exception{
		
		byte[] msgHeader = generateMsgHeader(msgId, 5, pkg.getMsgHeader().getFlowId());
		byte[] headerAndBody = msgHeader;
		//校验码
		int checkSum = BitOperator.getChecksumCRC16(headerAndBody, 0, headerAndBody.length-1);
		return doEncode(headerAndBody, checkSum);
	}
	
	
	/**指令下发*/
	public byte[] enCodeTerControlMsg(TerControl terControl,int flowId) throws Exception{
		byte[] control = terControl.getControlName().getBytes(PacketShare.STRING_ASCII);
		byte[] msgBody = BitOperator.concatAll(Arrays.asList(
				   BitOperator.integerTo1Bytes(4+control.length),
				   BitOperator.integerTo4Bytes(flowId),
				   control
				));
		//消息头
		byte[] msgHeader = TerControlMsgHeader(msgBody.length+1, PacketConstant.CMD_ORDER);

		byte[] headerAndBody = BitOperator.concatAll(msgHeader,msgBody);
		
		int checkSum = BitOperator.getChecksumCRC16(headerAndBody, 0, headerAndBody.length-1);
		return doEncode(headerAndBody, checkSum);
	}

	public byte[] encodeIpRespMsg(IpMsg ipMsg) {
		byte[] bytes = BitOperator.concatAll(Arrays.asList(
				BitOperator.integerTo1Bytes(PacketConstant.CMD_IP),// 协议号
				ipMsg.getServerIp().getAddress(),
				BitOperator.integerTo2Bytes(ipMsg.getServerPort()),
				BitOperator.integerTo2Bytes(ipMsg.getFlowId())));// 序列号

		bytes = BitOperator.concatAll(Arrays.asList(
				BitOperator.integerTo1Bytes(bytes.length + 2), // 包长度
				bytes)); // 协议号 ~ 序列号

		int checksumCRC16 = BitOperator.getChecksumCRC16(bytes, 0, bytes.length - 1);

		return BitOperator.concatAll(
				Arrays.asList(PacketConstant.START_CORE_IP,
						bytes,// 包长度 ~ 序列号
						BitOperator.integerTo2Bytes(checksumCRC16),
						PacketConstant.END_CORE)
		);
	}
	
	
	public static byte[] doEncode(byte[] headerAndBody,int checkSum) throws Exception{
		byte[] noEscapedBytes = BitOperator.concatAll(Arrays.asList(
				BitOperator.integerTo1Bytes(0x88),
				BitOperator.integerTo1Bytes(0x88),
				headerAndBody, 
				BitOperator.integerTo2Bytes(checkSum),
				PacketConstant.END_CORE
				));
		        		
		return noEscapedBytes;
	}
	
	public  byte[] doHeartEncode(int msgId) throws Exception{
		byte[] noEscapedBytes = BitOperator.concatAll(Arrays.asList(
				 PacketConstant.HEART_RSP_START_CODE,
				 BitOperator.integerTo1Bytes(msgId),
				 PacketConstant.END_CORE
				));
		return noEscapedBytes;
	}
	
	
	
	public static byte[] generateMsgHeader(int msgId,int len,int flowId) throws Exception{
		
		ByteArrayOutputStream baos = null;
		
		try {
			baos = new ByteArrayOutputStream();
			//1.包长度
			baos.write(BitOperator.integerTo1Bytes(len));
			//2.协议号
			baos.write(BitOperator.integerTo1Bytes(len));
			//3.信息序列号
			baos.write(BitOperator.integerTo2Bytes(flowId));
			return baos.toByteArray();
		} finally {
			if (baos != null) {
				baos.close();
			}
		}
	}
	
	//指令包头
	public static byte[] TerControlMsgHeader(int len,int msgId) throws Exception {
			ByteArrayOutputStream baos = null;
			try {
				baos = new ByteArrayOutputStream();
				//1.包长度
				baos.write(BitOperator.integerTo1Bytes(len));
				//2.协议号
				baos.write(BitOperator.integerTo1Bytes(msgId));
		        return baos.toByteArray();
			} finally{
				if (baos!= null) {
					baos.close();
				}
			}
	}
}
