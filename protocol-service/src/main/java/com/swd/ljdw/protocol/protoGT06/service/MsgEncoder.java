/**
 * 
 */
package com.swd.ljdw.protocol.protoGT06.service;

import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.protoGT06.common.PackageConstant;
import com.swd.ljdw.protocol.protoGT06.entity.PackageData;
import com.swd.ljdw.protocol.protoGT06.entity.request.LocationMsg;
import com.swd.ljdw.protocol.protoGT06.entity.request.StatusMsg;
import com.swd.ljdw.protocol.protoGT06.entity.request.VoiceMsg;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;

/**
 *  @author gsb
 *
 * @date 2020年3月16日  
 */
@Component("msgEncoderGT06")
public class MsgEncoder{

	@Autowired
	private RedisService redisService;

    /**通用应答*/
	public byte[] encodeServerCommonRespMsg(PackageData pkg) throws Exception {
		//消息头
		byte[] msgHeader = generateMsgHeader(5, pkg.getMsgHeader().getMsgId(), pkg.getMsgHeader().getFlowId());
		byte[] headerAndBody =msgHeader;
		//校验码
		int checkSum = BitOperator.getChecksumCRC16(headerAndBody, 0, headerAndBody.length -1);
		return doEncode78(headerAndBody,checkSum);
	}

	/**
	 * 通用应答，指定协议id
	 */
	public byte[] encodeServerCommonRespMsg(PackageData pkg, int msgId) throws Exception {
		//消息头
		byte[] msgHeader = generateMsgHeader(5, msgId, pkg.getMsgHeader().getFlowId());
		byte[] headerAndBody = msgHeader;
		//校验码
		int checkSum = BitOperator.getChecksumCRC16(headerAndBody, 0, headerAndBody.length - 1);
		return doEncode78(headerAndBody, checkSum);
	}
	/**指令下发*/
	public byte[] encodeTerControlMsg(TerControl terControl,int flowId) throws Exception{
		byte[] control = terControl.getControlName().getBytes(PacketShare.STRING_ASCII);
		byte[] msgBody = BitOperator.concatAll(Arrays.asList(
				    BitOperator.integerTo1Bytes(4+control.length),//指令长度
				    BitOperator.integerTo4Bytes(flowId),//服务标志位
				    control));//指令文本
		//消息头
		byte[] msgHeader = generateMsgHeader(msgBody.length+5,PackageConstant.CMD_ORDER,null);
		//流水号默认为0
		int outFlowId = 0;
		byte[] headerAndBody = BitOperator.concatAll(msgHeader,msgBody,BitOperator.integerTo2Bytes(outFlowId));
		
		int checkSum = BitOperator.getChecksumCRC16(headerAndBody, 0, headerAndBody.length-1);
		return doEncode78(headerAndBody,checkSum);
	}

	
	public byte[] encodeVoiceStartRespMsg(PackageData pkg) throws Exception{
		byte[] msgHeader = generateMsgHeader(3,pkg.getMsgHeader().getMsgId(),null);
		int checkSum = BitOperator.getChecksumCRC16(msgHeader, 0, msgHeader.length-1);
		return doEncode78(msgHeader,checkSum);
	}
	
	public byte[] encodeVoiceUploadRespMsg(VoiceMsg voiceMsg) throws Exception{
		PackageData pkg = voiceMsg.getPackageData();
		byte[] timeBytes = BitOperator.getByteRange(pkg.getMsgBodyBytes(), 0, 8);
		
		byte[] msgBody = BitOperator.concatAll(timeBytes,BitOperator.integerTo2Bytes(voiceMsg.getVoiceSeqId()));
		byte[] msgHeader = generateMsgHeader(msgBody.length+3,pkg.getMsgHeader().getMsgId(),null);
		byte[] headerAndBody = BitOperator.concatAll(msgHeader,msgBody);
		
		int checkSum = BitOperator.getChecksumCRC16(headerAndBody, 0, headerAndBody.length-1);
		return doEncode78(headerAndBody,checkSum);
	}
	
