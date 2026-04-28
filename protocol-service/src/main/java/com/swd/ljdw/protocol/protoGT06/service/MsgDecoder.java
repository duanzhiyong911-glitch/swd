/**
 *
 */
package com.swd.ljdw.protocol.protoGT06.service;

import cn.hutool.core.util.HexUtil;
import com.alibaba.fastjson.JSON;
import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.constant.*;
import com.swd.ljdw.protocol.pojo.PunchMsg;
import com.swd.ljdw.protocol.pojo.LbsInfo;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.pojo.WifiInfo;
import com.swd.ljdw.protocol.protoFileGT06.service.MsgProcessServiceImpl;
import com.swd.ljdw.protocol.protoGT06.common.PackageConstant;
import com.swd.ljdw.protocol.protoGT06.common.PacketAlarm;
import com.swd.ljdw.protocol.protoGT06.common.PacketPower;
import com.swd.ljdw.protocol.protoGT06.entity.MsgHeader;
import com.swd.ljdw.protocol.protoGT06.entity.PackageData;
import com.swd.ljdw.protocol.protoGT06.entity.request.*;
import com.swd.ljdw.protocol.protoGT06.enums.*;
import com.swd.ljdw.protocol.protoJT794.entity.AttachInfo;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.util.*;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 *  @author gsb
 *
 * @date 2020年3月16日
 */
@Slf4j
@Component("msgDecoderGT06")
public class MsgDecoder extends MsgDecoderBase{

	@Autowired
	private TerminalService terminalService;

	public PackageData parsePackageData(byte[] data, Integer startCode, ChannelHandlerContext ctx) {

		//以0x78开头
		if (startCode==PackageConstant.START_CODE[0]) {
			//1.消息头
			MsgHeader msgHeader = parseMsgHeader78(data);
			int msgId = msgHeader.getMsgId();
			if (msgId != 0x15) { //协议号是15的不进行检验
				//校验码
				int checksumInpkg = parseIntFromBytes(data,data.length -2 , 2);
				int calculatedChecksum = BitOperator.getChecksumCRC16(data, 0, data.length -3);
				if (checksumInpkg != calculatedChecksum){
					log.warn("检验码不一致,pkg:{},calculated:{}", checksumInpkg,calculatedChecksum);
					return null;
				}
			}
			PackageData pkg = new PackageData();
			pkg.setMsgHeader(msgHeader);
			//2.消息体
			int msgBodyByteStartIndex = 2;
			int trimLen = 5;
			int contentLen = msgHeader.getMsgBodyLength() - trimLen;
			//S06A、DWS02、S106、R31、R31L、R31L-6X录音校验前2位没有流水号
			if(msgId==PackageConstant.CMD_VOICE_PKGCNT_UP||msgId==PackageConstant.CMD_VOICE_CONFIRM) {
				// 检查型号是否有流水号
				boolean res = checkMachineIsFlowId(ctx);
				if (res){
					//消息流水号
					msgHeader.setFlowId(parseIntFromBytes(data, 2+contentLen, 2));
				} else {
					trimLen = 3;
					contentLen = msgHeader.getMsgBodyLength() - trimLen;
				}
			}else {
				//消息流水号
				msgHeader.setFlowId(parseIntFromBytes(data, 2+contentLen, 2));
			}
			byte[] tmp = new byte[contentLen];
			System.arraycopy(data, msgBodyByteStartIndex, tmp, 0, contentLen);
			pkg.setMsgBodyBytes(tmp);
			return pkg;

			//以79开头	不进行CRC校验
		}else if (startCode==PackageConstant.START_CODE_EX[0]) {
			//校验码
			log.debug("以79开头的：{}",startCode);
			PackageData pkg = new PackageData();
			int msgId = parseIntFromBytes(data, 2, 1);
			///当协议号是0x21时 S101T ZTINFO的协议
			if (msgId==PackageConstant.CMD_STRING_EX) {
				MsgHeader msgHeader = parseEX21_MsgHeader79(data);
				pkg.setMsgHeader(msgHeader);
				//消息体
				int msgBodyByteStartIndex = 6;
				byte[] tmp = new byte[msgHeader.getMsgBodyLength()-10];
				System.arraycopy(data, msgBodyByteStartIndex, tmp, 0, tmp.length);
				pkg.setMsgBodyBytes(tmp);
			}else {
				//1.消息头
				MsgHeader msgHeader = parseEX_MsgHeader79(data);
				pkg.setMsgHeader(msgHeader);
				//2.消息体
				int msgBodyByteStartIndex = 3;
				int trimLen = 5;
				int contentLen = msgHeader.getMsgBodyLength() - trimLen;
				//S06A、DWS02、S106、R31、R31L、R31L-6X录音校验前2位没有流水号
				if(msgId==PackageConstant.CMD_VOICE_PKG_DATA_UP) {
					boolean res = checkMachineIsFlowId(ctx);
					if (res){
						//消息流水号
						msgHeader.setFlowId(parseIntFromBytes(data, 3+contentLen, 2));
					} else {
						trimLen = 3;
						contentLen = msgHeader.getMsgBodyLength() - trimLen;
					}
				}else {
					//消息流水号
					msgHeader.setFlowId(parseIntFromBytes(data, 3+contentLen, 2));
				}
				byte[] tmp = new byte[contentLen];
				System.arraycopy(data, msgBodyByteStartIndex, tmp, 0, contentLen);
				pkg.setMsgBodyBytes(tmp);
			}
			return pkg;
		}
		return null;
	}

	/**
	 * 检擦是否有流水号
	 * @param ctx
	 * @return
	 */
	private boolean checkMachineIsFlowId(ChannelHandlerContext ctx) {
		String imei = ctx.channel().attr(MsgProcessServiceImpl.IMEI_ATTR_KEY).get();
		if (StringUtil.isEmpty(imei)){
			log.error("设备未登录，无imei，无法判断是何型号。");
			return false;
		}

		int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
		if (MachineTypeEnum._4G28.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.GX02.equalByMachineId(machineTypeId)
				|| MachineTypeEnum._4G107.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G05A.equalByMachineId(machineTypeId)) {
			return true;
		}
		return false;
	}

	//0x78 0x78开头
	private MsgHeader parseMsgHeader78(byte[] data) {
		MsgHeader msgHeader = new MsgHeader();
		//包长度
		msgHeader.setMsgBodyLength(parseIntFromBytes(data, 0, 1));
		//消息ID（协议号）
		msgHeader.setMsgId(parseIntFromBytes(data, 1, 1));
		return msgHeader;
	}
	//0x79 0x79开头
	private MsgHeader parseEX_MsgHeader79(byte[] data) {
		MsgHeader msgHeader = new MsgHeader();
		//包长度
		msgHeader.setMsgBodyLength(parseIntFromBytes(data, 0, 2));
		//协议号，消息ID
		msgHeader.setMsgId(parseIntFromBytes(data, 2, 1));
		return msgHeader;
	}
	//0x79 0x79开头 ZTINFO协议
	private MsgHeader parseEX21_MsgHeader79(byte[] data) {
		MsgHeader msgHeader = new MsgHeader();
		//包长度
		msgHeader.setMsgBodyLength(parseIntFromBytes(data, 0, 2));
		//协议号，消息ID
		msgHeader.setMsgId(parseIntFromBytes(data, 2, 1));
		//流水号
		msgHeader.setFlowId(parseIntFromBytes(data, 3, 4));
		//编码格式
		msgHeader.setEncodeType(parseIntFromBytes(data, 7, 1));
		return msgHeader;
	}


	/**登录消息内容*/
	public LoginMsg toLoginMsg(PackageData packageData) {
		LoginMsg msg = new LoginMsg();
		msg.setPackageData(packageData);
		byte[] data = packageData.getMsgBodyBytes();
		if (data.length < 8) {
			return null;
		}
		String imei = String.format("%015d", Long.valueOf(HexStringUtils.toHexString(getByteRange(data, 0, 8))));
		msg.setImei(imei);

		return msg;
	}
	/**定位数据解析*/
	public LocationMsg statusToLocationMsg(PackageData packageData) {
		byte[] data = packageData.getMsgBodyBytes();
		String imei = packageData.getSession().getImei();
		int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
		LocationMsg locationMsg = byte2LocationInfo(data,machineTypeId);
		locationMsg.setMachineTypdId(machineTypeId);
		locationMsg.setPackageData(packageData);
		return locationMsg;
	}

