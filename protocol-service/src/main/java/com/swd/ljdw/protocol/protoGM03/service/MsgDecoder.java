package com.swd.ljdw.protocol.protoGM03.service;

import org.springframework.stereotype.Component;

import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.PositionStatus;
import com.swd.ljdw.protocol.protoGM03.common.PacketAlarm;
import com.swd.ljdw.protocol.protoGM03.entity.MsgHeader;
import com.swd.ljdw.protocol.protoGM03.entity.PackageData;
import com.swd.ljdw.protocol.protoGM03.entity.request.LocationMsg;
import com.swd.ljdw.protocol.protoGM03.entity.request.LoginMsg;
import com.swd.ljdw.protocol.protoGM03.entity.request.StatusMsg;
import com.swd.ljdw.protocol.protoGM03.entity.request.TerminalReplyMsg;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;
import com.swd.ljdw.protocol.util.NumberUtils;

@Component("msgDecoderGM03")
public class MsgDecoder extends MsgDecoderBase{

    public PackageData parsePackageData(byte[] data) {
        PackageData pkg = new PackageData();

        // 1.消息头
        MsgHeader msgHeader = parseMsgHeader(data);
        pkg.setMsgHeader(msgHeader);

        // 2. 消息体;
        int msgBodyByteStartIndex = 5;
        byte[] tmp = new byte[msgHeader.getMsgBodyLength()-2];
        System.arraycopy(data, msgBodyByteStartIndex, tmp, 0, tmp.length);
        pkg.setMsgBodyBytes(tmp);
        return pkg;
    }

    private MsgHeader parseMsgHeader(byte[] data) {
        MsgHeader msgHeader = new MsgHeader();
        // 1. 消息ID
        msgHeader.setMsgId(parseIntFromBytes(data, 0, 1));
        
        // 2. 消息体属性=================>
        msgHeader.setMsgBodyLength(parseIntFromBytes(data, 1, 2));
        // 消息体属性<=================

        // 4. 消息流水号
        msgHeader.setFlowId(parseIntFromBytes(data, 3, 2));
        return msgHeader;
    }
    
    public LoginMsg toLoginMsg(PackageData packageData) {
    	LoginMsg msg = new LoginMsg();
        msg.setPkgData(packageData);
        byte[] data = packageData.getMsgBodyBytes();

        String imei = String.format("%015d", Long.valueOf(HexStringUtils.toHexString(getByteRange(data, 0, 8))));
        msg.setImei(imei);
        msg.setLang(parseIntFromBytes(data, 8, 1));
        return msg;
    }
    
    public LocationMsg toLocationMsg(PackageData packageData) {
    	byte[] data = packageData.getMsgBodyBytes();
    	LocationMsg locationMsg = byte2LocationInfo(data);
        //第24字节定位状态  	第1位	0：ACC位为0 1：ACC位为1
    	locationMsg.setAccState(BitOperator.getBitAt(data[24], 1)==1?true:false);
    	locationMsg.setPkgData(packageData);
    	return locationMsg;
    }
    
    public LocationMsg alarmToLocationMsg(PackageData packageData) {
    	byte[] data = packageData.getMsgBodyBytes();
    	LocationMsg locationMsg = byte2LocationInfo(data);
        //第24字节定位状态	 第1位 0：ACC位为0 1：ACC位为1
    	locationMsg.setAccState(BitOperator.getBitAt(data[24], 1)==1?true:false);
    	Integer alarmType = PacketAlarm.alarmTypeMap.get(parseIntFromBytes(data, 25, 1));
    	if(null!=alarmType) {
    		locationMsg.getAlarmTypes().add(alarmType);
    	}
    	locationMsg.setPkgData(packageData);
    	return locationMsg;
    }
    
    public LocationMsg statusToLocationMsg(PackageData packageData) {
    	byte[] data = packageData.getMsgBodyBytes();
    	LocationMsg locationMsg = byte2LocationInfo(data);
        //第24字节定位状态	 第1位 0：ACC位为0 1：ACC位为1
//    	locationMsg.setAccState(BitOperator.getBitAt(data[24], 1)==1?true:false);
    	//0x01	ACC点火	0x02	ACC熄火
    	int accState = parseIntFromBytes(data, 25, 1);
    	if(accState == 0x01) {
    		locationMsg.setAccState(true);
    	}else if(accState == 0x02) {
    		locationMsg.setAccState(false);
    	}
    	locationMsg.setPkgData(packageData);
    	return locationMsg;
    }
    
    private LocationMsg byte2LocationInfo(byte[] data) {
        LocationMsg msg = new LocationMsg();
        // UTC秒数
        msg.setLongTime(parseIntFromBytes(data, 0 , 4)*1000L);
        // 纬度，度数保留6位小数
        int lat = parseIntFromBytes(data, 4, 4);
        msg.setLatitude(Double.parseDouble(NumberUtils.numFormat(lat/(30000*60D), 6)));
        // 经度，度数保留6位小数
        int lon = parseIntFromBytes(data, 8, 4);
        msg.setLongitude(Double.parseDouble(NumberUtils.numFormat(lon/(30000*60D), 6)));
        // 速度
        msg.setSpeed(parseIntFromBytes(data, 12, 1));
        // 方向，正北为 0，顺时针
        msg.setDirection(parseIntFromBytes(data, 13, 2));
        byte[]  cellData = getByteRange(data, 15, 9);
        
        //基站信息<<<<<MCC	MNC	LAC	CI
        msg.setMcc(parseIntFromBytes(cellData, 0, 2));
        msg.setMnc(parseIntFromBytes(cellData, 2, 2));
        msg.setLac(parseIntFromBytes(cellData, 4, 2));
        msg.setCi(parseIntFromBytes(cellData, 6, 3));
        //基站信息>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>
        return msg;
    }
    
    public StatusMsg heartBeatToStatusMsg(PackageData packageData) {
    	byte[] data = packageData.getMsgBodyBytes();
    	StatusMsg statusMsg = new StatusMsg();
    	// 01:ACC OFF;11:ACC ON;00:无此状态
    	int accState = BitOperator.getBitRange(getByteRange(data, 0, 2), 1, 2);//可用于扩展心跳
    	if(accState==0b01) {
    		statusMsg.getExDataMap().put(LocationEumDef.Ext_Acc_Status,"0");
    	}else if(accState==0b11) {
    		statusMsg.getExDataMap().put(LocationEumDef.Ext_Acc_Status,"1");
    		statusMsg.getStatusSet().add(PositionStatus.STATUS_ACCON);
    	}
    	statusMsg.setPkgData(packageData);
    	return statusMsg;
    }
    
	//状态	GSM信号	电压等级
	//2		1		1
    public StatusMsg heartBeatExtToLocationMsg(PackageData packageData) {
    	byte[] data = packageData.getMsgBodyBytes();
    	StatusMsg statusMsg = heartBeatToStatusMsg(packageData);
    	Integer power = parseIntFromBytes(data, 3, 1);
    	statusMsg.getExDataMap().put(LocationEumDef.Ext_Power_Percent, power.toString());
    	return statusMsg;
    }
    
	//解析终端回复
	public TerminalReplyMsg toTerminalRespMsg(PackageData packageData) {
		TerminalReplyMsg ret = new TerminalReplyMsg();
		ret.setPkgData(packageData);
        byte[] data = packageData.getMsgBodyBytes();
        ret.setMsgId(parseIntFromBytes(data, 0, 1));
        ret.setDownFlowId(parseIntFromBytes(data, 1, 4));
        ret.setResult(parseUTF8StringFromBytes(data, 5, data.length-5));
        return ret;
	}
    
}
