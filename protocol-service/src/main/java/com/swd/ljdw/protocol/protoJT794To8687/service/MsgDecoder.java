package com.swd.ljdw.protocol.protoJT794To8687.service;

import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.constant.*;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.pojo.WifiInfo;
import com.swd.ljdw.protocol.protoJT794.common.ParamConstant;
import com.swd.ljdw.protocol.protoJT794.entity.AttachInfo;
import com.swd.ljdw.protocol.protoJT794.entity.MsgHeader;
import com.swd.ljdw.protocol.protoJT794.entity.PackageData;
import com.swd.ljdw.protocol.protoJT794.entity.request.*;
import com.swd.ljdw.protocol.protoJT794.service.LocationMsgDecoder;
import com.swd.ljdw.protocol.protoJT794To8687.common.PacketConstant;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.util.*;
import io.netty.util.internal.MacAddressUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Slf4j
@Component("msgDecoderJT794To8687")
public class MsgDecoder extends MsgDecoderBase{

	@Autowired
	private TerminalService terminalService;

	@Autowired
	private LocationMsgDecoder locationMsgDecoder;

    public PackageData parsePackageData(byte[] data) {
        //去掉分隔符之后，最后一位就是校验码
        int checkSumInPkg = BitOperator.oneByteToInteger(data[data.length - 1]);
        int calculatedCheckSum = BitOperator.getChecksumXOR(data, 0, data.length - 2);
        if (checkSumInPkg != calculatedCheckSum) {
            log.warn("检验码不一致,pkg:{},calculated:{}", checkSumInPkg, calculatedCheckSum);
            return null;
        }

        PackageData ret = new PackageData();
        ret.setCheckSum(checkSumInPkg);

        // 1. 消息头
		MsgHeader msgHeader = parseMsgHeaderFromBytes(data);
        ret.setMsgHeader(msgHeader);

        // 2. 消息体; 有子包信息,消息体起始字节后移四个字节:消息包总数+包序号
        int msgBodyByteStartIndex = 12;
        if (msgHeader.isHasSubPackage()) {
            msgBodyByteStartIndex = 16;
        }
        byte[] tmp = new byte[msgHeader.getMsgBodyLength()];
        System.arraycopy(data, msgBodyByteStartIndex, tmp, 0, tmp.length);
        ret.setMsgBodyBytes(tmp);
        return ret;
    }

    private MsgHeader parseMsgHeaderFromBytes(byte[] data) {
        MsgHeader msgHeader = new MsgHeader();
        // 1. 消息ID
        msgHeader.setMsgId(parseIntFromBytes(data, 0, 2));

        // 2. 消息体属性=================>
        int msgBodyProps = parseIntFromBytes(data, 2, 2);
        msgHeader.setMsgBodyPropsField(msgBodyProps);
        // [ 0-9 ] 0000,0011,1111,1111(3FF)(消息体长度)
        msgHeader.setMsgBodyLength(BitOperator.getBitRange(msgBodyProps,0,9));
        // [10-12] 0001,1100,0000,0000(1C00)(加密类型)
        msgHeader.setEncryptionType(BitOperator.getBitRange(msgBodyProps,10,12));
        // [ 13_ ] 0010,0000,0000,0000(2000)(是否有子包)
        msgHeader.setHasSubPackage(BitOperator.getBitAt(msgBodyProps,13) == 1);
        // [14-15] 1100,0000,0000,0000(C000)(保留位)
        msgHeader.setReservedBit(BitOperator.getBitRange(msgBodyProps,14,15) + "");
        // 消息体属性 word(16)<=================

        // 3. 终端手机号 bcd[6];实际为IMEI
//        msgHeader.setTerminalPhone(String.format("%012d", Long.valueOf(parseBcdStringFromBytes(data, 4, 6))));
        msgHeader.setTerminalPhone(NumberUtils.addZeroForNum(Long.valueOf(parseBcdStringFromBytes(data, 4, 6)), 12));

        // 4. 消息流水号 word(16) 按发送顺序从 0 开始循环累加
        msgHeader.setFlowId(parseIntFromBytes(data, 10, 2));

        // 5. 消息包封装项
        // 有子包信息
        if (msgHeader.isHasSubPackage()) {
            // 消息包封装项字段
            msgHeader.setPackageInfoField(parseIntFromBytes(data, 12, 4));
            // byte[0-1] 消息包总数
            msgHeader.setTotalSubPackage(parseIntFromBytes(data, 12, 2));
            // byte[2-3] 包序号 从 1 开始
            msgHeader.setSubPackageSeq(parseIntFromBytes(data, 14, 2));
        }
        return msgHeader;
    }

