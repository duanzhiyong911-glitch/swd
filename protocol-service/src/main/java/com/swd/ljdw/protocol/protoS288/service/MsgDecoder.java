/**
 * 
 */
package com.swd.ljdw.protocol.protoS288.service;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.constant.AlarmTypeConstant;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.MachineTypeEnum;
import com.swd.ljdw.protocol.pojo.PunchMsg;
import com.swd.ljdw.protocol.pojo.Session;
import com.swd.ljdw.protocol.protoS288.common.PacketAlarm;
import com.swd.ljdw.protocol.protoS288.common.PacketConstant;
import com.swd.ljdw.protocol.protoS288.entity.MsgHeader;
import com.swd.ljdw.protocol.protoS288.entity.PackageData;
import com.swd.ljdw.protocol.protoS288.entity.request.*;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.util.*;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.util.ReferenceCountUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 *  @author gsb
 *
 * @date 2020年4月15日  
 */
@Slf4j
@Component("msgDecoderS288")
public class MsgDecoder extends MsgDecoderBase {
	
	@Autowired 
	private TerminalService terminalService;
	
	public PackageData parsePackageData(byte[] data) {
		
		int checksumInpkg = parseIntFromBytes(data, data.length-1, 1);
		int calculateChecksum = BitOperator.getChecksumXOR(data, 0, data.length-2);
		if (checksumInpkg!=calculateChecksum) {
			log.warn("校验码不一致，checksumInpkg={},calculateChecksum={}", checksumInpkg,calculateChecksum);
			return null;
		}
		PackageData pkg = new PackageData();
		
		//1.消息头
		MsgHeader msgHeader = parseMsgHeader(data);
		pkg.setMsgHeader(msgHeader);
		pkg.setCheckSum(checksumInpkg);
		//2.消息体
		int msgBodyByteStartIndex = 7;
		byte[] tmp = new byte[msgHeader.getMsgBodyLength()-6];
		System.arraycopy(data, msgBodyByteStartIndex, tmp, 0, tmp.length);
		pkg.setMsgBodyBytes(tmp);
		
		return pkg;

	}
	
	private MsgHeader parseMsgHeader(byte[] data) {
		
		MsgHeader msgHeader = new MsgHeader();
		//消息id（协议号）
		msgHeader.setMsgId(parseIntFromBytes(data, 0, 1));
		//消息体属性（包长度）
		msgHeader.setMsgBodyLength(parseIntFromBytes(data, 1, 2));
		//伪IP
		msgHeader.setIpBytes(getByteRange(data, 3, 4));
		String imei = PacketConstant.parseImei(msgHeader.getIpBytes());
		msgHeader.setImei(imei);
		

		return msgHeader;
	}
	
	//定位信息解析 +定名应答
	public LocationMsg parseLocationMsg(PackageData pkg) {
		String imei = pkg.getMsgHeader().getImei();
		byte[] data = pkg.getMsgBodyBytes();
		LocationMsg locationMsg = byte2LocationInfo(data, imei);
		locationMsg.setImei(imei);
		locationMsg.setPkgData(pkg);
		parseLocationInfoStatus(data, locationMsg,pkg.getOriginalBytes().length);
		
		return locationMsg;
		
	}
	