	public LocationMsg bluetoothInfoDecoder(byte[] data) {
		LocationMsg msg = new LocationMsg();
		// 蓝牙状态标识
		int statusIdentification = BitOperator.getBitAt(parseIntFromBytes(data, 1, 1),0);
		//日期时间;
		msg.setDateTime(DateTimeUtil.UTCStringToDateTime(parseGT06DateString(data, 10)).getTime());
		msg.setDateTime(DateTimeUtil.fixGpsTimeReset(msg.getDateTime()));
		//gps卫星个数
		msg.setGpsCnt(parseIntFromBytes(data, 16, 1));
		//速度
		msg.setSpeed(parseIntFromBytes(data, 25, 1));
		//方向
		msg.setDirection(parseIntFromBytes(data, 26, 2) & 0x3ff);
		//定位状态
		msg.setPointed((parseIntFromBytes(data, 26, 2) & 0x1000)!= 0);
		//纬度保留6位小数
		if ((parseIntFromBytes(data, 26, 2) & 0x400) ==0) {
			msg.setLat(-Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 17, 4))*1.0)/(30000 *60), 6)));
		}else {
			msg.setLat(Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 17, 4))*1.0)/(30000 *60), 6)));
		}
		//经度 保留6位小数
		if ((parseIntFromBytes(data, 26, 2) & 0x800) ==0) {
			msg.setLon(Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 21, 4))*1.0)/(30000 *60), 6)));
		}else {
			msg.setLon(-Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 21, 4))*1.0)/(30000 *60), 6)));
		}
		int cellIdLen = 3;
		if (statusIdentification==1){
			cellIdLen = 4;
		}

		//基站定位信息
		byte[] cellData = getByteRange(data, 28, 2+1+2+cellIdLen);
		msg.setMcc(parseIntFromBytes(cellData, 0, 2));
		msg.setMnc(parseIntFromBytes(cellData, 2, 1));
		msg.setLac(parseIntFromBytes(cellData, 3, 2));
		msg.setCellid(parseIntFromBytes(cellData, 5, cellIdLen));

		// 蓝牙协议用途标识个数
		int count = parseIntFromBytes(data, 33 + cellIdLen, 1);
		int startIndex = 34 + cellIdLen;
		HashMap<String, Map> macInfoRes = new HashMap<>();
		for (int i = 0; i < count; i++) {
			int useIdentificationMsgId = parseIntFromBytes(data, startIndex, 1);
			startIndex++;
			if (useIdentificationMsgId == 0xE2 || useIdentificationMsgId == 0xE3 || useIdentificationMsgId == 0xE4) {
				// 消息体长度
				int msgLen = parseIntFromBytes(data, ++startIndex, 2);
				startIndex = startIndex + msgLen;
				continue;
			}
			// 门磁
			if (useIdentificationMsgId == 0xE1) {
				int nodeCount = parseIntFromBytes(data, startIndex, 1);
				int msgLen = parseIntFromBytes(data, ++startIndex, 2);
				startIndex = startIndex + 2;
				for (int j = 0; j < nodeCount; j++) {
					HashMap<String, String> macInfo = new HashMap<>();
					byte[] companyLogoBytes = BitOperator.getByteRange(data, startIndex, 2);
					startIndex = startIndex + 2;
					// mac地址
					byte[] macBytes = BitOperator.getByteRange(data, startIndex, 6);
					startIndex = startIndex + 6;
					String macStr = HexUtil.encodeHexStr(macBytes);
					// 电池电压
					int batteryVoltage = parseIntFromBytes(data, startIndex, 1);
					startIndex = startIndex + 1;
					BigDecimal batteryVoltageBig = BigDecimal.valueOf(batteryVoltage);
					macInfo.put(LocationEumDef.EXT_BLUETOOTH_VOLTAGE,batteryVoltageBig.toString());
					// 门磁状态
					int doorContactState = parseIntFromBytes(data, startIndex, 1);
					startIndex = startIndex + 1;
					macInfo.put(LocationEumDef.DOOR_CONTACT_STATE, doorContactState + "");
					macInfoRes.put(macStr,macInfo);
				}
				continue;
			}
			if (useIdentificationMsgId == 0xE5){
				// 消息体长度
				int nodeCount = parseIntFromBytes(data, startIndex, 1);
				int msgLen = parseIntFromBytes(data, ++startIndex, 2);
				startIndex = startIndex +2;

				for (int j = 0; j < nodeCount; j++) {
					HashMap<String, String> macInfo = new HashMap<>();
					byte[] companyLogoBytes = BitOperator.getByteRange(data, startIndex, 2);
					startIndex = startIndex+2;
					// mac地址
					byte[] macBytes = BitOperator.getByteRange(data, startIndex, 6);
					startIndex = startIndex+6;
					String macStr = HexUtil.encodeHexStr(macBytes);//HexStringUtils.toHexString(macBytes);
					// 电池电压
					int batteryVoltage = parseIntFromBytes(data, startIndex, 1);
					startIndex = startIndex+1;
					BigDecimal batteryVoltageBig = BigDecimal.valueOf(batteryVoltage).divide(new BigDecimal(10));
					macInfo.put(LocationEumDef.EXT_BLUETOOTH_VOLTAGE,batteryVoltageBig.toString());

					// 模拟量
					int oilAnalogue = parseIntFromBytes(data, startIndex, 2);
					startIndex = startIndex+2;
					macInfo.put(LocationEumDef.EXT_BLUETOOTH_RES,oilAnalogue+"");
					// 温度
					int temperature = parseIntFromBytes(data, startIndex, 1);
					startIndex++;
					macInfo.put(LocationEumDef.EXT_BLUETOOTH_TEMPERATURE,temperature+"");
					macInfoRes.put(macStr,macInfo);
				}
				continue;
			}
			if (useIdentificationMsgId == 0xE6){
				// 消息体长度
				int nodeCount = parseIntFromBytes(data, startIndex, 1);
				int msgLen = parseIntFromBytes(data, ++startIndex, 2);
				startIndex = startIndex + 2;
				for (int j = 0; j < nodeCount; j++) {
					HashMap<String, String> macInfo = new HashMap<>();
					byte[] companyLogoBytes = BitOperator.getByteRange(data, startIndex, 2);
					startIndex = startIndex+2;
					// mac地址
					byte[] macBytes = BitOperator.getByteRange(data, startIndex, 6);
					startIndex = startIndex+6;
					String macStr = HexUtil.encodeHexStr(macBytes);// HexStringUtils.toHexString(macBytes);
					// 模拟量
					int analogue = parseIntFromBytes(data, startIndex, 2);
					startIndex = startIndex+2;
					macInfo.put(LocationEumDef.EXT_HEAVY_DUTY_VOLTAGE,analogue+"");
					// 电池电量
					int batteryVoltage = parseIntFromBytes(data, startIndex, 1);
					startIndex = startIndex+1;
					BigDecimal batteryVoltageBig = BigDecimal.valueOf(batteryVoltage).divide(new BigDecimal(10));
					macInfo.put(LocationEumDef.EXT_BLUETOOTH_VOLTAGE,batteryVoltageBig.toString());
					// 温度
					startIndex++;
//					// 重量标定标识
//					int weightCalibrationMark = parseIntFromBytes(data, startIndex, 1);
//					startIndex = startIndex+1;
//					macInfo.put(LocationEumDef.EXT_HEAVY_DUTY_MARK,weightCalibrationMark+"");
//					// 载重重量
//					int loadWeight = parseIntFromBytes(data, startIndex, 2);
//					loadWeight = loadWeight * 10;
//					startIndex = startIndex+2;
//					macInfo.put(LocationEumDef.HEAVY_DUTY_VALUE,loadWeight+"");
					macInfoRes.put(macStr,macInfo);
				}
				continue;
			}
		}
		msg.getExData().put(LocationEumDef.EXT_BLUETOOTH_MAC, JSON.toJSONString(macInfoRes));
		return msg;
	}


	/**
	 * wifi信息解析
	 * @param pkg
	 */
	public LocationMsg wifiInfoParse(PackageData pkg) {
		byte[] data = pkg.getMsgBodyBytes();
		LocationMsg msg = new LocationMsg();
		//日期时间;
		msg.setDateTime(DateTimeUtil.UTCStringToDateTime(parseGT06DateString(data, 0)).getTime());
		msg.setDateTime(DateTimeUtil.fixGpsTimeReset(msg.getDateTime()));
		int wifiCnt = BitOperator.parseIntFromBytes(data, 52, 1);
		WifiInfo wifiInfo;
		for (int i = 0; i < wifiCnt * 7; i = i + 7) {
			wifiInfo = new WifiInfo();
			wifiInfo.setMac(parseMacFromBytes(getByteRange(data, i,6),  6));
			wifiInfo.setSignal(parseIntFromBytes(data, i + 6, 1));
			msg.getWifiInfoList().add(wifiInfo);
		}
		msg.setPointType(LocationEumDef.POINT_TYPE_WIFI);
		//设置默认速度为0
		msg.setSpeed(0);
		msg.setDirection(0);
		return msg;
	}



	/**
	 * wifi信息解析
	 * @param pkg
	 */
	public LocationMsg wifiLBSParse(PackageData pkg) {
		byte[] data = pkg.getMsgBodyBytes();
		LocationMsg msg = new LocationMsg();
		//日期时间;
		msg.setDateTime(DateTimeUtil.UTCStringToDateTime(parseGT06DateString(data, 0)).getTime());
		msg.setDateTime(DateTimeUtil.fixGpsTimeReset(msg.getDateTime()));
		msg.setPointType(LocationEumDef.POINT_TYPE_CELL);
		msg.setMcc(parseIntFromBytes(data, 6, 2));
		msg.setMnc(parseIntFromBytes(data, 8, 2));
		// 基站个数
		int lbsCnt = BitOperator.parseIntFromBytes(data, 11, 1);
		LbsInfo lbsInfo = null;
		for (int i = 0; i < lbsCnt * 7; i = i + 7) {
			byte[] lbsInfoByte = getByteRange(data, i, 7);
			int lac = parseIntFromBytes(lbsInfoByte, 0, 2);
			int cellId = parseIntFromBytes(lbsInfoByte, 2, 4);
			int signal = parseIntFromBytes(lbsInfoByte, 6, 1);
			if (Objects.isNull(lbsInfo) || lbsInfo.getSignal() > signal){
				continue;
			}
			lbsInfo.setLac(lac);
			lbsInfo.setCellId(cellId);
			lbsInfo.setSignal(signal);
		}
		if (Objects.nonNull(lbsInfo)){
			msg.setLac(lbsInfo.getLac());
			msg.setCellid(lbsInfo.getCellId());
			msg.setSignal(lbsInfo.getSignal());
		}
		//设置默认速度为0
		msg.setSpeed(0);
		msg.setDirection(0);
		return msg;
	}


	/**定位数据解析*/
	public LocationMsg byte2LocationInfo(byte[] data ,int machineTypeId) {
		LocationMsg msg = new LocationMsg();
		// 单独只解析gps定位
		aloneAnalysis(msg,data,machineTypeId);

		if (MachineTypeEnum._4G28.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.GX02.equalByMachineId(machineTypeId)
				|| MachineTypeEnum._4G107.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G05A.equalByMachineId(machineTypeId)) {
			//日期时间;
			msg.setDateTime(DateTimeUtil.UTCStringToDateTime(parseGT06DateString(data, 0)).getTime());
			msg.setDateTime(DateTimeUtil.fixGpsTimeReset(msg.getDateTime()));
			//gps卫星个数
			msg.setGpsCnt(parseIntFromBytes(data, 6, 1));
			//速度
			msg.setSpeed(parseIntFromBytes(data, 15, 1));
			//方向
			msg.setDirection(parseIntFromBytes(data, 16, 2) & 0x3ff);
			//定位状态
			msg.setPointed((parseIntFromBytes(data, 16, 2) & 0x1000)!= 0);
			//纬度保留6位小数
			if ((parseIntFromBytes(data, 16, 2) & 0x400) ==0) {
				msg.setLat(-Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 7, 4))*1.0)/(30000 *60), 6)));
			}else {
				msg.setLat(Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 7, 4))*1.0)/(30000 *60), 6)));
			}
			//经度 保留6位小数
			if ((parseIntFromBytes(data, 16, 2) & 0x800) ==0) {
				msg.setLon(Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 11, 4))*1.0)/(30000 *60), 6)));
			}else {
				msg.setLon(-Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 11, 4))*1.0)/(30000 *60), 6)));
			}
			//1-GPS定位，0-基站定位
			boolean lbsPointType = !msg.getPointed();
			msg.setPointType(lbsPointType ? LocationEumDef.POINT_TYPE_CELL : LocationEumDef.POINT_TYPE_GPS);
			if (lbsPointType) {
				//基站定位信息
				byte[] cellData = getByteRange(data, 18, 10);
				msg.setMcc(parseIntFromBytes(cellData, 0, 2));
				msg.setMnc(parseIntFromBytes(cellData, 2, 2));
				msg.setLac(parseIntFromBytes(cellData, 4, 2));
				msg.setCellid(parseIntFromBytes(cellData, 6, 4));
			}
			return msg;
		}

		if (MachineTypeEnum.S06A.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.DWS02.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S106.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.R31.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.WE31.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.R31L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.R31L6X.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S112B.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.R11.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.R11S.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.W18L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.W18LC.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.W18LE.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.C2.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S11L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.W21L.equalByMachineId(machineTypeId)
		) {
			//日期时间;
			msg.setDateTime(DateTimeUtil.UTCStringToDateTime(parseGT06DateString(data, 0)).getTime());
			msg.setDateTime(DateTimeUtil.fixGpsTimeReset(msg.getDateTime()));
			//gps卫星个数
			msg.setGpsCnt(parseIntFromBytes(data, 6, 1));
			//速度
			msg.setSpeed(parseIntFromBytes(data, 15, 1));
			//方向 
			msg.setDirection(parseIntFromBytes(data, 16, 2) & 0x3ff);
			//定位状态
			msg.setPointed((parseIntFromBytes(data, 16, 2) & 0x1000)!= 0);
			//纬度保留6位小数
			if ((parseIntFromBytes(data, 16, 2) & 0x400) ==0) {
				msg.setLat(-Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 7, 4))*1.0)/(30000 *60), 6)));
			}else {
				msg.setLat(Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 7, 4))*1.0)/(30000 *60), 6)));
			}
			//经度 保留6位小数
			if ((parseIntFromBytes(data, 16, 2) & 0x800) ==0) {
				msg.setLon(Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 11, 4))*1.0)/(30000 *60), 6)));
			}else {
				msg.setLon(-Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 11, 4))*1.0)/(30000 *60), 6)));
			}

			//1-GPS定位，0-基站定位
			boolean lbsPointType = !msg.getPointed();
			msg.setPointType(lbsPointType ? LocationEumDef.POINT_TYPE_CELL : LocationEumDef.POINT_TYPE_GPS);
			if (lbsPointType) {
				//基站定位信息
				byte[] cellData = getByteRange(data, 18, 8);
				msg.setMcc(parseIntFromBytes(cellData, 0, 2));
				msg.setMnc(parseIntFromBytes(cellData, 2, 1));
				msg.setLac(parseIntFromBytes(cellData, 3, 2));
				msg.setCellid(parseIntFromBytes(cellData, 5, 3));
			}

			if (data.length >= 31) {

				if(MachineTypeEnum.W18L.equalByMachineId(machineTypeId)
						|| MachineTypeEnum.W18LC.equalByMachineId(machineTypeId)){
					// 解析Acc状态
					int accStatus = parseIntFromBytes(data, 27, 1);
					msg.getExData().put(LocationEumDef.Ext_Acc_Status, accStatus+"");
					// 解析总里程
					int totalDistance = parseIntFromBytes(data, 30, 4);
					msg.getExData().put(LocationEumDef.EXT_GPS_MILEAGE, totalDistance+"");
					// 解析总行驶时长
					int drivingTime = parseIntFromBytes(data, 34, 4);
					msg.getExData().put(LocationEumDef.EXT_DRIVING_TIME, drivingTime+"");
					// 解析温度
					byte[] temperatureByte = getByteRange(data,38, 2);
					if (!Arrays.equals(temperatureByte, new byte[]{(byte) 0xff, (byte) 0xff})){
						int temperature = BitOperator.getBitRange(temperatureByte, 0, 14);
						int unit = BitOperator.getBitAt(temperatureByte, 15);
						msg.getExData().put(LocationEumDef.Ext_Temperature, (unit==1?-temperature:temperature)+"");
						// 解析湿度
						int humidity = parseIntFromBytes(data,40, 2);
						msg.getExData().put(LocationEumDef.EXT_HUMIDITY,humidity+"");
					}
				}

				if(MachineTypeEnum.W18LE.equalByMachineId(machineTypeId)
						|| MachineTypeEnum.C2.equalByMachineId(machineTypeId)
						|| MachineTypeEnum.S11L.equalByMachineId(machineTypeId)){
					// 解析Acc状态
					int accStatus = parseIntFromBytes(data, 27, 1);
					msg.getExData().put(LocationEumDef.Ext_Acc_Status, accStatus+"");
					// 解析总里程
					int totalDistance = parseIntFromBytes(data, 30, 4);
					msg.getExData().put(LocationEumDef.EXT_GPS_MILEAGE, totalDistance+"");
					// 解析总行驶时长
					int drivingTime = parseIntFromBytes(data, 34, 4);
					msg.getExData().put(LocationEumDef.EXT_DRIVING_TIME, drivingTime+"");
					// 解析温度
					byte[] temperatureByte = getByteRange(data,38, 2);
					int temperature = BitOperator.getBitRange(temperatureByte, 0, 14);
					int unit = BitOperator.getBitAt(temperatureByte, 15);
					msg.getExData().put(LocationEumDef.Ext_Temperature, (unit==1?-temperature:temperature)+"");
//					// 解析湿度
					int humidity = parseIntFromBytes(data,40, 2);
					msg.getExData().put(LocationEumDef.EXT_HUMIDITY,humidity+"");
				}else {
					///终端信息
					byte[] terMsg = getByteRange(data, 26, 5);
					/////////终端信息
					msg.setTerInfo(getByteRange(data, 26, 1));
					msg.setPower(parseIntFromBytes(terMsg, 1, 2) * 10);
					msg.setGsmLevel(parseIntFromBytes(terMsg, 3, 1));
					//解析电压
					msg.getExData().put(LocationEumDef.Ext_Voltage, msg.getPower() + "");
				}
				LocationMsgDecoder locationMsgDecoder = new LocationMsgDecoder();
				locationMsgDecoder.parseLocationByMachineType(msg, machineTypeId);
			}

			return msg;
		}else if (MachineTypeEnum.S5E.equalByMachineId(machineTypeId)
				||MachineTypeEnum.S5L.equalByMachineId(machineTypeId)
				||MachineTypeEnum.DWS04AD.equalByMachineId(machineTypeId)
				||MachineTypeEnum.DWS04SPY.equalByMachineId(machineTypeId)
				||MachineTypeEnum.W20L.equalByMachineId(machineTypeId)
		) {//S5E S5L DWS04AD DWS04SPY
			//日期时间;
			msg.setDateTime(DateTimeUtil.UTCStringToDateTime(parseGT06DateString(data, 0)).getTime());
			msg.setDateTime(DateTimeUtil.fixGpsTimeReset(msg.getDateTime()));
			//gps卫星个数
			msg.setGpsCnt(parseIntFromBytes(data, 6, 1));
			//速度
			msg.setSpeed(parseIntFromBytes(data, 15, 1));
			//方向 
			msg.setDirection(parseIntFromBytes(data, 16, 2) & 0x3ff);
			//定位状态
			msg.setPointed((parseIntFromBytes(data, 16, 2) & 0x1000)!= 0);
			//纬度保留6位小数
			if ((parseIntFromBytes(data, 16, 2) & 0x400) ==0) {
				msg.setLat(-Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 7, 4))*1.0)/(30000 *60), 6)));
			}else {
				msg.setLat(Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 7, 4))*1.0)/(30000 *60), 6)));
			}
			//经度 保留6位小数
			if ((parseIntFromBytes(data, 16, 2) & 0x800) ==0) {
				msg.setLon(Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 11, 4))*1.0)/(30000 *60), 6)));
			}else {
				msg.setLon(-Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 11, 4))*1.0)/(30000 *60), 6)));
			}

			//基站定位信息
			byte[] cellData = getByteRange(data, 18, 8);
			msg.setMcc(parseIntFromBytes(cellData, 0, 2));
			msg.setMnc(parseIntFromBytes(cellData, 2, 1));
			msg.setLac(parseIntFromBytes(cellData, 3, 2));
			msg.setCellid(parseIntFromBytes(cellData, 5, 3));

			///终端信息
			byte[] terMsg = getByteRange(data, 26, 5);
			/////////终端信息
			msg.setTerInfo(getByteRange(data, 26, 1));
			msg.setPower(parseIntFromBytes(terMsg, 1, 2)*10);
			msg.setGsmLevel(parseIntFromBytes(terMsg, 3, 1));
			//解析电压
			msg.getExData().put(LocationEumDef.Ext_Voltage, msg.getPower()+"");
			//解析电阻
			msg.setResistance(parseIntFromBytes(data, 31, 2));
			msg.getExData().put(LocationEumDef.Ext_Resistance, msg.getResistance()+"");
			LocationMsgDecoder locationMsgDecoder = new LocationMsgDecoder();
			//解析温度
			int temperature = parseIntFromBytes(data, 33, 1);
			if (temperature != 0xFF) { //0xFF表示为空
				int sign = BitOperator.getBitAt(data[33], 7);
				int t = BitOperator.getBitRange(data[33], 0, 6);
				msg.getExData().put(LocationEumDef.Ext_Temperature, (sign==1?-t:t)+"");
			}
			locationMsgDecoder.parseLocationByMachineType(msg, machineTypeId);
			// S5L载重解析
			s5LHeavyDutyParse(data, machineTypeId, msg);
			return msg;
		} else if (MachineTypeEnum.S16L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S420L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LA.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G416.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G417.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LB.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LD.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LX.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LZ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LP.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LQ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LA.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LB.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LD.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LX.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LZ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LP.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LQ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD11.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD12.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD15.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD17.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD18.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.TR11.equalByMachineId(machineTypeId)) {
			return byte2LocationInfo_EX10(data, machineTypeId);
		} else if (MachineTypeEnum.NT20.equalByMachineId(machineTypeId)) {
			return byte2LocationInfo_NT20(data);
		} else {
			//统一转成东八区的时间
			if (PacketAlarm.machineTypeSet.contains(machineTypeId)) { //UTC+0时区
				msg.setDateTime(DateTimeUtil.UTCStringToDateTime(parseGT06DateString(data, 0)).getTime());
			}else {
				//日期时间 S709 等解析出来的并不是UTC时间
				msg.setDateTime(DateTimeUtil.stringToDateTime(parseGT06DateString(data, 0)).getTime());
			}
			msg.setDateTime(DateTimeUtil.fixGpsTimeReset(msg.getDateTime()));
			//卫星个数
			msg.setGpsCnt(parseIntFromBytes(data, 6, 1));
			//速度
			msg.setSpeed(parseIntFromBytes(data, 15, 1));
			//方向
			msg.setDirection(parseIntFromBytes(data, 16, 2) & 0x3ff);
			//定位状态
			msg.setPointed((parseIntFromBytes(data, 16, 2) & 0x1000)!= 0);
			//纬度保留6位小数
			if ((parseIntFromBytes(data, 16, 2) & 0x400) ==0) {
				msg.setLat(-Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 7, 4))*1.0)/(30000 *60), 6)));
			}else {
				msg.setLat(Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 7, 4))*1.0)/(30000 *60), 6)));
			}
			//经度 保留6位小数
			if ((parseIntFromBytes(data, 16, 2) & 0x800) ==0) {
				msg.setLon(Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 11, 4))*1.0)/(30000 *60), 6)));
			}else {
				msg.setLon(-Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 11, 4))*1.0)/(30000 *60), 6)));
			}
			//acc状态，S102、S116L、DWS04M、S708、S20过滤acc状态
			if (!MachineTypeEnum.S102.equalByMachineId(machineTypeId)
					&& !MachineTypeEnum.S116L.equalByMachineId(machineTypeId)
					&& !MachineTypeEnum.DWS04M.equalByMachineId(machineTypeId)
					&& !MachineTypeEnum.S708.equalByMachineId(machineTypeId)
					&& !MachineTypeEnum.R12LE.equalByMachineId(machineTypeId)
					&& !MachineTypeEnum.DWS4GM.equalByMachineId(machineTypeId)
					&& !MachineTypeEnum.S109L.equalByMachineId(machineTypeId)
					&& !MachineTypeEnum.S710L.equalByMachineId(machineTypeId)
					&& !MachineTypeEnum.R12LFB.equalByMachineId(machineTypeId)
					&& !MachineTypeEnum.D10.equalByMachineId(machineTypeId)
					&& !MachineTypeEnum.D11L.equalByMachineId(machineTypeId)
					&& !MachineTypeEnum.R12LF.equalByMachineId(machineTypeId)
					&& !MachineTypeEnum.R12LS.equalByMachineId(machineTypeId)
					&& !MachineTypeEnum.D13L.equalByMachineId(machineTypeId)
					&& !MachineTypeEnum.R12LD.equalByMachineId(machineTypeId)
					&& !MachineTypeEnum.D11.equalByMachineId(machineTypeId)
					&& !MachineTypeEnum.D21.equalByMachineId(machineTypeId)
					&& !MachineTypeEnum.D21L.equalByMachineId(machineTypeId)
					&& !MachineTypeEnum.D20.equalByMachineId(machineTypeId)
					&& !MachineTypeEnum.G10L.equalByMachineId(machineTypeId)
					&& !MachineTypeEnum.G20L.equalByMachineId(machineTypeId)
					&& !MachineTypeEnum.S20.equalByMachineId(machineTypeId)) {
				if ((parseIntFromBytes(data, 16, 2) & 0x4000) != 0) {
					msg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Acc_On_Stop + "");
					if (!MachineTypeEnum.R16.equalByMachineId(machineTypeId) 
							&& (parseIntFromBytes(data, 16, 2) & 0x8000) != 0) {
						msg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Acc_On_Stop + "");
					}
				}
				if (MachineTypeEnum.R56LF.equalByMachineId(machineTypeId)){
					int status = parseIntFromBytes(data, 16, 2);
					if ((status & 0x4000) != 0) {
						msg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Acc_On_Stop + "");
						msg.getStatuSet().add(PositionStatus.STATUS_ACCON);
					}else {
						msg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Ext_Acc_Off + "");
					}
				}
			}
			//1-GPS定位，0-基站定位
			boolean lbsPointType = !msg.getPointed();
			msg.setPointType(lbsPointType ? LocationEumDef.POINT_TYPE_CELL : LocationEumDef.POINT_TYPE_GPS);
			if (lbsPointType && (MachineTypeEnum.S101B.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.S116B.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.S102A.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.EV02.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.S102.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.S102T.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.NT20.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.S709.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.S709N.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.R56.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.S709L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.S716L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.R56L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.R56LF.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.S116L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.DWS04M.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.S116M.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.R16.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.WE16.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.R12LE.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.DWS4GM.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.S109L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.S710L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.R12LFB.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.D10.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.D11L.equalByMachineId(machineTypeId))
					|| MachineTypeEnum.R12LF.equalByMachineId(machineTypeId)
					&& !MachineTypeEnum.R12LS.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.D13L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.R12LD.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.D11.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.D21.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.D21L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.D20.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.G10L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.G20L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.C7.equalByMachineId(machineTypeId)) {
				//基站定位信息
				byte[] cellData = getByteRange(data, 18, 8);
				msg.setMcc(parseIntFromBytes(cellData, 0, 2));
				msg.setMnc(parseIntFromBytes(cellData, 2, 1));
				msg.setLac(parseIntFromBytes(cellData, 3, 2));
				msg.setCellid(parseIntFromBytes(cellData, 5, 3));
			}

			//X3 ACC状态，暂时注释此代码
			/*if (MachineTypeEnum.X3.equalByMachineId(machineTypeId)) {
				if (parseIntFromBytes(data, 26, 1) != 0) {
					msg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Acc_On_Stop + "");
				} else {
					msg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Ext_Acc_Off + "");

				}
			}*/

			if (MachineTypeEnum.S09L.equalByMachineId(machineTypeId)
					/*&& BitOperator.getBitAt(parseIntFromBytes(data, 16, 2), 13) == 1*/
					&& BitOperator.getBitRange(getByteRange(data,20,1), 5, 7) == 2) {
				msg.setPointType(LocationEumDef.POINT_TYPE_DIFFERENTIAL);
			}
			return msg;
		}

	}

	/**
	 * 直解析gps
	 * @param msg
	 * @param data
	 * @param machineTypeId
	 */
	private void aloneAnalysis(LocationMsg msg, byte[] data, int machineTypeId) {
		if (MachineTypeEnum.G11L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G21L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G30L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G11LSE.equalByMachineId(machineTypeId)){
			//日期时间;
			msg.setDateTime(DateTimeUtil.UTCStringToDateTime(parseGT06DateString(data, 0)).getTime());
			msg.setDateTime(DateTimeUtil.fixGpsTimeReset(msg.getDateTime()));
			//gps卫星个数
			msg.setGpsCnt(parseIntFromBytes(data, 6, 1));
			//速度
			msg.setSpeed(parseIntFromBytes(data, 15, 1));
			//方向
			msg.setDirection(parseIntFromBytes(data, 16, 2) & 0x3ff);
			//定位状态
			msg.setPointed((parseIntFromBytes(data, 16, 2) & 0x1000)!= 0);
			//纬度保留6位小数
			if ((parseIntFromBytes(data, 16, 2) & 0x400) ==0) {
				msg.setLat(-Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 7, 4))*1.0)/(30000 *60), 6)));
			}else {
				msg.setLat(Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 7, 4))*1.0)/(30000 *60), 6)));
			}
			//经度 保留6位小数
			if ((parseIntFromBytes(data, 16, 2) & 0x800) ==0) {
				msg.setLon(Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 11, 4))*1.0)/(30000 *60), 6)));
			}else {
				msg.setLon(-Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 11, 4))*1.0)/(30000 *60), 6)));
			}
		}
	}


	public LocationMsg parseLocationEX_10Msg(PackageData packageData) {
		byte[] data = packageData.getMsgBodyBytes();
		LocationMsg msg = new LocationMsg();
		String imei = packageData.getSession().getImei();
		int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
		msg.setMachineTypdId(machineTypeId);
		msg.setImei(imei);
		msg = byte2LocationInfo_EX10(data,machineTypeId);
		return msg;
	}
	private LocationMsg byte2LocationInfo_EX10(byte[] data,int machineTypeId) {
		if (MachineTypeEnum.W21L.equalByMachineId(machineTypeId)||
			MachineTypeEnum.W20L.equalByMachineId(machineTypeId)){
			return 	byte2LocationInfo_A0_GPS_LBS(data,machineTypeId);
		}
		LocationMsg msg = new LocationMsg();
		//日期时间;
		if (PacketAlarm.machineTypeSet.contains(machineTypeId)) { //UTC+0时区
			msg.setDateTime(DateTimeUtil.UTCStringToDateTime(parseGT06DateString(data, 0)).getTime());
		}else {
			//日期时间 S709 等解析出来的并不是UTC时间
			msg.setDateTime(DateTimeUtil.stringToDateTime(parseGT06DateString(data, 0)).getTime());
		}
		msg.setDateTime(DateTimeUtil.fixGpsTimeReset(msg.getDateTime()));
		//gps卫星个数
		if (MachineTypeEnum.S309.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S309L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S420L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LA.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G416.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G417.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LB.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LD.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LX.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LZ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LP.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LQ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LA.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LB.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LD.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LX.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LZ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LP.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LQ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD11.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD12.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD15.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD17.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD18.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.TR11.equalByMachineId(machineTypeId)) {
			msg.setGpsCnt(BitOperator.getBitRange(parseIntFromBytes(data, 6, 1), 0, 4));
		} else {
			msg.setGpsCnt(parseIntFromBytes(data, 6, 1));
		}

		//速度
		msg.setSpeed(parseIntFromBytes(data, 15, 1));
		//方向
		msg.setDirection(parseIntFromBytes(data, 16, 2) & 0x3ff);
		//定位状态
		msg.setPointed((parseIntFromBytes(data, 16, 2) & 0x1000)!= 0);
		//纬度保留6位小数
		if ((parseIntFromBytes(data, 16, 2) & 0x400) ==0) {
			msg.setLat(-Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 7, 4))*1.0)/(30000 *60), 6)));
		}else {
			msg.setLat(Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 7, 4))*1.0)/(30000 *60), 6)));
		}
		//经度 保留6位小数
		if ((parseIntFromBytes(data, 16, 2) & 0x800) ==0) {
			msg.setLon(Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 11, 4))*1.0)/(30000 *60), 6)));
		}else {
			msg.setLon(-Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 11, 4))*1.0)/(30000 *60), 6)));
		}
		return msg;
	}

	private LocationMsg byte2LocationInfo_NT20(byte[] data) {
		LocationMsg msg = new LocationMsg();
		msg.setDateTime(DateTimeUtil.UTCStringToDateTime(parseGT06DateString(data, 9)).getTime());
		msg.setDateTime(DateTimeUtil.fixGpsTimeReset(msg.getDateTime()));
		//卫星个数
		msg.setGpsCnt(parseIntFromBytes(data, 21, 1) & 0x0F);
		//纬度保留6位小数
		if ((parseIntFromBytes(data, 31, 1) & 0x4) ==0) {
			msg.setLat(-Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 22, 4))*1.0)/(30000 *60), 6)));
		}else {
			msg.setLat(Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 22, 4))*1.0)/(30000 *60), 6)));
		}
		//经度保留6位小数
		if ((parseIntFromBytes(data, 31, 1) & 0x8) ==0) {
			msg.setLon(Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 26, 4))*1.0)/(30000 *60), 6)));
		}else {
			msg.setLon(-Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 26, 4))*1.0)/(30000 *60), 6)));
		}
		//速度
		msg.setSpeed(parseIntFromBytes(data, 30, 1));
		//定位状态
		msg.setPointed((parseIntFromBytes(data, 31, 1) & 0x10)!= 0);
		//方向
		msg.setDirection(parseIntFromBytes(data, 31, 2) & 0x3ff);
		//1-GPS定位，0-基站定位
		boolean lbsPointType = !msg.getPointed();
		msg.setPointType(lbsPointType ? LocationEumDef.POINT_TYPE_CELL : LocationEumDef.POINT_TYPE_GPS);
		if (lbsPointType) {
			//基站定位信息
			byte[] cellData = getByteRange(data, 33, 9);
			msg.setMcc(parseIntFromBytes(cellData, 1, 2));
			msg.setMnc(parseIntFromBytes(cellData, 3, 1));
			msg.setLac(parseIntFromBytes(cellData, 4, 2));
			msg.setCellid(parseIntFromBytes(cellData, 6, 3));
		}

		// 电压
		int powerVoltage = parseIntFromBytes(data, 43, 2);
		msg.getExData().put(LocationEumDef.Ext_Voltage,String.valueOf(powerVoltage * 10));

		// 告警
		int alarm = parseIntFromBytes(data, 47, 1);
		switch (alarm) {
			case 0x1:
				msg.getAlarmTypes().add(AlarmTypeConstant.ALARM_TYPE_SOS);
				break;
			case 0x2:
				msg.getAlarmTypes().add(AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
				break;
			case 0x3:
				msg.getAlarmTypes().add(AlarmTypeConstant.ALARM_TYPE_SHAKING);
				break;
			default:
				// do nothing
		}

		// 里程
		int mileage = parseIntFromBytes(data, 49, 3);
		msg.setSignalMile(mileage);

		return msg;
	}

	/**
	 * AO定位包兼容 LBS+GPS
	 * @param data
	 * @return
	 */
	private LocationMsg byte2LocationInfo_A0_GPS_LBS(byte[] data,int machineTypeId) {
		LocationMsg msg = new LocationMsg();
		//日期时间; //UTC+0时区
		if (PacketAlarm.machineTypeSet.contains(machineTypeId)) {
			msg.setDateTime(DateTimeUtil.UTCStringToDateTime(parseGT06DateString(data, 0)).getTime());
		}else {
			msg.setDateTime(DateTimeUtil.stringToDateTime(parseGT06DateString(data, 0)).getTime());
		}
		msg.setDateTime(DateTimeUtil.fixGpsTimeReset(msg.getDateTime()));
		//gps卫星个数
		msg.setGpsCnt(parseIntFromBytes(data, 6, 1));
		//速度
		msg.setSpeed(parseIntFromBytes(data, 15, 1));
		//方向
		msg.setDirection(parseIntFromBytes(data, 16, 2) & 0x3ff);
		//定位状态(GPS是否已定位）
		msg.setPointed((parseIntFromBytes(data, 16, 2) & 0x1000)!= 0);
		//纬度保留6位小数
		if ((parseIntFromBytes(data, 16, 2) & 0x400) ==0) {
			msg.setLat(-Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 7, 4))*1.0)/(30000 *60), 6)));
		}else {
			msg.setLat(Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 7, 4))*1.0)/(30000 *60), 6)));
		}
		//经度 保留6位小数
		if ((parseIntFromBytes(data, 16, 2) & 0x800) ==0) {
			msg.setLon(Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 11, 4))*1.0)/(30000 *60), 6)));
		}else {
			msg.setLon(-Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 11, 4))*1.0)/(30000 *60), 6)));
		}
		//1-GPS定位，0-基站定位
		boolean lbsPointType = !msg.getPointed();
		msg.setPointType(lbsPointType ? LocationEumDef.POINT_TYPE_CELL : LocationEumDef.POINT_TYPE_GPS);
		if (lbsPointType) {
			//基站定位信息
			byte[] cellData = getByteRange(data, 18, 9);
			msg.setMcc(parseIntFromBytes(cellData, 0, 2));
			msg.setMnc(parseIntFromBytes(cellData, 2, 1));
			msg.setLac(parseIntFromBytes(cellData, 3, 2));
			msg.setCellid(parseIntFromBytes(cellData, 5, 4));
		}
		return msg;
	}



	/**解析心跳包*/
	public StatusMsg heartBeatToStatusMsg(PackageData packageData) {
		byte[] pData = packageData.getMsgBodyBytes();
		String imei = packageData.getSession().getImei();
		StatusMsg statusMsg = new StatusMsg();
		statusMsg.setPkgData(packageData);
		statusMsg.setImei(imei);
		//总包长

		int pkgLength =  packageData.getOriginalBytes().length;
		Terminal typeByImei = terminalService.getTypeByImei(imei);
		int machineTypeId = typeByImei.getMachineTypeId();
		int terInfo;

		if (MachineTypeEnum.S309.equalByMachineId(machineTypeId)
				|| MachineTypeEnum._4G28.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.GX02.equalByMachineId(machineTypeId)
				|| MachineTypeEnum._4G107.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G05A.equalByMachineId(machineTypeId)) {
			// acc状态
			if((parseIntFromBytes(pData, 0, 1) & 0x02)!= 0) {
				statusMsg.getStatuSet().add(PositionStatus.STATUS_ACCON);
				statusMsg.getExDataMap().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Acc_On_Stop.toString());
			}else{
				statusMsg.getExDataMap().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Ext_Acc_Off.toString());
			}
			//获取电量值
			Integer power = PacketPower.powerS309Map.get(parseIntFromBytes(pData, 1, 1));
			if (power != null) {
				statusMsg.getExDataMap().put(LocationEumDef.Ext_Power_Percent, power + "");
			}
			return statusMsg;
		}

		if (MachineTypeEnum.S309L.equalByMachineId(machineTypeId)) {
			//获取电量值
			Integer power = PacketPower.powerS309LMap.get(parseIntFromBytes(pData, 1, 1));
			if (power != null) {
				statusMsg.getExDataMap().put(LocationEumDef.Ext_Power_Percent, power + "");
			}
			return statusMsg;
		}

		if (MachineTypeEnum.W18L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.W18LC.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.W18LE.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.C2.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S11L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.W21L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.W20L.equalByMachineId(machineTypeId)
		){
			//获取电量值
			Integer power = parseIntFromBytes(pData, 1, 1);
			if (power != null) {
				statusMsg.getExDataMap().put(LocationEumDef.Ext_Power_Percent, String.valueOf(power));
			}
		}

		if (MachineTypeEnum.W18L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.W18LE.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.C2.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.W21L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.W20L.equalByMachineId(machineTypeId)
		){
			//W20L 2G模式下不会上传充电模式，无需解析
			if(MachineTypeEnum.W20L.equalByMachineId(machineTypeId)){
				statusMsg.getExDataMap().put(LocationEumDef.EXT_CHARGING_MODE,LocationEumDef.EXT_CHARGING_MODE_0);
			}
			//获取充电状态
			Integer power = parseIntFromBytes(pData, 0, 1);
			if (power != null) {
				statusMsg.getExDataMap().put(LocationEumDef.EXT_TERMINAL_CHARGING_STATUS, String.valueOf((power & 0x04) >> 2));
			}
		}

		if (MachineTypeEnum.G30L.equalByMachineId(machineTypeId) ||
				MachineTypeEnum.G11L.equalByMachineId(machineTypeId) ||
				MachineTypeEnum.G11LSE.equalByMachineId(machineTypeId)){
			//获取电压值
			Integer voltage = parseIntFromBytes(pData, 3, 1);
			if (voltage != null) {
				statusMsg.getExDataMap().put(LocationEumDef.Ext_Voltage, String.valueOf(voltage*1000));
			}
		}

		if (pkgLength == 15) {//S116 S11 S709 S116T X3
			terInfo = parseIntFromBytes(pData, 0, 1);
			// R11-S型号无acc状态
			if (!MachineTypeEnum.R11S.equalByMachineId(machineTypeId)) {
				if ((terInfo & 0x2)!= 0) {
					statusMsg.getExDataMap().put(LocationEumDef.Ext_Acc_Status, "1");
				}else {
					statusMsg.getExDataMap().put(LocationEumDef.Ext_Acc_Status, "0");
				}
			}

			if (MachineTypeEnum._4G107.equalByMachineId(machineTypeId) ||
					MachineTypeEnum.G02H.equalByMachineId(machineTypeId)) {
				if ((terInfo & 0x07) == 1) {
					statusMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_DOOR_OPEN);
				}
				if ((terInfo & 0x03) == 1) {
					statusMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_DOOR_CLOSE);
				}
			}

			if (MachineTypeEnum.ET300.equalByMachineId(machineTypeId)) {//ET300
				if ((terInfo & 0x80) != 0) {
					statusMsg.getStatuSet().add(PositionStatus.STATUS_OILOFF);
				}
			}
			if (MachineTypeEnum.R12LE.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.R12LF.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.R12LS.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.D13L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.R12LD.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.G21L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.D21L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.D20.equalByMachineId(machineTypeId)
				    || MachineTypeEnum.W20L.equalByMachineId(machineTypeId)) {
				int bitAlarmCode = BitOperator.getBitRange(terInfo, 3, 5);
				Integer alarmType = PacketAlarm.bitAlarmR12LEMap.get(bitAlarmCode);
				if (Objects.nonNull(alarmType)) {
					// 车门/AC开关告警由报警位上报，终端信息只解析开关状态。
					// 设备安装时检测线可以用于检测车门状态或者AC状态，平台按配置解析。
					if (Objects.equals(alarmType, AlarmTypeConstant.ALARM_TYPE_DOOR_CLOSE)) {
						Map<String, String> map = getR12LEConsumeSwitchSignal(imei);
						String val = MapUtils.isNotEmpty(map) ? map.get(RedisConstant.CONSUME_SWITCH_SIGNAL_LINE1) : RedisConstant.CONSUME_SWITCH_SIGNAL_DOOR;
						statusMsg.getExDataMap().put(val, "0");
					} else if (Objects.equals(alarmType, AlarmTypeConstant.ALARM_TYPE_DOOR_OPEN)) {
						Map<String, String> map = getR12LEConsumeSwitchSignal(imei);
						String val = MapUtils.isNotEmpty(map) ? map.get(RedisConstant.CONSUME_SWITCH_SIGNAL_LINE1) : RedisConstant.CONSUME_SWITCH_SIGNAL_DOOR;
						statusMsg.getExDataMap().put(val, "1");
					} else {
						statusMsg.getAlarmSet().add(alarmType);
					}
				}
			}

			if (MachineTypeEnum.S11.equalByMachineId(machineTypeId)) {
				//获取电量值
				Integer power = (parseIntFromBytes(pData, 1, 1) % 7) * 100 / 6;
				statusMsg.getExDataMap().put(LocationEumDef.Ext_Power_Percent, power+"");

				Integer workMode = parseIntFromBytes(pData, 3, 1);
				statusMsg.setWorkMode(workMode);

			}

			if (MachineTypeEnum.W15LE.equalByMachineId(machineTypeId)){
				terInfo = parseIntFromBytes(pData, 0, 1);
				int powerFlag = BitOperator.getBitAt(terInfo, 7);
				if (powerFlag == 0) {
					//获取电量值
					Integer power = (parseIntFromBytes(pData, 1, 1) % 7) * 100 / 6;
					statusMsg.getExDataMap().put(LocationEumDef.Ext_Power_Percent, power+"");
				} else {
					int power = parseIntFromBytes(pData, 1, 1);
					statusMsg.getExDataMap().put(LocationEumDef.Ext_Power_Percent, power+"");
				}
				Integer workMode = parseIntFromBytes(pData, 3, 1);
				statusMsg.setWorkMode(workMode);
			}


			if (MachineTypeEnum.GT03C.equalByMachineId(machineTypeId)) {//GT03C
				Integer power = parseIntFromBytes(pData, 1, 1) * 100 / 6;
				statusMsg.getExDataMap().put(LocationEumDef.Ext_Power_Percent, power+"");
			}

			if (MachineTypeEnum.S06A.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.DWS02.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.S106.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.R31.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.WE31.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.R31L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.R31L6X.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.S5E.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.S5L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.DWS04AD.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.DWS04SPY.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.S112B.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.R11.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.R11S.equalByMachineId(machineTypeId)) {
				//获取电压
				Integer vol = parseIntFromBytes(pData, 1, 2)*10;
				statusMsg.getExDataMap().put(LocationEumDef.Ext_Voltage, vol+"");
			} else if (MachineTypeEnum.S116L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.DWS04M.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.R12LE.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.DWS4GM.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.S109L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.S710L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.R12LS.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.R12L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.R16L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.R12LFB.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.R56L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.R16.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.D10.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.D11L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.R56LF.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.R12LF.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.D13L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.R12LD.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.D11.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.D21.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.D21L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.D20.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.G10L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.G20L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.C7.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.C8.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.GX02.equalByMachineId(machineTypeId)){
				int vol = parseIntFromBytes(pData, 3, 1);
				statusMsg.getExDataMap().put(LocationEumDef.Ext_Voltage, Objects.toString(vol*1000));
				// 电压转电量百分比
				if (MachineTypeEnum.R12LFB.equalByMachineId(machineTypeId)) {
					String power = VoltageBatteryR12LFBEnum.getByVoltage(vol);
					statusMsg.getExDataMap().put(LocationEumDef.Ext_Power_Percent, power);
				}
			}
			//如果是无线设备 外部电压位 为 工作模式,语言位为设备休眠状态
			if (MachineTypeEnum.W18L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.W18LC.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.W18LE.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.C2.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.S11L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.W21L.equalByMachineId(machineTypeId)
			) {
				int work = parseIntFromBytes(pData, 3, 1);
				Integer workMode = WorkModeConstant.workModeMap.get(work);
				if (workMode != null){
					statusMsg.getExDataMap().put(LocationEumDef.Ext_Work_Mode,String.valueOf(workMode));
				}
			}

			if (MachineTypeEnum.VT03D.equalByMachineId(machineTypeId)) {
				//获取电压，1个字节，获取电量计算公式同S15
				Integer power = (parseIntFromBytes(pData, 1, 1)) * 100 / 6;
				statusMsg.getExDataMap().put(LocationEumDef.Ext_Power_Percent, power + "");
			}

		} else if (pkgLength == 16) {//S102A、EV02

			terInfo = parseIntFromBytes(pData, 0, 1);
			if (!MachineTypeEnum.S102.equalByMachineId(machineTypeId)) {
				if ((terInfo & 0x2) != 0) {
					statusMsg.getExDataMap().put(LocationEumDef.Ext_Acc_Status, "1");
				} else {
					statusMsg.getExDataMap().put(LocationEumDef.Ext_Acc_Status, "0");
				}
			}
			if (MachineTypeEnum.S102AD.equalByMachineId(machineTypeId)) {
				// 判断是否接外电，接通外电才有电压
				if ((terInfo & 0x04) != 0) {
					//获取电压
					Integer vol = parseIntFromBytes(pData, 1, 2) * 10;
					statusMsg.getExDataMap().put(LocationEumDef.Ext_Voltage, vol + "");
				} else {
					statusMsg.getExDataMap().put(LocationEumDef.Ext_Voltage, "0");
				}
			}

		} else if (pkgLength == 17) {
			terInfo = parseIntFromBytes(pData, 0, 1);
			if (!MachineTypeEnum.S708.equalByMachineId(machineTypeId)) {
				if ((terInfo & 0x2) != 0) {
					statusMsg.getExDataMap().put(LocationEumDef.Ext_Acc_Status, "1");
				} else {
					statusMsg.getExDataMap().put(LocationEumDef.Ext_Acc_Status, "0");
				}
			}
			if (MachineTypeEnum.ET300.equalByMachineId(machineTypeId)) {//ET300
				if ((terInfo & 0x80) != 0) {
					statusMsg.getStatuSet().add(PositionStatus.STATUS_OILOFF);
				}
			}

		} else if (pkgLength == 24) {
			terInfo = parseIntFromBytes(pData, 0, 1);
			if (!MachineTypeEnum.GS02N.equalByMachineId(machineTypeId)) {
				if ((terInfo & 0x2) != 0) {
					statusMsg.getExDataMap().put(LocationEumDef.Ext_Acc_Status, "1");
				} else {
					statusMsg.getExDataMap().put(LocationEumDef.Ext_Acc_Status, "0");
				}
			}
			if (MachineTypeEnum.ET300.equalByMachineId(machineTypeId)) {//ET300
				if ((terInfo & 0x80) != 0) {
					statusMsg.getStatuSet().add(PositionStatus.STATUS_OILOFF);
				}
			}
			if (MachineTypeEnum.GS02N.equalByMachineId(machineTypeId)) {
				if ((terInfo & 0x4) != 0) {
					statusMsg.getExDataMap().put(LocationEumDef.EXT_TERMINAL_CHARGING_STATUS, LocationEumDef.EXT_TERMINAL_CHARGING_STATUS_CHARGING);
				} else {
					statusMsg.getExDataMap().put(LocationEumDef.EXT_TERMINAL_CHARGING_STATUS, LocationEumDef.EXT_TERMINAL_CHARGING_STATUS_NOT_CHARGING);
				}
			}
			Integer power = parseIntFromBytes(pData, 5, 1);
			statusMsg.getExDataMap().put(LocationEumDef.Ext_Power_Percent, power+"");
		} else {
			terInfo = parseIntFromBytes(pData, 0, 1);
		}
		Boolean wireless = typeByImei.getWireless();
		// 非无线设备才解析断油电
		if(!wireless){
			//解析断油电
			if((terInfo & 128) != 0){
				statusMsg.getStatuSet().add(PositionStatus.STATUS_CUT_OFF);
				statusMsg.getExDataMap().put(LocationEumDef.EXT_OIL_ELECTRICITY_STATUS, LocationEumDef.EXT_OIL_ELECTRICITY_OFF);
			}
		}
		return statusMsg;
	}

	/**解析心跳0x23*/
	public StatusMsg heartBeatToStatusMsg_EX(PackageData packageData) {
		byte[] data = packageData.getMsgBodyBytes();
		String imei = packageData.getSession().getImei();
		int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
		//包长
		int pkgLength = packageData.getOriginalBytes().length;
		StatusMsg msg = new StatusMsg();
		msg.setPkgData(packageData);
		msg.setImei(imei);
		log.debug("包长={}，设备类型={}", pkgLength,machineTypeId);

		// 包长错误
		if (pkgLength != 16) {
			return msg;
		}

		int terInfo = parseIntFromBytes(data, 0, 1);

		//S16L无线设备电量计算，且无ACC
		if (MachineTypeEnum.S16L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S420L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LA.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G416.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G417.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LB.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LD.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LX.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LZ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LP.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LQ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LA.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LB.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LD.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LX.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LZ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LP.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LQ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD11.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD12.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD15.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD17.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD18.equalByMachineId(machineTypeId)) {
			int voltage = parseIntFromBytes(data, 1, 2);
			String power = null;
			if(MachineTypeEnum.G416.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.G417.equalByMachineId(machineTypeId)){
				power = VoltageBatteryG416G417Enum.getByVoltage(voltage);
			}else {
				power = VoltageBatteryS16LEnum.getByVoltage(voltage + "");
			}
			msg.getExDataMap().put(LocationEumDef.Ext_Power_Percent, power);

			if ((terInfo & 0x4) != 0) {
				msg.getExDataMap().put(LocationEumDef.EXT_TERMINAL_CHARGING_STATUS, LocationEumDef.EXT_TERMINAL_CHARGING_STATUS_CHARGING);
			} else {
				msg.getExDataMap().put(LocationEumDef.EXT_TERMINAL_CHARGING_STATUS, LocationEumDef.EXT_TERMINAL_CHARGING_STATUS_NOT_CHARGING);
			}
			return msg;
		}

		if (MachineTypeEnum.TR11.equalByMachineId(machineTypeId)){
			if (BitOperator.getBitAt(terInfo, 7) == 1) {
				// TF卡正常
				msg.getExDataMap().put(LocationEumDef.MEMORY_STATUS_KEY,String.valueOf(0));
			} else {
				// TF卡未插入
				msg.getExDataMap().put(LocationEumDef.MEMORY_STATUS_KEY,String.valueOf(2));
			}
			int voltage = parseIntFromBytes(data, 1, 2);
			msg.getExDataMap().put(LocationEumDef.Ext_Voltage,  voltage * 10 + "");
		} else {
			msg.getExDataMap().put(LocationEumDef.Ext_Voltage, "0");
		}

		if (MachineTypeEnum.AT6.equalByMachineId(machineTypeId)) {
			int voltage = parseIntFromBytes(data, 1, 2);
			String power = VoltageBatteryEnum.getByVoltage(voltage + "");
			msg.getExDataMap().put(LocationEumDef.Ext_Power_Percent, power);
		}

		// R11-S、S708无acc
		if (MachineTypeEnum.R11S.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S708.equalByMachineId(machineTypeId)) {
			return msg;
		}

		if ((terInfo & 0x2) != 0) {
			msg.getExDataMap().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Acc_On_Stop + "");
		} else {
			msg.getExDataMap().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Ext_Acc_Off + "");
		}

		return msg;
	}

	/**解析心跳0x36*/
	public StatusMsg heartBeatToStatusMsg_EX_36(PackageData packageData) {
		byte[] data = packageData.getMsgBodyBytes();
		String imei = packageData.getSession().getImei();
		int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
		StatusMsg msg = new StatusMsg();
		msg.setPkgData(packageData);
		msg.setImei(imei);
		if (MachineTypeEnum.S309L.equalByMachineId(machineTypeId)) {
			int power = parseIntFromBytes(data, 1, 1);
			msg.getExDataMap().put(LocationEumDef.Ext_Power_Percent, power + "");
		}
		if (MachineTypeEnum.S16L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S420L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LA.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G416.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G417.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LB.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LD.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LX.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LZ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LP.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LQ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LA.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LB.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LD.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LX.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LZ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LP.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LQ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD11.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD12.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD15.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD17.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD18.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.TR11.equalByMachineId(machineTypeId)) {
			Map<Integer, AttachInfo> attachMap = new HashMap<>();
			int startIndex = 5;
			while (data.length - (startIndex -1) > 3) {
				int additionalId = parseIntFromBytes(data, startIndex, 2);
				startIndex += 2;
				int additionalLength = parseIntFromBytes(data, startIndex++, 1);
				byte[] bs = getByteRange(data, startIndex, additionalLength);
				startIndex+=additionalLength;
				attachMap.put(additionalId, new AttachInfo(additionalId, additionalLength, bs));
			}

			// 目前只处理电池电压，转换为电量百分比
			AttachInfo batteryVoltageInfo = attachMap.get(PackageConstant.BATTERY_VOLTAGE_ATTACH_ID);
			if (Objects.nonNull(batteryVoltageInfo)) {
				byte[] infoData = batteryVoltageInfo.getInfoData();
				// batteryVoltage/100 为电池电压(V)
				int batteryVoltage = BitOperator.byteToInteger(infoData);
				String percent = null;
				if(MachineTypeEnum.G416.equalByMachineId(machineTypeId)
						|| MachineTypeEnum.G417.equalByMachineId(machineTypeId)){
					percent = VoltageBatteryG416G417Enum.getByVoltage(batteryVoltage);
				}else {
					percent = VoltageBatteryS16LExEnum.getByVoltage(batteryVoltage);
				}
				msg.getExDataMap().put(LocationEumDef.Ext_Power_Percent, percent);
			}
		}
		return msg;
	}

	/**解析心跳0xA3*/
	public StatusMsg heartBeatToStatusMsg_EX_A3(PackageData packageData,Integer machineTypeId) {
		byte[] data = packageData.getMsgBodyBytes();
		String imei = packageData.getSession().getImei();
		StatusMsg msg = new StatusMsg();
		msg.setPkgData(packageData);
		msg.setImei(imei);
		HashMap<String, String> exDataMap = new HashMap<>();
		// 终端信息
		int terInfo = parseIntFromBytes(data, 0, 1);
		// bit1表示acc状态
		int accStatus = BitOperator.getBitAt(terInfo, 1);
		exDataMap.put(LocationEumDef.Ext_Acc_Status, String.valueOf(accStatus));
		// IO状态(扩展位，W20L包含充电模式）
		int ioStatusBytes = parseIntFromBytes(data, 1, 2);
		// 获取设置的输入项
		if (MachineTypeEnum.W20L.equalByMachineId(machineTypeId)){
			Map<String, String> consumeSwitchSignalMap = getS208ConsumeSwitchSignal(imei);
			if (MapUtils.isNotEmpty(consumeSwitchSignalMap)) {
				for (Map.Entry<String, String> entry : consumeSwitchSignalMap.entrySet()) {
					Integer line = PacketAlarm.ALARM_LINE_MAP.get(entry.getKey());
					Integer lineStatus = getG21LInputLineStatus(ioStatusBytes, line);
					if (Objects.nonNull(lineStatus)) {
						exDataMap.put(entry.getValue(), String.valueOf(lineStatus));
					}
				}
			}
		}else {
			Map<String, String> consumeSwitchSignalMap = getS208ConsumeSwitchSignal(imei);
			if (MapUtils.isNotEmpty(consumeSwitchSignalMap)) {
				for (Map.Entry<String, String> entry : consumeSwitchSignalMap.entrySet()) {
					Integer line = PacketAlarm.ALARM_LINE_MAP.get(entry.getKey());
					Integer lineStatus = getG21LInputLineStatus(ioStatusBytes, line);
					// G21L输入1固定为Acc
					if (entry.getKey().equals(RedisConstant.CONSUME_SWITCH_SIGNAL_LINE1)) {
						exDataMap.put(LocationEumDef.Ext_Acc_Status, String.valueOf(lineStatus));
						continue;
					}
					// 输入2，输入3
					if (Objects.nonNull(lineStatus)) {
						exDataMap.put(entry.getValue(), String.valueOf(lineStatus));
					}
				}
			}
		}

		// 解析电压
		int voltage = parseIntFromBytes(data, 5, 1) * 1000;
		exDataMap.put(LocationEumDef.Ext_Voltage, voltage + "");
		// W20L 解析充电模式，电量百分比
		if (MachineTypeEnum.W20L.equalByMachineId(machineTypeId)) {
			//充电模式
			int bitAt1 = BitOperator.getBitAt(ioStatusBytes, 13);
			int bitAt2 = BitOperator.getBitAt(ioStatusBytes, 14);
			int bitAt3 = BitOperator.getBitAt(ioStatusBytes, 15);
			if (bitAt1 == 1) {
				//车载充电
				exDataMap.put(LocationEumDef.EXT_CHARGING_MODE, LocationEumDef.EXT_CHARGING_MODE_1);
			} else if (bitAt2 == 1) {
				//市电充电
				exDataMap.put(LocationEumDef.EXT_CHARGING_MODE, LocationEumDef.EXT_CHARGING_MODE_2);
			} else if (bitAt3 == 1) {
				//太阳能充电
				exDataMap.put(LocationEumDef.EXT_CHARGING_MODE, LocationEumDef.EXT_CHARGING_MODE_3);
			}else {
				// 未提供充电模式，平台按默认展示走
				exDataMap.put(LocationEumDef.EXT_CHARGING_MODE, LocationEumDef.EXT_CHARGING_MODE_0);
			}
			//充电状态
			Integer powerStatus = parseIntFromBytes(data, 0, 1);
			if (powerStatus != null) {
				exDataMap.put(LocationEumDef.EXT_TERMINAL_CHARGING_STATUS, String.valueOf((powerStatus & 0x04) >> 2));
			}
			//电量百分比
			Integer power = parseIntFromBytes(data, 3, 1);
			if (power != null) {
				exDataMap.put(LocationEumDef.Ext_Power_Percent, String.valueOf(power));
			}
		}
		msg.setExDataMap(exDataMap);
		return msg;
	}

	private Integer getG21LInputLineStatus(int ioStatusBytes, Integer line) {
		Integer status = null;
		if (line==1){
			// input1
			status = BitOperator.getBitAt(ioStatusBytes, 0);
		} else if (line == 2) {
			// input2
			status = BitOperator.getBitAt(ioStatusBytes, 1);
		} else if (line == 3) {
			//input3
			status = BitOperator.getBitAt(ioStatusBytes, 2);
		}
		return status;
	}

	private Map<String, String> getS208ConsumeSwitchSignal(String imei) {
		String consumeSwitchSignal = terminalService.getConsumeSwitchSignal(imei);
		if (StringUtil.isBlank(consumeSwitchSignal)) {
			return null;
		}
		Map<String, String> consumeSwitches = new HashMap<>();
		String[] lines = consumeSwitchSignal.split(",");
		for (String line : lines) {
			String[] consumeSwitch = line.split(":");
			consumeSwitches.put(consumeSwitch[0], consumeSwitch[1]);
		}
		return consumeSwitches;
	}

	/**
	 * 解析状态扩展包 0xB3
	 * @param packageData
	 * @return
	 */
	public StatusMsg heartBeatToStatusMsgEXB3(PackageData packageData) {
		/*
			data：
			6E 									—— 包长
			B3  								—— 协议号
			18 07 12 09 31 1C  					—— 日期时间（每个字节转十进制后，按：年 月 日 时 分 秒）
			00 00  								—— I/O检测（本次先不解析）
			08									—— 蓝牙（子）标签数量
			FE 97 70 15 35 12 0A 6C 00 00 5A 	—— 蓝牙（子）标签1
			FE 97 70 09 74 71 0A 28 00 00 50 	—— 蓝牙（子）标签2
			FE 97 70 01 29 82 09 D0 00 00 5A 	—— 蓝牙（子）标签3
			FE 97 80 00 14 97 09 9E 00 00 50 	—— 蓝牙（子）标签4
			FE 97 70 15 31 14 09 D0 00 00 5A 	—— 蓝牙（子）标签5
			FE 97 70 03 72 85 09 D6 15 E0 0A 	—— 蓝牙（子）标签6
			FE 97 18 23 05 58 0A 3D 00 00 64 	—— 蓝牙（子）标签7
			FE 97 70 08 85 78 0A 0F 00 00 64 	—— 蓝牙（子）标签8
			00 									—— 油量1百分比（本次先不解析）
			00 									—— 油量2百分比（本次先不解析）
			00 00 00 00 						—— 重量（本次先不解析）
			01 01 								—— 预留位，固定0x01 0x01
			00 05 								—— 序列号
			BC ED								—— 错误校验
		 */
		StatusMsg msg = new StatusMsg();
		try {
			byte[] data = packageData.getMsgBodyBytes();
			String imei = packageData.getSession().getImei();
			msg.setPkgData(packageData);
			msg.setImei(imei);
			// 获取时间
			String pointDt = this.parseGT06DateString(data);
			// 中间的I/O检测位暂不解析
			int blueToothCount = parseIntFromBytes(data, 8, 1);
			int baseIndex = 9;
			Map<String, String> exDataMap = new HashMap<>();
			exDataMap.put(LocationEumDef.EXT_POINT_DATE_BLUETOOTH, pointDt);
			for (int i = 0; i < blueToothCount; i++) {
				// 蓝牙标签id
				String blueToothId = parseGt06BlueToothId(data, baseIndex, 6).toUpperCase();
				// 蓝牙温度（100倍）
				Integer temperature = parseGt06Temperature(data, baseIndex + 6, 2);
				// 蓝牙湿度（100倍）
				Integer humidity = parseGt06Humidity(data, baseIndex + 8, 2);
				// 蓝牙电量百分比
				Integer power = parseIntFromBytes(data, baseIndex + 10, 1);
				exDataMap.put(LocationEumDef.Ext_Bluetooth_Tag + blueToothId, temperature + "," + humidity + "," + power);
				baseIndex += 11;
			}
			// 中间的油量、重量暂不解析
			msg.setExDataMap(exDataMap);
			return msg;
		} catch (Exception e) {
			log.error("imei:{}, 解析状态扩展包失败",e);
			return msg;
		}
	}

	/**
	 * 解析蓝牙标签的时间
	 */
	protected String parseGT06DateString(byte[] bytes) {
		int year = 2000 + bytes[0];
		int month = bytes[1];
		int day = bytes[2];
		int hour = bytes[3];
		int minute = bytes[4];
		int second = bytes[5];

		// 创建LocalDateTime对象
		LocalDateTime dateTime = LocalDateTime.of(year, month, day, hour, minute, second);

		// 格式化日期时间
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
		return dateTime.format(formatter);
	}

	/**
	 * 解析蓝牙标签id（按实际十六进制数值排列即可）
	 * @param data 数据主题
	 * @param startIndex 获取起始索引
	 * @param len 获取长度
	 * @return 蓝牙标签id
	 */
	private String parseGt06BlueToothId(byte[] data, int startIndex, int len) {
		byte[] tmp = new byte[len];
		System.arraycopy(data, startIndex, tmp, 0, len);
		// 将字节数组转化为16进制，并获取16进制拼接的字符串
		return BitOperator.bytesToHexString(tmp);
	}

	/**
	 * 解析蓝牙标签温度
	 * 温度单位:摄氏度
	 * 转换方法: bit15为温度符号（0：+  1：-）
	 * bit0-bit14为温度值(为真实值的100倍,0x8BD1：-30.25摄氏度)
	 * @param data
	 * @param startIndex
	 * @param len
	 * @return
	 */
	private Integer parseGt06Temperature(byte[] data, int startIndex, int len) {
		byte[] tmp = new byte[len];
		System.arraycopy(data, startIndex, tmp, 0, len);
		// 提取第15位作为符号位
		int bit15 = BitOperator.getBitAt(tmp, 15);
		// 将第15位转化为0后获取int
		int temperature = BitOperator.getBitRange(tmp, 0, len * 8 - 2);
		if (bit15 == 1) {
			temperature = -temperature;
		}
		return temperature;
	}

	/**
	 * 解析蓝牙标签湿度
	 * 湿度,单位：百分比相对湿度（%RH）。范围为0-100
	 * 转换方法：为真实值的100倍，如0x1AF0：68.96%
	 * @param data
	 * @param startIndex
	 * @param len
	 * @return
	 */
	private Integer parseGt06Humidity(byte[] data, int startIndex, int len) {
		byte[] tmp = new byte[len];
		System.arraycopy(data, startIndex, tmp, 0, len);
		return BitOperator.parseIntFromBytes(tmp, 0, len);
	}

	/**解析报警包 将报警包合并在定位类里面*/
	public LocationMsg alarmToLocAlarmMsg(PackageData packageData) {
		byte[] data = packageData.getMsgBodyBytes();
		String imei = packageData.getSession().getImei();
		int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
		LocationMsg msg = new LocationMsg();
		msg.setMachineTypdId(machineTypeId);
		//日期时间;
		if (PacketAlarm.machineTypeSet.contains(machineTypeId)) { //UTC+0时区
			msg.setDateTime(DateTimeUtil.UTCStringToDateTime(parseGT06DateString(data, 0)).getTime());
		}else {
			msg.setDateTime(DateTimeUtil.stringToDateTime(parseGT06DateString(data, 0)).getTime());
		}
		msg.setDateTime(DateTimeUtil.fixGpsTimeReset(msg.getDateTime()));
		//gps卫星个数
		if (MachineTypeEnum.S16L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S420L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LA.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G416.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G417.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LB.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LD.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LX.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LZ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LP.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LQ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LA.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LB.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LD.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LX.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LZ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LP.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LQ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD11.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD12.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD15.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD17.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD18.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.TR11.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.W20L.equalByMachineId(machineTypeId)
		) {
			msg.setGpsCnt(BitOperator.getBitRange(parseIntFromBytes(data, 6, 1), 0, 4));
		} else {
			msg.setGpsCnt(parseIntFromBytes(data, 6, 1));
		}
		//速度
		msg.setSpeed(parseIntFromBytes(data, 15, 1));
		//方向
		msg.setDirection(parseIntFromBytes(data, 16, 2) & 0x3ff);
		//定位状态
		msg.setPointed((parseIntFromBytes(data, 16, 2) & 0x1000)!= 0);
		//纬度保留6位小数
		if ((parseIntFromBytes(data, 16, 2) & 0x400) ==0) {
			msg.setLat(-Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 7, 4))*1.0)/(30000 *60), 6)));
		}else {
			msg.setLat(Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 7, 4))*1.0)/(30000 *60), 6)));
		}
		//经度 保留6位小数
		if ((parseIntFromBytes(data, 16, 2) & 0x800) ==0) {
			msg.setLon(Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 11, 4))*1.0)/(30000 *60), 6)));
		}else {
			msg.setLon(-Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 11, 4))*1.0)/(30000 *60), 6)));
		}
