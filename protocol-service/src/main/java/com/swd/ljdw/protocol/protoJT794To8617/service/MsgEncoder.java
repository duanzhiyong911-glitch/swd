package com.swd.ljdw.protocol.protoJT794To8617.service;

import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.constant.TerControlCmd;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.protoJT794.common.EscapeUtil;
import com.swd.ljdw.protocol.protoJT794.common.ResponseConstant;
import com.swd.ljdw.protocol.protoJT794.entity.PackageData;
import com.swd.ljdw.protocol.protoJT794.entity.request.RegisterMsg;
import com.swd.ljdw.protocol.protoJT794.entity.response.RegisterReplyMsg;
import com.swd.ljdw.protocol.protoJT794.entity.response.ServerReplyMsg;
import com.swd.ljdw.protocol.protoJT794To8617.common.PacketConstant;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Component("msgEncoderJT794To8617")
public class MsgEncoder {
	@Autowired
	private TerminalService terminalService;

	public byte[] encodeTerminalRegisterResp(RegisterMsg req, RegisterReplyMsg respMsgBody, int flowId) throws Exception {
		// 消息体字节数组
		byte[] msgBody = null;
		// 鉴权码(STRING) 只有在成功后才有该字段
		if (respMsgBody.getReplyCode() == ResponseConstant.REG_SUCCESS) {
			msgBody = BitOperator.concatAll(Arrays.asList(//
					BitOperator.integerTo2Bytes(respMsgBody.getReplyFlowId()), // 流水号(2)
					new byte[] { respMsgBody.getReplyCode() }, // 结果
					respMsgBody.getReplyToken().getBytes(PacketShare.STRING_GBK)// 鉴权码(STRING)
			));
		} else {
			msgBody = BitOperator.concatAll(Arrays.asList(//
					BitOperator.integerTo2Bytes(respMsgBody.getReplyFlowId()), // 流水号(2)
					new byte[] { respMsgBody.getReplyCode() }// 错误代码
			));
		}

		// 消息头
		int msgBodyProps = EscapeUtil.generateMsgBodyProps(msgBody.length, 0b000, false, 0);
		byte[] msgHeader = EscapeUtil.generateMsgHeader(req.getPkgData().getMsgHeader().getTerminalPhone(),
				PacketConstant.CMD_TERMINAL_REGISTER_RESP, msgBody, msgBodyProps, flowId);
		byte[] headerAndBody = BitOperator.concatAll(msgHeader, msgBody);

		// 校验码
		int checkSum = BitOperator.getChecksumXOR(headerAndBody, 0, headerAndBody.length - 1);
		// 连接并且转义
		return doEncode(headerAndBody, checkSum);
	}
	
	public byte[] encodeTerControlMsg(TerControl terControl, int flowId) throws Exception {
		String controlName = terControl.getControlName();
		String imei = terControl.getImei();
		Terminal terminal = terminalService.getTypeByImei(imei);
		Integer machineTypeId = terminal.getMachineTypeId();
		int msgId;
		byte[] msgBody;
		if (MachineTypeEnum.S718L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S708L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S21L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.I1.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.i1.equalByMachineId(machineTypeId)) {
			msgId = PacketConstant.CMD_COMMAND_EX;
			msgBody = BitOperator.concatAll(Arrays.asList(
					new byte[]{(byte) 0xFF},
					controlName.getBytes(PacketShare.STRING_GBK)//指令文本
			));
		} else {
			msgId = PacketConstant.CMD_COMMAND;
			if (terControl.getTextType() != null && terControl.getTextType() == 1){
				//语音播报
				msgBody = BitOperator.concatAll(Arrays.asList(
						new byte[]{8},
						controlName.getBytes(PacketShare.STRING_GBK)//指令文本
				));
			}else{
				msgBody = BitOperator.concatAll(Arrays.asList(
						new byte[]{1},//1紧急
						controlName.getBytes(PacketShare.STRING_GBK)//指令文本
				));
			}

		}
		
		if(TerControlCmd.OIL_ELECTRICITY_OFF.equals(controlName)) {
			msgId = PacketConstant.TER_CONTROL;
			msgBody = BitOperator.concatAll(new byte[]{0X64});
		}else if(TerControlCmd.OIL_ELECTRICITY_ON.equals(controlName)) {
			msgId = PacketConstant.TER_CONTROL;
			msgBody = BitOperator.concatAll(new byte[]{0X65});
		}
		// 消息头
		int msgBodyProps = EscapeUtil.generateMsgBodyProps(msgBody.length, 0b000, false, 0);
		byte[] msgHeader = EscapeUtil.generateMsgHeader(PacketConstant.imeiToPhone(imei),
				msgId, msgBody, msgBodyProps, flowId);
		byte[] headerAndBody = BitOperator.concatAll(msgHeader, msgBody);
		// 校验码
		int checkSum = BitOperator.getChecksumXOR(headerAndBody, 0, headerAndBody.length - 1);
		// 连接并且转义
		return doEncode(headerAndBody, checkSum);
	}
	
