package com.swd.ljdw.protocol.protoC26.service;

import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.protoC26.entity.MsgHeader;
import com.swd.ljdw.protocol.protoC26.entity.PackageData;
import com.swd.ljdw.protocol.protoC26.entity.request.LocationMsg;
import com.swd.ljdw.protocol.protoC26.entity.request.LoginMsg;
import com.swd.ljdw.protocol.protoC26.entity.request.StatusMsg;
import com.swd.ljdw.protocol.protoC26.entity.request.TerminalReplyMsg;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;
import com.swd.ljdw.protocol.util.NumberUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component("msgDecoderC26")
public class MsgDecoder extends MsgDecoderBase {

    @Autowired
    private TerminalService terminalService;

    public PackageData parsePackageData(byte[] data) {
        //以0x67开头
        //1.消息头
        MsgHeader msgHeader = parseMsgHeader(data);
        PackageData pkg = new PackageData();
        pkg.setMsgHeader(msgHeader);

        //2.消息体
        msgHeader.setFlowId(parseIntFromBytes(data, 3, 2));
        int msgBodyByteStartIndex = 5;
        int trimLen = 2;
        int contentLen = msgHeader.getMsgBodyLength() - trimLen;
        byte[] tmp = new byte[contentLen];
        System.arraycopy(data, msgBodyByteStartIndex, tmp, 0, contentLen);
        pkg.setMsgBodyBytes(tmp);
        return pkg;

    }

    private MsgHeader parseMsgHeader(byte[] data) {
        MsgHeader msgHeader = new MsgHeader();
        //消息ID（协议号）
        msgHeader.setMsgId(parseIntFromBytes(data, 0, 1));
        //包长度
        msgHeader.setMsgBodyLength(parseIntFromBytes(data, 1, 2));
        return msgHeader;
    }

    /**
     * 登录消息内容
     */
    public LoginMsg toLoginMsg(PackageData packageData) {
        LoginMsg msg = new LoginMsg();
        msg.setPackageData(packageData);
        byte[] data = packageData.getMsgBodyBytes();

        String imei = String.format("%015d", Long.valueOf(HexStringUtils.toHexString(getByteRange(data, 0, 8))));
        msg.setImei(imei);

        return msg;
    }

    /**
     * 定位数据解析
     */
    public LocationMsg statusToLocationMsg(PackageData packageData) {
        byte[] data = packageData.getMsgBodyBytes();
        LocationMsg locationMsg = byte2LocationInfo(data);
        String imei = packageData.getSession().getImei();
        locationMsg.setImei(imei);
        int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
        locationMsg.setMachineTypdId(machineTypeId);
        locationMsg.setPackageData(packageData);
        return locationMsg;
    }

    /**
     * 定位数据解析
     */
    public LocationMsg byte2LocationInfo(byte[] data) {
        LocationMsg msg = new LocationMsg();

        //前4个字节，UTC秒
        long dateSeconds = parseIntFromBytes(data, 0, 4);
        // 日期
        msg.setDateTime(dateSeconds * 1000L);

        msg.setLat(Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 4, 4)) * 1.0) / (30000 * 60), 6)));
        msg.setLon(Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 8, 4)) * 1.0) / (30000 * 60), 6)));
        //速度，0-225km/h
        msg.setSpeed(parseIntFromBytes(data, 12, 1));

        //方向(2字节) 0-360，正北为 0，顺时针
        msg.setDirection(parseIntFromBytes(data, 13, 2));

        //基站定位信息
        byte[] cellData = getByteRange(data, 15, 9);
        ////////基站定位信息
        msg.setMcc(parseIntFromBytes(cellData, 0, 2));
        msg.setMnc(parseIntFromBytes(cellData, 2, 2));
        msg.setLac(parseIntFromBytes(cellData, 4, 2));
        msg.setCellid(parseIntFromBytes(cellData, 6, 3));
        ////////基站定位信息

        //1字节，ACC信息等
        int terInfo = parseIntFromBytes(data, 24, 1);
        msg.setPointed((terInfo & 0x1) != 0);

        if ((terInfo & 0x2) != 0) {
            msg.getExData().put(LocationEumDef.Ext_Acc_Status, "1");
        } else {
            msg.getExData().put(LocationEumDef.Ext_Acc_Status, "0");
        }
        return msg;
    }

    public StatusMsg heartBeatToStatusMsg(PackageData packageData) {
        byte[] pData = packageData.getMsgBodyBytes();
        String imei = packageData.getSession().getImei();
        StatusMsg statusMsg = new StatusMsg();
        statusMsg.setPkgData(packageData);
        statusMsg.setImei(imei);

        int terInfo = parseIntFromBytes(pData, 0, 2);

        int acc = BitOperator.getBitRange(terInfo, 1, 2);
        if (acc == 0b11) {
            statusMsg.getExDataMap().put(LocationEumDef.Ext_Acc_Status, "1");
        } else if (acc == 0b01) {
            statusMsg.getExDataMap().put(LocationEumDef.Ext_Acc_Status, "0");
        }

        //电压
        int voltage = parseIntFromBytes(pData, 3, 1);
        statusMsg.getExDataMap().put(LocationEumDef.Ext_Power_Percent, voltage + "");

        return statusMsg;
    }

    //解析终端回复
    public TerminalReplyMsg toTerminalReplyMsg(PackageData packageData) {
        TerminalReplyMsg msg = new TerminalReplyMsg();
        msg.setPkgData(packageData);
        byte[] data = packageData.getMsgBodyBytes();
        msg.setInformationMark(parseIntFromBytes(data, 0, 1));
        msg.setDownFlowId(parseIntFromBytes(data, 1, 4));
        msg.setResult(parseASCLLStringFromBytes(data, 5, data.length - 5));
        return msg;
    }
}