//		//总包长
		int pkgLength = packageData.getOriginalBytes().length;
		msg.setPackageData(packageData);
		msg.setImei(packageData.getSession().getImei());

		return parseAlarmMsg(machineTypeId,pkgLength,msg,data);
	}

	private LocationMsg parseAlarmMsg(int machineTypeId,Integer pkgLength,LocationMsg msg,byte[] data) {
		String imei = msg.getImei();
		if (MachineTypeEnum.W20L.equalByMachineId(machineTypeId)){
			return 	parseAlarmMsgW20L(machineTypeId,pkgLength,msg,data);
		}
		if (MachineTypeEnum.S06A.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.DWS02.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S106.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.R31.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.WE31.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.R31L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.R31L6X.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S112B.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.R11.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.R11S.equalByMachineId(machineTypeId)) {
			//状态信息
			int status = parseIntFromBytes(data, 26, 1);
			int alarmExdata = parseIntFromBytes(data, 30, 1);
			msg.getStatuSet().add(PositionStatus.STATUS_UNLOCK);
			if (BitOperator.getBitAt(status, 0)==1) {
				msg.getStatuSet().add(PositionStatus.STATUS_LOCK);
			}
			//acc on 1（R11-S无acc）
			if (!MachineTypeEnum.R11S.equalByMachineId(machineTypeId)) {
				msg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Ext_Acc_Off + "");
				if (BitOperator.getBitAt(status, 1) == 1) {
					msg.getStatuSet().add(PositionStatus.STATUS_ACCON);
					msg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Acc_On_Stop + "");
				}
			}
			//未充电0
			if(BitOperator.getBitAt(status, 2)==0) {
				msg.getStatuSet().add(PositionStatus.STATUS_POWEROFF);
			}

			if (MachineTypeEnum.S106.equalByMachineId(machineTypeId)){
				Integer alarmCode = PacketAlarm.s106AlarmEXMap.get(alarmExdata);
				log.info("s106报警,imei:{},alarmCode={},alarmExdata={}", msg.getImei(),alarmCode, alarmExdata);
				if (alarmCode!=null) {
					msg.getAlarmTypes().add(alarmCode);
				}
			} else if (MachineTypeEnum.R31L6X.equalByMachineId(machineTypeId)) {
				Integer alarmCode = PacketAlarm.alarmR31L6XTypeMap.get(alarmExdata);
				if (alarmCode != null) {
					msg.getAlarmTypes().add(alarmCode);
				}
			} else {
				//S106去掉终端信息的报警位判断
				Integer bitAlarmType = PacketAlarm.bitAlarmMap.get((status >> 3) & 0x7);
				if (bitAlarmType!=null) {
					msg.getAlarmTypes().add(bitAlarmType);
				}
				if (msg.getAlarmTypes().size() ==0) {
					Integer alarmCode = PacketAlarm.alarmTypeMap.get(alarmExdata & 0x7);
					log.debug("alarmCode={},value={}", alarmCode, alarmExdata & 0x7);
					if (alarmCode!=null) {
						msg.getAlarmTypes().add(alarmCode);
					}
				}
			}

			//油电断开0
			if (BitOperator.getBitAt(status, 7)==0) {
				msg.getStatuSet().add(PositionStatus.STATUS_OILOFF);
			}
			//R31处理AC/车门报警
			if (MachineTypeEnum.R31.equalByMachineId(machineTypeId)){
				Integer alarmType = PacketAlarm.alarmR31TypeMap.get(alarmExdata);
				if (Objects.equals(alarmType, AlarmTypeConstant.ALARM_TYPE_DOOR_CLOSE)) {
					Map<String, String> map = getR12LEConsumeSwitchSignal(imei);
					String val = MapUtils.isNotEmpty(map) ? map.get(RedisConstant.CONSUME_SWITCH_SIGNAL_LINE1) : RedisConstant.CONSUME_SWITCH_SIGNAL_DOOR;
					msg.getExData().put(val, "0");
				} else if (Objects.equals(alarmType, AlarmTypeConstant.ALARM_TYPE_DOOR_OPEN)) {
					Map<String, String> map = getR12LEConsumeSwitchSignal(imei);
					String val = MapUtils.isNotEmpty(map) ? map.get(RedisConstant.CONSUME_SWITCH_SIGNAL_LINE1) : RedisConstant.CONSUME_SWITCH_SIGNAL_DOOR;
					msg.getExData().put(val, "1");
				}else if (Objects.equals(alarmType, AlarmTypeConstant.ALARM_TYPE_AC_OFF)){
					Map<String, String> map = getR12LEConsumeSwitchSignal(imei);
					String val = MapUtils.isNotEmpty(map) ? map.get(RedisConstant.CONSUME_SWITCH_SIGNAL_LINE1) : RedisConstant.CONSUME_SWITCH_SIGNAL_AC;
					msg.getExData().put(val, "0");
				}else if (Objects.equals(alarmType, AlarmTypeConstant.ALARM_TYPE_AC_ON)){
					Map<String, String> map = getR12LEConsumeSwitchSignal(imei);
					String val = MapUtils.isNotEmpty(map) ? map.get(RedisConstant.CONSUME_SWITCH_SIGNAL_LINE1) : RedisConstant.CONSUME_SWITCH_SIGNAL_AC;
					msg.getExData().put(val, "1");
				}
			}

			log.debug("status={},alarmExdata={}", status,alarmExdata);
			return msg;
		}else if (MachineTypeEnum.S5E.equalByMachineId(machineTypeId)
				||MachineTypeEnum.S5L.equalByMachineId(machineTypeId)
				||MachineTypeEnum.DWS04AD.equalByMachineId(machineTypeId)
				||MachineTypeEnum.DWS04SPY.equalByMachineId(machineTypeId)
		) {//S5E S5L DWS04AD DWS04SPY
			int status = parseIntFromBytes(data, 26, 1);
			int alarmExdata = parseIntFromBytes(data, 30, 1);
			msg.getStatuSet().add(PositionStatus.STATUS_UNLOCK);
			if (BitOperator.getBitAt(status, 0)==1) {
				msg.getStatuSet().add(PositionStatus.STATUS_LOCK);
			}
			//acc on 1
			msg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Ext_Acc_Off+"");
			if(BitOperator.getBitAt(status, 1)==1) {
				msg.getStatuSet().add(PositionStatus.STATUS_ACCON);
				msg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Acc_On_Stop+"");
			}
			//未充电0
			if(BitOperator.getBitAt(status, 2)==0) {
				msg.getStatuSet().add(PositionStatus.STATUS_POWEROFF);
			}
			Integer bitAlarmType = PacketAlarm.bitAlarmMap.get((status >> 3) & 0x7);
			if (bitAlarmType!=null) {
				msg.getAlarmTypes().add(bitAlarmType);
			}
			//油电断开0
			if (BitOperator.getBitAt(status, 7)==0) {
				msg.getStatuSet().add(PositionStatus.STATUS_OILOFF);
			}

			Integer alarmCode = PacketAlarm.alarmS5ELTypeMap.get(alarmExdata);
			if (alarmCode!=null) {
				msg.getAlarmTypes().add(alarmCode);
			}

			if (MachineTypeEnum.S5L.equalByMachineId(machineTypeId) || MachineTypeEnum.W20L.equalByMachineId(machineTypeId)) {
				//终端信息解析
				byte[] terMsg = getByteRange(data, 26, 5);
				//终端信息
				msg.setTerInfo(getByteRange(data, 26, 1));
				msg.setPower(parseIntFromBytes(terMsg, 1, 2)*10);
				msg.setGsmLevel(parseIntFromBytes(terMsg, 3, 1));
				//解析电压
				msg.getExData().put(LocationEumDef.Ext_Voltage, msg.getPower()+"");
				//解析油量电阻
				msg.setResistance(parseIntFromBytes(data, 31, 2));
				msg.getExData().put(LocationEumDef.Ext_Resistance, msg.getResistance()+"");
				//解析温度
				int temperature = parseIntFromBytes(data, 33, 1);
				if (temperature != 0xFF) { //0xFF表示为空
					int sign = BitOperator.getBitAt(data[33], 7);
					int t = BitOperator.getBitRange(data[33], 0, 6);
					msg.getExData().put(LocationEumDef.Ext_Temperature, (sign==1?-t:t)+"");
				}
			}
			return msg;

		} else if (MachineTypeEnum.S16L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S420L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LA.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G416.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G417.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LB.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LD.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LX.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LZ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LP.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LQ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LA.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LB.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LD.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LX.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LZ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LP.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LQ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD11.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD12.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD15.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD17.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD18.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.TR11.equalByMachineId(machineTypeId)) {
			int terInfo = parseIntFromBytes(data, 27, 1);
			int alarmCode = parseIntFromBytes(data, 30, 1);

			if (BitOperator.getBitAt(getByteRange(data, 19, 2), 15) == 1) {
				if (msg.getPackageData().getMsgHeader().getMsgId() == PackageConstant.CMD_ALARM_A3) {
					terInfo = parseIntFromBytes(data, 35, 1);
					alarmCode = parseIntFromBytes(data, 38, 1);
				} else {
					terInfo = parseIntFromBytes(data, 28, 1);
					alarmCode = parseIntFromBytes(data, 31, 1);
				}
			} else {
				if (msg.getPackageData().getMsgHeader().getMsgId() == PackageConstant.CMD_ALARM_A3) {
					terInfo = parseIntFromBytes(data, 34, 1);
					alarmCode = parseIntFromBytes(data, 37, 1);
				}
			}
			Integer alarmType = null;
			if (MachineTypeEnum.S16L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.S16LP.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.S16LQ.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.S420L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.S16LD.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.F16L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.F16LA.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.F16LB.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.F16LD.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.F16LX.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.F16LZ.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.F16LP.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.F16LQ.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.CD15.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.CD17.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.CD18.equalByMachineId(machineTypeId)) {
				alarmType = PacketAlarm.alarmS16LTypeMap.get(alarmCode);
			} else if (MachineTypeEnum.TR11.equalByMachineId(machineTypeId)) {
				int lbsLength = parseIntFromBytes(data, 18, 1);
				if (Objects.equals(lbsLength, 9)) {
					terInfo = parseIntFromBytes(data, 28, 1);
					alarmCode = parseIntFromBytes(data, 31, 1);
				}
				alarmType = PacketAlarm.alarmTR11TypeMap.get(alarmCode);
			} else {//S16LA和S16LB没有光感报警
				alarmType = PacketAlarm.alarmS16LATypeMap.get(alarmCode);
			}
			if (alarmType != null) {
				msg.getAlarmTypes().add(alarmType);
			}
			msg.getStatuSet().add(PositionStatus.STATUS_UNLOCK);
			if (BitOperator.getBitAt(terInfo, 0) == 1) {
				msg.getStatuSet().add(PositionStatus.STATUS_LOCK);
			}
			if (!MachineTypeEnum.TR11.equalByMachineId(machineTypeId)){
				if (BitOperator.getBitAt(terInfo, 2) == 1) {
					msg.getExData().put(LocationEumDef.EXT_TERMINAL_CHARGING_STATUS, LocationEumDef.EXT_TERMINAL_CHARGING_STATUS_CHARGING);
				} else {
					msg.getExData().put(LocationEumDef.EXT_TERMINAL_CHARGING_STATUS, LocationEumDef.EXT_TERMINAL_CHARGING_STATUS_NOT_CHARGING);
				}
			}
			return msg;
		} else if (MachineTypeEnum.W18L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.W18LC.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.W18LE.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.C2.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S11L.equalByMachineId(machineTypeId)) {
			// 状态信息
			int terInfo = parseIntFromBytes(data, 28, 1);
			int bitAlarmCode = BitOperator.getBitRange(terInfo, 3, 5);
			Integer statusType = PacketAlarm.bitW18LAlarmEXMap.get(bitAlarmCode);
			if (Objects.nonNull(statusType)) {
				// 暂不解析
			}
			int alarmCode = parseIntFromBytes(data, 31, 1);
			Integer alarmType = PacketAlarm.alarmW18LTypeMap.get(alarmCode);
			if (!Objects.isNull(alarmType)) {
				msg.getAlarmTypes().add(alarmType);
			}
			return msg;
		} else if (MachineTypeEnum._4G17H.equalByMachineId(machineTypeId) ||
				MachineTypeEnum.G02H.equalByMachineId(machineTypeId)) {
			int status = parseIntFromBytes(data, 26, 1);
			int alarmCode = parseIntFromBytes(data, 30, 1);
			Integer alarmType = PacketAlarm.alarm4G17HTypeMap.get(alarmCode);
			msg.getAlarmTypes().add(alarmType);
			return msg;
		}  else if (MachineTypeEnum.G05A.equalByMachineId(machineTypeId) ||
				MachineTypeEnum._4G107.equalByMachineId(machineTypeId)){
			// 低电报警
			if ((parseIntFromBytes(data, 29, 1) & 0x18)!= 0){
				msg.getAlarmTypes().add(AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
			}
			int alarmCode = parseIntFromBytes(data, 32, 1);
			Integer alarmType = PacketAlarm.alarmG05ATypeMap.get(alarmCode);
			msg.getAlarmTypes().add(alarmType);
			return msg;
		} else {
			if (pkgLength ==79) {
				byte[] terMsg = getByteRange(data, 64, 4);
				//状态信息
				int status = parseIntFromBytes(terMsg, 0, 1);
				int alarmCoedEX = parseIntFromBytes(terMsg, 3, 1);
				int lang = parseIntFromBytes(data, 68, 1);
				msg.getStatuSet().add(PositionStatus.STATUS_UNLOCK);
				if (BitOperator.getBitAt(status, 0)==1) {
					msg.getStatuSet().add(PositionStatus.STATUS_LOCK);
				}
				//acc on 1,S708无acc
				if (!MachineTypeEnum.S708.equalByMachineId(machineTypeId)) {
					msg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Ext_Acc_Off+"");
					if(BitOperator.getBitAt(status, 1)==1) {
						msg.getStatuSet().add(PositionStatus.STATUS_ACCON);
						msg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Acc_On_Stop+"");
					}
				}
				//未充电0
				if(BitOperator.getBitAt(status, 2)==0) {
					msg.getStatuSet().add(PositionStatus.STATUS_POWEROFF);
				}
				if (lang == PackageConstant.CMD_LANG_81 || lang == PackageConstant.CMD_LANG_82) { //语言是高位时才去报警数据
					Integer alarmType = PacketAlarm.alarm79EXMap.get(alarmCoedEX);
					if (alarmType!=null) {
						msg.getAlarmTypes().add(alarmType);
					}
				}else {
					Integer bitAlarmType = PacketAlarm.bitAlarmEXMap.get((status >> 3) & 0x7);
					if (bitAlarmType!=null) {
						msg.getAlarmTypes().add(bitAlarmType);
					}
				}
				return msg;
			} else if (MachineTypeEnum._4G28.equalByMachineId(machineTypeId) ||
					MachineTypeEnum.GX02.equalByMachineId(machineTypeId)) {
				Integer alarmCode = parseIntFromBytes(data, 30, 1);
				Integer alarmType = PacketAlarm.bitAlarmXyrMap.get(alarmCode);
				if (alarmType!=null) {
					msg.getAlarmTypes().add(alarmType);
				}
				return msg;
			} else {
				//状态信息
				int terInfo = parseIntFromBytes(data, 27, 1);
				int alarmCode = parseIntFromBytes(data, 30, 1);
				if (MachineTypeEnum.S102AD.equalByMachineId(machineTypeId)) {
					if ((terInfo & 0x04) != 0) {
						//获取电压
						Integer vol = parseIntFromBytes(data, 28, 2) * 10;
						msg.getExData().put(LocationEumDef.Ext_Voltage, vol + "");
					} else {
						msg.getExData().put(LocationEumDef.Ext_Voltage, "0");
					}

					//报警位顺延一位
					alarmCode = parseIntFromBytes(data, 31, 1);
				}

				int bitAlarmCode = BitOperator.getBitRange(terInfo, 3, 5);
				if (MachineTypeEnum.R12LE.equalByMachineId(machineTypeId)
						||MachineTypeEnum.R12LF.equalByMachineId(machineTypeId)
						||MachineTypeEnum.R12LS.equalByMachineId(machineTypeId)
						||MachineTypeEnum.D13L.equalByMachineId(machineTypeId)
						||MachineTypeEnum.R12LD.equalByMachineId(machineTypeId)
						||MachineTypeEnum.G11L.equalByMachineId(machineTypeId)
						||MachineTypeEnum.G11LSE.equalByMachineId(machineTypeId)
						||MachineTypeEnum.G21L.equalByMachineId(machineTypeId)
						||MachineTypeEnum.D21L.equalByMachineId(machineTypeId)
						||MachineTypeEnum.D20.equalByMachineId(machineTypeId)
						||MachineTypeEnum.G30L.equalByMachineId(machineTypeId)) {
					Integer alarmType = PacketAlarm.bitAlarmR12LEMap.get(bitAlarmCode);
					if (Objects.nonNull(alarmType)) {
						// 车门/AC开关告警由报警位上报，终端信息只解析开关状态。
						// 设备安装时检测线可以用于检测车门状态或者AC状态，平台按配置解析。
						if (Objects.equals(alarmType, AlarmTypeConstant.ALARM_TYPE_DOOR_CLOSE)) {
							Map<String, String> map = getR12LEConsumeSwitchSignal(imei);
							String val = MapUtils.isNotEmpty(map) ? map.get(RedisConstant.CONSUME_SWITCH_SIGNAL_LINE1) : RedisConstant.CONSUME_SWITCH_SIGNAL_DOOR;
							msg.getExData().put(val, "0");
						} else if (Objects.equals(alarmType, AlarmTypeConstant.ALARM_TYPE_DOOR_OPEN)) {
							Map<String, String> map = getR12LEConsumeSwitchSignal(imei);
							String val = MapUtils.isNotEmpty(map) ? map.get(RedisConstant.CONSUME_SWITCH_SIGNAL_LINE1) : RedisConstant.CONSUME_SWITCH_SIGNAL_DOOR;
							msg.getExData().put(val, "1");
						} else {
							msg.getAlarmTypes().add(alarmType);
						}
					}
				} else if (!MachineTypeEnum.S102A.equalByMachineId(machineTypeId)
						&& !MachineTypeEnum.EV02.equalByMachineId(machineTypeId)
						&& !MachineTypeEnum.S102AD.equalByMachineId(machineTypeId)
						&& !MachineTypeEnum.W15LE.equalByMachineId(machineTypeId)) {
					Integer alarmType = PacketAlarm.bitAlarmOtherMap.get(bitAlarmCode);
					if (alarmType != null) {
						msg.getAlarmTypes().add(alarmType);
					}
				}
				if (MachineTypeEnum.S102A.equalByMachineId(machineTypeId)||
						MachineTypeEnum.EV02.equalByMachineId(machineTypeId)||
						MachineTypeEnum.S11.equalByMachineId(machineTypeId)||
						MachineTypeEnum.S708.equalByMachineId(machineTypeId)||
						MachineTypeEnum.S102T.equalByMachineId(machineTypeId)||
						MachineTypeEnum.S102AD.equalByMachineId(machineTypeId)) {//兼容S708，S102A，EV02，S11，S102T，S102A-D的报警包
					Integer alarmType = PacketAlarm.alarmS102ATypeMap.get(alarmCode);
					if (alarmType!=null) {
						msg.getAlarmTypes().add(alarmType);
					}
					if (BitOperator.getBitAt(terInfo, 0)==1) {
						msg.getStatuSet().add(PositionStatus.STATUS_LOCK);
					}else {
						msg.getStatuSet().add(PositionStatus.STATUS_UNLOCK);
					}
					//acc,S708需过滤acc状态
					if (!MachineTypeEnum.S708.equalByMachineId(machineTypeId)) {
						msg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Ext_Acc_Off+"");
						if (BitOperator.getBitAt(terInfo, 1)==1) {
							msg.getStatuSet().add(PositionStatus.STATUS_ACCON);
							msg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Acc_On_Stop+"");
						}
					}
					//未充电
					if (BitOperator.getBitAt(terInfo, 2)==0) {
						msg.getStatuSet().add(PositionStatus.STATUS_POWEROFF);
					}

				} else if (MachineTypeEnum.W15LE.equalByMachineId(machineTypeId)) {
					Integer alarmType = PacketAlarm.alarmW15LETypeMap.get(alarmCode);
					if (alarmType != null) {
						msg.getAlarmTypes().add(alarmType);
					}
					if (BitOperator.getBitAt(terInfo, 0) == 1) {
						msg.getStatuSet().add(PositionStatus.STATUS_LOCK);
					} else {
						msg.getStatuSet().add(PositionStatus.STATUS_UNLOCK);
					}
					msg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Ext_Acc_Off + "");
					if (BitOperator.getBitAt(terInfo, 1) == 1) {
						msg.getStatuSet().add(PositionStatus.STATUS_ACCON);
						msg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Acc_On_Stop + "");
					}
					//未充电
					if (BitOperator.getBitAt(terInfo, 2) == 0) {
						msg.getStatuSet().add(PositionStatus.STATUS_POWEROFF);
					}
				} else if (MachineTypeEnum.ET300.equalByMachineId(machineTypeId)) {
					Integer alarmType = PacketAlarm.alarmET300TypeMap.get(alarmCode);
					if (alarmType!=null) {
						msg.getAlarmTypes().add(alarmType);
					}
					msg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Ext_Acc_Off+"");
					if ((terInfo & 0x2)!=0) {
						msg.getStatuSet().add(PositionStatus.STATUS_ACCON);
						msg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Acc_On_Stop+"");
					}else if ((terInfo & 0x4)==0) {
						msg.getStatuSet().add(PositionStatus.STATUS_POWEROFF);
					}else if ((terInfo & 0x80)!=0) {
						msg.getStatuSet().add(PositionStatus.STATUS_OILOFF);
					}
					return msg;
				} else if (MachineTypeEnum.S309.equalByMachineId(machineTypeId)) {
					int alarms = BitOperator.getBitRange(terInfo, 2, 5);
					Integer alarmType = PacketAlarm.alarmS309TypeMap.get(alarms);
					if (alarmType != null) {
						msg.getAlarmTypes().add(alarmType);
					}
					return msg;
				} else if (MachineTypeEnum.S309L.equalByMachineId(machineTypeId)) {
					int alarms = BitOperator.getBitRange(terInfo, 2, 5);
					Integer alarmType = PacketAlarm.alarmS309LTypeMap.get(alarms);
					if (alarmType != null) {
						msg.getAlarmTypes().add(alarmType);
					}
					return msg;
				} else {
					Integer alarmType;
					if (MachineTypeEnum.GT800.equalByMachineId(machineTypeId)) {
						alarmType = PacketAlarm.alarmGT800TypeMap.get(alarmCode);
					} else if (MachineTypeEnum.S116M.equalByMachineId(machineTypeId)) {
						// S116M 驾驶行为
						alarmType = PacketAlarm.alarmS116MTypeMap.get(alarmCode);
					} else if (MachineTypeEnum.R16.equalByMachineId(machineTypeId)
							|| MachineTypeEnum.WE16.equalByMachineId(machineTypeId)) {
						// R16 驾驶行为
						alarmType = PacketAlarm.alarmR16TypeMap.get(alarmCode);
					} else if (MachineTypeEnum.NT20.equalByMachineId(machineTypeId)) {
						// NT20 驾驶行为
						alarmType = PacketAlarm.alarmNT20TypeMap.get(alarmCode);
					} else if (MachineTypeEnum.R12LE.equalByMachineId(machineTypeId)
							|| MachineTypeEnum.R12LFB.equalByMachineId(machineTypeId)
							|| MachineTypeEnum.D10.equalByMachineId(machineTypeId)
							|| MachineTypeEnum.D11L.equalByMachineId(machineTypeId)
							|| MachineTypeEnum.R12LF.equalByMachineId(machineTypeId)
							|| MachineTypeEnum.R12LS.equalByMachineId(machineTypeId)
							|| MachineTypeEnum.D13L.equalByMachineId(machineTypeId)
							|| MachineTypeEnum.R12LD.equalByMachineId(machineTypeId)
							|| MachineTypeEnum.D11.equalByMachineId(machineTypeId)
							|| MachineTypeEnum.D21.equalByMachineId(machineTypeId)
							|| MachineTypeEnum.D21L.equalByMachineId(machineTypeId)
							|| MachineTypeEnum.D20.equalByMachineId(machineTypeId)
							|| MachineTypeEnum.G10L.equalByMachineId(machineTypeId)
							|| MachineTypeEnum.G20L.equalByMachineId(machineTypeId)
							|| MachineTypeEnum.G30L.equalByMachineId(machineTypeId)) {
						alarmType = PacketAlarm.alarmR12LETypeMap.get(alarmCode);
					} else if (MachineTypeEnum.G11L.equalByMachineId(machineTypeId)
							|| MachineTypeEnum.G21L.equalByMachineId(machineTypeId)
							|| MachineTypeEnum.G11LSE.equalByMachineId(machineTypeId)) {
						alarmType = PacketAlarm.alarmG11LTypeMap.get(alarmCode);
					} else {
						alarmType = PacketAlarm.alarmOtherTypeMap.get(alarmCode);
					}

					if (alarmType != null) {
						msg.getAlarmTypes().add(alarmType);
					}

					if (BitOperator.getBitAt(terInfo, 0)==1) {
						msg.getStatuSet().add(PositionStatus.STATUS_LOCK);
					}else {
						msg.getStatuSet().add(PositionStatus.STATUS_UNLOCK);
					}
					//acc
					if (!MachineTypeEnum.S102.equalByMachineId(machineTypeId)) {
						msg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Ext_Acc_Off+"");
						if (BitOperator.getBitAt(terInfo, 1)==1) {
							msg.getStatuSet().add(PositionStatus.STATUS_ACCON);
							msg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Acc_On_Stop+"");
						}
					}
					//未充电
					if (BitOperator.getBitAt(terInfo, 2)==0) {
						msg.getStatuSet().add(PositionStatus.STATUS_POWEROFF);
					}

				}
				return msg;
			}
		}
	}


	private LocationMsg parseAlarmMsgW20L(int machineTypeId,Integer pkgLength,LocationMsg msg,byte[] data) {
		if (MachineTypeEnum.W20L.equalByMachineId(machineTypeId)
		) {
			//状态信息
			int status = parseIntFromBytes(data, 27, 1);
			int alarmExdata = parseIntFromBytes(data, 30, 1);
			msg.getStatuSet().add(PositionStatus.STATUS_UNLOCK);
			if (BitOperator.getBitAt(status, 0) == 1) {
				msg.getStatuSet().add(PositionStatus.STATUS_LOCK);
			}

			msg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Ext_Acc_Off + "");
			if (BitOperator.getBitAt(status, 1) == 1) {
				msg.getStatuSet().add(PositionStatus.STATUS_ACCON);
				msg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Acc_On_Stop + "");
			}
			Integer alarmCode = PacketAlarm.alarmW20LTypeMap.get(alarmExdata);
			if (alarmCode!=null) {
				msg.getAlarmTypes().add(alarmCode);
			}
		}
		return msg;
	}



		/**
         * S106报警判断
         */
	private void checkS106Alarm(int machineTypeId, LocationMsg msg, int status, int alarmExdata) {
		if (MachineTypeEnum.S106.equalByMachineId(machineTypeId)){
			//S106新增报警类型判断，取第31位
			Integer alarmCode = PacketAlarm.s106AlarmEXMap.get(alarmExdata);
			log.info("s106报警,imei:{},alarmCode={},alarmExdata={}", msg.getImei(),alarmCode, alarmExdata);
			if (alarmCode!=null) {
				msg.getAlarmTypes().add(alarmCode);
			}
		}else {
			//S106去掉终端信息的报警位判断
			Integer bitAlarmType = PacketAlarm.bitAlarmMap.get((status >> 3) & 0x7);
			if (bitAlarmType!=null) {
				msg.getAlarmTypes().add(bitAlarmType);
			}
			if (msg.getAlarmTypes().size() ==0) {
				Integer alarmCode = PacketAlarm.alarmTypeMap.get(alarmExdata & 0x7);
				log.debug("alarmCode={},value={}", alarmCode, alarmExdata & 0x7);
				if (alarmCode!=null) {
					msg.getAlarmTypes().add(alarmCode);
				}
			}
		}
	}

	/**解析录音包 以[0x79 0x79]开头的 协议号为0x8D */
	public VoiceMsg toTerminalVoceMsg8D(PackageData packageData) {
		VoiceMsg voice = new VoiceMsg();
		voice.setPackageData(packageData);
		byte[] data = packageData.getMsgBodyBytes();
		//录音包序列号
		int voiceSeqId = parseIntFromBytes(data, 6, 1);
		//获取总包数
		int pkgCnt = parseIntFromBytes(data, 5, 1);
		voice.setPackageCount(pkgCnt);
		voice.setVoiceSeqId(voiceSeqId);
		/**包长度*/
		int len = parseIntFromBytes(data, 7, 2);
		byte[] tmp = new byte[len];
		System.arraycopy(data, 9, tmp, 0, len);
		voice.setVoiceContent(tmp);
		return voice;

	}

	/**解析录音包 以[0x79 0x79]开头的 协议号为0x8D */
	public VoiceMsg toTerminalVoceMsg8F(PackageData packageData) {
		VoiceMsg voice = new VoiceMsg();
		voice.setPackageData(packageData);
		byte[] data = packageData.getMsgBodyBytes();
		//录音包序列号
		int voiceSeqId = parseIntFromBytes(data, 7, 2);
		//获取总包数
		int pkgCnt = parseIntFromBytes(data, 5, 2);
		voice.setPackageCount(pkgCnt);
		voice.setVoiceSeqId(voiceSeqId);
		/**包长度*/
		int len = parseIntFromBytes(data, 9, 2);
		byte[] tmp = new byte[len];
		System.arraycopy(data, 11, tmp, 0, len);
		voice.setVoiceContent(tmp);
		return voice;

	}

	//上传分包数
	/**解析录音包 以[0x78 0x78]开头  协议号：0x31*/
	public VoiceMsg toTerminalVoicePkgCntPkg(PackageData packageData) {
		VoiceMsg voice = new VoiceMsg();
		byte[] data = packageData.getMsgBodyBytes();
		int pkgCnt = parseIntFromBytes(data, 29, 2);
		voice.setPackageCount(pkgCnt);
		return 	voice;
	}
	/**上传分包，协议号：0x32*/
	public VoiceMsg toTerMinalVoicePkg(PackageData packageData) {
		VoiceMsg voice = new VoiceMsg();
		voice.setPackageData(packageData);
		byte[] data = packageData.getMsgBodyBytes();
		//包长度
		int pkgLength = packageData.getMsgHeader().getMsgBodyLength();
		//分段编号
		int voiceseqId = parseIntFromBytes(data, 8, 2);
		//分段数据
		int len = pkgLength - 13;
		byte[] tmp = new byte[len];
		System.arraycopy(data, 10, tmp, 0, tmp.length);
		voice.setVoiceSeqId(voiceseqId);
		voice.setVoiceContent(tmp);
		return voice;
	}

	//解析终端回复
	public TerminalReplyMsg toTerminalReplyMsg15(PackageData packageData) {
		TerminalReplyMsg msg = new TerminalReplyMsg();
		msg.setPkgData(packageData);
		byte[] data = packageData.getMsgBodyBytes();
		msg.setMsgId(parseIntFromBytes(data, 0, 1));
		msg.setDownFlowId(parseIntFromBytes(data, 1, 4));
		msg.setResult(parseASCLLStringFromBytes(data, 5, data.length-5));
		return msg;
	}
	//解析终端回复 7979开头的
	public TerminalReplyMsg toTerminalReplyMsg21(PackageData packageData) {
		TerminalReplyMsg msg = new TerminalReplyMsg();
		msg.setPkgData(packageData);
		byte[] data = packageData.getMsgBodyBytes();
		msg.setMsgId(parseIntFromBytes(data, 0, 1));
		msg.setDownFlowId(packageData.getMsgHeader().getFlowId());
		int encode = packageData.getMsgHeader().getEncodeType();
		if (encode ==1) { //以ASCll编码
			msg.setResult(parseASCLLStringFromBytes(data,0,data.length));
		}else {
			msg.setResult(parseGB2312StringFromBytes(data, 0, data.length));
		}
		return msg;
	}

	//解析终端回复 0x81
	public TerminalReplyMsg toTerminalReplyMsg81(PackageData packageData) {
		TerminalReplyMsg msg = new TerminalReplyMsg();
		msg.setPkgData(packageData);
		byte[] data = packageData.getMsgBodyBytes();
		int machineTypeId = terminalService.getTypeByImei(packageData.getSession().getImei()).getMachineTypeId();
		if (MachineTypeEnum.S309.equalByMachineId(machineTypeId)) {
			msg.setMsgId(packageData.getMsgHeader().getMsgId());
			int infoLength = parseIntFromBytes(data, 0, 2);
			msg.setDownFlowId(parseIntFromBytes(data, 2, 4));
			byte[] infoData = BitOperator.getByteRange(data, 6, infoLength - 6);

			//指令内容文本编码方式， 1=UNICODE 2=ASCII
			int encodeType = parseIntFromBytes(data, infoLength + 1, 1);
			if (encodeType == 1) {
				for (int i = 0; i < infoData.length - 1; i += 2) {
					swap(infoData, i, i + 1);
				}
				msg.setResult(parseUnicodeStringFromBytes(infoData, 0, infoData.length));
			} else {
				msg.setResult(parseASCLLStringFromBytes(infoData, 0, infoData.length));
			}
		} else if (MachineTypeEnum.S309L.equalByMachineId(machineTypeId)) {
			msg.setMsgId(packageData.getMsgHeader().getMsgId());
			Integer startCode = BitOperator.parseIntFromBytes(packageData.getOriginalBytes(), 0, 1);
			//以0x78开头
			if (startCode==PackageConstant.START_CODE[0]) {
				int infoLength = parseIntFromBytes(data, 0, 1);
				byte[] infoData = BitOperator.getByteRange(data, 1, infoLength);
				msg.setDownFlowId(parseIntFromBytes(infoData, 0, 4));
				//指令内容文本编码方式， 1=UTF8 2=ASCII
				int encodeType = parseIntFromBytes(data, infoLength, 1);
				if (encodeType == 1) {
					msg.setResult(parseUTF8StringFromBytes(infoData, 4, infoData.length - 5));
				} else {
					msg.setResult(parseASCLLStringFromBytes(infoData, 4, infoData.length - 5));
				}
				//以79开头	不进行CRC校验
			}else if (startCode==PackageConstant.START_CODE_EX[0]) {
				int infoLength = parseIntFromBytes(data, 0, 2);
				byte[] infoData = BitOperator.getByteRange(data, 2, infoLength);
				msg.setDownFlowId(parseIntFromBytes(infoData, 0, 4));
				//指令内容文本编码方式， 1=UTF8 2=ASCII
				int encodeType = parseIntFromBytes(data, infoLength, 1);
				if (encodeType == 1) {
					msg.setResult(parseUTF8StringFromBytes(infoData, 4, infoData.length - 5));
				} else {
					msg.setResult(parseASCLLStringFromBytes(infoData, 4, infoData.length - 5));
				}
			}
		}else {
			msg.setMsgId(parseIntFromBytes(data, 0, 1));
			msg.setDownFlowId(parseIntFromBytes(data, 1, 4));
			msg.setResult(parseASCLLStringFromBytes(data, 5, data.length - 5));
		}

		return msg;
	}
	private   void swap(byte[] arr, int i, int j) {
		byte tmp = arr[i];
		arr[i] = arr[j];
		arr[j] = tmp;
	}

	public LocationMsg parseLocationMsg_LBS(PackageData packageData,int msgId) {
		byte[] data = packageData.getMsgBodyBytes();
		String imei = packageData.getSession().getImei();
		int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
		LocationMsg msg;

		//TODO 目前S116-B和S101-B硬件上不支持WiFi模块，以后是否存在同时上传基站和WiFi信息的情况？
		//0x2C:S11、W15L-E接入wifi定位
		if (MachineTypeEnum.S11.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.W15LE.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S420L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LA.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G416.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G417.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LB.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LD.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LX.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LZ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LP.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LQ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S102A.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.EV02.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LA.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LB.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LD.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LX.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LZ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LP.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LQ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD11.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD12.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD15.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD17.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD18.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.TR11.equalByMachineId(machineTypeId)
		) {
			msg = byte2LocationInfo_Wifi_2C(data, machineTypeId, msgId);
		} else if (MachineTypeEnum.S309.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S309L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.R11.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.R11S.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S112B.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.W18L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.W18LC.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.W18LE.equalByMachineId(machineTypeId)
                || MachineTypeEnum.C2.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S11L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.W20L.equalByMachineId(machineTypeId)) {
			msg = byte2LocationInfo_LBS_Wifi_2C(data, machineTypeId,msgId);
		} else {
			//0x2C:S116M、R16、NT20接入基站定位
			msg = byte2LocationInfo_LBS(data, machineTypeId,msgId);
		}

		msg.setMachineTypdId(machineTypeId);
		msg.setImei(imei);
		return msg;
	}

	//S309 S309L 0x2C包含基站和WiFi信息
	private LocationMsg byte2LocationInfo_LBS_Wifi_2C(byte[] data, int machineTypeId, int msgId) {
		int wifiCnt = parseIntFromBytes(data, 52, 1);
		//优先选WiFi定位
		if (wifiCnt > 0) {
			return byte2LocationInfo_Wifi_2C(data, machineTypeId, msgId);
		}

		return byte2LocationInfo_LBS(data, machineTypeId,msgId);
	}

	private LocationMsg byte2LocationInfo_LBS(byte[] data,int machineTypeId, int msgId) {

		LocationMsg msg = new LocationMsg();

		//S116-B基站定位或所有2C报文，不取数据包内的定位时间，取平台时间
		if (MachineTypeEnum.S116B.equalByMachineId(machineTypeId) || PackageConstant.CMD_POS_LBS_2C == msgId) {
			msg.setDateTime(new Date().getTime());
		} else {
			//日期时间;
			if (PacketAlarm.machineTypeSet.contains(machineTypeId)) { //UTC+0时区
				msg.setDateTime(DateTimeUtil.UTCStringToDateTime(parseGT06DateString(data, 0)).getTime());
			}else {
				//日期时间 S709 等解析出来的并不是UTC时间
				msg.setDateTime(DateTimeUtil.stringToDateTime(parseGT06DateString(data, 0)).getTime());
			}
		}
		msg.setDateTime(DateTimeUtil.fixGpsTimeReset(msg.getDateTime()));
		msg.setPointType(LocationEumDef.POINT_TYPE_CELL);
		msg.setPointed(false);

		byte[] cellData = getByteRange(data, 6, 8);
		////////基站定位信息
		msg.setMcc(parseIntFromBytes(cellData, 0, 2));
		msg.setMnc(parseIntFromBytes(cellData, 2, 1));
		msg.setLac(parseIntFromBytes(cellData, 3, 2));
		msg.setCellid(parseIntFromBytes(cellData, 5, 3));
		////////基站定位信息

		//设置默认速度为0
		msg.setSpeed(0);
		msg.setDirection(0);
		return msg;
	}

	public LocationMsg parseLocationMsg_LBS_A1(PackageData packageData) {
		byte[] data = packageData.getMsgBodyBytes();
		String imei = packageData.getSession().getImei();
		int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
		LocationMsg msg = byte2LocationInfo_LBS_A1(data, machineTypeId);
		msg.setMachineTypdId(machineTypeId);
		msg.setImei(imei);
		return msg;
	}
	private LocationMsg byte2LocationInfo_LBS_A1(byte[] data, int machineTypeId) {

		LocationMsg msg = new LocationMsg();

		//日期时间;
		if (PacketAlarm.machineTypeSet.contains(machineTypeId)) { //UTC+0时区
			msg.setDateTime(DateTimeUtil.UTCStringToDateTime(parseGT06DateString(data, 0)).getTime());
		} else {
			//日期时间 S709 等解析出来的并不是UTC时间
			msg.setDateTime(DateTimeUtil.stringToDateTime(parseGT06DateString(data, 0)).getTime());
		}
		msg.setDateTime(DateTimeUtil.fixGpsTimeReset(msg.getDateTime()));

		msg.setPointType(LocationEumDef.POINT_TYPE_CELL);
		msg.setPointed(false);
		//基站定位信息

		//bit15=1，则MNC用两个字节表示
		if ((parseIntFromBytes(data, 6, 2) & 0x8000) == 0) {
			byte[] cellData = getByteRange(data, 6, 16);
			msg.setMcc(parseIntFromBytes(cellData, 0, 2));
			msg.setMnc(parseIntFromBytes(cellData, 2, 1));
			msg.setLac(parseIntFromBytes(cellData, 3, 4));
			msg.setCellid(parseIntFromBytes(cellData, 7, 8));
		} else {
			byte[] cellData = getByteRange(data, 6, 17);
			msg.setMcc(BitOperator.getBitRange(getByteRange(cellData, 0, 2),0,14));
			msg.setMnc(parseIntFromBytes(cellData, 2, 2));
			msg.setLac(parseIntFromBytes(cellData, 4, 4));
			msg.setCellid((int)BitOperator.bytes2Long(getByteRange(cellData, 8, 8)));

		}

		//设置默认速度为0
		msg.setSpeed(0);
		msg.setDirection(0);
		return msg;
	}
	private LocationMsg byte2LocationInfo_Wifi_2C(byte[] data, int machineTypeId, int msgId) {

		LocationMsg msg = new LocationMsg();

		//所有2C报文不取数据包内的定位时间，取平台时间
		if (PackageConstant.CMD_POS_LBS_2C == msgId) {
			msg.setDateTime(new Date().getTime());
		} else {
			//日期时间;
			if (PacketAlarm.machineTypeSet.contains(machineTypeId)) { //UTC+0时区
				msg.setDateTime(DateTimeUtil.UTCStringToDateTime(parseGT06DateString(data, 0)).getTime());
			} else {
				//日期时间 S709 等解析出来的并不是UTC时间
				msg.setDateTime(DateTimeUtil.stringToDateTime(parseGT06DateString(data, 0)).getTime());
			}
		}
		msg.setDateTime(DateTimeUtil.fixGpsTimeReset(msg.getDateTime()));
		//wifi个数
		int wifiCnt = parseIntFromBytes(data, 52, 1);
		byte[] wifiData = getByteRange(data, 53, wifiCnt * 7);
		if ((MachineTypeEnum.S16L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S420L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LA.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G416.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G417.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LB.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LD.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LX.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LZ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LP.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LQ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LA.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LB.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LD.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LX.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LZ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LP.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LQ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD11.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD12.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD15.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD17.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD18.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.TR11.equalByMachineId(machineTypeId)
		) && BitOperator.getBitAt(getByteRange(data, 6, 2), 15) == 1) {
			wifiCnt = parseIntFromBytes(data, 53, 1);
			wifiData = getByteRange(data, 54, wifiCnt * 7);
		}
		msg.setWifiCnt(wifiCnt);

		WifiInfo wifiInfo;
		for (int i = 0; i < wifiCnt * 7; i = i + 7) {
			wifiInfo = new WifiInfo();
			wifiInfo.setMac(parseMacFromBytes(getByteRange(wifiData, i,6),  6));
			wifiInfo.setSignal(parseIntFromBytes(wifiData, i + 6, 1));
			wifiInfo.setOrgMac(getByteRange(wifiData, i, 6));
			msg.getWifiInfoList().add(wifiInfo);
		}
		msg.setPointType(LocationEumDef.POINT_TYPE_WIFI);
		//设置默认速度为0
		msg.setSpeed(0);
		msg.setDirection(0);

		return msg;
	}

	public LocationMsg parseLocationMsg_Wifi(PackageData packageData) {
		byte[] data = packageData.getMsgBodyBytes();
		String imei = packageData.getSession().getImei();
		int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
		LocationMsg msg= byte2LocationInfo_Wifi(data, machineTypeId);
		msg.setMachineTypdId(machineTypeId);
		msg.setImei(imei);
		return msg;
	}
	private LocationMsg byte2LocationInfo_Wifi(byte[] data, int machineTypeId) {

		LocationMsg msg = new LocationMsg();

		//日期时间;
		if (PacketAlarm.machineTypeSet.contains(machineTypeId)) { //UTC+0时区
			msg.setDateTime(DateTimeUtil.UTCStringToDateTime(parseGT06DateString(data, 0)).getTime());
		} else {
			//日期时间 S709 等解析出来的并不是UTC时间
			msg.setDateTime(DateTimeUtil.stringToDateTime(parseGT06DateString(data, 0)).getTime());
		}
		msg.setDateTime(DateTimeUtil.fixGpsTimeReset(msg.getDateTime()));
		//wifi个数
		int wifiCnt = parseIntFromBytes(data, 6, 1);
		msg.setWifiCnt(wifiCnt);

		byte[] wifiData = getByteRange(data, 7, wifiCnt *8);
		WifiInfo wifiInfo;
		if (MachineTypeEnum.GS02N.equalByMachineId(machineTypeId)) {
			for (int i = 0; i < wifiCnt * 8; i = i + 8) {
				wifiInfo = new WifiInfo();
				byte[] orgMac = getByteRange(wifiData, i + 2, 6);
				wifiInfo.setMac(parseMacFromBytes(orgMac, 6));
				wifiInfo.setSignal(0); // 设备无上报
				wifiInfo.setOrgMac(orgMac);
				msg.getWifiInfoList().add(wifiInfo);
			}
		} else {
			for (int i = 0; i < wifiCnt * 8; i = i + 8) {
				wifiInfo = new WifiInfo();
				wifiInfo.setMac(parseMacFromBytes(getByteRange(wifiData, i, 6), 6));
				wifiInfo.setSignal(parseIntFromBytes(wifiData, i + 6, 2));
				wifiInfo.setOrgMac(getByteRange(wifiData, i, 6));
				msg.getWifiInfoList().add(wifiInfo);
			}
		}
		msg.setPointType(LocationEumDef.POINT_TYPE_WIFI);
		//设置默认速度为0
		msg.setSpeed(0);
		msg.setDirection(0);

		return msg;
	}
	public LocationMsg parseLocationMsg_Wifi_A2(PackageData packageData) {
		byte[] data = packageData.getMsgBodyBytes();
		String imei = packageData.getSession().getImei();
		int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
		LocationMsg msg;
		if (MachineTypeEnum.R12LF.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.DWS4GM.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.R56LF.equalByMachineId(machineTypeId)) {
			msg = byte2LocationInfo_LBS_A2(data, machineTypeId);
		} else if (MachineTypeEnum.W21L.equalByMachineId(machineTypeId)){

			msg = byte2LocationInfo_Wifi_A2_NEW(data, machineTypeId);
		}else
		{
			msg = byte2LocationInfo_Wifi_A2(data, machineTypeId);
		}
		msg.setMachineTypdId(machineTypeId);
		msg.setImei(imei);
		return msg;
	}

	private LocationMsg byte2LocationInfo_LBS_A2(byte[] data, int machineTypeId) {
		LocationMsg msg = new LocationMsg();
		//日期时间;
		if (PacketAlarm.machineTypeSet.contains(machineTypeId)) { //UTC+0时区
			msg.setDateTime(DateTimeUtil.UTCStringToDateTime(parseGT06DateString(data, 0)).getTime());
		}else {
			//日期时间 S709 等解析出来的并不是UTC时间
			msg.setDateTime(DateTimeUtil.stringToDateTime(parseGT06DateString(data, 0)).getTime());
		}
		msg.setDateTime(DateTimeUtil.fixGpsTimeReset(msg.getDateTime()));

		msg.setPointType(LocationEumDef.POINT_TYPE_CELL);
		//设置默认速度为0
		msg.setSpeed(0);
		msg.setDirection(0);

		int cellDataIndex = 6;
		// 单基站定位信息
		msg.setMcc(parseIntFromBytes(data, cellDataIndex, 2));
		msg.setMnc(parseIntFromBytes(data, cellDataIndex += 2, 1));
		msg.setLac(parseIntFromBytes(data, cellDataIndex += 1 , 2));
		msg.setCellid(parseIntFromBytes(data, cellDataIndex += 2, 4));
		int rssi = parseIntFromBytes(data, cellDataIndex += 4, 1);
		// 多基站定位信息
		if (Objects.equals(msg.getLac(), 0) && Objects.equals(msg.getCellid(), 0)) {
			// 记录多基站信号最强的rssi，并取它的lac和cellId作为基站信息
			int strongestSignalRssi = 0;
			for (int i = 0; i < 6; i++) {
				int nlac = parseIntFromBytes(data, cellDataIndex += 1, 2);
				int nci = parseIntFromBytes(data, cellDataIndex += 2, 3);
				int nrssi = parseIntFromBytes(data, cellDataIndex += 3, 1);
				if (nrssi >= strongestSignalRssi) {
					msg.setLac(nlac);
					msg.setCellid(nci);
					strongestSignalRssi = nrssi;
				}
			}
		}
		return msg;
	}
	private LocationMsg byte2LocationInfo_Wifi_A2(byte[] data, int machineTypeId) {
		LocationMsg msg = new LocationMsg();
		msg.setDateTime(DateTimeUtil.UTCStringToDateTime(parseGT06DateString(data, 0)).getTime());
		msg.setDateTime(DateTimeUtil.fixGpsTimeReset(msg.getDateTime()));
		msg.setPointType(LocationEumDef.POINT_TYPE_WIFI);
		//设置默认速度为0
		msg.setSpeed(0);
		msg.setDirection(0);

		//wifi个数
		int wifiCnt;
		int macIndex;
		//bit15=1，则MNC用两个字节表示
		if ((parseIntFromBytes(data, 6, 2) & 0x8000) == 0) {
			wifiCnt = parseIntFromBytes(data, 101, 1);
			macIndex = 102;
		} else {
			wifiCnt = parseIntFromBytes(data, 102, 1);
			macIndex = 103;
		}


		msg.setWifiCnt(wifiCnt);

		if (wifiCnt <= 0) {
			return msg;
		}
		byte[] wifiData = getByteRange(data, macIndex, wifiCnt * 7);
		WifiInfo wifiInfo;
		for (int i = 0; i < wifiCnt * 7; i = i + 7) {
			wifiInfo = new WifiInfo();
			wifiInfo.setMac(parseMacFromBytes(getByteRange(wifiData, i, 6), 6));
			wifiInfo.setSignal(parseIntFromBytes(wifiData, i + 6, 1));
			wifiInfo.setOrgMac(getByteRange(wifiData, i, 6));
			msg.getWifiInfoList().add(wifiInfo);
		}


		return msg;
	}

	/**
	 * 4G设备的WIFI信息包（协议号0xA2） 根据W21L文档协议
	 * 该数据包包含基站定位信息和扫描到的WIFI热点信息
	 *	78 78 49 A2 19 0B 15 06 13 00 01 CC 00 26 33 0D 64 77 4C 42 26 33 00 00 00 00 26 33 90 B8 41 40 26 33 00 00 00 00 26 33 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 00 02 48 5F 08 55 7D 4B D1 4A 5F 08 25 7D 4B D0 00 05 60 11 0D 0A
	 * @param data 原始字节数据
	 * @param machineTypeId 设备类型ID
	 * @return 解析后的位置信息对象，包含WIFI列表
	 * @throws IllegalArgumentException 当数据格式不正确或长度不足时抛出异常
	 */
	private LocationMsg byte2LocationInfo_Wifi_A2_NEW(byte[] data, int machineTypeId) {
		// 数据长度校验：至少需要到WiFi数量字段（偏移53字节）
		if (data == null || data.length < 54) {
			throw new IllegalArgumentException("A2 WIFI数据包长度不足");
		}

		// 打印原始数据十六进制字符串，用于调试
//		String hexString = bytesToHex(data);
//		System.out.println("原始数据(Hex): " + hexString);

		LocationMsg msg = new LocationMsg();
		// 解析日期时间（6字节：YY MM DD HH mm SS）
		msg.setDateTime(DateTimeUtil.UTCStringToDateTime(parseGT06DateString(data, 0)).getTime());
		msg.setDateTime(DateTimeUtil.fixGpsTimeReset(msg.getDateTime()));
		msg.setPointType(LocationEumDef.POINT_TYPE_WIFI);
		msg.setSpeed(0);
		msg.setDirection(0);

		// === 根据协议计算各字段偏移量 ===
		int offset = 6; // 跳过日期时间(6字节)

		// MCC (2字节) - 移动用户所属国家代号
		int mcc = parseIntFromBytes(data, offset, 2);
		offset += 2;

		// MNC: 1或2字节？根据MCC的最高位判断
		// 协议说明：bit15=1，则MNC用两个字节表示
		boolean mncTwoBytes = (mcc & 0x8000) != 0;
		int mncLen = mncTwoBytes ? 2 : 1;
		offset += mncLen; // 跳过MNC字段

		// 服务基站信息：LAC(2字节) + CI(4字节) + RSSI(1字节)
		offset += 2 + 4 + 1;

		// 邻区基站信息：6组 × (LAC(2字节) + NCI(3字节) + NRSSI(1字节)) = 6×6 = 36字节
		// 注意：协议中NCI是3字节，但服务基站的CI是4字节
		offset += 36;

		// 时间提前量 (1字节)
		offset += 1;

		// 此时offset应指向WiFi数量字段（协议中的偏移量应为53字节）
		if (offset >= data.length) {
			throw new IllegalArgumentException("数据在WiFi数量字段前结束");
		}

		// WiFi数量 (1字节) - 无符号处理
		int wifiCnt = parseIntFromBytes(data, offset, 1) & 0xFF;
		msg.setWifiCnt(wifiCnt);
		offset += 1;

		// 若无检测到WiFi，直接返回
		if (wifiCnt <= 0) {
			return msg;
		}

		// 检查剩余数据是否足够存储所有WiFi信息
		// 每个WiFi信息包含：MAC地址(6字节) + 信号强度(1字节) = 7字节
		int requiredWifiBytes = wifiCnt * 7;
		if (offset + requiredWifiBytes > data.length) {
			throw new IllegalArgumentException(
					"数据不足以存储" + wifiCnt + "个WiFi信息。需要" + requiredWifiBytes +
							"字节，但只有" + (data.length - offset) + "字节可用"
			);
		}

		// 解析每个WiFi热点信息
		for (int i = 0; i < wifiCnt; i++) {
			WifiInfo wifiInfo = new WifiInfo();

			// MAC地址（6字节）
			byte[] macBytes = getByteRange(data, offset, 6);
			wifiInfo.setOrgMac(macBytes); // 保存原始字节数组
			wifiInfo.setMac(parseMacFromBytes(macBytes, 6)); // 格式化为字符串如 "AA:BB:CC:DD:EE:FF"

			// 信号强度（1字节，无符号处理，0x00信号最弱，0xFF信号最强）
			int rssi = parseIntFromBytes(data, offset + 6, 1) & 0xFF;
			wifiInfo.setSignal(rssi);

			msg.getWifiInfoList().add(wifiInfo);

			offset += 7; // 移动到下一个WiFi信息
		}

		return msg;
	}

	public static String bytesToHex(byte[] bytes) {
		StringBuilder sb = new StringBuilder();
		for (byte b : bytes) {
			sb.append(String.format("%02x ", b));
		}
		return sb.toString().trim();
	}

	protected String parseMacFromBytes(byte[] data, int length) {
		if (length != 6) {
			return "";
		}
		StringBuilder wifiMac = new StringBuilder();
		for (int i = 0; i < length; i++) {
			wifiMac.append(HexStringUtils.oneByteToHexString(data[i])).append(":");
		}
		String macStr = wifiMac.toString();
		if (macStr.endsWith(":")) {
			macStr = macStr.substring(0, macStr.length() - 1);
		}
		return macStr;

	}


	public StatusMsg punchToStatusMsg(PackageData packageData) {

		byte[] data = packageData.getMsgBodyBytes();
		String imei = packageData.getSession().getImei();
		StatusMsg msg = new StatusMsg();
		msg.setPkgData(packageData);
		msg.setImei(imei);
		int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
		if (PacketAlarm.machineTypeSet.contains(machineTypeId)) {
			msg.getExDataMap().put(LocationEumDef.Ext_PUNCH_IN_OUT_TIME, DateTimeUtil.UTCStringToDateTime(parseGT06DateString(data, 0)).getTime() + "");
		} else {
			msg.getExDataMap().put(LocationEumDef.Ext_PUNCH_IN_OUT_TIME, DateTimeUtil.stringToDateTime(parseGT06DateString(data, 0)).getTime() + "");
		}
		int terInfo = parseIntFromBytes(data, 21, 1);
		if (BitOperator.getBitRange(terInfo, 2, 5) == 1) {//上班打卡
			msg.getExDataMap().put(LocationEumDef.Ext_PUNCH_IN_OUT_STATUS, LocationEumDef.Ext_PUNCH_IN);
		} else if (BitOperator.getBitRange(terInfo, 2, 5) == 2) {//下班打卡
			msg.getExDataMap().put(LocationEumDef.Ext_PUNCH_IN_OUT_STATUS, LocationEumDef.Ext_PUNCH_OUT);
		}

		return msg;
	}

	public TerminalReplyMsg address(PackageData packageData) {
		TerminalReplyMsg msg = new TerminalReplyMsg();
		msg.setPkgData(packageData);
		byte[] data = packageData.getMsgBodyBytes();
		msg.setMsgId(packageData.getMsgHeader().getMsgId());
		int infoLength = parseIntFromBytes(data, 0, 1);
		msg.setDownFlowId(parseIntFromBytes(data, 1, 4));
		byte[] infoData = BitOperator.getByteRange(data, 5, infoLength - 4);

		String prefix = parseASCLLStringFromBytes(infoData, 0, 9);
		String address = parseUnicodeStringFromBytes(infoData, 9, infoData.length - 34);
		String end = parseASCLLStringFromBytes(infoData, infoData.length - 25, 25);
		msg.setResult(prefix + address + end);


		return msg;
	}

	public StatusMsg alarmToLocAlarmMsg_A5(PackageData packageData) {
		byte[] data = packageData.getMsgBodyBytes();
		String imei = packageData.getSession().getImei();
		int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
		StatusMsg msg = new StatusMsg();
		int alarmCode;
		int terInfo;
		if (BitOperator.getBitAt(getByteRange(data, 0, 2), 15) == 1) {
			terInfo = parseIntFromBytes(data, 16, 1);
			alarmCode = parseIntFromBytes(data, 19, 1);
		} else {
			terInfo = parseIntFromBytes(data, 15, 1);
			alarmCode = parseIntFromBytes(data, 18, 1);
		}
		if (MachineTypeEnum.G21L.equalByMachineId(machineTypeId)
		|| MachineTypeEnum.W18LE.equalByMachineId(machineTypeId)
		|| MachineTypeEnum.W21L.equalByMachineId(machineTypeId)
		|| MachineTypeEnum.W20L.equalByMachineId(machineTypeId)) {
			terInfo = parseIntFromBytes(data, 28, 1);
			alarmCode = parseIntFromBytes(data, 31, 1);
		}
		if (BitOperator.getBitAt(terInfo, 2) == 1) {
			msg.getExDataMap().put(LocationEumDef.EXT_TERMINAL_CHARGING_STATUS, LocationEumDef.EXT_TERMINAL_CHARGING_STATUS_CHARGING);
		} else {
			msg.getExDataMap().put(LocationEumDef.EXT_TERMINAL_CHARGING_STATUS, LocationEumDef.EXT_TERMINAL_CHARGING_STATUS_NOT_CHARGING);
		}

		Integer alarmType;
		if (MachineTypeEnum.G21L.equalByMachineId(machineTypeId)) {
			alarmType = PacketAlarm.alarmG11LTypeMap.get(alarmCode);
		} else if (MachineTypeEnum.W18LE.equalByMachineId(machineTypeId)){
			alarmType = PacketAlarm.alarmW18LE4GTypeMap.get(alarmCode);
		}else if (MachineTypeEnum.W21L.equalByMachineId(machineTypeId)){
			alarmType = PacketAlarm.alarmW21LTypeMap.get(alarmCode);
		}else if (MachineTypeEnum.W20L.equalByMachineId(machineTypeId)){
			alarmType = PacketAlarm.alarmW20LTypeMap.get(alarmCode);
		}
		else {
			alarmType = PacketAlarm.alarmS16LTypeMap.get(alarmCode);
		}
		if (alarmType != null) {
			msg.getAlarmSet().add(alarmType);
		}


		return msg;
	}

	private Map<String, String> getR12LEConsumeSwitchSignal(String imei) {
		String consumeSwitchSignal = terminalService.getConsumeSwitchSignal(imei);
		if (StringUtil.isBlank(consumeSwitchSignal)) {
			return Collections.emptyMap();
		}
		Map<String, String> consumeSwitches = new HashMap<>();
		String[] lines = consumeSwitchSignal.split(",");
		for (String line : lines) {
			String[] consumeSwitch = line.split(":");
			// 这里为了兼容R12L-E旧有逻辑设置单路IO状态时不带LINE1作为key的情况
			if (consumeSwitch.length == 1) {
				consumeSwitches.put(RedisConstant.CONSUME_SWITCH_SIGNAL_LINE1, consumeSwitch[0]);
				continue;
			}
			consumeSwitches.put(consumeSwitch[0], consumeSwitch[1]);
		}
		return consumeSwitches;
	}

	public LocationMsg parseLocationMsg_LBS_4G(PackageData pkg, int msgId) {
		byte[] data = pkg.getMsgBodyBytes();
		String imei = pkg.getSession().getImei();
		int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
		LocationMsg msg = new LocationMsg();

		//日期时间;
		if (PacketAlarm.machineTypeSet.contains(machineTypeId)) { //UTC+0时区
			msg.setDateTime(DateTimeUtil.UTCStringToDateTime(parseGT06DateString(data, 0)).getTime());
		}else {
			//日期时间 S709 等解析出来的并不是UTC时间
			msg.setDateTime(DateTimeUtil.stringToDateTime(parseGT06DateString(data, 0)).getTime());
		}
		msg.setDateTime(DateTimeUtil.fixGpsTimeReset(msg.getDateTime()));

		msg.setPointType(LocationEumDef.POINT_TYPE_CELL);
		msg.setPointed(false);

		int cellDataIndex = 6;
		// 基站定位信息
		msg.setMcc(parseIntFromBytes(data, cellDataIndex, 2));
		msg.setMnc(parseIntFromBytes(data, cellDataIndex = cellDataIndex + 2, 1));
		cellDataIndex = cellDataIndex + 1; // 只支持单基站,跳过基站个数对应字节
		msg.setLac(parseIntFromBytes(data, cellDataIndex = cellDataIndex + 1 , 2));
		msg.setCellid(parseIntFromBytes(data, cellDataIndex + 2, 4));
		// 基站定位信息

		//设置默认速度为0
		msg.setSpeed(0);
		msg.setDirection(0);
		msg.setMachineTypdId(machineTypeId);
		msg.setImei(imei);
		return msg;
	}

	/**
	 *  解析S5L重载设备的数据

	 *
	 * @param data 设备数据字节数组
	 * @param machineTypeId 设备类型ID
	 * @param msg 位置信息消息对象
	 */
	private static void s5LHeavyDutyParse(byte[] data, int machineTypeId, LocationMsg msg) {
		if (!MachineTypeEnum.S5L.equalByMachineId(machineTypeId)){
			return;
		}
		if (data.length > 38){
			byte[] byteRange = BitOperator.getByteRange(data, 38, 1);
			if (byteRange[0] == (byte) 0xF1){
				byte[] weightLenByte  = BitOperator.getByteRange(data, 39,2);
				int weightLen = BitOperator.byteToInteger(weightLenByte);
				byte[] weightVoltageByte  = BitOperator.getByteRange(data,41,weightLen);
				int weightVoltage = BitOperator.byteToInteger(weightVoltageByte);
				msg.getExData().put(LocationEumDef.EXT_HEAVY_DUTY_VOLTAGE, weightVoltage+"");
			}
		}
	}

	public PunchMsg parsePunchMsg(PackageData packageData, String imei) {
		byte[] data = packageData.getMsgBodyBytes();
		long longTime = DateTimeUtil.UTCStringToDateTime(parseGT06DateString(data, 0)).getTime();
		int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
		longTime = DateTimeUtil.fixGpsTimeReset(longTime);
		String dateTime = DateTimeUtil.getUTCTime(longTime);
		//定位状态
		boolean isPointed = (parseIntFromBytes(data, 16, 2) & 0x1000) != 0 ;
		// rfid
		byte[] byteRange = getByteRange(data, 18, 8);
		String rfid = String.valueOf(BitOperator.byteToLong(byteRange));

		PunchMsg msg = new PunchMsg();
		msg.setImei(imei);
		// 设备打卡
		msg.setPunchMethod(1);
		// 正常打卡
		msg.setPunchStatus(1);
		// 打卡时间
		msg.setPunchTime(dateTime);
		// 打卡
		msg.setPunchType(1);
		//纬度保留6位小数
		if ((parseIntFromBytes(data, 16, 2) & 0x400) ==0) {
			msg.setLat(-Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 7, 4))*1.0)/(30000 *60), 6)));
		}else {
			msg.setLat(Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 7, 4))*1.0)/(30000 *60), 6)));
		}
		//经度 保留6位小数
		if ((parseIntFromBytes(data, 16, 2) & 0x800) ==0) {
			msg.setLon(Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 11, 4))*1.0)/(30000 *60), 6)));
		}else {
			msg.setLon(-Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 11, 4))*1.0)/(30000 *60), 6)));
		}
		msg.setCardNumber(rfid);
		msg.setReusePos(isPointed);
		return msg;
	}



	public LocationMsg parseLocation_31Msg(PackageData packageData) {
		byte[] data = packageData.getMsgBodyBytes();
		String imei = packageData.getSession().getImei();
		int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
		LocationMsg locationMsg = byte2LocationInfo(data,machineTypeId);
		locationMsg.setMachineTypdId(machineTypeId);
		locationMsg.setPackageData(packageData);
		return locationMsg;
	}

	/**
	 *
	 * @param pkg
	 * @param machineTypeId
	 */
	public void parseSatelliteModule(PackageData pkg, Integer machineTypeId) {
		if(!MachineTypeEnum.W20L.equalByMachineId(machineTypeId)){
			return;
		}
		byte[] data = pkg.getMsgBodyBytes();
		int typeCode = parseIntFromBytes(data, 0, 1);
		String imei = pkg.getSession().getImei();
		// 铱星
		if (typeCode == 0x0D){
			String satelliteId = HexStringUtils.toHexString(BitOperator.getByteRange(data, 9, 8)).replace("-", "");
			log.info("[终端信息-0x0D-satelliteId]，imei:{},设备satelliteId=[{}]",imei,satelliteId);
			String non0Str = StringUtil.getNon0Str(satelliteId,1);
			String satelliteIdView = StringUtil.padTo15Digits(satelliteId);
			terminalService.updateTerSatelliteId(imei,non0Str,satelliteIdView);
		}
		// 天启
		if (typeCode == 0x0E){
			String satelliteId = HexStringUtils.toHexString(BitOperator.getByteRange(data, 9, 8)).replace("-", "");
			log.info("[终端信息-0x0E-satelliteId]，imei:{},设备satelliteId=[{}]",imei,satelliteId);
			String non0Str = StringUtil.getNon0Str(satelliteId,8);
			String satelliteIdView = StringUtil.padTo15Digits(satelliteId);
			terminalService.updateTerSatelliteId(imei,non0Str,satelliteIdView);
		}

	}
}