	/*兼容S19指令*/
	public byte[] encodeTerControlSpecilMsg(TerControl terControl, int flowId) throws Exception {
		String controlName = terControl.getControlName();
		int msgId = PacketConstant.ATTACH_ID_SETTING;
        byte[] msgBody = new byte[0];
        
        if (controlName.startsWith(TerControlCmd.TIMER_CLOCK_WAKE)) {
        	controlName = controlName.substring(TerControlCmd.TIMER_CLOCK_WAKE.length(), controlName.length()-1);
        	byte[] params = new byte[0];
        	if(StringUtil.isNotBlank(controlName)) {
    			String[] paramArray =  controlName.split(",");
    			List<byte[]> paramList = new ArrayList<byte[]>();
    			for (int i = 0; i < paramArray.length; i++) {
    			    paramList.add(BitOperator.integerTo1Bytes(Integer.valueOf(paramArray[i].substring(0, 2))));
    			    paramList.add(BitOperator.integerTo1Bytes(Integer.valueOf(paramArray[i].substring(2, 4))));			
    			}
    			params = BitOperator.concatAll(paramList);
        	}
			msgBody = BitOperator.concatAll(BitOperator.integerTo1Bytes(0x01),
											PacketConstant.ATTACH_ID_CLOCK_WAKE,
											BitOperator.integerTo1Bytes(params.length),params);
		
		}else if (controlName.startsWith(TerControlCmd.TIMER_INTERVAL_UPLOAD)) {
			controlName = controlName.substring(TerControlCmd.TIMER_INTERVAL_UPLOAD.length(),controlName.length()-1);
			byte[] params = BitOperator.integerTo4Bytes(Integer.parseInt(controlName)*60);
            
			msgBody = BitOperator.concatAll(BitOperator.integerTo1Bytes(0x01),//参数总数
											PacketConstant.ATTACH_ID_CALLBACK,
											BitOperator.integerTo1Bytes(params.length),params);
			
		}else if (controlName.startsWith(TerControlCmd.ALARM_OPEN_DISMANTLE)) {
		   msgBody = new byte[]{0x01,0x04};
		   msgBody = BitOperator.concatAll(BitOperator.integerTo1Bytes(0x01),PacketConstant.ATTACH_ID_UNPACK,msgBody);
		   
		}else if (controlName.startsWith(TerControlCmd.ALARM_CLOSE_DISMANTLE)) {
			msgBody = new byte[] {0x01,0x01};
			msgBody = BitOperator.concatAll(BitOperator.integerTo1Bytes(0x01),PacketConstant.ATTACH_ID_UNPACK,msgBody);
			
		}else if (controlName.startsWith(TerControlCmd.REFENCE_PARAM)) {
			msgId = 0x8104;
		}  	
		// 消息头
		int msgBodyProps = EscapeUtil.generateMsgBodyProps(msgBody.length, 0b000, false, 0);//最右3bit位标识加密信息
		byte[] msgHeader = EscapeUtil.generateMsgHeader(PacketConstant.imeiToPhone(terControl.getImei()),
				msgId, msgBody, msgBodyProps, flowId);
		byte[] headerAndBody = BitOperator.concatAll(msgHeader, msgBody);
		// 校验码
		int checkSum = BitOperator.getChecksumXOR(headerAndBody, 0, headerAndBody.length - 1);
		// 连接并且转义
		return doEncode(headerAndBody, checkSum);	
	}
	