    public RegisterMsg toTerminalRegisterMsg(PackageData packageData) {
        RegisterMsg ret = new RegisterMsg();
        ret.setPkgData(packageData);
        byte[] data = packageData.getMsgBodyBytes();

        // 1. byte[0-1] 省域ID
        // 设备安装车辆所在的省域，省域ID采用GB/T2260中规定的行政区划代码6位中前两位
        // 0保留，由平台取默认值
        ret.setProvinceId(parseIntFromBytes(data, 0, 2));
        // 2. byte[2-3] 设备安装车辆所在的市域或县域,市县域ID采用GB/T2260中规定的行 政区划代码6位中后四位
        // 0保留，由平台取默认值
        ret.setCityId(parseIntFromBytes(data, 2, 2));
        // 3. byte[4-8] 制造商ID(BYTE[5]) 5 个字节，终端制造商编码
        ret.setManufacturerId(parseStringFromBytes(data, 4, 5));
        // 4. byte[9-16] 终端型号(BYTE[8]) 八个字节， 此终端型号 由制造商自行定义 位数不足八位的，补空格。
        ret.setTerminalType(parseStringFromBytes(data, 9, 8));
        // 5. byte[17-23] 终端ID(BYTE[7]) 七个字节， 由大写字母 和数字组成， 此终端 ID由制造 商自行定义
        ret.setTerminalId(parseStringFromBytes(data, 17, 7));
        // 6. byte[24] 车牌颜色(BYTE) 车牌颜 色按照JT/T415-2006 中5.4.12 的规定
        ret.setLicensePlateColor(parseIntFromBytes(data, 24, 1));
        // 7. byte[25-x] 车牌(STRING) 公安交 通管理部门颁 发的机动车号牌
        ret.setLicensePlate(parseStringFromBytes(data, 25, data.length - 25));

        return ret;
    }

    public LocationBatchMsg toLocationInfoUploadBatchMsg(PackageData packageData) {
    	byte[] data = packageData.getMsgBodyBytes();
    	int batchSize = parseIntFromBytes(data, 0, 2);
    	int posType = parseIntFromBytes(data, 2, 1);
    	int startIndex = 3;
    	List<byte[]> posByteList = new ArrayList<>(batchSize);
    	for(int i=0;i<batchSize;i++) {
    		int len = parseIntFromBytes(data, startIndex, 2);
    		startIndex+=2;
    		posByteList.add(getByteRange(data, startIndex, len));
    		startIndex+=len;
    	}
    	List<LocationMsg> posList = new ArrayList<>(batchSize);
    	String imei = PacketConstant.phoneToImei(packageData.getMsgHeader().getTerminalPhone());
    	for(byte[] posByte:posByteList) {
    		LocationMsg msg = byte2LocationInfo(posByte, imei);
    		msg.setImei(imei);
    		posList.add(msg);
    	}
    	LocationBatchMsg locationBatch = new LocationBatchMsg();
    	locationBatch.setLocationInfoMsg(posList);
    	locationBatch.setPosType(posType);
    	locationBatch.setPkgData(packageData);
    	return locationBatch;
    }

    public LocationMsg toLocationMsg(PackageData packageData) {
    	byte[] data = packageData.getMsgBodyBytes();
    	String imei = PacketConstant.phoneToImei(packageData.getMsgHeader().getTerminalPhone());
    	LocationMsg locationMsg = byte2LocationInfo(data, imei);
    	locationMsg.setPkgData(packageData);
    	return locationMsg;
    }

