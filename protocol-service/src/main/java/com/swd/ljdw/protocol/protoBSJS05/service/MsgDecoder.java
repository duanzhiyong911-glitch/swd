package com.swd.ljdw.protocol.protoBSJS05.service;

import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.constant.*;
import com.swd.ljdw.protocol.pojo.WifiInfo;
import com.swd.ljdw.protocol.protoBSJS05.common.PacketConstant;
import com.swd.ljdw.protocol.protoBSJS05.entity.AttachInfo;
import com.swd.ljdw.protocol.protoBSJS05.entity.MsgHeader;
import com.swd.ljdw.protocol.protoBSJS05.entity.PackageData;
import com.swd.ljdw.protocol.protoBSJS05.entity.request.LocationMsg;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.util.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Slf4j
@Component("msgDecoderBSJA5")
public class MsgDecoder extends MsgDecoderBase{

	@Autowired
	private TerminalService terminalService;
	
    public PackageData parsePackageData(byte[] data) {
        //去掉分隔符之后，最后一位就是校验码
        int checksumInPkg = parseIntFromBytes(data, data.length - 1, 1);
        int calculatedChecksum = BitOperator.getChecksumXOR(data, 0, data.length - 2);
        if (checksumInPkg != calculatedChecksum) {
            log.warn("检验码不一致,pkg:{},calculated:{}", checksumInPkg, calculatedChecksum);
            return null;
        }
        
        PackageData pkg = new PackageData();
        pkg.setCheckSum(checksumInPkg);
        // 1.消息头
        MsgHeader msgHeader = parseMsgHeader(data);
        pkg.setMsgHeader(msgHeader);

        // 2. 消息体;
        int msgBodyByteStartIndex = 7;
        byte[] tmp = new byte[msgHeader.getMsgBodyLength()-4-1-1];//伪IP4字节 校验1字节 结尾1字节
        System.arraycopy(data, msgBodyByteStartIndex, tmp, 0, tmp.length);
        pkg.setMsgBodyBytes(tmp);
        return pkg;
    }

	//2		1		2	4		n	1	1
	//包头	主信令	包长	伪 IP		内容	校验	包尾
    private MsgHeader parseMsgHeader(byte[] data) {
        MsgHeader msgHeader = new MsgHeader();
        // 1. 消息ID
        msgHeader.setMsgId(parseIntFromBytes(data, 0, 1));
        
        // 2. 消息体属性=================>
        msgHeader.setMsgBodyLength(parseIntFromBytes(data, 1, 2));
        // 消息体属性<=================
        byte[] ipBytes = getByteRange(data, 3, 4);
        String imei = PacketConstant.parseImei(ipBytes);
        msgHeader.setImei(imei);
        msgHeader.setIpBytes(ipBytes);
        return msgHeader;
    }

    public LocationMsg toLocationMsg(PackageData pkg) {
    	byte[] data = pkg.getMsgBodyBytes();
    	String imei = pkg.getMsgHeader().getImei();
		int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
    	LocationMsg locationMsg = byte2LocationInfo(data, machineTypeId);
    	locationMsg.setImei(imei);
    	locationMsg.setPkgData(pkg);
    	//扩展信息的解析
    	byte[] exData = getByteRange(data, 34, data.length - 34);
        Map<Integer,AttachInfo> attachMap = new HashMap<>();
        int len = 0;
        int id = 0;
        int j = 0;
		while (j + 5 <= exData.length) {//剩余长度不足5，则不处理
			len = parseIntFromBytes(exData, j, 2);
			j += 2;
			if (j + len <= exData.length) {
				id = parseIntFromBytes(exData, j, 2);
				j += 2;
				byte[] ex = new byte[len - 2];
				System.arraycopy(exData, j, ex, 0, len-2);
				attachMap.put(id, new AttachInfo(id, len, ex));
				j += ex.length;
			}
		}

		parseLocationInfoStatus(locationMsg, machineTypeId);
		parseLocationInfoAttach(locationMsg, attachMap, machineTypeId);

        parserLocateType(locationMsg, machineTypeId, attachMap);
        // 20211020 S05新增LBS定位(单基站)
        parseLBSLocation(locationMsg, machineTypeId, attachMap);
        parseWifiLocation(locationMsg, machineTypeId, attachMap);
    	return locationMsg;
    }

