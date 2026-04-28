package com.swd.ljdw.protocol.protoST906.service;

import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.AlarmTypeConstant;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.constant.TerControlConstant;
import com.swd.ljdw.protocol.protoGT02.common.PackageConstant;
import com.swd.ljdw.protocol.protoST906.common.PacketConstant;
import com.swd.ljdw.protocol.protoST906.entity.MsgHeader;
import com.swd.ljdw.protocol.protoST906.entity.PackageData;
import com.swd.ljdw.protocol.protoST906.entity.request.LocationMsg;
import com.swd.ljdw.protocol.protoST906.entity.request.StatusMsg;
import com.swd.ljdw.protocol.protoST906.entity.request.TerminalReplyMsg;
import com.swd.ljdw.protocol.protoTK102.common.enums.GpsDataLatType;
import com.swd.ljdw.protocol.protoTK102.common.enums.GpsDataLonType;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.util.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.function.Supplier;

@Component("msgDecoderST906")
public class MsgDecoder extends MsgDecoderBase {

    @Autowired
    private TerminalService terminalService;

    public PackageData parsePackageData(byte[] bs) {
        PackageData pkg = new PackageData();
        pkg.setOriginalBytes(bs);

        if (bs[0] == PacketConstant.START_CODE[0]) {
            String pktMsg = new String(bs, PacketShare.STRING_ASCII);
            pkg.setMsgBodyStr(pktMsg);
            MsgHeader msgHeader = new MsgHeader();
            msgHeader.setMsgId(pktMsg.split(",")[2]);
            msgHeader.setImei(PacketConstant.parseImei(pktMsg.split(",")[1]));
            pkg.setMsgHeader(msgHeader);
        }
        return pkg;
    }

    public StatusMsg heartBeatToStatusMsg(PackageData pkg) {
        StatusMsg statusMsg = new StatusMsg();
        statusMsg.setPkgData(pkg);
        statusMsg.setImei(pkg.getMsgHeader().getImei());

        //暂时不解析ACC状态
       /* String[] data = pkg.getMsgBodyStr().split(",", -1);
        String statusStr = data[12];

        byte[] status = HexStringUtils.hexString2Bytes(statusStr);
        int terInfo = parseIntFromBytes(status, 2, 1);
        if ((terInfo & 0x02) != 0) {
            statusMsg.getExDataMap().put(LocationEumDef.Ext_Acc_Status, "1");
        } else {
            statusMsg.getExDataMap().put(LocationEumDef.Ext_Acc_Status, "0");
        }*/
        return statusMsg;
    }

    public LocationMsg toLocationMsg(PackageData packageData) {
//        byte[] data = packageData.getMsgBodyBytes();
        LocationMsg locationMsg = stringLocationInfo(packageData.getMsgBodyStr());

        String imei = packageData.getSession().getImei();
//        int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
        locationMsg.setImei(imei);
        locationMsg.setExData(locationMsg.getExDataMap());
//        locationMsg.setMachineTypdId(machineTypeId);
        locationMsg.setPackageData(packageData);
        return locationMsg;
    }



    private LocationMsg stringLocationInfo(String msgBodyStr){

        //*HQ,9171666058,V1,062519,A,0214.4766,S,11352.9593,E,000.00,017,100822,FFFFBBFF,510,10,18602,40835#
        //*XX,YYYYYYYYYY,V1,HHMMSS,S,latitude,D,longitude,G,speed,direction,DDMMYY,vehicle_status#

        LocationMsg msg = new LocationMsg();

        String[] bodySplit = msgBodyStr.split(PacketShare.COMMA);
        //切割获取时间
        String time = bodySplit[3];
        String date = bodySplit[11];
        String dateTimeStr = date + time;

        LocalDateTime localDateTime = LocalDateTime.parse(dateTimeStr, PackageConstant.DATE_TIME_FORMATTER);

        //日期时间
        msg.setLongTime(localDateTime.plusHours(8L).toInstant(PacketShare.UTC8).toEpochMilli());


        Double speed = Double.valueOf(bodySplit[9]);
        //速度
        msg.setSpeed(speed.intValue());

        Double direction = Double.valueOf(bodySplit[10]);
        //方向
        msg.setDirection(direction.intValue());

        //纬度
        parseLat(bodySplit[5],msg,bodySplit[6]);

        //经度
        parseLon(bodySplit[7],msg,bodySplit[8]);

        HashMap<String, String> exDataHashMap = new HashMap<>();

        exDataHashMap.put("exData",msg.toString());
        msg.setExData(exDataHashMap);

        return msg;
    }