	//解析状态信息
	private void parseLocationInfoStatus(byte[] data,LocationMsg msg,Integer length) {
				
		int acc = parseIntFromBytes(data, 20, 1);
		//ACC 1是ACC开  0 ACC关
		msg.getExDataMap().put(LocationEumDef.Ext_Acc_Status, acc+"");		
		int oil = parseIntFromBytes(data, 21, 2);
		//电阻值
		msg.getExDataMap().put(LocationEumDef.Ext_Resistance, oil+"");
		int vbatHight = parseIntFromBytes(data, 23, 1);
		int vbatLow = parseIntFromBytes(data, 24, 1);
		int voltage;
		if (vbatLow <10) {
			voltage = vbatHight *1000 + vbatLow *100;
		}else if (vbatLow<100) {
			voltage = vbatHight *1000 + vbatLow * 10;
		}else {
			voltage = vbatHight * 1000+vbatLow;
		}
		//电压
		msg.getExDataMap().put(LocationEumDef.Ext_Voltage, voltage+"");
		//里程
		msg.setMile(parseIntFromBytes(data, 25, 4));
        
		if (length >40) {
			//温度    t1表示正负 t2表示值
			int sign = parseIntFromBytes(data, 29, 1);
			int t = parseIntFromBytes(data, 30, 1);
			if (t!=0xFF) {
				msg.getExDataMap().put(LocationEumDef.Ext_Temperature, sign==1?-t+"":t+"");
			}
		}
		if (length > 43 && data.length >= 41) {
			//子信令位置若为6，表示最后内容位后两个字节有湿度数据
			if (parseIntFromBytes(data, 34, 1) == 6) {
				int humidity = parseIntFromBytes(data, 39, 1);
				double humidityDecimal = parseIntFromBytes(data, 40, 1) / 100.0;

				msg.getExDataMap().put(LocationEumDef.EXT_HUMIDITY, String.valueOf(humidity + humidityDecimal));
			}
		}

		if (MachineTypeEnum.S208.equalByMachineId(terminalService.getTypeByImei(msg.getImei()).getMachineTypeId())
				|| MachineTypeEnum.S208L.equalByMachineId(terminalService.getTypeByImei(msg.getImei()).getMachineTypeId())) {
			if (data.length > 34) {
				if (parseIntFromBytes(data, 34, 1)==3) { //子信令位置 若为3 表示最后内容位前四个字节有主副油箱数据
					int oil2 = parseIntFromBytes(data, 35, 2);
					msg.getExDataMap().put(LocationEumDef.Ext_Resistance_EX, oil2+"");
				}
			}
		}

		if (length >= 54) {
			if (parseIntFromBytes(data, 34, 1)==3) { //子信令位置 若为3 表示最后内容位前四个字节有主副油箱数据
				int oil2 = parseIntFromBytes(data, 35, 2);
				msg.getExDataMap().put(LocationEumDef.Ext_Resistance_EX, oil2+"");
				int sign1 = parseIntFromBytes(data, 37, 1);
				int t1 = parseIntFromBytes(data, 38, 1);
				if (t1!=0xFF) {
					msg.getExDataMap().put(LocationEumDef.Ext_Temperature1, sign1==1?-t1+"":t1+"");
				}
				int sign2 = parseIntFromBytes(data, 39, 1);
				int t2 = parseIntFromBytes(data, 40, 1);
				if (t2!=0xFF) {
					msg.getExDataMap().put(LocationEumDef.Ext_Temperature2, sign2==1?-t2+"":t2+"");
				}
				int sign3 = parseIntFromBytes(data, 41, 1);
				int t3 = parseIntFromBytes(data, 42, 1);
				if (t3!=0xFF) {
					msg.getExDataMap().put(LocationEumDef.Ext_Temperature3, sign3==1?-t3+"":t3+"");
				}
			}
		}			
	}
	
	
	//解析位置信息
	private LocationMsg byte2LocationInfo(byte[] data, String imei) {
		LocationMsg msg = new LocationMsg();		
		//时间
		int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
		long longTime = DateTimeUtil.bcdStringToDateTime(parseBcdStringFromBytes(data, 0, 6)).getTime();
		msg.setLongTime(DateTimeUtil.fixGpsTimeReset(longTime));
		//纬度
		double latitude = parseLonLat(getByteRange(data, 6, 4)); 
		msg.setLatitude(Double.parseDouble(NumberUtils.numFormat(latitude, 6)));
		//经度
		double longitude = parseLonLat(getByteRange(data, 10, 4)); 
		msg.setLongitude(Double.parseDouble(NumberUtils.numFormat(longitude, 6)));
		//速度
		msg.setSpeed(Integer.valueOf(parseBcdStringFromBytes(data, 14, 2)));
		//方向
		msg.setDirection(Integer.valueOf(parseBcdStringFromBytes(data, 16, 2)));
		//定位标识
		msg.setGpsStatus(parseIntFromBytes(data, 18, 1));
		msg.setPointed(false);
		if (BitOperator.getBitAt(msg.getGpsStatus(),7)==1) {
			msg.setPointed(true);
		}
		int terInfo = parseIntFromBytes(data, 19, 1);
		// S208，指的是车门/AC报警位
		if (MachineTypeEnum.S208.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S208L.equalByMachineId(machineTypeId)) {
			handleS208ConsumeSwitchSignal(msg, imei, terInfo);
		} else {
			//空载状态
			msg.setCarnullState(terInfo);
		}
		return msg;
	}
	