	public byte[] encodeVoiceEndRespMsg(PackageData pkg, int pkgCnt, int pkgCounter, byte[] seqBytes) throws Exception{
		byte[] timeBytes = BitOperator.getByteRange(pkg.getMsgBodyBytes(), 0, 8);
		byte[] msgBody = BitOperator.concatAll(
				timeBytes,
				BitOperator.integerTo2Bytes(pkgCnt),
				BitOperator.integerTo2Bytes(pkgCounter),
				seqBytes);
		byte[] msgHeader = generateMsgHeader(msgBody.length+3,pkg.getMsgHeader().getMsgId(),null);
		byte[] headerAndBody = BitOperator.concatAll(msgHeader,msgBody);
		
		int checkSum = BitOperator.getChecksumCRC16(headerAndBody, 0, headerAndBody.length-1);
		return doEncode79(headerAndBody,checkSum);
	}
	
	/**录音回复*/
	public byte[] encodeVocidControlMsg(PackageData pkg) throws Exception{
		byte[] headerAndbody = BitOperator.concatAll(
				BitOperator.integerTo2Bytes(5),
				BitOperator.integerTo1Bytes(PackageConstant.CMD_VOICE_UPLOAD_EX),
				BitOperator.integerTo1Bytes(0),
				BitOperator.integerTo2Bytes(pkg.getMsgHeader().getFlowId())
				);
		int checkSum = BitOperator.getChecksumCRC16(headerAndbody, 0, headerAndbody.length-1);
		return doEncode79(headerAndbody, checkSum);
	}
	
	public static byte[] doEncode79(byte[] headerAndBody, int checkSum) throws Exception{
		return doEncode(PackageConstant.START_CODE_EX, headerAndBody, checkSum);
	}
	
	public static byte[] doEncode78(byte[] headerAndBody, int checkSum) throws Exception{
		return doEncode(PackageConstant.START_CODE, headerAndBody, checkSum);
	}
	
	private static byte[] doEncode(byte[] startCode, byte[] headerAndBody,int checkSum)throws Exception {
		byte[] noEscapedBytes = BitOperator.concatAll(Arrays.asList(
				startCode,
				headerAndBody,
				BitOperator.integerTo2Bytes(checkSum),
				PackageConstant.END_CODE
				));
		return noEscapedBytes;
	}
	
	public static byte[] generateMsgHeader(int len, int msgId, Integer flowId) throws Exception {
		ByteArrayOutputStream baos = null;
		try {
			baos = new ByteArrayOutputStream();
			//1.包长度
			baos.write(BitOperator.integerTo1Bytes(len));
			//2.消息id
			baos.write(BitOperator.integerTo1Bytes(msgId));
			if(null!=flowId) {
				//3.消息流水号
				baos.write(BitOperator.integerTo2Bytes(flowId));
			}
			return baos.toByteArray();
		} finally {
			if (baos != null) {
				baos.close();
			}
		}
	}

	public byte[] encodeSyncTimeRespMsg(PackageData pkg) throws Exception {
		// 消息体+消息头
		byte[] msgBody = BitOperator.concatAll(
				BitOperator.longToBytes(System.currentTimeMillis()/1000,4),// 时间：UTC+0，单位-秒
				BitOperator.integerTo2Bytes(0),//扩展字段：2字节，默认0x00,0x00
				BitOperator.integerTo2Bytes(pkg.getMsgHeader().getFlowId()));// flowId

		byte[] msgHeader = generateMsgHeader(PackageConstant.CMD_GET_TIME_RSP_LEN, pkg.getMsgHeader().getMsgId(), null);
		byte[] headerAndBody = BitOperator.concatAll(msgHeader, msgBody);
		// 校验码
		int checkSum = BitOperator.getChecksumCRC16(headerAndBody, 0, headerAndBody.length - 1);

		return doEncode78(headerAndBody, checkSum);
	}