    public static final Supplier<IndexOutOfBoundsException> DECODE_EXCEPTION = () -> new IndexOutOfBoundsException("协议解析异常");



    public  void parseLat(String gpsData, LocationMsg msg,String latSignString) {
        // 纬度
        String latDegreeString = StringUtil.getSubStringOrThrow(gpsData,0, 2,DECODE_EXCEPTION);
        String latPointString = StringUtil.getSubStringOrThrow(gpsData,2,DECODE_EXCEPTION);
        double latValue = PositionUtil.degreeAndPointToDec(latDegreeString, latPointString);
        latValue = GpsDataLatType.isNorth(latSignString) ? latValue : -latValue;
        latValue = new BigDecimal(latValue).setScale(6, RoundingMode.HALF_UP).doubleValue();
        msg.setLat(latValue);

    }


    //0214.4766,S,11352.9593,E
    public  void parseLon(String gpsData, LocationMsg msg,String lonSignString) {
        // 经度
        String lonDegreeString = StringUtil.getSubStringOrThrow(gpsData,0, 3, DECODE_EXCEPTION);
        String lonPointString = StringUtil.getSubStringOrThrow(gpsData,3, DECODE_EXCEPTION);
        double lonValue = PositionUtil.degreeAndPointToDec(lonDegreeString,lonPointString);
        lonValue = GpsDataLonType.isEast(lonSignString) ? lonValue : -lonValue;
        lonValue = new BigDecimal(lonValue).setScale(4, RoundingMode.HALF_UP).doubleValue();
        msg.setLon(lonValue);
    }





    public LocationMsg byte2LocationInfo(byte[] data) {
        LocationMsg msg = new LocationMsg();
        String time = HexStringUtils.toHexString(getByteRange(data, 0, 3));
        String date = HexStringUtils.toHexString(getByteRange(data, 5, 1)) + HexStringUtils.toHexString(getByteRange(data, 4, 1)) + HexStringUtils.toHexString(getByteRange(data, 3, 1));
        //日期时间;
        msg.setLongTime(DateTimeUtil.bcdUTCStringToDateTime(date + time).getTime());

        char[] speedDirChars = HexStringUtils.encodeHex(getByteRange(data, 16, 3));

        //速度
        msg.setSpeed(charArrToInteger(speedDirChars, 0, 3));
        //方向
        msg.setDirection(charArrToInteger(speedDirChars, 3, 3));
        //定位状态
        msg.setPointed(true);
        msg.setValidDataFlag((parseIntFromBytes(data, 15, 1) & 0x02) != 0);

        //纬度保留6位小数
        if ((parseIntFromBytes(data, 15, 1) & 0x04) == 0) {
            msg.setLat(-Double.parseDouble(NumberUtils.numFormat(Integer.parseInt(HexStringUtils.toHexString(getByteRange(data, 6, 1)))
                            + Double.parseDouble(HexStringUtils.toHexString(getByteRange(data, 7, 1)) + "." + HexStringUtils.toHexString(getByteRange(data, 8, 2))) / 60.0
                    , 6)));
        } else {
            msg.setLat(Double.parseDouble(NumberUtils.numFormat(Integer.parseInt(HexStringUtils.toHexString(getByteRange(data, 6, 1)))
                            + Double.parseDouble(HexStringUtils.toHexString(getByteRange(data, 7, 1)) + "." + HexStringUtils.toHexString(getByteRange(data, 8, 2))) / 60.0
                    , 6)));
        }
        //经度 保留6位小数
        char[] lonChars = HexStringUtils.encodeHex(getByteRange(data, 11, 5));
        Double lonDouble = charArrToInteger(lonChars, 0, 3) + Double.parseDouble((charArrToInteger(lonChars, 3, 2) + "." + charArrToString(lonChars, 5, 4))) / 60.0;

        if ((parseIntFromBytes(data, 15, 1) & 0x08) == 0) {
            msg.setLon(-Double.parseDouble(NumberUtils.numFormat(lonDouble, 6)));
        } else {
            msg.setLon(Double.parseDouble(NumberUtils.numFormat(lonDouble, 6)));
        }

        //电压，单位是0.1V，前端显示时会做计算除于1000，所以电压值需*100
        int voltage = parseIntFromBytes(data, 38, 2) * 100;
        msg.getExData().put(LocationEumDef.Ext_Voltage, voltage + "");

        parseAlarmMsg(data, msg);
        return msg;
    }