	 private double parseLonLat(byte[] lonLatData) {
		 	int signBit = BitOperator.getBitAt(lonLatData, 31);
		 	byte[] valueByte = BitOperator.integerTo4Bytes(BitOperator.getBitRange(lonLatData, 0, 30));
		 	int lonLat = Integer.parseInt(parseBcdStringFromBytes(valueByte,0,4));
		 	
	        int integer = Math.abs(lonLat / 100000);
	        int fraction = Math.abs(lonLat % 100000);
	        if (signBit == 0) {
	        	 return integer + fraction/(1000*60D);
	        }else {
	        	return -(integer + fraction/(1000*60D));
	        }
	    }
	
	//解析告警包
	 public LocationMsg parseAlarmMsg (PackageData pkg) {
		 String imei = pkg.getMsgHeader().getImei();
		byte[] data = pkg.getMsgBodyBytes();
		LocationMsg locationMsg = byte2LocationInfo(data, imei);
		locationMsg.setImei(imei);
		locationMsg.setPkgData(pkg);
		
		parseLocationInfoStatus(data, locationMsg,pkg.getOriginalBytes().length);
		//定位数据长度不确定，倒着数报警字段
		int alarmCode_ex = parseIntFromBytes(data, data.length-1, 1);
		int alarmCode = parseIntFromBytes(data, data.length-2, 1);
		parseAlarmCode(alarmCode,alarmCode_ex, locationMsg);
		
		return locationMsg;
	 }
	 //解析告警
	 private void parseAlarmCode(int alarmCode,int alarmCode_ex ,LocationMsg msg) {
		
		 if (BitOperator.getBitAt(alarmCode_ex, 0)==1) {
			msg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SOS);
		}
		 if (BitOperator.getBitAt(alarmCode_ex, 3)==1) {
			msg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
		}
		 if (BitOperator.getBitAt(alarmCode_ex, 5)==1) {
			msg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SHAKING);
		}
		 if (BitOperator.getBitAt(alarmCode_ex, 7)==1) {
			msg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_DOOR_OPENED);
		}
		 if (BitOperator.getBitAt(alarmCode, 1)==1) {
			msg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_ACC_TIMEOUT);
		}
		 if (BitOperator.getBitAt(alarmCode, 6)==1) {
			msg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_OIL_CHANGE);
		}
		 if (BitOperator.getBitAt(alarmCode, 5)==1) {
			 msg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SAFETY_BELT_CLOSE);
		 }
	 }
	 
	 //解析心跳包
	 public  LocationMsg parseStatusMsg(PackageData pkg) {		 
		 LocationMsg msg = new LocationMsg();
		 msg.setPkgData(pkg);
		 msg.setLongTime(DateTimeUtil.bcdUTCStringToDateTime(DateTimeUtil.getUTCNowTime()).getTime());
		 msg.setImei(pkg.getMsgHeader().getImei());
		 
		 return msg;
	 }
	 
	 //解析盲点位置数据上传
	 public  LocationMsg parseLocation_EXMsg(PackageData pkg) {
		String imei = pkg.getMsgHeader().getImei();
		byte[] data = pkg.getMsgBodyBytes();
		LocationMsg locationMsg = byte2LocationInfo(data, imei);
		locationMsg.setImei(imei);
		locationMsg.setPkgData(pkg);
		parseLocationEX_InfoStatus(data, locationMsg);
		
		return locationMsg;
	 }
	//解析状态信息
		private void  parseLocationEX_InfoStatus (byte[] data,LocationMsg msg) {
					
			int acc = parseIntFromBytes(data, 20, 1);
			//ACC 1是ACC开  0 ACC关
			msg.getExDataMap().put(LocationEumDef.Ext_Acc_Status, acc+"");		
			int oil = parseIntFromBytes(data, 21, 2);
			//电阻值
			msg.getExDataMap().put(LocationEumDef.Ext_Resistance, oil+"");
			int vbatHight = parseIntFromBytes(data, 23, 1);
			int vbatLow = parseIntFromBytes(data, 24, 1);
			int voltage;
			if (vbatLow <10) {
				voltage = vbatHight *1000 + vbatLow *100;
			}else if (vbatLow<100) {
				voltage = vbatHight *1000 + vbatLow * 10;
			}else {
				voltage = vbatHight * 1000+vbatLow;
			}
			//电压
			msg.getExDataMap().put(LocationEumDef.Ext_Voltage, voltage+"");			
			// 副油箱解析
			if (MachineTypeEnum.S208.equalByMachineId(terminalService.getTypeByImei(msg.getImei()).getMachineTypeId())
					|| MachineTypeEnum.S208L.equalByMachineId(terminalService.getTypeByImei(msg.getImei()).getMachineTypeId())) {
				if (data.length > 34) {
					if (parseIntFromBytes(data, 34, 1)==3) { //子信令位置 若为3 表示最后内容位前四个字节有主副油箱数据
						int oil2 = parseIntFromBytes(data, 35, 2);
						msg.getExDataMap().put(LocationEumDef.Ext_Resistance_EX, oil2+"");
					}
				}
			}
		}
	 
	 //解析车载设备调度信息
		public SchedulingMsg parseSchedulingMsg (PackageData pkg) {
			byte[] data = pkg.getMsgBodyBytes();
			
			SchedulingMsg msg = new SchedulingMsg();
			msg.setImei(pkg.getMsgHeader().getImei());
			msg.setPkg(pkg);
			msg.setMessage(parseASCLLStringFromBytes(data, 0, data.length));
		    return msg;
		}
		//车载设备版本数据
		public SchedulingMsg parseEquipmentMsg(PackageData pkg) {
			
			byte[] data = pkg.getMsgBodyBytes();
			
			SchedulingMsg msg = new SchedulingMsg();
			msg.setImei(pkg.getMsgHeader().getImei());
			msg.setPkg(pkg);
			msg.setMainCmd(pkg.getMsgHeader().getMsgId());
			int versions = parseIntFromBytes(data, 1, 1);
			int y = parseIntFromBytes(data, 2, 1);
			int m = parseIntFromBytes(data, 3, 1);
			int d = parseIntFromBytes(data, 4, 1);
			int h = parseIntFromBytes(data, 5, 1);
			String dataString = new String();
			dataString = "Version:"+Integer.toHexString(versions)+"  Time:"+Integer.toHexString(y)+"-"+
			Integer.toHexString(m)+"-"+Integer.toHexString(d)+"-"+Integer.toHexString(h)+":00:00";
			msg.setData(dataString);
			return msg;
		}
		//车载设备应答数据-85  //处理点名应答
		public SchedulingMsg parseTerOrderRsp(PackageData pkg) {
			
			byte[] data = pkg.getMsgBodyBytes();
			SchedulingMsg msg = new SchedulingMsg();
			
			msg.setImei(pkg.getMsgHeader().getImei());
			msg.setPkg(pkg);
			//主信令
			msg.setMainCmd(parseIntFromBytes(data, 0, 1));
			//子信令
			msg.setSubCmd(parseIntFromBytes(data, 1, 1));
			//标志
			msg.setFlag(parseIntFromBytes(data, 2, 1));
			return msg;
		}


	public BatchWritePhoneReqMsg parseBatchWritePhoneReqMsg(PackageData pkg) {

		byte[] data = pkg.getMsgBodyBytes();
		BatchWritePhoneReqMsg msg = new BatchWritePhoneReqMsg();

		//结果回复
		msg.setPage(parseIntFromBytes(data, 1, 1));
		//已存入号码数
		return msg;
	}


	public BatchWriteManagerPhoneReplyMsg parseWriteManage(PackageData pkg) {

		byte[] data = pkg.getMsgBodyBytes();
		BatchWriteManagerPhoneReplyMsg msg = new BatchWriteManagerPhoneReplyMsg();

		msg.setImei(pkg.getMsgHeader().getImei());
		//结果回复
		msg.setResult(parseIntFromBytes(data, 1, 1));
		return msg;
	}


	/**
	 * 解析删除全部回复
	 * @param pkg
	 * @return
	 */
	public DelPhoneReplyMsg parseDelPhone(PackageData pkg) {

		byte[] data = pkg.getMsgBodyBytes();
		DelPhoneReplyMsg msg = new DelPhoneReplyMsg();

		msg.setImei(pkg.getMsgHeader().getImei());
		//结果回复
		msg.setResult(parseIntFromBytes(data, 1, 1));
		//删除类型
		msg.setDelType(parseIntFromBytes(data, 2, 1));
		return msg;
	}


	/**
	 * 解析批量号码请求应答
	 * @param pkg
	 * @return
	 */
	public BatchWritePhoneReplyMsg parsBatchWritePhone(PackageData pkg) {

		byte[] data = pkg.getMsgBodyBytes();
		BatchWritePhoneReplyMsg msg = new BatchWritePhoneReplyMsg();

		msg.setImei(pkg.getMsgHeader().getImei());
		//结果回复
		msg.setResult(parseIntFromBytes(data, 1, 1));
		return msg;
	}
		
		//查询参数配置-7d
		public TerSettingMsg parseTerSettingMsg(PackageData pkg) {
			
			byte[] data = pkg.getMsgBodyBytes();
			TerSettingMsg msg = new TerSettingMsg();
			
			msg.setImei(pkg.getMsgHeader().getImei());
			msg.setPkg(pkg);
			msg.setSubCmd(parseIntFromBytes(data, 0, 1));
			msg.setB1(parseIntFromBytes(data, 1, 1));
			msg.setB2(parseIntFromBytes(data, 2, 1));
			msg.setSpeed(parseIntFromBytes(data, 3, 1));
			msg.setPilao(parseIntFromBytes(data, 4, 1));
			msg.setStop(parseIntFromBytes(data, 5, 1));
			msg.setOilHigh(parseIntFromBytes(data, 6, 1));
			msg.setOilLow(parseIntFromBytes(data, 7, 1));
			msg.setTemHigh(parseIntFromBytes(data, 8, 1));
			msg.setOilLow(parseIntFromBytes(data, 8, 1));
			String datasString = new String();
			datasString = msg.getB1()+","+msg.getB2()+","+msg.getSpeed()+","+msg.getPilao()+
					","+msg.getStop()+","+msg.getOilHigh()+","+msg.getOilLow()+","+msg.getTemHigh()+","+msg.getTemLow();
			msg.setData(datasString);
			
			return msg;
		}
		//短信功能结果返回-7b
		public TerSmsConfigMsg parseSmsConfigMsg(PackageData pkg) {
			byte[] data = pkg.getMsgBodyBytes();
			TerSmsConfigMsg msg = new TerSmsConfigMsg();
			msg.setMainCmd(pkg.getMsgHeader().getMsgId());
			msg.setPkg(pkg);
			msg.setImei(pkg.getMsgHeader().getImei());
			msg.setSubCmd(parseIntFromBytes(data, 0, 1));
			msg.setConfigHigh(parseIntFromBytes(data, 1, 1));
			msg.setConfigLow(parseIntFromBytes(data, 2, 1));
			msg.setConfig((msg.getConfigHigh() << 8) | msg.getConfigLow());
			return msg;
		}
		
		//服务短信号码设置-91
		public TerPhoneRspMsg parseTerPhoneRspMsg(PackageData pkg) {
			byte[] data = pkg.getMsgBodyBytes();
			TerPhoneRspMsg msg = new TerPhoneRspMsg();
			msg.setMainCmd(pkg.getMsgHeader().getMsgId());
			msg.setPkg(pkg);
			msg.setImei(pkg.getMsgHeader().getImei());
			msg.setSubCmd(parseIntFromBytes(data, 0, 1));
			msg.setMessage(parseASCLLStringFromBytes(data, 1, data.length-1));
			return msg;
		}
		
		//解析扫码枪
		public ScannerMsg parseScannerMsg(PackageData pkg) {
			
			byte[] data = pkg.getMsgBodyBytes();
			ScannerMsg msg = new ScannerMsg();
			msg.setpData(pkg);
			msg.setImei(pkg.getMsgHeader().getImei());
			msg.setSubSigal(parseIntFromBytes(data, 0, 1));
			msg.setLongTime(DateTimeUtil.stringToDateTime(parseS288DateString(data, 1)).getTime());
			msg.setPointType(parseIntFromBytes(data, 7, 1));
			
			//纬度
			double latitude = parseLonLat(getByteRange(data, 8, 4)); 
			msg.setLatitude(Double.parseDouble(NumberUtils.numFormat(latitude, 6)));
			//经度
			double longitude = parseLonLat(getByteRange(data, 12, 4)); 
			msg.setLongitude(Double.parseDouble(NumberUtils.numFormat(longitude, 6)));
			
			msg.setBarcode(parseASCLLStringFromBytes(data, 18, data.length-19));
			
			return msg;
		}
		
		
		public TerminalReplyMsg parseSMSRespMsg(PackageData pkg) {
			TerminalReplyMsg terMsg = new TerminalReplyMsg();
			terMsg.setImei(pkg.getMsgHeader().getImei());
			byte[] data = pkg.getMsgBodyBytes();
			terMsg.setResult(parseUTF8StringFromBytes(data, 0, data.length));
			return terMsg;
		}

		public CameraReplyMsg parseCameraReplyMsg(PackageData pkg) {
			byte[] msgBodyBytes = pkg.getMsgBodyBytes();
			ByteBuf msgBody = null;
			try {
				msgBody = Unpooled.copiedBuffer(msgBodyBytes);
				short cmd = msgBody.getUnsignedByte(0);
				String imei = pkg.getMsgHeader().getImei();
				if (cmd == CameraReplyMsg.CAPTURE_SENDING) {
					short chunkNum = msgBody.getUnsignedByte(1);
					return new CameraReplyMsg.CaptureSending(imei, (int) chunkNum);
				} else if (cmd == CameraReplyMsg.RECEIVE_SUCCESS) {
					return new CameraReplyMsg.ReceiveSuccess(imei);
				}
			} finally {
				ReferenceCountUtil.release(msgBody);
			}
			return null;
		}

	public CameraDataMsg parseCameraDataMsg(PackageData pkg) {
		byte[] msgBodyBytes = pkg.getMsgBodyBytes();
		ByteBuf msgBody = null;
		try {
			msgBody = Unpooled.copiedBuffer(msgBodyBytes);
			short chunk = msgBody.getUnsignedByte(0);
			byte[] data = new byte[msgBody.readableBytes() - 1];
			msgBody.getBytes(1, data);
			CameraDataMsg cameraDataMsg = new CameraDataMsg();
			Session session = pkg.getSession();
			String fileId = session.getCtx().channel().attr(PacketConstant.FILE_ID_ATTR_KEY).get();
			cameraDataMsg.setFileId(fileId);
			cameraDataMsg.setChunk((int) chunk);
			cameraDataMsg.setData(data);
			return cameraDataMsg;
		} finally {
			ReferenceCountUtil.release(msgBody);
		}
	}

	public PunchMsg parseSwipeIdMsg(PackageData pkg) {
		byte[] msgBodyBytes = pkg.getMsgBodyBytes();
		ByteBuf msgBody = null;
		ByteBuf location = null;
		ByteBuf rfid = null;
		try {
			msgBody = Unpooled.copiedBuffer(msgBodyBytes);
			//子信令
			byte subCmd = msgBody.readByte();
			String imei = pkg.getMsgHeader().getImei();
			PunchMsg punchMsg = new PunchMsg();
			punchMsg.setImei(imei);
			// 设备打卡
			punchMsg.setPunchMethod(1);
			// 正常打卡
			punchMsg.setPunchStatus(1);
			// 打卡
			punchMsg.setPunchType(1);
			//有效性
			msgBody.readByte();
			//位置信息
			location = Unpooled.copiedBuffer(msgBody.readBytes(15));
			//ID号码
			rfid =  Unpooled.copiedBuffer(msgBody.readBytes(4));
			punchMsg.setCardNumber(String.valueOf(rfid.readUnsignedInt()));
			int isPointed = location.getByte(14);
			boolean b = isPointed == 1;
			punchMsg.setReusePos(!b);
			//时间
			byte[] dateBcdByteArr = new byte[6];
			location.readBytes(dateBcdByteArr);
			String dateTime = BCD8421Operater.bcdString(dateBcdByteArr);
			long longTime = DateTimeUtil.bcdStringToDateTime(dateTime).getTime();
			int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
			longTime = DateTimeUtil.fixGpsTimeReset(longTime);
			dateTime = DateTimeUtil.getUTCTime(longTime);
			punchMsg.setPunchTime(dateTime);
			if (b) {
				byte[] tempByteArr = new byte[4];
				//纬度
				location.readBytes(tempByteArr);
				double latitude = parseLonLat(tempByteArr);
				punchMsg.setLat(Double.parseDouble(NumberUtils.numFormat(latitude, 6)));
				//经度
				location.readBytes(tempByteArr);
				double longitude = parseLonLat(tempByteArr);
				punchMsg.setLon(Double.parseDouble(NumberUtils.numFormat(longitude, 6)));
			}
			log.info("刷卡ID上报对象{},{}", JSON.toJSONString(punchMsg),isPointed);
			return punchMsg;
		} finally {
			ReferenceCountUtil.release(msgBody);
			ReferenceCountUtil.release(location);
			ReferenceCountUtil.release(rfid);
		}
	}

	public PunchMsg parsePunchMsg(PackageData pkg) {
		byte[] msgBodyBytes = pkg.getMsgBodyBytes();
		ByteBuf msgBody = null;
		try {
			msgBody = Unpooled.copiedBuffer(msgBodyBytes);
			byte subCmd = msgBody.readByte();
			// 固定子信令，协议没说明具体含义
			if(subCmd != 0x02) {
				return null;
			}

			String imei = pkg.getMsgHeader().getImei();
			PunchMsg punchMsg = new PunchMsg();
			punchMsg.setImei(imei);
			// 设备打卡
			punchMsg.setPunchMethod(1);
			// 正常打卡
			punchMsg.setPunchStatus(1);
			// 打卡
			punchMsg.setPunchType(1);

			int rfidEndIndex = ByteBufUtil.indexOf(PacketConstant.RFID_END_SYMBOLS, msgBody);
			CharSequence rfid = msgBody.readCharSequence(rfidEndIndex - msgBody.readerIndex(), StandardCharsets.UTF_8);
			punchMsg.setCardNumber(Objects.toString(rfid));

			// 跳过结束符
			msgBody.skipBytes(PacketConstant.RFID_END_SYMBOLS.readableBytes());

			// 0x41代表有定位，否则未定位
			boolean isPointed = msgBody.readByte() == 0x41;
			punchMsg.setReusePos(!isPointed);


			//时间
			byte[] dateBcdByteArr = new byte[6];
			msgBody.readBytes(dateBcdByteArr);
			String dateTime = BCD8421Operater.bcdString(dateBcdByteArr);
			long longTime = DateTimeUtil.bcdStringToDateTime(dateTime).getTime();
			int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
			longTime = DateTimeUtil.fixGpsTimeReset(longTime);
			dateTime = DateTimeUtil.getUTCTime(longTime);
			punchMsg.setPunchTime(dateTime);

			if (isPointed) {
				byte[] tempByteArr = new byte[4];
				//纬度
				msgBody.readBytes(tempByteArr);
				double latitude = parseLonLat(tempByteArr);
				punchMsg.setLat(Double.parseDouble(NumberUtils.numFormat(latitude, 6)));
				//经度
				msgBody.readBytes(tempByteArr);
				double longitude = parseLonLat(tempByteArr);
				punchMsg.setLon(Double.parseDouble(NumberUtils.numFormat(longitude, 6)));
			}
			return punchMsg;
		} finally {
			ReferenceCountUtil.release(msgBody);
		}
	}

	private void handleS208ConsumeSwitchSignal(LocationMsg msg, String imei, int terInfo) {
		Map<String, String> consumeSwitchSignalMap = getS208ConsumeSwitchSignal(imei);
		if (CollectionUtils.isEmpty(consumeSwitchSignalMap)) {
			return;
		}
 		for (Map.Entry<String, String> entry : consumeSwitchSignalMap.entrySet()) {
			Integer line = PacketAlarm.ALARM_LINE_MAP.get(entry.getKey());
			Integer alarmSwitch = PacketAlarm.bitAlarmS208Map.get(terInfo, line);
			if (Objects.nonNull(alarmSwitch)) {
				// S208车门和状态特殊处理：协议里的0.开 1.关 -> 平台里的0.关 1.开，保持和R12LE一致
				if (Objects.equals(alarmSwitch, 1)) {
					msg.getExDataMap().put(entry.getValue(), "0");
				} else {
					msg.getExDataMap().put(entry.getValue(), "1");
				}
			}
		}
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

}
