/**
 * 
 */
package com.swd.ljdw.protocol.protoS100.service;

import org.springframework.stereotype.Component;

import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.PositionStatus;
import com.swd.ljdw.protocol.protoS100.common.PackageConstant;
import com.swd.ljdw.protocol.protoS100.common.PacketAlarm;
import com.swd.ljdw.protocol.protoS100.entity.MsgHeader;
import com.swd.ljdw.protocol.protoS100.entity.PackageData;
import com.swd.ljdw.protocol.protoS100.entity.request.AgpsMsg;
import com.swd.ljdw.protocol.protoS100.entity.request.LocationMsg;
import com.swd.ljdw.protocol.protoS100.entity.request.LoginMsg;
import com.swd.ljdw.protocol.protoS100.entity.request.ParamMsg;
import com.swd.ljdw.protocol.protoS100.entity.request.StatusMsg;
import com.swd.ljdw.protocol.protoS100.entity.request.TerminalReplyMsg;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.NumberUtils;

/**
 * @author gsb
 *
 * @date 2020年5月13日
 */
@Component("MsgDecoderS100")
public class MsgDecoder extends MsgDecoderBase {

	public PackageData parsePackageData(byte[] data) {
		// 拆包时进行校验，拆包后无需再进行校验
		PackageData pkg = new PackageData();
		// 1.消息头
		MsgHeader msgHeader = parseMsgHeader(data);
		pkg.setMsgHeader(msgHeader);
		// 2.消息体
		int msgBodyByteStartIndex = 5;
		byte[] tmp = new byte[msgHeader.getMsgBodyLength() - 6];
		System.arraycopy(data, msgBodyByteStartIndex, tmp, 0, tmp.length);
		pkg.setMsgBodyBytes(tmp);
		// 流水号定死0
		return pkg;
	}

	private MsgHeader parseMsgHeader(byte[] data) {
		MsgHeader msg = new MsgHeader();
		// 1.包长度
		msg.setMsgBodyLength(parseIntFromBytes(data, 0, 2));
		// 2.消息ID 协议号
		msg.setMsgId(parseIntFromBytes(data, 2, 1));
		// 报文协议版本3,1
		// 3.保留字 0/1
		msg.setResered(parseIntFromBytes(data, 4, 1));
		// 4.imei
		msg.setImei(PackageConstant.parseImei(data, 5, 9));
		return msg;
	}

	public LoginMsg toLoginMsg(PackageData pkg) {
		LoginMsg msg = new LoginMsg();
		byte[] data = pkg.getMsgBodyBytes();
		msg.setImei(PackageConstant.parseImei(data, 0, 9));
		pkg.getMsgHeader().setImei(msg.getImei());
		msg.setPackageData(pkg);

		return msg;
	}

	public StatusMsg parseStatusMsg(PackageData pkg) {
		byte[] data = pkg.getMsgBodyBytes();
		StatusMsg msg = new StatusMsg();
		msg.setImei(PackageConstant.parseImei(data, 0, 9));
		int status = parseIntFromBytes(data, 9, 2);
		msg.setStatus(status);
		int power = BitOperator.getBitRange(status, 4, 7) * 10;
		if (power == 90) {
			power = 100;
		}
		msg.getExDataMap().put(LocationEumDef.Ext_Power_Percent, power + "");
		pkg.getMsgHeader().setImei(msg.getImei());
		msg.setPkg(pkg);
		return msg;
	}

	public LocationMsg parseLocationMsg(PackageData pkg) {
		byte[] data = pkg.getMsgBodyBytes();
		LocationMsg msg = new LocationMsg();
		msg.setImei(PackageConstant.parseImei(data, 0, 9));
		pkg.getMsgHeader().setImei(msg.getImei());
		msg.setPkg(pkg);
		msg.setPointFlowId(getByteRange(data, 9, 1));
		msg.setCnt(parseIntFromBytes(data, 10, 1));
		byte2ToLocationMsg(msg, data);
		return msg;
	}

	private void byte2ToLocationMsg(LocationMsg msg, byte[] data) {

		long dateSeconds = parseIntFromBytes(data, 11, 4);
		// 日期
		msg.setDateTime(dateSeconds * 1000L);
		// 信号
		int singal = parseIntFromBytes(data, 15, 2);
		msg.setPointed(false);
		if ((singal & 0x3) == 1 || (singal & 0x3) == 3) {
			msg.setPointed(true);
		}
		msg.setSingal(parseIntFromBytes(data, 15, 2));
		// 速度
		msg.setSpeed(parseIntFromBytes(data, 17, 1) * PackageConstant.GPS_SPEED_LEN);
		// 位置
		msg.setDir(parseIntFromBytes(data, 18, 1) * 2);
		// 高度
		msg.setHigh(parseIntFromBytes(data, 19, 2));
		// 经度
		msg.setLon(Double
				.parseDouble(NumberUtils.numFormat(parseIntFromBytes(data, 21, 4) / PackageConstant.BASE_LOCATION, 6)));
		// 纬度
		msg.setLat(Double
				.parseDouble(NumberUtils.numFormat(parseIntFromBytes(data, 25, 4) / PackageConstant.BASE_LOCATION, 6)));
		// 车辆状态
		msg.setCarStatus(parseIntFromBytes(data, 29, 1));
		// 报警字段
		msg.setAlarmCode(parseIntFromBytes(data, 31, 1));
		// 附加信息条数
		msg.setAttDataCnt(parseIntFromBytes(data, 32, 1));

		parseLocationAlarmMsg(msg, msg.getCarStatus(), parseIntFromBytes(data, 30, 1), msg.getAlarmCode());
	}

