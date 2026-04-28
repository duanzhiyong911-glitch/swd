package com.swd.ljdw.protocol.protoBSJS15.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.PositionStatus;
import com.swd.ljdw.protocol.protoBSJS15.common.PacketAlarm;
import com.swd.ljdw.protocol.protoBSJS15.entity.MsgHeader;
import com.swd.ljdw.protocol.protoBSJS15.entity.PackageData;
import com.swd.ljdw.protocol.protoBSJS15.entity.request.LocationMsg;
import com.swd.ljdw.protocol.protoBSJS15.entity.request.LoginMsg;
import com.swd.ljdw.protocol.protoBSJS15.entity.request.StatusMsg;
import com.swd.ljdw.protocol.protoBSJS15.entity.request.TerminalReplyMsg;
import com.swd.ljdw.protocol.protoBSJS15.entity.request.VoiceMsg;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.DateTimeUtil;
import com.swd.ljdw.protocol.util.HexStringUtils;

import com.swd.ljdw.protocol.util.NumberUtils;

@Slf4j
@Component("msgDecoderBSJ")
public class MsgDecoder extends MsgDecoderBase{

    public PackageData parsePackageData(byte[] data, boolean startMatch) {
    	int checksumInPkg = 0;
    	if(startMatch) {
            //校验码2字节
            checksumInPkg = parseIntFromBytes(data, data.length - 2, 2);
            int calculatedChecksum = BitOperator.getChecksumCRC16(data, 0, data.length - 3);
            if (checksumInPkg != calculatedChecksum) {
                log.warn("检验码不一致,pkg:{},calculated:{}", checksumInPkg, calculatedChecksum);
                return null;
            }
    	}
        
        PackageData pkg = new PackageData();
        pkg.setCheckSum(checksumInPkg);
        // 1.消息头
        MsgHeader msgHeader = new MsgHeader();
        int msgBodyByteStartIndex = 0;
        if(startMatch) {
            msgHeader.setMsgBodyLength(parseIntFromBytes(data, 0, 1));
            msgHeader.setMsgId(parseIntFromBytes(data, 1, 1));
            msgBodyByteStartIndex = 2;
        }else {
            msgHeader.setMsgBodyLength(parseIntFromBytes(data, 0, 2));
            msgHeader.setMsgId(parseIntFromBytes(data, 2, 1));
            msgBodyByteStartIndex = 3;
        }
        int flowId = parseIntFromBytes(data, data.length - 4, 2);
        msgHeader.setFlowId(flowId);
        pkg.setMsgHeader(msgHeader);
        byte[] tmp = new byte[msgHeader.getMsgBodyLength()-5];//协议号1字节 序列号2字节 校验2字节
        System.arraycopy(data, msgBodyByteStartIndex, tmp, 0, tmp.length);
        pkg.setMsgBodyBytes(tmp);
        return pkg;
    }

    public LoginMsg toLoginMsg(PackageData packageData) {
    	LoginMsg msg = new LoginMsg();
        msg.setPkgData(packageData);
        byte[] data = packageData.getMsgBodyBytes();

        String imei = NumberUtils.addZeroForNum(Long.parseLong(HexStringUtils.toHexString(getByteRange(data, 0, 8))), 15);
        msg.setImei(imei);
        return msg;
    }
    
    public LocationMsg toLocationMsg(PackageData packageData) {
    	byte[] data = packageData.getMsgBodyBytes();
    	LocationMsg msg = byte2LocationInfo(data);
        byte[]  cellData = getByteRange(data, 18, 8);
        //基站信息<<<<<MCC	MNC	LAC	C
        msg.setMcc(parseIntFromBytes(cellData, 0, 2));
        msg.setMnc(parseIntFromBytes(cellData, 2, 1));
        msg.setLac(parseIntFromBytes(cellData, 3, 2));
        msg.setCi(parseIntFromBytes(cellData, 5, 3));
        //基站信息>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>
        
        int accSate = parseIntFromBytes(data, 26, 1);
        msg.setAccState(accSate==1?true:false);
        msg.getExDataMap().put(LocationEumDef.Ext_Acc_Status, accSate+"");
    	msg.setPkgData(packageData);
    	return msg;
    }
    
    public LocationMsg alarmToLocationMsg(PackageData packageData) {
    	byte[] data = packageData.getMsgBodyBytes();
    	LocationMsg msg = byte2LocationInfo(data);
        byte[]  cellData = getByteRange(data, 18, 9);
        //基站信息<<<<<MCC	MNC	LAC	C
        msg.setLbsLen(parseIntFromBytes(cellData, 0, 1));
        msg.setMcc(parseIntFromBytes(cellData, 1, 2));
        msg.setMnc(parseIntFromBytes(cellData, 3, 1));
        msg.setLac(parseIntFromBytes(cellData, 4, 2));
        msg.setCi(parseIntFromBytes(cellData, 6, 3));
        //基站信息>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>
        //终端信息内容：状态及报警信息 1字节
        int status = parseIntFromBytes(data, 27, 1);
        parseStatus(msg, status);
        //电压 1字节
        Integer powerPercent = parseIntFromBytes(data, 28, 1)*100/6;
        msg.getExDataMap().put(LocationEumDef.Ext_Power_Percent, powerPercent.toString());
        //GMS信号强度 1字节 29,1
        //报警扩展 2字节
        Integer alarmType = PacketAlarm.alarmTypeMap.get(parseIntFromBytes(data, 30, 1));
        if(alarmType!=null) {
        	msg.getAlarmSet().add(alarmType);
        }
    	msg.setPkgData(packageData);
    	return msg;
    }
    
