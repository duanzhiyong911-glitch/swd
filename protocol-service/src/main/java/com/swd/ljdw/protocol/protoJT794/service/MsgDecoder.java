package com.swd.ljdw.protocol.protoJT794.service;

import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.constant.*;
import com.swd.ljdw.protocol.pojo.Terminal;
import com.swd.ljdw.protocol.pojo.TerminalStatus;
import com.swd.ljdw.protocol.pojo.WifiInfo;
import com.swd.ljdw.protocol.protoJT794.common.PacketConstant;
import com.swd.ljdw.protocol.protoJT794.common.ParamConstant;
import com.swd.ljdw.protocol.protoJT794.entity.AttachInfo;
import com.swd.ljdw.protocol.protoJT794.entity.MsgHeader;
import com.swd.ljdw.protocol.protoJT794.entity.PackageData;
import com.swd.ljdw.protocol.protoJT794.entity.request.*;
import com.swd.ljdw.protocol.protoJT794.server.commonHandler.AttachHandler;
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
@Component("msgDecoderJT794")
public class MsgDecoder extends MsgDecoderBase{

	@Autowired
	private TerminalService terminalService;

	@Autowired
	private LocationMsgDecoder locationMsgDecoder;

    @Autowired
    private List<AttachHandler> attachHandlers;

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
        msgHeader.setMsgBodyLength(BitOperator.getBitRange(msgBodyProps, 0, 9));
        // [10-12] 0001,1100,0000,0000(1C00)(加密类型)
        msgHeader.setEncryptionType(BitOperator.getBitRange(msgBodyProps, 10, 12));
        // [ 13_ ] 0010,0000,0000,0000(2000)(是否有子包)
        msgHeader.setHasSubPackage(BitOperator.getBitAt(msgBodyProps, 13) == 1);
        // [14-15] 1100,0000,0000,0000(C000)(保留位)
        msgHeader.setReservedBit(BitOperator.getBitRange(msgBodyProps, 14, 15) + "");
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
        for (int i = 0; i < batchSize; i++) {
            int len = parseIntFromBytes(data, startIndex, 2);
            startIndex += 2;
            posByteList.add(getByteRange(data, startIndex, len));
            startIndex += len;
        }
        List<LocationMsg> posList = new ArrayList<>(batchSize);
        String imei = PacketConstant.phoneToImei(packageData.getMsgHeader().getTerminalPhone());
        for (byte[] posByte : posByteList) {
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

    public LocationMsg responseToLocationMsg(PackageData packageData) {
        byte[] data = packageData.getMsgBodyBytes();
        byte[] locationData = getByteRange(data, 2, data.length - 2);
        String imei = PacketConstant.phoneToImei(packageData.getMsgHeader().getTerminalPhone());
        LocationMsg locationMsg = byte2LocationInfo(locationData, imei);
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

        if (MachineTypeEnum.S28L.equalByMachineId(machineTypeId)){
             int bitAt = BitOperator.getBitAt(statusFlag,18);
             if (bitAt == 1 ){
                 ret.setLocateType(LocationEumDef.POINT_TYPE_GPS);
             }
        }

        if (!ter.getWireless()
                && !MachineTypeEnum.S706L.equalByMachineId(machineTypeId)
                && !MachineTypeEnum.S716L.equalByMachineId(machineTypeId)
                && !MachineTypeEnum.R12LS.equalByMachineId(machineTypeId)
                && !MachineTypeEnum.C8.equalByMachineId(machineTypeId)) {
            if (BitOperator.getBitAt(statusFlag, 0) == 1) {
                ret.getStatusSet().add(PositionStatus.STATUS_ACCON);
                ret.getExDataMap().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Acc_On_Stop.toString());
            } else {
                ret.getExDataMap().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Ext_Acc_Off.toString());
            }
        }
        if (MachineTypeEnum.S718L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S708L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.R16L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.XYR_JT808_2013_LIST.contains(machineTypeId)) {
            if (BitOperator.getBitAt(statusFlag, 6) == 1) {
                ret.getStatusSet().add(PositionStatus.STATUS_LOCK);
            } else {
                ret.getStatusSet().add(PositionStatus.STATUS_UNLOCK);
            }
        }
        if (BitOperator.getBitAt(statusFlag, 10) == 1) {
            ret.getStatusSet().add(PositionStatus.STATUS_OILOFF);
        }
        //断油电
        if (MachineTypeEnum.XMV8.equalByMachineId(machineTypeId)
        ||MachineTypeEnum.MH40.equalByMachineId(machineTypeId)){
            if (BitOperator.getBitAt(statusFlag, 11) == 1) {
                ret.getStatusSet().add(PositionStatus.STATUS_CUT_OFF);
                ret.getExDataMap().put(LocationEumDef.EXT_OIL_ELECTRICITY_STATUS,LocationEumDef.EXT_OIL_ELECTRICITY_OFF.toString());

            }else {
                ret.getExDataMap().put(LocationEumDef.EXT_OIL_ELECTRICITY_STATUS,LocationEumDef.EXT_OIL_ELECTRICITY_ON.toString());

            }
        }

        // S21L 新增充电状态 ，位在26
        if (MachineTypeEnum.S21L.equalByMachineId(machineTypeId)){
            if (BitOperator.getBitAt(statusFlag, 26) == 1) {
                ret.getExDataMap().put(LocationEumDef.EXT_TERMINAL_CHARGING_STATUS, LocationEumDef.EXT_TERMINAL_CHARGING_STATUS_CHARGING);
            }else {
                ret.getExDataMap().put(LocationEumDef.EXT_TERMINAL_CHARGING_STATUS, LocationEumDef.EXT_TERMINAL_CHARGING_STATUS_NOT_CHARGING);
            }
        }