	public byte[] encodeServerCommonRespMsg(PackageData req, ServerReplyMsg respMsgBody, int flowId)
			throws Exception {
		byte[] msgBody = BitOperator.concatAll(Arrays.asList(//
				BitOperator.integerTo2Bytes(respMsgBody.getReplyFlowId()), // 应答流水号
				BitOperator.integerTo2Bytes(respMsgBody.getReplyId()), // 应答ID,对应的终端消息的ID
				new byte[] { respMsgBody.getReplyCode() }// 结果
		));

		// 消息头
		int msgBodyProps = EscapeUtil.generateMsgBodyProps(msgBody.length, 0b000, false, 0);
		byte[] msgHeader = EscapeUtil.generateMsgHeader(req.getMsgHeader().getTerminalPhone(),
				PacketConstant.CMD_COMMON_RESP, msgBody, msgBodyProps, flowId);
		byte[] headerAndBody = BitOperator.concatAll(msgHeader, msgBody);
		// 校验码
		int checkSum = BitOperator.getChecksumXOR(headerAndBody, 0, headerAndBody.length - 1);
		// 连接并且转义
		return doEncode(headerAndBody, checkSum);
	}
	public byte[] encodeServerS19RespMsg(PackageData req, ServerReplyMsg respMsgBody, int flowId)
			throws Exception {
		byte[] msgBody = BitOperator.concatAll(Arrays.asList(//
				BitOperator.integerTo2Bytes(respMsgBody.getReplyFlowId()), // 应答流水号
				BitOperator.integerTo2Bytes(respMsgBody.getReplyId()), // 应答ID,对应的终端消息的ID
				new byte[] { respMsgBody.getReplyCode() }// 结果
		));

		// 消息头
		int msgBodyProps = EscapeUtil.generateMsgBodyProps(msgBody.length, 0b000, false, 0);
		byte[] msgHeader = EscapeUtil.generateMsgHeader(req.getMsgHeader().getTerminalPhone(),
				PacketConstant.CMD_COMMON_RESP, msgBody, msgBodyProps, flowId);
		byte[] headerAndBody = BitOperator.concatAll(msgHeader, msgBody);
		// 校验码
		int checkSum = BitOperator.getChecksumXOR(headerAndBody, 0, headerAndBody.length - 1);
		// 连接并且转义
		return doEncode(headerAndBody, checkSum);
	}
	
	public byte[] doEncode(byte[] headerAndBody, int checkSum) throws Exception {
		byte[] noEscapedBytes = BitOperator.concatAll(Arrays.asList(//
				new byte[] { PacketConstant.PKG_DELIMITER}, // 0x7e
				headerAndBody, // 消息头+ 消息体
				BitOperator.integerTo1Bytes(checkSum), // 校验码
				new byte[] { PacketConstant.PKG_DELIMITER}// 0x7e
		));
		// 转义
		return EscapeUtil.doEscape4Send(noEscapedBytes, 1, noEscapedBytes.length - 2);
	}


	public byte[] encodeServerVoiceRespMsg(TerControl terControl, int flowId)
			throws Exception {
		byte[] msgBody = BitOperator.concatAll(Arrays.asList(
				// 录音命令，0:停止录音; 0x01: 开始录音;
				BitOperator.integerTo1Bytes(1),
				// 下发手动录音指令SOUND,050,1#
				BitOperator.integerTo2Bytes(Integer.parseInt(terControl.getControlName().split(",")[1])),
				//	保存标识，0:实时上传; 1:保存
				BitOperator.integerTo1Bytes(0),
				//	音频采样率，0: 8K; 1: 11K; 2: 23K; 3: 32K; 其他保留
				BitOperator.integerTo1Bytes(0)// 结果
		));
		// 消息头
		int msgBodyProps = EscapeUtil.generateMsgBodyProps(msgBody.length, 0b000, false, 0);
		byte[] msgHeader = EscapeUtil.generateMsgHeader(PacketConstant.imeiToPhone(terControl.getImei()),
				PacketConstant.CMD_VOICE, msgBody, msgBodyProps, flowId);
		byte[] headerAndBody = BitOperator.concatAll(msgHeader, msgBody);
		// 校验码
		int checkSum = BitOperator.getChecksumXOR(headerAndBody, 0, headerAndBody.length - 1);
		// 连接并且转义
		return doEncode(headerAndBody, checkSum);
	}
}
