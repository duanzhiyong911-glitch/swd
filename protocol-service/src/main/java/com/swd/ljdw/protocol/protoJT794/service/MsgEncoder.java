package com.swd.ljdw.protocol.protoJT794.service;

import cn.hutool.core.util.StrUtil;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.constant.TerControlCmd;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.protoJT794.common.EscapeUtil;
import com.swd.ljdw.protocol.protoJT794.common.PacketConstant;
import com.swd.ljdw.protocol.protoJT794.common.ResponseConstant;
import com.swd.ljdw.protocol.protoJT794.entity.PackageData;
import com.swd.ljdw.protocol.protoJT794.entity.request.RegisterMsg;
import com.swd.ljdw.protocol.protoJT794.entity.response.RegisterReplyMsg;
import com.swd.ljdw.protocol.protoJT794.entity.response.ServerReplyMsg;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.util.BCD8421Operater;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Slf4j
@Component("msgEncoderJT794")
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
				|| MachineTypeEnum.S24L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S25L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S26L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.P1.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.P3.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.I1.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.i1.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.P2.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.P5.equalByMachineId(machineTypeId)
		) {
			msgId = PacketConstant.CMD_COMMAND_EX;
			msgBody = BitOperator.concatAll(Arrays.asList(
					new byte[]{(byte) 0xFF},
					controlName.getBytes(PacketShare.STRING_GBK)//指令文本
			));
		} else {
			msgId = PacketConstant.CMD_COMMAND;
			msgBody = BitOperator.concatAll(Arrays.asList(
					new byte[]{1},//1紧急
					controlName.getBytes(PacketShare.STRING_GBK)//指令文本
			));
		}
		
		if(TerControlCmd.OIL_ELECTRICITY_OFF.equals(controlName)) {
			msgId = PacketConstant.TER_CONTROL;
			msgBody = BitOperator.concatAll(new byte[]{0X64});
		}else if(TerControlCmd.OIL_ELECTRICITY_ON.equals(controlName)) {
			msgId = PacketConstant.TER_CONTROL;
			msgBody = BitOperator.concatAll(new byte[]{0X65});
		}
		//XM-V8 自定义指令走透传
		if (MachineTypeEnum.XMV8.equalByMachineId(machineTypeId)){
			if (terControl.getControlType()==4){
				log.info("XM-V8透传指令,imei={},controlName={}", imei, controlName);
				msgId = PacketConstant.CMD_COMMAND_EX;
				msgBody = BitOperator.concatAll(Arrays.asList(
						new byte[]{(byte) 0xFF},
						controlName.getBytes(PacketShare.STRING_GBK)//指令文本
				));
			}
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




	public byte[] encodeServerW15LVoiceRespMsg(TerControl terControl, int flowId)
			throws Exception {
		byte[] msgBody = BitOperator.concatAll(Arrays.asList(
				// 录音命令，0:停止录音; 0x01: 开始录音;
				BitOperator.integerTo1Bytes(1),
				// 下发手动录音指令SOUND,60#
				BitOperator.integerTo2Bytes(Integer.parseInt(terControl.getControlName().split(",")[1])),
				//	录音质量，2质量最好
				BitOperator.integerTo1Bytes(2)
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

	/**
	 * G12设备下发手动录音指令
	 * @return byte[]
	 */
	public byte[] encodeG12ServerVoiceReqMsg(TerControl terControl, int flowId) throws Exception {
		//G12下发手动录音指令 格式：SOUND,"录音时长","SessionId"
		String[] control = terControl.getControlName().split(",");
		byte[] sessionId = control[2].getBytes(PacketShare.STRING_GBK);
		if(sessionId.length > 8){
			sessionId = BitOperator.getByteRange(sessionId, 0, 8);
		}
		byte[] msgBody = BitOperator.concatAll(Arrays.asList(
				// 录音时长;
				BitOperator.integerTo1Bytes(Integer.parseInt(control[1])),
				// SessionId
				sessionId
		));
		// 消息头
		int msgBodyProps = EscapeUtil.generateMsgBodyProps(msgBody.length, 0b000, false, 0);
		byte[] msgHeader = EscapeUtil.generateMsgHeader(PacketConstant.imeiToPhone(terControl.getImei()),
				PacketConstant.CMD_VOICE_G12, msgBody, msgBodyProps, flowId);
		byte[] headerAndBody = BitOperator.concatAll(msgHeader, msgBody);
		// 校验码
		int checkSum = BitOperator.getChecksumXOR(headerAndBody, 0, headerAndBody.length - 1);
		// 连接并且转义
		return doEncode(headerAndBody, checkSum);
	}

	public byte[] encodeG12ServerVoiceRespMsg(PackageData req, int packageSerialNum, int voiceId) throws Exception {
		byte[] msgBody = BitOperator.concatAll(Arrays.asList(
				BitOperator.integerTo1Bytes(packageSerialNum),
				BitOperator.integerTo4Bytes(voiceId)
		));

		// 消息头
		int msgBodyProps = EscapeUtil.generateMsgBodyProps(msgBody.length, 0b000, false, 0);
		byte[] msgHeader = EscapeUtil.generateMsgHeader(req.getMsgHeader().getTerminalPhone(),
				PacketConstant.CMD_AUTO_VOICE_RESP, msgBody, msgBodyProps, req.getMsgHeader().getFlowId());
		byte[] headerAndBody = BitOperator.concatAll(msgHeader, msgBody);
		// 校验码
		int checkSum = BitOperator.getChecksumXOR(headerAndBody, 0, headerAndBody.length - 1);
		// 连接并且转义
		return doEncode(headerAndBody, checkSum);
	}

	public byte[] encodeR12LCControlMsg(TerControl terControl, int flowId) throws Exception {
		String controlName = terControl.getControlName();
		String imei = terControl.getImei();
		int msgId = PacketConstant.CMD_R12LC_COMMAND;
		int length = controlName.length();
		byte[] msgBody = BitOperator.concatAll(Arrays.asList(
				new byte[]{0x4E},
				BitOperator.integerTo2Bytes(length),
				controlName.getBytes(PacketShare.STRING_GBK)//指令文本
		));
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

	public byte[] encodeS28LControlMsg(TerControl terControl, int flowId) throws Exception {
		String controlName = terControl.getControlName();
		int msgId = PacketConstant.CMD_TERMINAL_PARAM_SETTINGS;
		byte[] msgBody = new byte[0];

		// 定位模式
		if (controlName.startsWith(TerControlCmd.S28L_POWER_SAVING_PATTERNS)) {
			String value = controlName.replace(TerControlCmd.S28L_POWER_SAVING_PATTERNS, "");
			value = StrUtil.padPre(value, 4, '0');
			msgBody = BitOperator.concatAll(BitOperator.integerTo1Bytes(0x01),
					PacketConstant.S28L_POSITIONING_MODE_EXD,
					BitOperator.integerTo1Bytes(3), new byte[]{0x07}, BCD8421Operater.stringBcd(value));
		}
		// 常用模式
		if (controlName.startsWith(TerControlCmd.S28L_COMMON_PATTERNS)) {
			String value = controlName.replace(TerControlCmd.S28L_COMMON_PATTERNS, "");
			value = StrUtil.padPre(value, 4, '0');
			msgBody = BitOperator.concatAll(BitOperator.integerTo1Bytes(0x01),
					PacketConstant.S28L_POSITIONING_MODE_EXD,
					BitOperator.integerTo1Bytes(3), new byte[]{0x01}, BCD8421Operater.stringBcd(value));
		}
		// 点名模式
		if (controlName.equals(TerControlCmd.S28L_ROLL_CALL_PATTERNS)) {
			msgBody = BitOperator.concatAll(BitOperator.integerTo1Bytes(0x01),
					PacketConstant.S28L_POSITIONING_MODE_EXD,
					BitOperator.integerTo1Bytes(3), new byte[]{0x08, 0x00, 0x00});
		}

		// 点名
		if (controlName.equals(TerControlCmd.S28L_ROLL_CALL_COMMAND)) {
			msgId = PacketConstant.GET_LOCATION_COMM;
		}

		// 震动报警
		if (controlName.startsWith(TerControlCmd.S28L_VIBRATION_ALARM_COMMAND)) {

			HashMap<Integer, String> alarmLevelMap = new HashMap<>();
			alarmLevelMap.put(0,"0");
			alarmLevelMap.put(1,"28");
			alarmLevelMap.put(2,"58");
			alarmLevelMap.put(3,"84");
			// 去除前缀
			String switchStr = controlName.replace(TerControlCmd.S28L_VIBRATION_ALARM_COMMAND, "");
			// 去除后缀
			switchStr = switchStr.replace("#", "");

			String[] switchArr = switchStr.split(",");
			Integer alarmLevel = 0;
			if ("ON".equals(switchArr[0])) {
				alarmLevel = Integer.valueOf(switchArr[1]);
			}
			String alarmLevelValue = Objects.isNull(alarmLevelMap.get(alarmLevel)) ?alarmLevelMap.get(0) :alarmLevelMap.get(alarmLevel);
			alarmLevelValue = StrUtil.padPre(alarmLevelValue, 2, '0');
			msgBody = BitOperator.concatAll(BitOperator.integerTo1Bytes(0x01),
					PacketConstant.S28L_VIBRATION_ALARM_EXD,
					BitOperator.integerTo1Bytes(1), BCD8421Operater.stringBcd(alarmLevelValue));
		}
		// 低电报警
		if (controlName.startsWith(TerControlCmd.S28L_LOW_POWER_ALARM_COMMAND)) {
			// 去除前缀
			String switchStr = controlName.replace(TerControlCmd.S28L_LOW_POWER_ALARM_COMMAND, "");
			// 去除后缀
			switchStr = switchStr.replace("#", "");
			Integer alarmNum = 0;
			if ("ON".equals(switchStr)) {
				alarmNum = 1;
			}
			msgBody = BitOperator.concatAll(BitOperator.integerTo1Bytes(0x01),
					PacketConstant.S28L_LOW_POWER_ALARM_EXD,
					BitOperator.integerTo1Bytes(1), new byte[alarmNum.byteValue()]);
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
}
