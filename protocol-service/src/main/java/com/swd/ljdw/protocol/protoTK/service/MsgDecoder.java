package com.swd.ljdw.protocol.protoTK.service;

import org.springframework.stereotype.Component;

import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.PositionStatus;
import com.swd.ljdw.protocol.protoTK.common.PacketAlarm;
import com.swd.ljdw.protocol.protoTK.common.PacketCmd;
import com.swd.ljdw.protocol.protoTK.entity.PackageData;
import com.swd.ljdw.protocol.protoTK.entity.request.LocationMsg;
import com.swd.ljdw.protocol.protoTK.entity.request.LoginMsg;
import com.swd.ljdw.protocol.protoTK.entity.request.TerminalReplyMsg;
import com.swd.ljdw.protocol.util.DateTimeUtil;
import com.swd.ljdw.protocol.util.NumberUtils;
import com.swd.ljdw.protocol.util.StringUtil;

@Component("msgDecoderTK")
public class MsgDecoder extends MsgDecoderBase{

    public LoginMsg toLoginMsg(PackageData packageData) {
    	LoginMsg msg = new LoginMsg();
        msg.setPkgData(packageData);
        String data = packageData.getMsgBodyStr();
        
        //##,imei:359586015829802,A;
        String imei = data.split(",")[1].split(":")[1];
        msg.setImei(imei);
        return msg;
    }
    
    public LocationMsg toLocationMsg(PackageData pkg) {
    	String[] data = pkg.getMsgBodyStr().split(",",-1);
    	String imei = data[0].split(":")[1];
    	LocationMsg msg = new LocationMsg();
    	msg.setImei(imei);
    	msg.setPkgData(pkg);
    	String firstKey = data[1];
    	
    	//是否指令回复
    	Integer serNo = PacketCmd.serNoMap.get(firstKey);
    	if(serNo!=null) {
    		TerminalReplyMsg replyMsg = new TerminalReplyMsg();
    		replyMsg.setImei(imei);
    		replyMsg.setDownFlowId(serNo);
    		replyMsg.setResult("");
    		msg.setReplyMsg(replyMsg);
    	}
    	
    	//第一个字段的解析:报警信息或者ACC信息
    	Integer alarmId = PacketAlarm.alarmTypeMap.get(firstKey);
    	if(null!=alarmId) {
    		msg.getAlarmSet().add(alarmId);
    	}else {
            if("acc on".equals(firstKey)) {
            	msg.getStatusSet().add(PositionStatus.STATUS_ACCON);
            	msg.getExDataMap().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Acc_On_Stop.toString());
            }
            if("acc off".equals(firstKey)) {
            	msg.getExDataMap().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Ext_Acc_Off.toString());
            }
    	}
    	
    	String utcTime = DateTimeUtil.getUTCNowTime().substring(0,10)+" "+data[5].substring(0, 2)+":"+data[5].substring(2, 4)+":"+data[5].substring(3, 5);
    	msg.setLongTime(DateTimeUtil.UTCStringToDateTime(utcTime).getTime());
    	
		double latOri = Double.parseDouble(data[7]);
		double lat = (int)Math.floor(latOri/100) + (latOri%100)/60;
    	if(!"N".equals(data[8])) {
    		lat = lat*-1;
    	}
    	msg.setLatitude(Double.parseDouble(NumberUtils.numFormat(lat,6)));
    	
		double lonOri = Double.parseDouble(data[9]);
		double lon = (int)Math.floor(lonOri/100) + (lonOri%100)/60;
    	if(!"E".equals(data[10])) {
    		lon = lon*-1;
    	}
    	msg.setLongitude(Double.parseDouble(NumberUtils.numFormat(lon,6)));
    	
    	msg.setSpeed(0);
    	if(StringUtil.isNotBlank(data[11])) {
    		msg.setSpeed(Double.valueOf(data[11]).intValue());
    	}
    	
    	msg.setDirection(0);
    	if(StringUtil.isNotBlank(data[12])) {
    		int direction = Double.valueOf(data[12]).intValue();
    		if(direction!=1) {
    			msg.setDirection(direction);
    		}
    	}
    	
    	if(data.length<=13) {
    		return msg;
    	}
    	
    	//数据充足
    	msg.setHigh(0);
    	if(StringUtil.isNotBlank(data[13])) {
    		msg.setHigh(Integer.parseInt(data[13]));
    	}
    	
    	if(StringUtil.isNotBlank(data[14])) {
    		int accState = Integer.parseInt(data[14]);
            if(accState==1) {
            	msg.getStatusSet().add(PositionStatus.STATUS_ACCON);
            	msg.getExDataMap().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Acc_On_Stop.toString());
            }else if(accState==0) {
            	msg.getExDataMap().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Ext_Acc_Off.toString());
            }
    	}
    	return msg;
    }
    
}