    private void parseWifiLocation(LocationMsg locationMsg, int machineTypeId, Map<Integer, AttachInfo> attachExtMap) {
        byte[] infoDataBytes = Optional.of(attachExtMap)
                .map(map -> map.get(PacketConstant.ATTACH_EXT_FLAG_B9))
                .map(AttachInfo::getInfoData)
                .orElse(null);
        if (Objects.isNull(infoDataBytes) || Objects.equals(LocationEumDef.POINT_TYPE_GPS, locationMsg.getLocateType())) {
            return;
        }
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
            locationMsg.setLocateType(LocationEumDef.POINT_TYPE_WIFI);
            locationMsg.setWifiInfoList(wifiInfoList);
        }
    }

    /**
     * 解析基站定位
     * @param locationMsg 定位信息
     * @param machineTypeId 机器类型
     * @param attachExtMap 扩展信息
     */
    private static void parseLBSLocation(LocationMsg locationMsg, int machineTypeId, Map<Integer, AttachInfo> attachExtMap) {
        // 未定位且S05、S05L、W16L、S03、S03A、S18、S27L型号才支持基站定位
        if (!MachineTypeEnum.S05.equalByMachineId(machineTypeId)
                && !MachineTypeEnum.S05LA.equalByMachineId(machineTypeId)
                && !MachineTypeEnum.S05L.equalByMachineId(machineTypeId)
                && !MachineTypeEnum.S40.equalByMachineId(machineTypeId)
                && !MachineTypeEnum.W16L.equalByMachineId(machineTypeId)
                && !MachineTypeEnum.S03.equalByMachineId(machineTypeId)
                && !MachineTypeEnum.S03A.equalByMachineId(machineTypeId)
                && !MachineTypeEnum.S18.equalByMachineId(machineTypeId)
                && !MachineTypeEnum.S27L.equalByMachineId(machineTypeId)
                && !MachineTypeEnum.BD01.equalByMachineId(machineTypeId)) {
            return;
        }
        if (!Objects.equals(locationMsg.getLocateType(), LocationEumDef.POINT_TYPE_UNKNOWN)) {
            return;
        }

        AttachInfo LBSInfo;
        LBSInfo = attachExtMap.get(PacketConstant.ATTACH_EXT_FLAG_24);
        if (Objects.nonNull(LBSInfo)) {
            parseSingleLBSLocation(locationMsg, LBSInfo);
        }

        LBSInfo = attachExtMap.get(PacketConstant.ATTACH_EXT_FLAG_A9);
        if (Objects.nonNull(LBSInfo)) {
            parseMultiLBS2GLocation(locationMsg, LBSInfo);
        }

        LBSInfo = attachExtMap.get(PacketConstant.ATTACH_EXT_FLAG_D8);
        if (Objects.nonNull(LBSInfo)) {
            parseSingleLBS4GLocation(locationMsg, LBSInfo);
        } else {
            parseMultiLBS4GLocation(locationMsg, LBSInfo);
        }
    }

    private static void parseSingleLBS4GLocation(LocationMsg locationMsg, AttachInfo lbsInfo) {
        byte[] infoDataBytes = Optional.ofNullable(lbsInfo)
                .map(AttachInfo::getInfoData)
                .orElse(null);
        if (Objects.isNull(infoDataBytes)) {
            return;
        }
        locationMsg.setLocateType(LocationEumDef.POINT_TYPE_CELL);
        locationMsg.setMcc(BitOperator.parseIntFromBytes(infoDataBytes, 0, 2));
        locationMsg.setMnc(BitOperator.parseIntFromBytes(infoDataBytes, 2, 1));
        locationMsg.setLac(BitOperator.parseIntFromBytes(infoDataBytes, 3, 2));
        locationMsg.setCellid(BitOperator.parseIntFromBytes(infoDataBytes, 5, 4));
    }

    private static void parseMultiLBS4GLocation(LocationMsg locationMsg, AttachInfo lbsInfo) {
        byte[] infoDataBytes = Optional.ofNullable(lbsInfo)
                .map(AttachInfo::getInfoData)
                .orElse(null);
        if (Objects.isNull(infoDataBytes)) {
            return;
        }
        int count = BitOperator.parseIntFromBytes(infoDataBytes, 3, 1);
        if (count > 0) {
            locationMsg.setLocateType(LocationEumDef.POINT_TYPE_CELL);
            locationMsg.setMcc(BitOperator.parseIntFromBytes(infoDataBytes, 0, 2));
            locationMsg.setMnc(BitOperator.parseIntFromBytes(infoDataBytes, 2, 1));
            locationMsg.setLac(BitOperator.parseIntFromBytes(infoDataBytes, 4, 2));
            locationMsg.setCellid(BitOperator.parseIntFromBytes(infoDataBytes, 6, 4));
        }
    }

    private static void parseMultiLBS2GLocation(LocationMsg locationMsg, AttachInfo lbsInfo) {
        byte[] infoDataBytes = Optional.ofNullable(lbsInfo)
                .map(AttachInfo::getInfoData)
                .orElse(null);
        if (Objects.isNull(infoDataBytes)) {
            return;
        }
        int count = BitOperator.parseIntFromBytes(infoDataBytes, 3, 1);
        if (count > 0) {
            locationMsg.setLocateType(LocationEumDef.POINT_TYPE_CELL);
            locationMsg.setMcc(BitOperator.parseIntFromBytes(infoDataBytes, 0, 2));
            locationMsg.setMnc(BitOperator.parseIntFromBytes(infoDataBytes, 2, 1));
            locationMsg.setLac(BitOperator.parseIntFromBytes(infoDataBytes, 4, 2));
            locationMsg.setCellid(BitOperator.parseIntFromBytes(infoDataBytes, 6, 2));
        }
    }

    private static void parseSingleLBSLocation(LocationMsg locationMsg, AttachInfo attachInfo) {
        byte[] infoDataBytes = Optional.ofNullable(attachInfo)
                .map(AttachInfo::getInfoData)
                .orElse(null);
        if (Objects.isNull(infoDataBytes)) {
            return;
        }
        String infoData = new String(infoDataBytes, PacketShare.STRING_ASCII);
        String[] split = infoData.split(";");
        locationMsg.setLocateType(LocationEumDef.POINT_TYPE_CELL);
        locationMsg.setMcc(Integer.parseInt(split[0]));
        locationMsg.setMnc(Integer.parseInt(split[1]));
        locationMsg.setLac(Integer.parseInt(split[2]));
        locationMsg.setCellid(Integer.parseInt(split[3]));
    }

    //定位方式
    private static void parserLocateType(LocationMsg locationMsg, int machineTypeId, Map<Integer, AttachInfo> attachExtMap) {
        if (MachineTypeEnum.S05L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.W16L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S40.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S05LA.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S05.equalByMachineId(machineTypeId)
                || MachineTypeEnum.BD01.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S27L.equalByMachineId(machineTypeId)) {
            AttachInfo attachInfo = attachExtMap.get(PacketConstant.ATTACH_EXT_FLAG_C5);
            if (attachInfo != null) {
                int pointType = BitOperator.getBitRange(attachInfo.getInfoData(), 3, 4);
                //Bit3/Bit4 定位状态:
                //Bit3=0 Bit4=0 不定位
                //Bit3=1 Bit4=0 GPS 定位
                //Bit3=0 Bit4=1 WIFI 定位
                if (pointType == PacketConstant.CMD_EXT_ALARM_STATUS_2_LOCATION_STATUS_GPS) {//高位在前，低位在后
                    locationMsg.setLocateType(LocationEumDef.POINT_TYPE_GPS);
                } else if (pointType == PacketConstant.CMD_EXT_ALARM_STATUS_2_LOCATION_STATUS_WIFI) {
                    locationMsg.setLocateType(LocationEumDef.POINT_TYPE_WIFI);
                } else if (pointType == PacketConstant.CMD_EXT_ALARM_STATUS_2_LOCATION_STATUS_UNKNOW) {
                    locationMsg.setLocateType(LocationEumDef.POINT_TYPE_UNKNOWN);
                }
            }
        }
    }

    //如果需要根据型号特殊处理，扩展类型入参即可
	private void parseLocationInfoAttach(LocationMsg locationMsg, Map<Integer, AttachInfo> attachMap, int machineTypeId) {
        //非法拆除
        AttachInfo alarmInfo = attachMap.get(0x0089);
        if(alarmInfo!=null) {
            if (BitOperator.getBitAt(alarmInfo.getInfoData(), 12)==0) {
            	locationMsg.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_TEAR_DOWN);
            }
        }
        //电量
        AttachInfo powerInfo = attachMap.get(0x0008);
        if (powerInfo != null) {
            Integer percent = BitOperator.byteToInteger(powerInfo.getInfoData());
            if (MachineTypeEnum.S03.equalByMachineId(machineTypeId)) {
                percent = percent * 100 / 600;
            } else if (MachineTypeEnum.S05L.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.S40.equalByMachineId(machineTypeId)) {
                percent = percent * 100 / 1200;
            } else {
                percent = percent * 100 / 1500;
            }
            locationMsg.getExDataMap().put(LocationEumDef.Ext_Power_Percent, percent.toString());
        }
        if (MachineTypeEnum.BD01.equalByMachineId(machineTypeId)) {
            AttachInfo iccidInfo = attachMap.get(0x00FB);
            if (Objects.nonNull(iccidInfo)) {
                String iccid = new String(iccidInfo.getInfoData(), PacketShare.STRING_ASCII);
                locationMsg.setIccid(iccid);
            }
        } else {
            // iccid
            AttachInfo iccidInfo = attachMap.get(0x00B2);
            if (Objects.nonNull(iccidInfo)) {
                String iccid = new String(iccidInfo.getInfoData(), PacketShare.STRING_ASCII);
                locationMsg.setIccid(iccid);
            }
        }
    }
    
	private void parseLocationInfoStatus(LocationMsg locationMsg, int machineTypeId) {
		int powerState = BitOperator.getBitRange(locationMsg.getGpsStatus(), 3, 4);
        if (MachineTypeEnum.S27L.equalByMachineId(machineTypeId)) {
            //电源状态：
            //11：正常
            //10：设备电源电压过低
            if (powerState == 0b10) {
                locationMsg.getStatusSet().add(PositionStatus.STATUS_POWER_LOW);
            }
        } else {
            //电源状态：
            //11：正常
            //10：使用设备电源
            //01：设备电源电压过低
            if (powerState == 0b01) {
                locationMsg.getStatusSet().add(PositionStatus.STATUS_POWER_LOW);
            } else if (powerState == 0b10) {
                locationMsg.getStatusSet().add(PositionStatus.STATUS_POWEROFF);
            }
            //拆除状态
            byte[] carStatus = locationMsg.getCarStatus();
            int tearState = parseIntFromBytes(carStatus, 3, 1);
            if(tearState == 1) {
                locationMsg.getStatusSet().add(PositionStatus.STATUS_TEAR_DOWN);
            }
        }
	}
	
    private LocationMsg byte2LocationInfo(byte[] data, int machineTypeId) {
        LocationMsg msg = new LocationMsg();
        // UTC
        msg.setLongTime(DateTimeUtil.bcdStringToDateTime(parseBcdStringFromBytes(data, 0, 6)).getTime());
        //纬度
        double latitude = parseLonLat(getByteRange(data, 6, 4));
        msg.setLatitude(Double.parseDouble(NumberUtils.numFormat(latitude, 6)));
        //经度
        double longitude = parseLonLat(getByteRange(data, 10, 4));
        msg.setLongitude(Double.parseDouble(NumberUtils.numFormat(longitude, 6)));

        // 速度
        msg.setSpeed(Integer.valueOf(parseBcdStringFromBytes(data, 14, 2)));
        // 方向，正北为 0，顺时针
        msg.setDirection(Integer.valueOf(parseBcdStringFromBytes(data, 16, 2)));
        //定位标识 1字节
        int gpsStatus = parseIntFromBytes(data, 18, 1);
        msg.setGpsStatus(gpsStatus);
        int bit7 = BitOperator.getBitAt(gpsStatus, 7);
        if (MachineTypeEnum.S27L.equalByMachineId(machineTypeId)) {
            if (bit7 == 1) {
                msg.setLocateType(LocationEumDef.POINT_TYPE_WIFI);
            }else {
                msg.setLocateType(LocationEumDef.POINT_TYPE_UNKNOWN);
            }
        } else {
            msg.setLocateType(bit7);
        }
        //LLL 19,3
        //车辆状态
        msg.setCarStatus(getByteRange(data, 22, 4));
        // 预留位 26,8
        return msg;
    }

    private double parseLonLat(byte[] lonLatData) {
        int signBit = BitOperator.getBitAt(lonLatData, 31);
        byte[] valueByte = BitOperator.integerTo4Bytes(BitOperator.getBitRange(lonLatData, 0, 30));
        int lonLat = Integer.parseInt(parseBcdStringFromBytes(valueByte, 0, 4));

        int integer = Math.abs(lonLat / 100000);
        int fraction = Math.abs(lonLat % 100000);
        if (signBit == 0) {
            return integer + fraction / (1000 * 60D);
        } else {
            return -(integer + fraction / (1000 * 60D));
        }
    }
    private static double parseLonLat(int lonLat) {
        int integer = Math.abs(lonLat / 100000);
        int fraction = Math.abs(lonLat % 100000);
        if (lonLat >= 0) {
        	 return integer + fraction/(1000*60D);
        }else {
        	return -(integer + fraction/(1000*60D));
        }
    }

}
