/**
 * 
 */
package com.swd.ljdw.protocol.protoS100.service;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;

import org.springframework.stereotype.Service;

import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.protoS100.common.PackageConstant;
import com.swd.ljdw.protocol.protoS100.common.PacketControllMsg;
import com.swd.ljdw.protocol.protoS100.entity.request.ControllParam;
import com.swd.ljdw.protocol.util.BitOperator;

/**
 *  @author gsb
 *
 * @date 2020年5月13日  
 */
@Service("msgEncoderS100")
public class MsgEncoder {
	
	/*通用应答*/
	public byte[] encodeServerCommonRespMsg(byte[] data,int msgId) throws Exception{
		int len = PackageConstant.Base_Pkg_Len+1;//1个字节的校验位
		if(null!=data) {
			len = len+data.length;
		}
		byte[] msgheader = generateMsgHeader(len, msgId, PackageConstant.CMD_VERSION);
		byte[] headerAndBody = msgheader;
		if(null!=data) {
			headerAndBody = BitOperator.concatAll(msgheader,data);
		}
		int checkSum =  BitOperator.getCheckSumTotal(headerAndBody);
		return doEncode(headerAndBody, checkSum);
	}
	
	/**指令下发*/
	public byte[] enCodeTerControlMsg(TerControl terControl, long flowId) throws Exception{
		ControllParam param = PacketControllMsg.getControllParam(terControl);
		int len = PackageConstant.Base_Pkg_Len+2+param.getData().length;//2=流水号1+校验和1
		byte[] msgHeader = generateMsgHeader(len, param.getCmd(), PackageConstant.CMD_VERSION);
		byte[] headerAndBody = BitOperator.concatAll(Arrays.asList(
				    msgHeader,
				    BitOperator.integerTo1Bytes((int)flowId),
				    param.getData()
				));
		int checkSum = BitOperator.getCheckSumTotal(headerAndBody);
		return doEncode(headerAndBody, checkSum);
	}
	
	private static byte[] doEncode(byte[] headerAndBody,int checkSum) throws Exception {
		byte[] noEscapedBytes = BitOperator.concatAll(headerAndBody,BitOperator.integerTo1Bytes(checkSum));
		return noEscapedBytes;
	}
	
	private static byte[] generateMsgHeader(int len, int msgId, int version) throws Exception{
		ByteArrayOutputStream baos = null;
		try {
			baos = new ByteArrayOutputStream();
			//1.包长度
			baos.write(BitOperator.integerTo2Bytes(len));
			//2.消息id
			baos.write(BitOperator.integerTo1Bytes(msgId));
			//3.报文协议版本
			baos.write(BitOperator.integerTo1Bytes(version));
			//4.保留字
			baos.write(BitOperator.integerTo1Bytes(0));
			
			return baos.toByteArray();
		} finally {
			if (baos!=null) {
				baos.close();
			}
		}
	}
	
}