	public byte[] encodePunchRespMsg(StatusMsg msg) throws Exception {
		// 消息体+消息头
		byte[] msgBody = BitOperator.concatAll(
				BitOperator.getByteRange(msg.getPkgData().getMsgBodyBytes(), 0, 6),
				BitOperator.integerTo1Bytes(1),//状态：1 表示打卡成功，0 表示打卡失败
				BitOperator.integerTo1Bytes(Integer.parseInt(msg.getExDataMap().get(LocationEumDef.Ext_PUNCH_IN_OUT_STATUS))),//打卡类型：1 表示上班打卡，2 表示下班打卡
				BitOperator.getByteRange(msg.getPkgData().getMsgBodyBytes(), 7, 2),//终端信息
				BitOperator.integerTo2Bytes(msg.getPkgData().getMsgHeader().getFlowId()));// flowId

		byte[] msgHeader = generateMsgHeader(15, msg.getPkgData().getMsgHeader().getMsgId(), null);
		byte[] headerAndBody = BitOperator.concatAll(msgHeader, msgBody);
		// 校验码
		int checkSum = BitOperator.getChecksumCRC16(headerAndBody, 0, headerAndBody.length - 1);

		return doEncode78(headerAndBody, checkSum);
	}

	public byte[] encodeSOSAlarmRespMsg(LocationMsg msg) throws Exception {
		// 消息体：1byte信息内容长度+4byte服务器标志位+7byte ADDRESS+2byte &&+地址内容+2byte &&+21byte 电话号码（都为0）+2byte ##
		Long downFlowId = redisService.increOne(RedisConstant.SerNo + msg.getImei());
		String prefix = "ADDRESS&&";
		String address = "SOS报警";
		//byte[] address = HexStringUtils.hexString2Bytes("0020");
		byte[] phoneNumber = HexStringUtils.hexString2Bytes("26260000000000000000000000000000000000000000002323");
		byte[] infoBody = BitOperator.concatAll(
				BitOperator.integerTo4Bytes(downFlowId.intValue()),//服务器标志位
				prefix.getBytes(PacketShare.STRING_ASCII),
				//address,
				address.getBytes(PacketShare.STRING_UNICODE),
				phoneNumber
		);

		byte[] msgBody = BitOperator.concatAll(
				BitOperator.integerTo1Bytes(infoBody.length),
				infoBody,
				BitOperator.integerTo2Bytes(msg.getPackageData().getMsgHeader().getFlowId()) //flowId
		);
		//消息头：报文长度+协议ID
		byte[] msgHeader = generateMsgHeader(3 + msgBody.length, msg.getPackageData().getMsgHeader().getMsgId(), null);
		byte[] headerAndBody = BitOperator.concatAll(msgHeader, msgBody);
		// 校验码
		int checkSum = BitOperator.getChecksumCRC16(headerAndBody, 0, headerAndBody.length - 1);

		return doEncode78(headerAndBody, checkSum);
	}

	public byte[] encodeAlarmRespMsgForS16L(LocationMsg msg) throws Exception {
		// 消息体：1byte信息内容长度+4byte服务器标志位+7byte ADDRESS+2byte &&+地址内容+2byte &&+21byte 电话号码（都为0）+2byte ##
		Long downFlowId = 1L;
		String prefix = "ADDRESS&&";
		String address = "报警";
		//手机号+##
		byte[] phoneNumber = HexStringUtils.hexString2Bytes("26260000000000000000000000000000000000000000002323");
		byte[] infoBody = BitOperator.concatAll(
				BitOperator.integerTo4Bytes(downFlowId),//服务器标志位
				prefix.getBytes(PacketShare.STRING_ASCII),
				address.getBytes(PacketShare.STRING_UNICODE),//address
				phoneNumber
		);

		byte[] msgBody = BitOperator.concatAll(
				BitOperator.integerTo1Bytes(infoBody.length),
				infoBody,
				BitOperator.integerTo2Bytes(msg.getPackageData().getMsgHeader().getFlowId()) //flowId
		);
		//消息头：报文长度+协议ID
		byte[] msgHeader = generateMsgHeader(3 + msgBody.length, 0x17, null);
		byte[] headerAndBody = BitOperator.concatAll(msgHeader, msgBody);
		// 校验码
		int checkSum = BitOperator.getChecksumCRC16(headerAndBody, 0, headerAndBody.length - 1);

		return doEncode78(headerAndBody, checkSum);
	}
}