    private LocationMsg byte2LocationInfo(byte[] data, String imei) {
        Terminal ter = terminalService.getTypeByImei(imei);
        int machineTypeId = ter.getMachineTypeId();

        LocationMsg ret = new LocationMsg();
        // 1. byte[0-3] 报警标志(DWORD(32))
		int alarmFlag = parseIntFromBytes(data, 0, 4);
		ret.setAlarmFlag(alarmFlag);
        // 2. byte[4-7] 状态(DWORD(32))
        int statusFlag = parseIntFromBytes(data, 4, 4);
        ret.setStatusFlag(statusFlag);
        if(!ter.getWireless()
				&& !MachineTypeEnum.S706L.equalByMachineId(machineTypeId)
				&& !MachineTypeEnum.S716L.equalByMachineId(machineTypeId)) {
            if(BitOperator.getBitAt(statusFlag, 0)==1) {
            	ret.getStatusSet().add(PositionStatus.STATUS_ACCON);
            	ret.getExDataMap().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Acc_On_Stop.toString());
            }else{
            	ret.getExDataMap().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Ext_Acc_Off.toString());
            }
        }
		if (MachineTypeEnum.S718L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S708L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.R16L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.XYR_JT808_2013_LIST.contains(machineTypeId)) {
			if(BitOperator.getBitAt(statusFlag, 6)==1) {
				ret.getStatusSet().add(PositionStatus.STATUS_LOCK);
			} else {
				ret.getStatusSet().add(PositionStatus.STATUS_UNLOCK);
			}
		}
        if(BitOperator.getBitAt(statusFlag, 10)==1) {
        	ret.getStatusSet().add(PositionStatus.STATUS_OILOFF);
        }
        // 3. byte[8-11] 纬度(DWORD(32)) 以度为单位的纬度值乘以10^6，精确到百万分之一度
        if (BitOperator.getBitAt(statusFlag, 2)==0) {//北纬
        	 ret.setLatitude(Double.parseDouble(NumberUtils.numFormat(parseIntFromBytes(data, 8, 4)/1000000D, 6)));
		}else {
			 ret.setLatitude(-Double.parseDouble(NumberUtils.numFormat(parseIntFromBytes(data, 8, 4)/1000000D, 6)));
		}
        // 4. byte[12-15] 经度(DWORD(32)) 以度为单位的经度值乘以10^6，精确到百万分之一度
       if (BitOperator.getBitAt(statusFlag, 3)==0) {//东经
    	      ret.setLongitude(Double.parseDouble(NumberUtils.numFormat(parseIntFromBytes(data, 12, 4)/1000000D, 6)));
	   }else {
		      ret.setLongitude(-Double.parseDouble(NumberUtils.numFormat(parseIntFromBytes(data, 12, 4)/1000000D, 6)));
	   }
        // 5. byte[16-17] 高程(WORD(16)) 海拔高度，单位为米（ m）
        ret.setHigh(parseIntFromBytes(data, 16, 2));
        // byte[18-19] 速度(WORD) 1/10km/h
        ret.setSpeed(parseIntFromBytes(data, 18, 2)/10);
        // byte[20-21] 方向(WORD) 0-359，正北为 0，顺时针
        ret.setDirection(parseIntFromBytes(data, 20, 2));
        // byte[22-x] 时间(BCD[6]) YY-MM-DD-hh-mm-ss
        // GMT+8 时间，本标准中之后涉及的时间均采用此时区
        ret.setLongTime(DateTimeUtil.bcdStringToDateTime(parseBcdStringFromBytes(data, 22, 6)).getTime());

        Map<Integer,AttachInfo> attachMap = new HashMap<>();
        Map<Integer,AttachInfo> attachExtMap = new HashMap<>();
        //附加信息解析
        int startIndex = 28;
        while (data.length-(startIndex-1)>=3) {
            int additionalId = parseIntFromBytes(data, startIndex, 1);
            startIndex++;
            int additionalLength = parseIntFromBytes(data, startIndex, 1);
            startIndex++;
            byte[] bs = getByteRange(data, startIndex, additionalLength);
            startIndex+=additionalLength;

            if(PacketConstant.ATTACH_FLAG == additionalId) {
                int len = 0;
                int id = 0;
                int j = 0;
				while (j + 5 <= bs.length) {//剩余长度不足5，则不处理
					len = parseIntFromBytes(bs, j, 2);
					j += 2;
					if (j + len <= bs.length) {
						id = parseIntFromBytes(bs, j, 2);
						j += 2;
						byte[] exData = new byte[len - 2];
						System.arraycopy(bs, j, exData, 0, len-2);
						attachExtMap.put(id, new AttachInfo(id, len, exData));
						j += exData.length;
					}
				}
            }else {
            	attachMap.put(additionalId, new AttachInfo(additionalId, additionalLength, bs));
            }
        }
		if (ter.getWireless() && MachineTypeEnum.XYR_JT808_2013_LIST.contains(machineTypeId)) {
			// 拆除报警（无线才有）
			if (BitOperator.getBitAt(ret.getAlarmFlag(), 17) == 1) {
				ret.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_TEAR);
			}
		}

		if (MachineTypeEnum.XYR_JT808_2013_LIST.contains(machineTypeId)) {
			// 震动报警
			if (BitOperator.getBitAt(ret.getAlarmFlag(), 15) == 1) {
				ret.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SHAKING);
			}
			// 低电报警
			if (BitOperator.getBitAt(ret.getAlarmFlag(), 16) == 1) {
				ret.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_POWER_LACK);
			}
		}
        //直接解析附加信息
        toLocationInfoUploadMsgAttach(ret, attachMap, machineTypeId);
        //解析附加信息中的扩展
        locationMsgDecoder.parseLocationByMachineType(ret, machineTypeId, attachExtMap);
		//解析WiFi定位信息
		//暂时注释掉，S13目前不接入WiFi定位
		//parserWifiLocate(ret, machineTypeId, attachExtMap);
        return ret;
    }
	//定位方式
	private void parserWifiLocate(LocationMsg locationMsg, int machineTypeId, Map<Integer, AttachInfo> attachExtMap) {
		if (!MachineTypeEnum.S13.equalByMachineId(machineTypeId)) {
			return;
		}
		AttachInfo attachInfo = attachExtMap.get(PacketConstant.ATTACH_EXT_FLAG_B9);
		if (attachInfo == null) {
			return;
		}
		byte[] infoData = attachInfo.getInfoData();
		int wifiCnt = parseIntFromBytes(infoData, 0, 1);

		String wifiMac = parseASCLLStringFromBytes(infoData, 1, infoData.length - 1);
		locationMsg.setWifiInfoList(parserMacFromASCLLString(wifiCnt, wifiMac));
	}

	private List<WifiInfo> parserMacFromASCLLString(Integer wifiCnt, String wifiMac) {
		if (StringUtil.isBlank(wifiMac)) {
			return new ArrayList<>();
		}

		List<WifiInfo> wifiInfoList = new ArrayList<>();
		WifiInfo wifiInfo;
		String[] wifis = wifiMac.split(",");
		for (int i = 0; i < wifis.length; i += 2) {
			wifiInfo = new WifiInfo();
			wifiInfo.setMac(wifis[i]);
			wifiInfo.setOrgMac(HexStringUtils.hexString2Bytes(wifis[i].replace(":", "")));
			boolean minus = wifis[i+1].contains("-");
			byte[] signalData = HexStringUtils.hexString2Bytes(wifis[i + 1].replace("-", ""));
			wifiInfo.setSignal(minus ? -parseIntFromBytes(signalData, 0, signalData.length) : parseIntFromBytes(signalData, 0, signalData.length));
			wifiInfoList.add(wifiInfo);
		}
		return wifiInfoList;
	}
	private void toLocationInfoUploadMsgAttach(LocationMsg ret, Map<Integer, AttachInfo> attachMap, int machineTypeId) {
		AttachInfo mileageInfo = attachMap.get(PacketConstant.ATTACH_ID_MILEAGE);
		if(mileageInfo!=null) {
			// 里程
			ret.setMileage(BitOperator.bytes2Long(mileageInfo.getInfoData()));
		}

		if(MachineTypeEnum.S19.equalByMachineId(machineTypeId)) {
//			AttachInfo voltageInfo = attachMap.get(PacketConstant.ATTACH_ID_VOLTAGE_S19);
//			if(voltageInfo!=null) {
//				//已经除以10了，乘以100得到毫伏
//				Integer volt = BitOperator.byteToInteger(voltageInfo.getInfoData())*100;
//				ret.getExDataMap().put(LocationEumDef.Ext_Voltage, volt.toString());
//			}

			AttachInfo powerInfo = attachMap.get(PacketConstant.ATTACH_ID_POWER_PERCENT_S19);
			if(powerInfo!=null) {
				Integer percent = BitOperator.byteToInteger(powerInfo.getInfoData());
				ret.getExDataMap().put(LocationEumDef.Ext_Power_Percent, percent.toString());
			}
			return;
		}

		if (MachineTypeEnum.S5LC.equalByMachineId(machineTypeId)) {

			AttachInfo temperatureInfo = attachMap.get(PacketConstant.ATTACH_ID_TEMPERATURE_S5LC);
			if (temperatureInfo != null && temperatureInfo.getInfoLen() == 2) {
				//温度    t1表示正负(1为负) t2表示值
				int sign = parseIntFromBytes(temperatureInfo.getInfoData(), 0, 1);
				int t = parseIntFromBytes(temperatureInfo.getInfoData(), 1, 1);
				if (t != 0xFF) {
					ret.getExDataMap().put(LocationEumDef.Ext_Temperature, sign == 1 ? -t + "" : t + "");
				}
			}

			AttachInfo oilInfo = attachMap.get(PacketConstant.ATTACH_ID_OIL_S5LC);
			if (oilInfo != null) {
				int res = parseIntFromBytes(oilInfo.getInfoData(), 0, 2);
				ret.getExDataMap().put(LocationEumDef.Ext_Resistance, res + "");
				if(oilInfo.getInfoLen()==4){
					int resex = parseIntFromBytes(oilInfo.getInfoData(), 2, 2);
					ret.getExDataMap().put(LocationEumDef.Ext_Resistance_EX, resex + "");
				}
			}
		}

		// 20211018 S105L新增LBS定位
		if (MachineTypeEnum.S105L.equalByMachineId(machineTypeId)
			|| MachineTypeEnum.R12L.equalByMachineId(machineTypeId)
			|| MachineTypeEnum.R16L.equalByMachineId(machineTypeId)
			|| MachineTypeEnum.V8S.equalByMachineId(machineTypeId)
			|| MachineTypeEnum.R12LS.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.C8.equalByMachineId(machineTypeId)) {
			AttachInfo attachInfo = attachMap.get(PacketConstant.ATTACH_ID_LBS_LOCATION);
			if (Objects.nonNull(attachInfo)) {
				byte[] infoData = attachInfo.getInfoData();
				//基站定位信息 目前只支持单基站，取第一个基站信息
				byte[] cellData = getByteRange(infoData, 1, 10);
				ret.setLocateType(LocationEumDef.POINT_TYPE_CELL);
				ret.setMcc(parseIntFromBytes(cellData, 0, 2));
				ret.setMnc(parseIntFromBytes(cellData, 2, 1));
				ret.setLac(parseIntFromBytes(cellData, 3, 2));
				ret.setCellid(parseIntFromBytes(cellData, 5, 4));
			}
		}

		if (MachineTypeEnum.R16L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.R12L.equalByMachineId(machineTypeId)) {
			AttachInfo voltage = attachMap.get(PacketConstant.ATTACH_ID_VOLTAGE_EXT);
			if (Objects.nonNull(voltage)) {
				int volt = BitOperator.byteToInteger(getByteRange(voltage.getInfoData(), 0, 2)) * 10;
				ret.getExDataMap().put(LocationEumDef.Ext_Voltage, Objects.toString(volt));
			}

			AttachInfo status = attachMap.get(PacketConstant.ATTACH_ID_STATUS);
			if (Objects.nonNull(status) && (status.getInfoData()[1] & 0x02) != 0) {
				ret.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_TEAR_DOWN);
			}
		}

		if (MachineTypeEnum.R12L.equalByMachineId(machineTypeId)
			|| MachineTypeEnum.R16L.equalByMachineId(machineTypeId)) {
			AttachInfo attachInfo = attachMap.get(PacketConstant.ATTACH_ID_WIFI_LOCATION_EC);
			if (Objects.nonNull(attachInfo)) {
				byte[] infoData = attachInfo.getInfoData();
				int wifiCount = parseIntFromBytes(infoData, 0, 1);
				int wifiInfoStartIndex = 1;
				for (int num = 0; num < wifiCount; num++) {
					WifiInfo wifiInfo = new WifiInfo();
					byte[] orgMac = getByteRange(infoData, wifiInfoStartIndex, 6);
					wifiInfo.setMac(MacAddressUtil.formatAddress(orgMac));
					wifiInfo.setOrgMac(orgMac);
					wifiInfoStartIndex = wifiInfoStartIndex + 6;
					wifiInfo.setSignal(parseIntFromBytes(infoData, wifiInfoStartIndex,1));
					wifiInfoStartIndex = wifiInfoStartIndex + 1;
					ret.getWifiInfoList().add(wifiInfo);
				}
				ret.setLocateType(LocationEumDef.POINT_TYPE_WIFI);
			}
		}

		if (MachineTypeEnum.S718L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S708L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S21L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.i1.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CX11.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.IX106.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.IX608.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.IX609.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.iX103.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CX601.equalByMachineId(machineTypeId)
		) {
			AttachInfo voltageInfo = attachMap.get(PacketConstant.ATTACH_ID_VOLTAGE);
			if (Objects.nonNull(voltageInfo)) {
				byte[] infoData = voltageInfo.getInfoData();
				ret.getExDataMap().put(LocationEumDef.Ext_Voltage, Objects.toString(BitOperator.byteToInteger(infoData) * 100));
			}

			AttachInfo iccidInfo = attachMap.get(PacketConstant.ATTACH_ID_ICCID_S718L);
			if (Objects.nonNull(iccidInfo)) {
				ret.setIccid(new String(iccidInfo.getInfoData(), StandardCharsets.UTF_8));
			}

			AttachInfo multiLbsInfo = attachMap.get(PacketConstant.ATTACH_ID_MULTI_LBS_LOCATION);
			if (Objects.nonNull(multiLbsInfo)) {
				String multiLbs = new String(multiLbsInfo.getInfoData(), StandardCharsets.UTF_8);
				String[] split = multiLbs.split(",");
				//基站定位信息 目前只支持单基站，取第一个基站信息
				ret.setLocateType(LocationEumDef.POINT_TYPE_CELL);
				ret.setMcc(Integer.parseInt(split[0]));
				ret.setMnc(Integer.parseInt(split[1]));
				ret.setLac(BitOperator.byteToInteger(HexStringUtils.hexString2Bytes(HexStringUtils.adjustHexDump(split[2]))));
				ret.setCellid(BitOperator.byteToInteger(HexStringUtils.hexString2Bytes(HexStringUtils.adjustHexDump(split[3]))));
			}

			AttachInfo highInfo = attachMap.get(PacketConstant.ATTACH_ID_HIGH);
			if (Objects.nonNull(highInfo)) {
				ret.setHigh(BitOperator.byteToInteger(highInfo.getInfoData()));
			}

			AttachInfo powerPercentInfo = attachMap.get(PacketConstant.ATTACH_ID_POWER_PERCENT_S718L);
			if (Objects.nonNull(powerPercentInfo)) {
				ret.getExDataMap().put(LocationEumDef.Ext_Power_Percent, Objects.toString(BitOperator.byteToInteger(powerPercentInfo.getInfoData())));
			}
		}
		// xyr解析
		if (MachineTypeEnum.XYR_JT808_2013_LIST.contains(machineTypeId)) {
			this.parseXyrExtInfo(ret, attachMap, machineTypeId);
		}
	}

	/**
	 * 解析Xyr设备拓展信息
	 * @param ret
	 * @param attachMap
	 * @param machineTypeId
	 */
	private void parseXyrExtInfo(LocationMsg ret, Map<Integer, AttachInfo> attachMap, int machineTypeId) {
		// 电量百分比
		AttachInfo powerPercentInfo = attachMap.get(PacketConstant.ATTACH_ID_POWER_PERCENT_XYR);
		if (Objects.nonNull(powerPercentInfo)) {
			ret.getExDataMap().put(LocationEumDef.Ext_Power_Percent, Objects.toString(BitOperator.byteToInteger(powerPercentInfo.getInfoData())));
		}

		// 油量
		AttachInfo oilInfo = attachMap.get(PacketConstant.ATTACH_ID_OIL_XYR);
		if (oilInfo != null) {
			int oil = BitOperator.byteToInteger(oilInfo.getInfoData());
			ret.getExDataMap().put(LocationEumDef.Ext_Oil_Volum, oil / 10 + "");
		}

		// 无线信号强度
		AttachInfo signalInfo = attachMap.get(PacketConstant.ATTACH_ID_SIGNAL_XYR);
		if (signalInfo != null && signalInfo.getInfoLen() == 1) {
			int signal = BitOperator.byteToInteger(signalInfo.getInfoData());
			ret.setSignal(signal);
		}

		//温度
		AttachInfo temperatureInfo = attachMap.get(PacketConstant.ATTACH_ID_TEMPERATURE_XYR);
		if (temperatureInfo != null && temperatureInfo.getInfoLen() == 2) {
			//t1表示正负(1为负) t2表示值
			int t = BitOperator.byteToInteger(temperatureInfo.getInfoData());
			if (t > 32767) {
				t = t - 65536;
			}
			ret.getExDataMap().put(LocationEumDef.Ext_Temperature, BigDecimal.valueOf(t).divide(BigDecimal.valueOf(10), 1, RoundingMode.HALF_UP).toString());
		}

		//湿度
		AttachInfo humidityInfo = attachMap.get(PacketConstant.ATTACH_ID_HUMIDITY_XYR);
		if (humidityInfo != null && humidityInfo.getInfoLen() == 2) {
			// 报文为0.1%
			int h = BitOperator.byteToInteger(humidityInfo.getInfoData());
			ret.getExDataMap().put(LocationEumDef.EXT_HUMIDITY, BigDecimal.valueOf(h).divide(BigDecimal.valueOf(10), 1, RoundingMode.HALF_UP).toString());
		}

		// 2G基站解析
		AttachInfo baseStation2GInfo = attachMap.get(PacketConstant.ATTACH_ID_MULTI_2G_XRY_LOCATION);
		if (Objects.nonNull(baseStation2GInfo)) {
			byte[] infoData = baseStation2GInfo.getInfoData();
			//基站定位信息 目前只支持单基站，取第一个基站信息
			byte[] cellData = getByteRange(infoData, 1, 8);
			ret.setLocateType(LocationEumDef.POINT_TYPE_CELL);
			ret.setMcc(parseIntFromBytes(cellData, 0, 2));
			ret.setMnc(parseIntFromBytes(cellData, 2, 1));
			ret.setLac(parseIntFromBytes(cellData, 3, 2));
			ret.setCellid(parseIntFromBytes(cellData, 5, 2));
		}

		// wifi解析
		AttachInfo wifiAttachInfo = attachMap.get(PacketConstant.ATTACH_ID_MULTI_WIFI_XRY);
		if (wifiAttachInfo != null && wifiAttachInfo.getInfoData() != null) {
			byte[] infoDataBytes = wifiAttachInfo.getInfoData();
			int count = BitOperator.parseIntFromBytes(infoDataBytes, 0, 1);
			if (count > 0) {
				infoDataBytes = Arrays.copyOfRange(infoDataBytes, 1, infoDataBytes.length - 1);
				String infoData = new String(infoDataBytes, PacketShare.STRING_ASCII);
				String[] split = infoData.split(",");
				List<WifiInfo> wifiInfoList = new LinkedList<>();
				for (int index = 0; index <= split.length - 2; index = index + 2) {
					WifiInfo wifiInfo = new WifiInfo();
					wifiInfo.setMac(split[index]);
					wifiInfo.setOrgMac(HexStringUtils.hexString2Bytes(split[index].replace(":", "")));
					wifiInfo.setSignal(Integer.valueOf(split[index + 1]));
					wifiInfoList.add(wifiInfo);
				}
				ret.setLocateType(LocationEumDef.POINT_TYPE_WIFI);
				ret.setWifiInfoList(wifiInfoList);
			}
		}


		// 4G基站解析
		AttachInfo baseStation4GInfo = attachMap.get(PacketConstant.ATTACH_ID_MULTI_4G_XRY_LOCATION);
		if (Objects.nonNull(baseStation4GInfo)) {
			byte[] infoData = baseStation4GInfo.getInfoData();
			//基站定位信息 目前只支持单基站，取第一个基站信息
			byte[] cellData = getByteRange(infoData, 1, 10);
			ret.setLocateType(LocationEumDef.POINT_TYPE_CELL);
			ret.setMcc(parseIntFromBytes(cellData, 0, 2));
			ret.setMnc(parseIntFromBytes(cellData, 2, 1));
			ret.setLac(parseIntFromBytes(cellData, 3, 2));
			ret.setCellid(parseIntFromBytes(cellData, 5, 4));
		}

		// 电压解析
		AttachInfo voltageInfo = attachMap.get(PacketConstant.ATTACH_ID_XYR_VOLTAGE_EXT);
		if (Objects.nonNull(voltageInfo)) {
			Integer volt = BitOperator.byteToInteger(voltageInfo.getInfoData());
			// 报文为0.1V，转化为毫伏要乘100
			ret.getExDataMap().put(LocationEumDef.Ext_Voltage, volt * 100 + "");
		}

	}

	//解析终端通用回复
	public TerminalReplyMsg toTerminalRespMsg(PackageData packageData) {
		TerminalReplyMsg ret = new TerminalReplyMsg();
		ret.setPkgData(packageData);
        byte[] data = packageData.getMsgBodyBytes();
        ret.setDownFlowId(parseIntFromBytes(data, 0, 2));
        ret.setMsgId(parseIntFromBytes(data, 2, 2));
        ret.setResult(parseIntFromBytes(data, 4, 1));
        return ret;
	}
	//解析终端通用回复
	public TerminalReplyMsg toTerminalRespMsg_6006(PackageData packageData) {
		TerminalReplyMsg ret = new TerminalReplyMsg();
		ret.setPkgData(packageData);
		byte[] data = packageData.getMsgBodyBytes();
		if (parseIntFromBytes(data, 0, 1) == 0) {
			ret.setData(parseGB2312StringFromBytes(data, 1, data.length - 1));
		} else {
			ret.setData(parseASCLLStringFromBytes(data, 1, data.length - 1));

		}
		return ret;
	}
	//解析终端通用回复,S5L-C
	public TerminalReplyMsg toTerminalRespMsg_90(PackageData packageData) {
		TerminalReplyMsg ret = new TerminalReplyMsg();
		String imei = PacketConstant.phoneToImei(packageData.getMsgHeader().getTerminalPhone());
		Terminal ter = terminalService.getTypeByImei(imei);
		int machineTypeId = ter.getMachineTypeId();
		ret.setPkgData(packageData);

		if (MachineTypeEnum.S5LC.equalByMachineId(machineTypeId)) {
			byte[] data = packageData.getMsgBodyBytes();
			ret.setDownFlowId(packageData.getMsgHeader().getFlowId());
			ret.setMsgId(packageData.getMsgHeader().getMsgId());

			ret.setData(parseASCLLStringFromBytes(data, 1, data.length - 1));
			//from黄文忠：指令错误，设备不会回复，没有执行失败的数据回馈
			ret.setResult(TerControlConstant.TER_RESULT_OK);
		}

		if (MachineTypeEnum.V8S.equalByMachineId(machineTypeId)
				||MachineTypeEnum.S718L.equalByMachineId(machineTypeId)
				||MachineTypeEnum.S708L.equalByMachineId(machineTypeId)
				||MachineTypeEnum.S08L.equalByMachineId(machineTypeId)
				||MachineTypeEnum.W18LU.equalByMachineId(machineTypeId)
		) {
			byte[] data = packageData.getMsgBodyBytes();
			ret.setMsgId(packageData.getMsgHeader().getMsgId());
			ret.setData(parseASCLLStringFromBytes(data, 1, data.length - 1));
		}

		// 新增S312L,D80L文本解析
		if (MachineTypeEnum.S312L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.D80L.equalByMachineId(machineTypeId)) {
			byte[] data = packageData.getMsgBodyBytes();
			ret.setDownFlowId(parseIntFromBytes(data, 1, 2));
			ret.setMsgId(packageData.getMsgHeader().getMsgId());
			ret.setData(parseStringFromBytes(data, 3, data.length - 4));
			ret.setResult(TerControlConstant.TER_RESULT_OK);
		}

		return ret;
	}

	public TerminalReplyMsg toTerminalRespMsg_XYR(PackageData packageData) {
		TerminalReplyMsg ret = new TerminalReplyMsg();
		ret.setPkgData(packageData);

		byte[] data = packageData.getMsgBodyBytes();
		ret.setDownFlowId(packageData.getMsgHeader().getFlowId());
		ret.setMsgId(packageData.getMsgHeader().getMsgId());

		int len = BitOperator.parseIntFromBytes(data, 0, 4);
		ret.setData(parseStringFromBytes(data, 4, len));
		ret.setResult(TerControlConstant.TER_RESULT_OK);

		return ret;
	}

	//解析终端参数
	public TerminalReplyMsg toParamRespMsg(PackageData packageData) {
		TerminalReplyMsg paramMsg = new TerminalReplyMsg();
		paramMsg.setPkgData(packageData);
		 byte[] data = packageData.getMsgBodyBytes();
		 paramMsg.setDownFlowId(parseIntFromBytes(data, 0, 2));
		 int j =3;
		 StringBuffer buffer = new StringBuffer();
		 for (int i = 0; i <parseIntFromBytes(data, 2, 1); i++) {
			int paramId = parseIntFromBytes(data, j, 4);
			int count = parseIntFromBytes(data, j+4, 1);
			String result="";

			String paramName = ParamConstant.params.get(paramId);
			if (StringUtil.isNotBlank(paramName)) {
				if (PacketConstant.APN==paramId) {
					 result = parseASCLLStringFromBytes(data, j+5, count);
				}else if (PacketConstant.ALARM==paramId) {
					byte[] time = getByteRange(data, j+5, count);
				   result = StringUtil.parseTimeString(HexStringUtils.splitHexString(time));
				}else {
					result = parseIntFromBytes(data, j+5, count)+"";
				}
				if (PacketConstant.AGPS==paramId || PacketConstant.DISMANTLING==paramId) {
					Integer value = Integer.parseInt(result);
					result = value==1?"ON":"OFF";
				}else if (PacketConstant.LOCATE_MODE==paramId) {
					Integer value = Integer.parseInt(result);
					result = ParamConstant.locateMode.get(value);
				}else if (PacketConstant.ALARM == paramId) {

				}
				buffer.append(paramName+":"+result+";");
			}
			j+=(5+count);
		}
		paramMsg.setData(buffer.toString());
		paramMsg.setResult(TerControlConstant.TER_RESULT_OK);
		return paramMsg;
	}

	public VoiceMsg toTerminalVoiceMsg(PackageData packageData) {
		VoiceMsg voice = new VoiceMsg();
		voice.setPkgData(packageData);
		byte[] data = packageData.getMsgBodyBytes();
		MsgHeader header = packageData.getMsgHeader();
		int voiceSeqId = parseIntFromBytes(data, 0, 1);
		String imei = PacketConstant.phoneToImei(packageData.getMsgHeader().getTerminalPhone());
		voice.setImei(imei);
		voice.setVoiceSeqId(voiceSeqId);
		//无分包，既是第一个包也是最后一个包
		if(!header.isHasSubPackage()) {
			int startIndex = 1+8; //seqId 1byte; 首包 8byte;
			int contentLength = data.length -startIndex -16; //末包 16byte
	        byte[] tmp = new byte[contentLength];
	        System.arraycopy(data, startIndex, tmp, 0, contentLength);
			voice.setVoiceContent(tmp);
			return voice;
		}

		int subPkgSeq = header.getSubPackageSeq();
		//分包的第一个包
		if(subPkgSeq == 1) {
 			int startIndex = 1+8; //seqId 1byte; 首包 8byte;
			int contentLength = data.length -startIndex;
	        byte[] tmp = new byte[contentLength];
	        System.arraycopy(data, startIndex, tmp, 0, contentLength);
			voice.setVoiceContent(tmp);
			return voice;
		}
		//分包的最后一个包
		if(subPkgSeq == header.getTotalSubPackage()) {
			int startIndex = 1; //seqId 1byte;
			int contentLength = data.length -startIndex -16; //末包 16byte
	        byte[] tmp = new byte[contentLength];
	        System.arraycopy(data, startIndex, tmp, 0, contentLength);
			voice.setVoiceContent(tmp);
			return voice;
		}
		//分包的中间包
		int startIndex = 1; //seqId 1byte;
		int contentLength = data.length -startIndex;
        byte[] tmp = new byte[contentLength];
        System.arraycopy(data, startIndex, tmp, 0, contentLength);
		voice.setVoiceContent(tmp);
		return voice;
	}

}