        // 3. byte[8-11] 纬度(DWORD(32)) 以度为单位的纬度值乘以10^6，精确到百万分之一度
        if (BitOperator.getBitAt(statusFlag, 2) == 0) {//北纬
            ret.setLatitude(Double.parseDouble(NumberUtils.numFormat(parseIntFromBytes(data, 8, 4) / 1000000D, 6)));
        } else {
            ret.setLatitude(-Double.parseDouble(NumberUtils.numFormat(parseIntFromBytes(data, 8, 4) / 1000000D, 6)));
        }
        // 4. byte[12-15] 经度(DWORD(32)) 以度为单位的经度值乘以10^6，精确到百万分之一度
        if (BitOperator.getBitAt(statusFlag, 3) == 0) {//东经
            ret.setLongitude(Double.parseDouble(NumberUtils.numFormat(parseIntFromBytes(data, 12, 4) / 1000000D, 6)));
        } else {
            ret.setLongitude(-Double.parseDouble(NumberUtils.numFormat(parseIntFromBytes(data, 12, 4) / 1000000D, 6)));
        }
        // 5. byte[16-17] 高程(WORD(16)) 海拔高度，单位为米（ m）
        ret.setHigh(parseIntFromBytes(data, 16, 2));
        // byte[18-19] 速度(WORD) 1/10km/h
        ret.setSpeed(parseIntFromBytes(data, 18, 2) / 10);
        // byte[20-21] 方向(WORD) 0-359，正北为 0，顺时针
        ret.setDirection(parseIntFromBytes(data, 20, 2));
        // byte[22-x] 时间(BCD[6]) YY-MM-DD-hh-mm-ss
        // GMT+8 时间，本标准中之后涉及的时间均采用此时区
        String bcdDateTime = parseBcdStringFromBytes(data, 22, 6);
        ret.setLongTime(DateTimeUtil.bcdStringToDateTime(bcdDateTime).getTime());
        // 自适应时区
        if (MachineTypeEnum.ADAPTIVE_DEVICES.contains(machineTypeId)) {
            String originalTime = DateTimeUtil.bcdStringToDateStr(bcdDateTime);
            ret.setOriginalTime(originalTime);
        }

