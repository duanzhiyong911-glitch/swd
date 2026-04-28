package com.swd.ljdw.protocol.protoLK.service;

import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.AlarmTypeConstant;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.constant.TerControlConstant;
import com.swd.ljdw.protocol.protoLK.common.PacketConstant;
import com.swd.ljdw.protocol.protoLK.entity.MsgHeader;
import com.swd.ljdw.protocol.protoLK.entity.PackageData;
import com.swd.ljdw.protocol.protoLK.entity.request.LocationMsg;
import com.swd.ljdw.protocol.protoLK.entity.request.StatusMsg;
import com.swd.ljdw.protocol.protoLK.entity.request.TerminalReplyMsg;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.DateTimeUtil;
import com.swd.ljdw.protocol.util.HexStringUtils;
import com.swd.ljdw.protocol.util.NumberUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component("msgDecoderLK")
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

        } else if (bs[0] == PacketConstant.START_CODE_$[0]) {//定位包
            byte[] data = BitOperator.getByteRange(bs, 6, bs.length - 6);//不包含开头$（1个字节）+IMEI（5个字节）
            pkg.setMsgBodyBytes(data);

            MsgHeader msgHeader = new MsgHeader();
            msgHeader.setImei(PacketConstant.parseImei(HexStringUtils.toHexString(getByteRange(bs, 1, 5))));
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
        byte[] data = packageData.getMsgBodyBytes();
        LocationMsg locationMsg = byte2LocationInfo(data);

        String imei = packageData.getSession().getImei();
        int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
        locationMsg.setImei(imei);
        locationMsg.setMachineTypdId(machineTypeId);
        locationMsg.setPackageData(packageData);
        return locationMsg;
    }


    public LocationMsg byte2LocationInfo(byte[] data) {
        LocationMsg msg = new LocationMsg();
        String time = HexStringUtils.toHexString(getByteRange(data, 0, 3));
        String date = HexStringUtils.toHexString(getByteRange(data, 5, 1)) + HexStringUtils.toHexString(getByteRange(data, 4, 1)) + HexStringUtils.toHexString(getByteRange(data, 3, 1));
        //日期时间;
        msg.setLongTime(DateTimeUtil.bcdUTCStringToDateTime(date + time).getTime());

        char[] speedDirChars = HexStringUtils.encodeHex(getByteRange(data, 16, 3));

        //速度 （协议是海里，需要转为公里)
        int speedInKnots = charArrToInteger(speedDirChars, 0, 3);
        int speedInKm = (int) Math.round(speedInKnots * 1.852);
        msg.setSpeed(speedInKm);
//        msg.setSpeed(charArrToInteger(speedDirChars, 0, 3));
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

        //S20:断油电/恢复油电指令，回复的报文里data[4]是执行内容，eg:*HQ,7201074046,V4,S20,DONE,095517,100142,A,2310.1266,N,11326.0722,E,000.00,000,010321,F7FFDFFF,460,00,0,0,6#
        if ("S20".equals(data[3])) {
            msg.setDownFlowId(Long.parseLong(data[5]));
        } else {
            msg.setDownFlowId(Long.parseLong(data[4]));
        }
        msg.setResult(TerControlConstant.CONTROL_RET_RSP_SUCC_CONTENT);
        return msg;
    }
}