    private void parseAlarmMsg(byte[] data, LocationMsg msg) {
        byte[] vehicleStatus = getByteRange(data, 19, 4);

        //报警采用负逻辑，比特位为0代表有报警

        //断电报警
        if (BitOperator.getBitAt(getByteRange(vehicleStatus, 0, 1), 4) == 0) {
            msg.getAlarmTypes().add(AlarmTypeConstant.ALARM_TYPE_BATTERY_BREAK);
        }

        //震动报警
        if (BitOperator.getBitAt(getByteRange(vehicleStatus, 1, 1), 1) == 0) {
            msg.getAlarmTypes().add(AlarmTypeConstant.ALARM_TYPE_SHAKING);
        }

    }

    private Integer charArrToInteger(char[] data, int startIndex, int len) {
        int j = 1;
        int result = 0;
        for (int i = startIndex + len - 1; i >= startIndex; i--) {
            result += Integer.parseInt(String.valueOf(data[i])) * j;
            j *= 10;
        }
        return result;
    }

    private String charArrToString(char[] data, int startIndex, int len) {
        StringBuilder result = new StringBuilder();
        for (int i = startIndex; i < startIndex + len; i++) {
            result.append(data[i]);
        }
        return result.toString();
    }


    //解析终端回复
    public TerminalReplyMsg toTerminalReplyMsg(PackageData packageData) {
        TerminalReplyMsg msg = new TerminalReplyMsg();
        msg.setPkgData(packageData);
        msg.setImei(packageData.getMsgHeader().getImei());
        msg.setMsgId(packageData.getMsgHeader().getMsgId());
        String[] data = packageData.getMsgBodyStr().split(",", -1);

        //ST906
        //*TH,2020916012,V4,S20,ERROR,130305,050316,A,2212.8745,N,11346.6574,E,14.28,028,220902,FFFFFBFF#
        //*TH,2020916012,V4,S20,DONE,130305,050316,A,2212.8745,N,11346.6574,E,14.28,028,220902,F7FFFBFF#
        //*TH,2020916012,V4,S20,OK,130305,050316,A,2212.8745,N,11346.6574,E,14.28,028,220902,FFFFFBFF#
        //S20:断油电/恢复油电指令，回复的报文里data[4]是执行内容，eg:*HQ,7201074046,V4,S20,DONE,095517,100142,A,2310.1266,N,11326.0722,E,000.00,000,010321,F7FFDFFF,460,00,0,0,6#
        if (PacketConstant.CUT_OFF_FUEL_AND_POWER.equals(data[3])) {
            //设置流水ID,流水Id为时间hhmmss
            msg.setDownFlowId(Long.parseLong(data[5]));
            //设置结果，ok，error，done
            msg.setResult(data[4]);
        } else if (PacketConstant.SET_SPEED_LIMIT.equals(data[3])){
            msg.setDownFlowId(Long.parseLong(data[8]));
            msg.setResult(TerControlConstant.CONTROL_RET_RSP_SUCC_CONTENT);
        }else {
            msg.setDownFlowId(Long.parseLong(data[4]));
            msg.setResult(TerControlConstant.CONTROL_RET_RSP_SUCC_CONTENT);
        }

        return msg;
    }
}