        Map<Integer, AttachInfo> attachMap = new HashMap<>();
        Map<Integer, AttachInfo> attachExtMap = new HashMap<>();
        //附加信息解析
        int startIndex = 28;
        while (data.length - (startIndex - 1) >= 3) {
            int additionalId = parseIntFromBytes(data, startIndex, 1);
            startIndex++;
            int additionalLength = parseIntFromBytes(data, startIndex, 1);
            startIndex++;
            byte[] bs = getByteRange(data, startIndex, additionalLength);
            startIndex += additionalLength;

            if (PacketConstant.ATTACH_FLAG == additionalId  && !MachineTypeEnum.S28L.equalByMachineId(machineTypeId)) {
                processEB(ter, ret, bs, attachExtMap);
            } else {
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
//		parserWifiLocate(ret, machineTypeId, attachExtMap);
        return ret;
    }

    private void processEB(Terminal ter, LocationMsg ret, byte[] bs, Map<Integer, AttachInfo> attachExtMap) {
        if (MachineTypeEnum.M3D.equalByMachineId(ter.getMachineTypeId())) {
            int index = 0;
            // M3D系列，0xEB为基站解析，只取最强信号的基站
            ret.setMcc(parseIntFromBytes(bs, index, 2));
            index += 2;
            ret.setMnc(parseIntFromBytes(bs, index, 1));
            index++;
            int signal = 0;
            while (index + 5 <= bs.length) { //剩余长度不足5，则不处理
                // 保存信号最强的基站信息
                if (parseIntFromBytes(bs, index + 4, 1) >= signal) {
                    ret.setLac(parseIntFromBytes(bs, index, 2));
                    index += 2;
                    ret.setCellid(parseIntFromBytes(bs, index, 2));
                    index += 2;
                    ret.setSignal(parseIntFromBytes(bs, index, 1));
                    signal = ret.getSignal();
                    index++;
                } else {
                    index += 5;
                }
            }
        } else {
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
                    System.arraycopy(bs, j, exData, 0, len - 2);
                    attachExtMap.put(id, new AttachInfo(id, len, exData));
                    j += exData.length;
                }
            }
        }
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
            boolean minus = wifis[i + 1].contains("-");
            byte[] signalData = HexStringUtils.hexString2Bytes(wifis[i + 1].replace("-", ""));
            wifiInfo.setSignal(minus ? -parseIntFromBytes(signalData, 0, signalData.length) : parseIntFromBytes(signalData, 0, signalData.length));
            wifiInfoList.add(wifiInfo);
        }
        return wifiInfoList;
    }

    private void toLocationInfoUploadMsgAttach(LocationMsg ret, Map<Integer, AttachInfo> attachMap, int machineTypeId) {
        AttachInfo mileageInfo = attachMap.get(PacketConstant.ATTACH_ID_MILEAGE);
        if (mileageInfo != null) {
            // 里程
            ret.setMileage(BitOperator.bytes2Long(mileageInfo.getInfoData()));
        }
        // 电池电量百分比
        AttachInfo powerPercentInfo = attachMap.get(PacketConstant.ATTACH_ID_POWER_PERCENT);
        if (Objects.nonNull(powerPercentInfo)
                && !MachineTypeEnum.R12LC.equalByMachineId(machineTypeId)
                && !MachineTypeEnum.S28L.equalByMachineId(machineTypeId)
                && !MachineTypeEnum.M3D_PROTOCOL_MACHINE_IDS.contains(machineTypeId)) {
            ret.getExDataMap().put(LocationEumDef.Ext_Power_Percent, Objects.toString(BitOperator.byteToInteger(powerPercentInfo.getInfoData())));
        }
        if (MachineTypeEnum.S19.equalByMachineId(machineTypeId)) {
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

        if (MachineTypeEnum.R12LC.equalByMachineId(machineTypeId)
                || MachineTypeEnum.C8.equalByMachineId(machineTypeId)) {
            //这款设备的单位是0.01V 转成毫伏应该是  乘以10
            AttachInfo temperatureInfo = attachMap.get(PacketConstant.ATTACH_ID_EXTERNAL_VOLTAGE);
            if (temperatureInfo != null){
                int v = parseIntFromBytes(temperatureInfo.getInfoData(), 0, temperatureInfo.getInfoData().length) * 10;
                ret.getExDataMap().put(LocationEumDef.Ext_Voltage,String.valueOf(v));
            }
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
                if (oilInfo.getInfoLen() == 4) {
                    int resex = parseIntFromBytes(oilInfo.getInfoData(), 2, 2);
                    ret.getExDataMap().put(LocationEumDef.Ext_Resistance_EX, resex + "");
                }
            }
        }

        // 20211014 S105L新增LBS定位
        if (MachineTypeEnum.S105L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.R12L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.BD02A.equalByMachineId(machineTypeId)
                || MachineTypeEnum.BD02B.equalByMachineId(machineTypeId)
                || MachineTypeEnum.BD02.equalByMachineId(machineTypeId)
                || MachineTypeEnum.R16L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.V8S.equalByMachineId(machineTypeId)
                || MachineTypeEnum.R12LS.equalByMachineId(machineTypeId)
                || MachineTypeEnum.R12LC.equalByMachineId(machineTypeId)
                || MachineTypeEnum.C8.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CX11.equalByMachineId(machineTypeId)
                || MachineTypeEnum.IX106.equalByMachineId(machineTypeId)
                || MachineTypeEnum.IX608.equalByMachineId(machineTypeId)
                || MachineTypeEnum.IX609.equalByMachineId(machineTypeId)
                || MachineTypeEnum.iX103.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CX601.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CX301.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CX306.equalByMachineId(machineTypeId)
        )
        {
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

        if(
                MachineTypeEnum.S08L.equalByMachineId(machineTypeId)
                        || MachineTypeEnum.W18LU.equalByMachineId(machineTypeId)
        ){
            AttachInfo status = attachMap.get(PacketConstant.ATTACH_ID_STATUS);
            // 拆机警报
            if (Objects.nonNull(status) && BitOperator.getBitAtBinaryString(status.getInfoData(),10)==1) {
                ret.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_TEAR_DOWN);
            }
        }

        if (MachineTypeEnum.S28L.equalByMachineId(machineTypeId)) {
            AttachInfo attachInfo = attachMap.get(PacketConstant.ATTACH_ID_ALARM);
            // 震动报警
            if (Objects.nonNull(attachInfo) && BitOperator.getBitAtBinaryString(attachInfo.getInfoData(), 48)==1) {
                ret.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SHAKING);
            }

            // 基站解析
            AttachInfo LbsInfo = attachMap.get(PacketConstant.ATTACH_ID_S28L_LBS_LOCATION);
            if (Objects.nonNull(LbsInfo)) {
                byte[] infoData = LbsInfo.getInfoData();
                //基站定位信息 目前只支持单基站，取第一个基站信息
                byte[] cellData = getByteRange(infoData, 0, 12);
                if (Objects.isNull(ret.getLocateType())){
                    ret.setLocateType(LocationEumDef.POINT_TYPE_CELL);
                }
                ret.setMcc(parseIntFromBytes(cellData, 0, 2));
                ret.setMnc(parseIntFromBytes(cellData, 2, 2));
                ret.setLac(parseIntFromBytes(cellData, 4, 3));
                ret.setCellid(parseIntFromBytes(cellData, 7, 4));
                ret.setSignal(parseIntFromBytes(cellData, 11, 1));
            }

            // 电量百分比和充电状态
            AttachInfo batteryInfo = attachMap.get(PacketConstant.ATTACH_ID_BATTERY_PERCENT);
            if (Objects.nonNull(batteryInfo)) {
                ret.getExDataMap().put(LocationEumDef.EXT_TERMINAL_CHARGING_STATUS, Objects.toString(parseIntFromBytes(batteryInfo.getInfoData(), 0, 1) == 0 ? 1 : 0));
                ret.getExDataMap().put(LocationEumDef.Ext_Power_Percent, Objects.toString(parseIntFromBytes(batteryInfo.getInfoData(), 1, 1)));
            }
        }

        if (MachineTypeEnum.BD02A.equalByMachineId(machineTypeId)
                || MachineTypeEnum.BD02B.equalByMachineId(machineTypeId)
                || MachineTypeEnum.BD02.equalByMachineId(machineTypeId)
                || MachineTypeEnum.R12L.equalByMachineId(machineTypeId)) {
            AttachInfo voltage = attachMap.get(PacketConstant.ATTACH_ID_VOLTAGE_EXT);
            if (Objects.nonNull(voltage)) {
                int volt = BitOperator.byteToInteger(getByteRange(voltage.getInfoData(), 0, 2)) * 10;
                ret.getExDataMap().put(LocationEumDef.Ext_Voltage, Objects.toString(volt));
            }
        }

        if (MachineTypeEnum.R16L.equalByMachineId(machineTypeId)) {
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

        // 网络信号强度、定位卫星数
        if (MachineTypeEnum.P2.equalByMachineId(machineTypeId)
                || MachineTypeEnum.P1.equalByMachineId(machineTypeId)
                || MachineTypeEnum.P3.equalByMachineId(machineTypeId)
                || MachineTypeEnum.P5.equalByMachineId(machineTypeId)
        ) {
            // 网络信号强度、定位卫星数
            signal(ret, attachMap, machineTypeId);
        }


        if (MachineTypeEnum.R12L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.BD02A.equalByMachineId(machineTypeId)
                || MachineTypeEnum.BD02B.equalByMachineId(machineTypeId)
                || MachineTypeEnum.BD02.equalByMachineId(machineTypeId)
                || MachineTypeEnum.R16L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S24L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S25L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S26L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S08L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.W18LU.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S28L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.P1.equalByMachineId(machineTypeId)
                || MachineTypeEnum.P3.equalByMachineId(machineTypeId)
                || MachineTypeEnum.P2.equalByMachineId(machineTypeId)
                || MachineTypeEnum.P5.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CX11.equalByMachineId(machineTypeId)
                || MachineTypeEnum.IX106.equalByMachineId(machineTypeId)
                || MachineTypeEnum.IX608.equalByMachineId(machineTypeId)
                || MachineTypeEnum.IX609.equalByMachineId(machineTypeId)
                || MachineTypeEnum.iX103.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CX601.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CX301.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CX306.equalByMachineId(machineTypeId)
        ) {
            AttachInfo attachInfo;
            //解析S24L/S25L的wifi定位
            if (MachineTypeEnum.S24L.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.S25L.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.S26L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.S08L.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.W18LU.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.P1.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.P3.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.P2.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.P5.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.CX11.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.IX106.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.IX608.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.IX609.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.iX103.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.CX601.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.CX301.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.CX306.equalByMachineId(machineTypeId)
            ) {
                attachInfo = attachMap.get(PacketConstant.ATTACH_ID_WIFI_LOCATION_54);
            } else {
                attachInfo = attachMap.get(PacketConstant.ATTACH_ID_WIFI_LOCATION_EC);
            }
            if (Objects.nonNull(attachInfo)) {
                if (MachineTypeEnum.S28L.equalByMachineId(machineTypeId)){
                    byte[] infoData = attachInfo.getInfoData();
                    int wifiCount =infoData.length/7;
                    int wifiInfoStartIndex = 0;
                    for (int num = 0; num < wifiCount; num++) {
                        WifiInfo wifiInfo = new WifiInfo();
                        if (MachineTypeEnum.P5.equalByMachineId(machineTypeId)) {
                            // P5报文中mac地址会传冒号、逗号、分号过来，如7A:2B:3C:4E:4D:2A:4D,-56;1A:3B:4C:5E:8D:3A:2D,-54;
                            byte[] orgMac = getByteRange(infoData, wifiInfoStartIndex, 17);
                            wifiInfo.setMac(parseStringFromBytes(infoData, wifiInfoStartIndex, 17));
                            wifiInfo.setOrgMac(orgMac);
                            // 一个mac地址17个字节
                            wifiInfoStartIndex = wifiInfoStartIndex + 17;
                            // 跳过mac地址后的逗号（一个字节）、信号强度前的横杠（一个字节）
                            wifiInfoStartIndex = wifiInfoStartIndex + 2;
                            wifiInfo.setSignal(Integer.parseInt(parseStringFromBytes(infoData, wifiInfoStartIndex, 2)));
                            // 信号强度（2个字节）分号（一个字节）
                            wifiInfoStartIndex = wifiInfoStartIndex + 3;
                        } else {
                            //P2报文中mac地址不会传冒号、逗号、分号过来
                            byte[] orgMac = getByteRange(infoData, wifiInfoStartIndex, 6);
                            wifiInfo.setMac(MacAddressUtil.formatAddress(orgMac));
                            wifiInfo.setOrgMac(orgMac);
                            // mac地址6个字节
                            wifiInfoStartIndex = wifiInfoStartIndex + 6;
                            // 信号强度1个字节
                            wifiInfo.setSignal(parseIntFromBytes(infoData, wifiInfoStartIndex, 1));
                            wifiInfoStartIndex = wifiInfoStartIndex + 1;
                        }
                        ret.getWifiInfoList().add(wifiInfo);
                    }
                    if (Objects.isNull(ret.getLocateType())){
                        ret.setLocateType(LocationEumDef.POINT_TYPE_WIFI);
                    }
                } else if (MachineTypeEnum.P2.equalByMachineId(machineTypeId) || MachineTypeEnum.P5.equalByMachineId(machineTypeId)) {
                    byte[] infoData = attachInfo.getInfoData();
                    int wifiCount = parseIntFromBytes(infoData, 0, 1);
                    int wifiInfoStartIndex = 1;
                    for (int num = 0; num < wifiCount; num++) {
                        WifiInfo wifiInfo = new WifiInfo();
                        byte[] orgMac = getByteRange(infoData, wifiInfoStartIndex, 6);
                        wifiInfo.setMac(MacAddressUtil.formatAddress(orgMac));
                        wifiInfo.setOrgMac(orgMac);
                        wifiInfoStartIndex = wifiInfoStartIndex + 6;
                        wifiInfo.setSignal(parseIntFromBytes(infoData, wifiInfoStartIndex, 1));
                        wifiInfoStartIndex = wifiInfoStartIndex + 1;
                        ret.getWifiInfoList().add(wifiInfo);
                    }
                    ret.setHomeStatus(parseIntFromBytes(infoData, wifiInfoStartIndex, 1));
                    wifiInfoStartIndex = wifiInfoStartIndex + 1;
                    ret.setLocateType(LocationEumDef.POINT_TYPE_WIFI);
                } else {
                    byte[] infoData = attachInfo.getInfoData();
                    int wifiCount = parseIntFromBytes(infoData, 0, 1);
                    int wifiInfoStartIndex = 1;
                    for (int num = 0; num < wifiCount; num++) {
                        WifiInfo wifiInfo = new WifiInfo();
                        byte[] orgMac = getByteRange(infoData, wifiInfoStartIndex, 6);
                        wifiInfo.setMac(MacAddressUtil.formatAddress(orgMac));
                        wifiInfo.setOrgMac(orgMac);
                        wifiInfoStartIndex = wifiInfoStartIndex + 6;
                        wifiInfo.setSignal(parseIntFromBytes(infoData, wifiInfoStartIndex, 1));
                        wifiInfoStartIndex = wifiInfoStartIndex + 1;
                        ret.getWifiInfoList().add(wifiInfo);
                    }
                    ret.setLocateType(LocationEumDef.POINT_TYPE_WIFI);
                }
            }
        }

        if (MachineTypeEnum.S718L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S708L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S21L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.M3D.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S24L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S25L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S26L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S08L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.W18LU.equalByMachineId(machineTypeId)
                || MachineTypeEnum.P1.equalByMachineId(machineTypeId)
                || MachineTypeEnum.P3.equalByMachineId(machineTypeId)
                || MachineTypeEnum.i1.equalByMachineId(machineTypeId)
                || MachineTypeEnum.XMV8.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CX11.equalByMachineId(machineTypeId)
                || MachineTypeEnum.IX106.equalByMachineId(machineTypeId)
                || MachineTypeEnum.IX608.equalByMachineId(machineTypeId)
                || MachineTypeEnum.IX609.equalByMachineId(machineTypeId)
                || MachineTypeEnum.iX103.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CX601.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CX301.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CX306.equalByMachineId(machineTypeId)
        ) {
            AttachInfo voltageInfo = attachMap.get(PacketConstant.ATTACH_ID_VOLTAGE);
            if (Objects.nonNull(voltageInfo)) {
                byte[] infoData = voltageInfo.getInfoData();
                ret.getExDataMap().put(LocationEumDef.Ext_Voltage, Objects.toString(BitOperator.byteToInteger(infoData) * 100));
            }
            // ICCID
            AttachInfo iccidInfo = attachMap.get(PacketConstant.ATTACH_ID_ICCID_S718L);
            if (Objects.nonNull(iccidInfo)) {
                ret.setIccid(new String(iccidInfo.getInfoData(), StandardCharsets.UTF_8));
            }
            if (MachineTypeEnum.XMV8.equalByMachineId(machineTypeId)){
                 iccidInfo = attachMap.get(PacketConstant.ATTACH_ID_ICCID_XMV8);
                if (Objects.nonNull(iccidInfo)) {
                    ret.setIccid(new String(iccidInfo.getInfoData(), StandardCharsets.UTF_8));
                }
            }
            // 多基站定位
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

            //震动报警 CX11
            if (MachineTypeEnum.CX11.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.IX106.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.IX608.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.IX609.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.iX103.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.CX601.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.CX301.equalByMachineId(machineTypeId)
                    || MachineTypeEnum.CX306.equalByMachineId(machineTypeId)
            ) {
                log.info("CX11 ATTACH_ID_VIBRATION"+ret.getImei());
                AttachInfo vibrationAlarmInfo = attachMap.get(PacketConstant.ATTACH_ID_VIBRATION);
                if(vibrationAlarmInfo!=null) {
                    if (BitOperator.getBitAt(vibrationAlarmInfo.getInfoData(),0)==1) {
                        ret.getAlarmSet().add(AlarmTypeConstant.ALARM_TYPE_SHAKING);
                    }
                }
            }
        }


        if (MachineTypeEnum.G480P.equalByMachineId(machineTypeId)
                || MachineTypeEnum.G480D.equalByMachineId(machineTypeId)
                || MachineTypeEnum.G480Q.equalByMachineId(machineTypeId)
                || MachineTypeEnum.G480X.equalByMachineId(machineTypeId)
                || MachineTypeEnum.G480Z.equalByMachineId(machineTypeId)
                || MachineTypeEnum.G710.equalByMachineId(machineTypeId)
                || MachineTypeEnum.G440.equalByMachineId(machineTypeId)
                || MachineTypeEnum.G430.equalByMachineId(machineTypeId)
                || MachineTypeEnum.PD11.equalByMachineId(machineTypeId)
        ) {
            AttachInfo attachInfoLbs = attachMap.get(PacketConstant.G480_ATTACH_ID_LBS_LOCATION_EXT);
            if (Objects.nonNull(attachInfoLbs)) {
                byte[] infoData = attachInfoLbs.getInfoData();
                //基站定位信息 目前只支持单基站，取第一个基站信息
                byte[] cellData = BitOperator.getByteRange(infoData, 1, 8);
                ret.setLocateType(LocationEumDef.POINT_TYPE_CELL);
                ret.setMcc(BitOperator.parseIntFromBytes(cellData, 0, 2));
                ret.setMnc(BitOperator.parseIntFromBytes(cellData, 2, 1));
                ret.setLac(BitOperator.parseIntFromBytes(cellData, 3, 2));
                ret.setCellid(BitOperator.parseIntFromBytes(cellData, 5, 2));
            }
            AttachInfo attachInfo = attachMap.get(PacketConstant.ATTACH_ID_POWER_PERCENT_G480);
            int power = parseIntFromBytes(attachInfo.getInfoData(), 1, 1);
            ret.getExDataMap().put(LocationEumDef.Ext_Power_Percent, String.valueOf(power));
        }

        if (MachineTypeEnum.CX11.equalByMachineId(machineTypeId)
                || MachineTypeEnum.IX106.equalByMachineId(machineTypeId)
                || MachineTypeEnum.IX608.equalByMachineId(machineTypeId)
                || MachineTypeEnum.IX609.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CX601.equalByMachineId(machineTypeId)
                || MachineTypeEnum.iX103.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CX301.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CX306.equalByMachineId(machineTypeId)
        ) {
            AttachInfo attachInfo = attachMap.get(PacketConstant.ATTACH_ID_POWER_PERCENT_G480);
            if(attachInfo != null){
                int power = parseIntFromBytes(attachInfo.getInfoData(), 1, 1);
                ret.getExDataMap().put(LocationEumDef.Ext_Power_Percent, String.valueOf(power));
            }
        }

        if (MachineTypeEnum.CX301.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CX306.equalByMachineId(machineTypeId)
        ) {
            AttachInfo attachInfo = attachMap.get(PacketConstant.ATTACH_ID_VOLTAGE_PERCENT_CX301);
            if(attachInfo != null){
                int voltage = parseIntFromBytes(attachInfo.getInfoData(), 0, 2);
                ret.getExDataMap().put(LocationEumDef.Ext_Voltage, String.valueOf(voltage *100));
            }

            AttachInfo statusAttachInfo = attachMap.get(PacketConstant.ATTACH_ID_STATUS_CX301);
            if(statusAttachInfo != null){
                int statusFlag = parseIntFromBytes(statusAttachInfo.getInfoData(), 0, 4);
                int defenceStatus = BitOperator.getBitAt(statusFlag, 7);
                if(defenceStatus == 0){
                    ret.getStatusSet().add(PositionStatus.STATUS_UNLOCK);
                }else {
                    ret.getStatusSet().add(PositionStatus.STATUS_LOCK);
                }
                int bitAt = BitOperator.getBitAt(statusFlag, 6);
                ret.getExDataMap().put(LocationEumDef.DEFENCE_MODE, String.valueOf(bitAt));
            }
        }

        if (MachineTypeEnum.M3D_PROTOCOL_MACHINE_IDS.contains(machineTypeId)) {
            // E1为基站信息
            AttachInfo LbsInfo = attachMap.get(PacketConstant.ATTACH_ID_POWER_PERCENT);
            if (Objects.nonNull(LbsInfo)) {
                byte[] infoData = LbsInfo.getInfoData();
                //基站定位信息 目前只支持单基站，取第一个基站信息
                byte[] cellData = getByteRange(infoData, 0, 12);
                ret.setLocateType(LocationEumDef.POINT_TYPE_CELL);
                ret.setMcc(parseIntFromBytes(cellData, 0, 2));
                ret.setMnc(parseIntFromBytes(cellData, 2, 2));
                ret.setLac(parseIntFromBytes(cellData, 4, 3));
                ret.setCellid(parseIntFromBytes(cellData, 7, 4));
                ret.setSignal(parseIntFromBytes(cellData, 11, 1));
            }

            // 电量百分比和充电状态
            AttachInfo batteryInfo = attachMap.get(PacketConstant.ATTACH_ID_BATTERY_PERCENT);
            if (Objects.nonNull(batteryInfo)) {
                ret.getExDataMap().put(LocationEumDef.EXT_TERMINAL_CHARGING_STATUS, Objects.toString(parseIntFromBytes(batteryInfo.getInfoData(), 0, 1) == 0 ? 1 : 0));
                ret.getExDataMap().put(LocationEumDef.Ext_Power_Percent, Objects.toString(parseIntFromBytes(batteryInfo.getInfoData(), 1, 1)));
            }
        }
        // xyr解析
        if (MachineTypeEnum.XYR_JT808_2013_LIST.contains(machineTypeId)) {
            this.parseXyrExtInfo(ret, attachMap, machineTypeId);
        }

        //MH40 解析wifi跟基站:（存在wifi跟基站一起上的情况，定位类型优先级wifi大于基站，所以先解析基站的）
        // 同时存在gps、wifi/lbs的，在后续如果有gps都会以gps为准
        if (MachineTypeEnum.MH40.equalByMachineId(machineTypeId)
        ||MachineTypeEnum.MH100.equalByMachineId(machineTypeId)){
            //基站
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
            //wifi
            attachInfo = attachMap.get(PacketConstant.ATTACH_ID_WIFI_LOCATION_54);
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
                    wifiInfo.setSignal(parseIntFromBytes(infoData, wifiInfoStartIndex, 1));
                    wifiInfoStartIndex = wifiInfoStartIndex + 1;
                    ret.getWifiInfoList().add(wifiInfo);
                }
                if (wifiCount>0){
                    ret.setLocateType(LocationEumDef.POINT_TYPE_WIFI);
                }
            }
        }

        //扩展id处理器
        for (AttachHandler handler : attachHandlers) {
            if (handler.support(machineTypeId)) {
                handler.handle(ret, attachMap, machineTypeId);
            }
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
        AttachInfo baseStation4GInfo = attachMap.get(com.swd.ljdw.protocol.protoJT794To8687.common.PacketConstant.ATTACH_ID_MULTI_4G_XRY_LOCATION);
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
        AttachInfo voltageInfo = attachMap.get(com.swd.ljdw.protocol.protoJT794To8687.common.PacketConstant.ATTACH_ID_XYR_VOLTAGE_EXT);
        if (Objects.nonNull(voltageInfo)) {
            Integer volt = BitOperator.byteToInteger(voltageInfo.getInfoData());
            // 报文为0.1V，转化为毫伏要乘100
            ret.getExDataMap().put(LocationEumDef.Ext_Voltage, volt * 100 + "");
        }

    }

    //S24L信号强度
    private void signal(LocationMsg ret, Map<Integer, AttachInfo> attachMap, int machineTypeId) {
        AttachInfo wirelessNetworkStrength = attachMap.get(PacketConstant.WIRELESS_NETWORK_STRENGTH);
        int wirelessNetworkStrengthInfo = parseIntFromBytes(wirelessNetworkStrength.getInfoData(), 0, 1);
        ret.getExDataMap().put(LocationEumDef.WIRELESS_NETWORK_STRENGTH, String.valueOf(wirelessNetworkStrengthInfo));

        AttachInfo overallCnt = attachMap.get(PacketConstant.OVER_ALL_CNT);
        int overallCntInfo = parseIntFromBytes(overallCnt.getInfoData(), 0, 1);
        ret.getExDataMap().put(LocationEumDef.OVER_ALL_CNT, String.valueOf(overallCntInfo));

        log.info("MachineType:{} signal decoded, wirelessNetworkStrengthInfo:{}, overallCntInfo:{}",
                machineTypeId, wirelessNetworkStrengthInfo, overallCntInfo);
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


    //解析位置信息查询回复
    public TerminalReplyMsg toTerminalLocationRespMsg(PackageData packageData) {
        TerminalReplyMsg ret = new TerminalReplyMsg();
        ret.setPkgData(packageData);
        byte[] data = packageData.getMsgBodyBytes();
        ret.setDownFlowId(parseIntFromBytes(data, 0, 2));
        ret.setResult(0);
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
			|| MachineTypeEnum.S718L.equalByMachineId(machineTypeId)
			|| MachineTypeEnum.S708L.equalByMachineId(machineTypeId)
			|| MachineTypeEnum.S21L.equalByMachineId(machineTypeId)
            || MachineTypeEnum.M3D.equalByMachineId(machineTypeId)
			|| MachineTypeEnum.S25L.equalByMachineId(machineTypeId)
			|| MachineTypeEnum.S26L.equalByMachineId(machineTypeId)
			|| MachineTypeEnum.S08L.equalByMachineId(machineTypeId)
            || MachineTypeEnum.W18LU.equalByMachineId(machineTypeId)
            || MachineTypeEnum.P1.equalByMachineId(machineTypeId)
            || MachineTypeEnum.I1.equalByMachineId(machineTypeId)
            || MachineTypeEnum.i1.equalByMachineId(machineTypeId)
            || MachineTypeEnum.P3.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CX11.equalByMachineId(machineTypeId)
            || MachineTypeEnum.XMV8.equalByMachineId(machineTypeId)
                || MachineTypeEnum.P2.equalByMachineId(machineTypeId)
                || MachineTypeEnum.P5.equalByMachineId(machineTypeId)
                || MachineTypeEnum.IX106.equalByMachineId(machineTypeId)
                || MachineTypeEnum.IX608.equalByMachineId(machineTypeId)
                || MachineTypeEnum.IX609.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CX601.equalByMachineId(machineTypeId)
                || MachineTypeEnum.iX103.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CX301.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CX306.equalByMachineId(machineTypeId)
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

    //解析终端通用回复,W18LU
    public TerminalReplyMsg toTerminalRespMsg_07(PackageData packageData) {
        TerminalReplyMsg ret = new TerminalReplyMsg();
        String imei = PacketConstant.phoneToImei(packageData.getMsgHeader().getTerminalPhone());
        Terminal ter = terminalService.getTypeByImei(imei);
        int machineTypeId = ter.getMachineTypeId();
        ret.setPkgData(packageData);

        if (MachineTypeEnum.W18LU.equalByMachineId(machineTypeId)) {
            byte[] data = packageData.getMsgBodyBytes();
            ret.setMsgId(packageData.getMsgHeader().getMsgId());
            int len = parseIntFromBytes(data, 0, 4);
            ret.setData(parseStringFromBytes(data, 4, len));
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
        int j = 3;
        StringBuffer buffer = new StringBuffer();
        for (int i = 0; i < parseIntFromBytes(data, 2, 1); i++) {
            int paramId = parseIntFromBytes(data, j, 4);
            int count = parseIntFromBytes(data, j + 4, 1);
            String result = "";

            String paramName = ParamConstant.params.get(paramId);
            if (StringUtil.isNotBlank(paramName)) {
                if (PacketConstant.APN == paramId) {
                    result = parseASCLLStringFromBytes(data, j + 5, count);
                } else if (PacketConstant.ALARM == paramId) {
                    byte[] time = getByteRange(data, j + 5, count);
                    result = StringUtil.parseTimeString(HexStringUtils.splitHexString(time));
                } else {
                    result = parseIntFromBytes(data, j + 5, count) + "";
                }
                if (PacketConstant.AGPS == paramId || PacketConstant.DISMANTLING == paramId) {
                    Integer value = Integer.parseInt(result);
                    result = value == 1 ? "ON" : "OFF";
                } else if (PacketConstant.LOCATE_MODE == paramId) {
                    Integer value = Integer.parseInt(result);
                    result = ParamConstant.locateMode.get(value);
                } else if (PacketConstant.ALARM == paramId) {

                }
                buffer.append(paramName + ":" + result + ";");
            }
            j += (5 + count);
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
        if (!header.isHasSubPackage()) {
            int startIndex = 1 + 8; //seqId 1byte; 首包 8byte;
            int contentLength = data.length - startIndex - 16; //末包 16byte
            byte[] tmp = new byte[contentLength];
            System.arraycopy(data, startIndex, tmp, 0, contentLength);
            voice.setVoiceContent(tmp);
            return voice;
        }

        int subPkgSeq = header.getSubPackageSeq();
        //分包的第一个包
        if (subPkgSeq == 1) {
            int startIndex = 1 + 8; //seqId 1byte; 首包 8byte; 00 00 00 00（多媒体数据ID）  01(多媒体类型) 05（多媒体格式编码） 00（平台下发指令） 00（通道ID）
            Terminal ter = terminalService.getTypeByImei(imei);
            if (MachineTypeEnum.S718L.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.S708L.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.S21L.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.M3D.equalByMachineId(ter.getMachineTypeId())) {
                // 硬件：xm产品跳过gps信息
                startIndex += 27; // 跳过 00 00 00 00(报警状态) 00 00 00 00（车辆状态） 01 58 e0 1b（纬度） 06 c9 60 cd（经度） 00 04（高度） 00 00（速度） 00 9b（方向） 22 09 23 14 46 35（日期）
            }
            int contentLength = data.length - startIndex;
            byte[] tmp = new byte[contentLength];
            System.arraycopy(data, startIndex, tmp, 0, contentLength);
            voice.setVoiceContent(tmp);
            return voice;
        }
        //分包的最后一个包
        if (subPkgSeq == header.getTotalSubPackage()) {
            int startIndex = 1; //seqId 1byte;
            int contentLength = data.length - startIndex - 16; //末包 16byte
            byte[] tmp = new byte[contentLength];
            System.arraycopy(data, startIndex, tmp, 0, contentLength);
            voice.setVoiceContent(tmp);
            return voice;
        }
        //分包的中间包
        int startIndex = 1; //seqId 1byte;
        int contentLength = data.length - startIndex;
        byte[] tmp = new byte[contentLength];
        System.arraycopy(data, startIndex, tmp, 0, contentLength);
        voice.setVoiceContent(tmp);
        return voice;
    }

    /**
     * G12设备声控录音数据解析
     * @param packageData
     * @return
     */
    public VoiceMsg toG12TerminalVoiceMsg(PackageData packageData) {
        byte[] data = packageData.getMsgBodyBytes();
        //总包数
        int packageTotal = parseIntFromBytes(data, 0, 1);
        //包序号
        int packageSerialNum = parseIntFromBytes(data, 1, 1);
        //录音文件ID
        int voiceId = parseIntFromBytes(data, 2, 4);
        //录音文件数据
        byte[] byteRange = getByteRange(data, 6, data.length - 6);
        VoiceMsg voiceMsg = new VoiceMsg();
        voiceMsg.setImei(packageData.getSession().getImei());
        voiceMsg.setVoiceSeqId(packageSerialNum);
        voiceMsg.setVoiceContent(byteRange);
        voiceMsg.setTotal(packageTotal);
        voiceMsg.setVoiceId(voiceId);
        voiceMsg.setPkgData(packageData);
        return voiceMsg;
    }

    /**
     * 解析心跳包
     */
    public StatusMsg heartBeatToStatusMsg(PackageData packageData) {
        byte[] data = packageData.getMsgBodyBytes();
        String imei = packageData.getSession().getImei();
        int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
        //包长
        int pkgLength = packageData.getOriginalBytes().length;
        StatusMsg msg = new StatusMsg();
        msg.setPkgData(packageData);
        msg.setImei(imei);
        log.debug("包长={}，设备类型={}", pkgLength, machineTypeId);
        // 包长错误
        if (pkgLength != 17) {
            return msg;
        }
        //录音状态
        int recordingStatus = parseIntFromBytes(data, 0, 1);
        //电量百分比
        int power = parseIntFromBytes(data, 1, 1);
        //电量电压 单位：mv
        Integer voltage = parseIntFromBytes(data, 2, 2);
        msg.getExDataMap().put(LocationEumDef.Ext_Recoding_Status, String.valueOf(recordingStatus));
        if (!MachineTypeEnum.R12LC.equalByMachineId(machineTypeId)){
            msg.getExDataMap().put(LocationEumDef.Ext_Power_Percent, String.valueOf(power));
        }
        msg.getExDataMap().put(LocationEumDef.Ext_Voltage, String.valueOf(voltage));
        return msg;
    }


    /**
     * 解析假心跳包
     */
    public StatusMsg falseShutdownHeartBeatToStatusMsg(PackageData packageData) {
        byte[] data = packageData.getMsgBodyBytes();
        String imei = packageData.getSession().getImei();
        //包长
        int pkgLength = packageData.getOriginalBytes().length;
        StatusMsg msg = new StatusMsg();
        msg.setPkgData(packageData);
        msg.setImei(imei);
        log.debug("假心跳包长={}，设备类型={}", pkgLength);
        //电量百分比
        int power = parseIntFromBytes(data, 2, 1);
        msg.getExDataMap().put(LocationEumDef.Ext_Power_Percent, String.valueOf(power));
        return msg;
    }

    public DeviceAttributeMsg toDeviceAttributeMsg(PackageData packageData) {
        byte[] data = packageData.getMsgBodyBytes();
        String imei = packageData.getSession().getImei();
        int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
        //包长
        int pkgLength = packageData.getOriginalBytes().length;
        log.debug("包长={}，设备类型={}", pkgLength, machineTypeId);
        String iccid = HexStringUtils.toHexString(BitOperator.getByteRange(data, 34, 10));
        DeviceAttributeMsg deviceAttributeMsg = new DeviceAttributeMsg();
        deviceAttributeMsg.setPkgData(packageData);
        deviceAttributeMsg.setImei(imei);
        deviceAttributeMsg.setICCID(iccid);
        return deviceAttributeMsg;
    }


    /**
     * 解析参数指令
     *
     * @param packageData
     * @return
     */
    public ParameterInstructionMsg toDeviceParameterInstructionMsg(PackageData packageData) {
        byte[] data = packageData.getMsgBodyBytes();
        String imei = packageData.getSession().getImei();
        //电量
        String power = Objects.toString(BitOperator.byteToInteger(BitOperator.getByteRange(data, 6, 1)));
        //充电状态
        String chargingStatus = Objects.toString(BitOperator.byteToInteger(BitOperator.getByteRange(data, 7, 1)));
        ParameterInstructionMsg parameterInstructionMsg = new ParameterInstructionMsg();
        parameterInstructionMsg.setPkgData(packageData);
        parameterInstructionMsg.setImei(imei);
        parameterInstructionMsg.setPower(power);
        parameterInstructionMsg.setChargingStatus(chargingStatus);
        if (MachineTypeEnum.P2.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId()) ||
                MachineTypeEnum.P5.equalByMachineId(terminalService.getTypeByImei(imei).getMachineTypeId())
        ){
            //运动状态
            String movingStatus = Objects.toString(BitOperator.byteToInteger(BitOperator.getByteRange(data, 8, 1)));
            //运动累计时间
            String movingTime = Objects.toString(BitOperator.byteToInteger(BitOperator.getByteRange(data, 9, 2)));
            parameterInstructionMsg.setMovingStatus(movingStatus);
            parameterInstructionMsg.setMovingTime(movingTime);
        }
        return parameterInstructionMsg;
    }

    public TerminalReplyMsg toR12LCTerminalRespMsg(PackageData packageData) {
        TerminalReplyMsg ret = new TerminalReplyMsg();
        ret.setPkgData(packageData);
        byte[] data = packageData.getMsgBodyBytes();
        if (data != null && data.length > 0) {
        ret.setDownFlowId(parseIntFromBytes(data, 0, 2));
        int type = parseIntFromBytes(data,2,1);
        int length = parseIntFromBytes(data,3,2);

        if (type == 0x4F) {
            ret.setData(parseStringFromBytes(data, 5, length));
        } else {
            ret.setData(parseASCLLStringFromBytes(data, 5, length));

            }
        }
        return ret;
    }

    public TerminalStatus toRestingChargeMsg(PackageData pkg) {
        String imei = pkg.getSession().getImei();
        Terminal terminal = terminalService.getTypeByImei(imei);
        if (terminal == null || !MachineTypeEnum.M3D_PROTOCOL_MACHINE_IDS.contains(terminal.getMachineTypeId())) {
            return null;
        }

        byte[] data = pkg.getMsgBodyBytes();
        TerminalStatus terStatus = new TerminalStatus();
        terStatus.setImei(imei);
        //电量
        String power = Objects.toString(BitOperator.byteToInteger(BitOperator.getByteRange(data, 0, 1)));
        Map<String, String> map = new HashMap<>();
        map.put(LocationEumDef.Ext_Power_Percent, power);
        terStatus.setExDataMap(map);
        return terStatus;
    }

    public TerminalReplyMsg toM3DTerminalRespMsg(PackageData pkg) {
        byte[] data = pkg.getMsgBodyBytes();
        TerminalReplyMsg cmdReplyMsg = new TerminalReplyMsg();
        if (data != null && data.length > 0) {
            cmdReplyMsg.setPkgData(pkg);
            cmdReplyMsg.setResult(TerControlConstant.CONTROL_RET_RSP_SUCC);
            cmdReplyMsg.setDownFlowId(parseIntFromBytes(data, 0, 2));
            cmdReplyMsg.setData(parseUnicodeStringFromBytes(data, 2, data.length - 2));
        }
        return cmdReplyMsg;
    }
}