	private void parseLocationAlarmMsg(LocationMsg msg, int status, int status_ex, int alarmCode) {
		if (BitOperator.getBitAt(status_ex, 0) == 1) {
			msg.getStatuSet().add(PositionStatus.STATUS_LOCK);
		}else {
			msg.getStatuSet().add(PositionStatus.STATUS_UNLOCK);
		}
		if (BitOperator.getBitAt(status_ex, 1) == 1) {
			msg.getStatuSet().add(PositionStatus.STATUS_OILOFF);
		}
		if (BitOperator.getBitAt(status_ex, 2) == 1) {
			msg.getStatuSet().add(PositionStatus.STATUS_DOORON);
		}
		msg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Ext_Acc_Off + "");
		if (BitOperator.getBitAt(status_ex, 3) == 1) {
			msg.getStatuSet().add(PositionStatus.STATUS_ACCON);
			msg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Acc_On_Stop + "");
		}
		if (BitOperator.getBitAt(status_ex, 4) == 1) {
			msg.getStatuSet().add(PositionStatus.STATUS_EMLOCK);
		}
		if (BitOperator.getBitAt(status_ex, 6) == 1) {
			msg.getStatuSet().add(PositionStatus.STATUS_POWEROFF);
		}
		if (BitOperator.getBitAt(status_ex, 7) == 1) {
			msg.getStatuSet().add(PositionStatus.STATUS_SWON);
		}
		if (BitOperator.getBitAt(status, 7) == 1) {
			msg.getStatuSet().add(PositionStatus.STATUS_SLEEP);
		}

		Integer alarmType = PacketAlarm.alarmCodeMap.get(alarmCode);
		if (alarmType != null) {
			msg.getAlarmsSet().add(alarmType);
		}
	}

	public LocationMsg parseAlarmMsg(PackageData pkg) {

		byte[] data = pkg.getMsgBodyBytes();
		LocationMsg msg = new LocationMsg();
		msg.setPkg(pkg);
		byte2ToAlarmMsg(msg, data);
		return msg;
	}

	private void byte2ToAlarmMsg(LocationMsg msg, byte[] data) {
		int dateSeconds = parseIntFromBytes(data, 9, 4);
		// 日期
		msg.setDateTime(dateSeconds * 1000L);
		// 信号
		byte[] singalByte = getByteRange(data, 13, 2);
		msg.setPointed(false);
		int signal = BitOperator.getBitRange(singalByte, 0, 1);
		if (signal == 1 || signal == 3) {
			msg.setPointed(true);
		}
		msg.setSingal(parseIntFromBytes(data, 13, 2));
		// 速度
		msg.setSpeed(parseIntFromBytes(data, 15, 1) * PackageConstant.GPS_SPEED_LEN);
		// 位置
		msg.setDir(parseIntFromBytes(data, 16, 1) * 2);
		// 高度
		msg.setHigh(parseIntFromBytes(data, 17, 2));
		// 经度
		msg.setLon(Double
				.parseDouble(NumberUtils.numFormat(parseIntFromBytes(data, 19, 4) / PackageConstant.BASE_LOCATION, 6)));
		// 纬度
		msg.setLat(Double
				.parseDouble(NumberUtils.numFormat(parseIntFromBytes(data, 23, 4) / PackageConstant.BASE_LOCATION, 6)));
		// 小区信息
		msg.setCellId(getByteRange(data, 27, 13));
		// 车辆状态
		msg.setCarStatus(parseIntFromBytes(data, 40, 1));
		// 报警字段
		msg.setAlarmCode(parseIntFromBytes(data, 42, 1));
		// 附加信息条数
		msg.setAttDataCnt(parseIntFromBytes(data, 43, 1));

		parseLocationAlarmMsg(msg, msg.getCarStatus(), parseIntFromBytes(data, 41, 1), msg.getAlarmCode());
	}

	public LocationMsg parseLocation_ExMsg(PackageData pkg) {
		byte[] data = pkg.getMsgBodyBytes();
		LocationMsg msg = new LocationMsg();
		msg.setImei(PackageConstant.parseImei(data, 0, 9));
		byte2ToLocation_EXMsg(msg, data);
		return msg;
	}

	private void byte2ToLocation_EXMsg(LocationMsg msg, byte[] data) {
		int dateSeconds = parseIntFromBytes(data, 9, 4);
		// 日期
		msg.setDateTime(dateSeconds * 1000L);
		// 信号
		byte[] singalByte = getByteRange(data, 13, 2);
		msg.setPointed(false);
		int signal = BitOperator.getBitRange(singalByte, 0, 1);
		if (signal == 1 || signal == 3) {
			msg.setPointed(true);
		}
		msg.setSingal(parseIntFromBytes(data, 13, 2));
		// 速度
		msg.setSpeed(parseIntFromBytes(data, 15, 1) * PackageConstant.GPS_SPEED_LEN);
		// 位置
		msg.setDir(parseIntFromBytes(data, 16, 1) * 2);
		// 高度
		msg.setHigh(parseIntFromBytes(data, 17, 2));
		// 经度
		msg.setLon(Double
				.parseDouble(NumberUtils.numFormat(parseIntFromBytes(data, 19, 4) / PackageConstant.BASE_LOCATION, 6)));
		// 纬度
		msg.setLat(Double
				.parseDouble(NumberUtils.numFormat(parseIntFromBytes(data, 23, 4) / PackageConstant.BASE_LOCATION, 6)));
		// 小区信息
		msg.setCellId(getByteRange(data, 27, 13));
		// 车辆状态
		msg.setCarStatus(parseIntFromBytes(data, 40, 2));
		parseLocationAlarmMsg(msg, msg.getCarStatus());
	}

	private void parseLocationAlarmMsg(LocationMsg msg, int carStates) {

		msg.getStatuSet().add(PositionStatus.STATUS_UNLOCK);
		if (BitOperator.getBitAt(carStates, 1) == 1) {
			msg.getStatuSet().add(PositionStatus.STATUS_LOCK);
		}
		if (BitOperator.getBitAt(carStates, 2) == 1) {
			msg.getStatuSet().add(PositionStatus.STATUS_OILOFF);
		}
		if (BitOperator.getBitAt(carStates, 3) == 1) {
			msg.getStatuSet().add(PositionStatus.STATUS_DOORON);
		}
		msg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Ext_Acc_Off + "");
		if (BitOperator.getBitAt(carStates, 4) == 1) {
			msg.getStatuSet().add(PositionStatus.STATUS_ACCON);
			msg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Acc_On_Stop + "");
		}
		if (BitOperator.getBitAt(carStates, 5) == 1) {
			msg.getStatuSet().add(PositionStatus.STATUS_EMLOCK);
		}
		if (BitOperator.getBitAt(carStates, 7) == 1) {
			msg.getStatuSet().add(PositionStatus.STATUS_POWEROFF);
		}
		if (BitOperator.getBitAt(carStates, 8) == 1) {
			msg.getStatuSet().add(PositionStatus.STATUS_SWON);
		}
		if (BitOperator.getBitAt(carStates, 16) == 1) {
			msg.getStatuSet().add(PositionStatus.STATUS_SLEEP);
		}
	}

	public AgpsMsg parseAgpsMsg(PackageData pkg) {

		byte[] data = pkg.getMsgBodyBytes();
		AgpsMsg msg = new AgpsMsg();
		// 经度
		msg.setLon(Double
				.parseDouble(NumberUtils.numFormat(parseIntFromBytes(data, 9, 4) / PackageConstant.BASE_LOCATION, 6)));
		// 纬度
		msg.setLat(Double
				.parseDouble(NumberUtils.numFormat(parseIntFromBytes(data, 13, 4) / PackageConstant.BASE_LOCATION, 6)));
		// 分包大小
		msg.setPackageSize(parseIntFromBytes(data, 17, 2));
		// 分包索引
		msg.setPackageIndex(parseIntFromBytes(data, 19, 1));
		return msg;
	}

	public LocationMsg parseConcisePosMsg(PackageData pkg) {
//			 byte[] data = pkg.getMsgBodyBytes();
		LocationMsg msg = new LocationMsg();
		return msg;
	}

	public ParamMsg parseParamQueryMsg(PackageData pkg) {
		byte[] data = pkg.getMsgBodyBytes();
		ParamMsg msg = new ParamMsg();
		msg.setPkgSerNo(parseIntFromBytes(data, 9, 1));
		msg.setOrder(parseASCLLStringFromBytes(data, 10, pkg.getMsgHeader().getMsgBodyLength() - 10 - 6));
		return msg;
	}

	public ParamMsg parseParamSettingMsg(PackageData pkg) {
		byte[] data = pkg.getMsgBodyBytes();
		ParamMsg msg = new ParamMsg();
		msg.setPkgSerNo(parseIntFromBytes(data, 9, 1));
		msg.setOrder(parseASCLLStringFromBytes(data, 10, pkg.getMsgHeader().getMsgBodyLength() - 16));
		return msg;
	}

	public TerminalReplyMsg parseTerminalReplyMsg(PackageData pkg) {
		byte[] data = pkg.getMsgBodyBytes();
		TerminalReplyMsg msg = new TerminalReplyMsg();
		// imei 0,9
		msg.setDownFlowId(parseIntFromBytes(data, 9, 1));
		msg.setControlType(parseIntFromBytes(data, 10, 1));
		msg.setResultCode(parseIntFromBytes(data, 11, 1));
		msg.setResult(msg.getResultCode() == 1 ? "OK" : String.format("FAIL:{%d}", msg.getResultCode()));
		return msg;
	}

}