    public StatusMsg heartBeatToStatusMsg(PackageData packageData) {
    	byte[] data = packageData.getMsgBodyBytes();
    	StatusMsg msg = new StatusMsg();
    	//终端信息内容：状态及报警信息 1字节
    	
        //电压 1字节
        Integer powerPercent = parseIntFromBytes(data, 1, 1)*100/6;
        msg.getExDataMap().put(LocationEumDef.Ext_Power_Percent, powerPercent.toString());
        //GMS信号强度 1字节 2， 1
        //报警扩展 2字节
        Integer alarmType = PacketAlarm.alarmTypeMap.get(parseIntFromBytes(data, 3, 1));
        if(alarmType!=null) {
        	msg.getAlarmSet().add(alarmType);
        }
     	msg.setPkgData(packageData);
     	return msg;
    }
    
	//解析终端回复
	public TerminalReplyMsg toTerminalRespMsg(PackageData packageData) {
		TerminalReplyMsg ret = new TerminalReplyMsg();
        byte[] data = packageData.getMsgBodyBytes();
        //包长度 1字节
        int len = parseIntFromBytes(data, 0, 1);
        ret.setDownFlowId(parseIntFromBytes(data, 1, 4));
        ret.setResult(parseStringFromBytes(data, 5, len-4));
        return ret;
	}
    
    private void parseStatus(LocationMsg msg, int status) {
        //设防1 撤防0
        msg.getStatusSet().add(PositionStatus.STATUS_UNLOCK);
        if(BitOperator.getBitAt(status, 0)==1) {
        	msg.getStatusSet().add(PositionStatus.STATUS_LOCK);
        }
        //acc on 1
        msg.getExDataMap().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Ext_Acc_Off+"");
        if(BitOperator.getBitAt(status, 1)==1) {
        	msg.getStatusSet().add(PositionStatus.STATUS_ACCON);
        	msg.getExDataMap().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Acc_On_Stop+"");
        }
        //未充电0
        if(BitOperator.getBitAt(status, 2)==0) {
        	msg.getStatusSet().add(PositionStatus.STATUS_POWEROFF);
        }
        Integer bitAlarmType = PacketAlarm.bitAlarmMap.get(BitOperator.getBitRange(status, 3, 5));
        if(bitAlarmType!=null) {
        	 msg.getAlarmSet().add(bitAlarmType);
        }
        //油电断开0
        if(BitOperator.getBitAt(status, 7)==0) {
        	msg.getStatusSet().add(PositionStatus.STATUS_OILOFF);
        }
    }
    
    private LocationMsg byte2LocationInfo(byte[] data) {
        LocationMsg msg = new LocationMsg();
        // UTC
        String time = HexStringUtils.toIntegerString(data, 0, 6);
        msg.setLongTime(DateTimeUtil.bcdUTCStringToDateTime(time).getTime());
        //GPS 信息卫星 1字节	6,1
        msg.setGpsMsgLen(BitOperator.getBitRange(data[6], 4, 7));
        msg.setGpsNum(BitOperator.getBitRange(data[6], 0, 3));
        // 纬度
        int lat = parseIntFromBytes(data, 7, 4);
        // 经度
        int lon = parseIntFromBytes(data, 11, 4);
        // 速度
        msg.setSpeed(parseIntFromBytes(data, 15, 1));
        byte[] status = getByteRange(data, 16, 2);
        int locateType = BitOperator.getBitAt(status, 12);
        msg.setLocateType(locateType);
        msg.setLatitude(0D);
        msg.setLongitude(0D);
        if(locateType==1) {
            //纬度,度数保留6位小数
            double latD = Double.parseDouble(NumberUtils.numFormat(lat/(30000*60D), 6));
            if(BitOperator.getBitAt(status, 10)==0) {//纬度负
            	latD = latD*-1;
            }
            msg.setLatitude(latD);
            //经度,度数保留6位小数
            double lonD = Double.parseDouble(NumberUtils.numFormat(lon/(30000*60D), 6));
            if(BitOperator.getBitAt(status, 11)==1) {//经度负
            	lonD = lonD*-1;
            }
            msg.setLongitude(lonD);
        } else {
            msg.setLocateType(LocationEumDef.POINT_TYPE_CELL);
        }
        // 方向，正北为 0，顺时针
        msg.setDirection(BitOperator.getBitRange(status, 0, 9));
        return msg;
    }

	public VoiceMsg toTerminalVoiceMsg(PackageData packageData) {
		VoiceMsg voice = new VoiceMsg();
		voice.setPkgData(packageData);
		byte[] data = packageData.getMsgBodyBytes();
		//	    文件类型	0,1
		//	    文件总长度	1,4
		//	    总包数	1
		voice.setTotalSeqCount(parseIntFromBytes(data, 5, 1));
		//	    包序列	1
		voice.setVoiceSeqId(parseIntFromBytes(data, 6, 1));
		//	    当前内容长度	2
		int contentLength = parseIntFromBytes(data, 7, 2);
		
		int startIndex = 9;
        byte[] tmp = new byte[contentLength];
        System.arraycopy(data, startIndex, tmp, 0, contentLength);
		voice.setVoiceContent(tmp);
		return voice;
	}
    
}
