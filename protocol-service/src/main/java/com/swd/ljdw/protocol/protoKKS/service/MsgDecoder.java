/**
 * 
 */
package com.swd.ljdw.protocol.protoKKS.service;

import com.swd.ljdw.protocol.config.ConcoxConfig;
import com.swd.ljdw.protocol.protoKKS.entity.request.IpMsg;
import com.swd.ljdw.protocol.util.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.swd.ljdw.protocol.common.MsgDecoderBase;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.protoKKS.common.PacketConstant;
import com.swd.ljdw.protocol.protoKKS.entity.MsgHeader;
import com.swd.ljdw.protocol.protoKKS.entity.PackageData;
import com.swd.ljdw.protocol.protoKKS.entity.request.LocationMsg;
import com.swd.ljdw.protocol.protoKKS.entity.request.StatusMsg;
import com.swd.ljdw.protocol.protoKKS.entity.request.TerminalReplyMsg;

import java.net.InetAddress;
import java.net.UnknownHostException;

/**
 *  @author gsb
 *
 * @date 2020年4月1日  
 */
@Slf4j
@Component("msgDecoderKKS")
public class MsgDecoder extends MsgDecoderBase{

	@Autowired
	private ConcoxConfig concoxConfig;
	
	public PackageData parsePackageData(byte[] data,byte[] startCode) {
		boolean startMatch = BitOperator.byteMatch(startCode,0, 1, PacketConstant.START_CORE);
		boolean startMatchIp = BitOperator.byteMatch(startCode,0, 1, PacketConstant.START_CORE_IP);

		PackageData pkg = new PackageData();
		if (startMatch) {
			//消息头
			MsgHeader msgHeader = parseMsgHeader(data);
			pkg.setMsgHeader(msgHeader);
			//2.消息体
			int msgBodyByteStartIndex = 14;
			byte[] tmp = new byte[msgHeader.getMsgBodyLength() - 13];
			System.arraycopy(data, msgBodyByteStartIndex, tmp, 0, tmp.length);
			pkg.setMsgBodyBytes(tmp);
		} else if (startMatchIp) {
			//校验码
			int checksumInpkg = parseIntFromBytes(data,data.length -2 , 2);
			int calculatedChecksum = BitOperator.getChecksumCRC16(data, 0, data.length -3);
			if (checksumInpkg != calculatedChecksum){
				log.warn("检验码不一致,pkg:{},calculated:{}", checksumInpkg,calculatedChecksum);
				return null;
			}
			MsgHeader msgHeader = parseMsgHeaderIp(data);
			pkg.setMsgHeader(msgHeader);
		}
		return pkg;
	}
	
	private MsgHeader parseMsgHeader(byte[] data) {
			MsgHeader msgHeader = new MsgHeader();
			//1.包长度
			msgHeader.setMsgBodyLength(parseIntFromBytes(data, 0, 1));
			//1.2电压等级
			msgHeader.setVol(parseIntFromBytes(data, 1, 1));
			//1.3GSM
			msgHeader.setGsm(parseIntFromBytes(data, 2, 1));
			//2.imei
			String imeiString = HexStringUtils.toHexString(getByteRange(data, 3, 8));
			msgHeader.setImei(PacketConstant.parseImei(imeiString));
			//3.信息序列号
			msgHeader.setFlowId(parseIntFromBytes(data, 11, 2));
			//4.协议号
			msgHeader.setMsgId(parseIntFromBytes(data, 13, 1));
				
			return msgHeader;
	}

	private MsgHeader parseMsgHeaderIp(byte[] data) {
		MsgHeader msgHeader = new MsgHeader();
		// 协议号
		msgHeader.setMsgId(parseIntFromBytes(data, 1, 1));
		// imei
		String imeiString = HexStringUtils.toHexString(getByteRange(data, 2, 8));
		msgHeader.setImei(PacketConstant.parseImei(imeiString));
		// 信息序列号
		msgHeader.setFlowId(parseIntFromBytes(data, data.length-4, 2));
		return msgHeader;
	}

	/**定位数据解析*/
	public LocationMsg parseLocationMsg(PackageData packageData) {
		
//		    String imei = packageData.getSession().getImei();
//		    int machineType = terminalService.getTypeByImei(imei).getMachineTypeId();
		    int machineType = 57;
			byte[] data = packageData.getMsgBodyBytes();
			LocationMsg locationMsg = new LocationMsg();
			locationMsg = byte2LocationMsg(data,machineType);
			locationMsg.setPackageData(packageData);
			return locationMsg;
	}
	
	//定位数据解析
	public LocationMsg byte2LocationMsg(byte[] data,int machineTypeId) {
			LocationMsg msg = new LocationMsg();
			//日期时间
			msg.setDateTime(DateTimeUtil.stringToDateTime(parseGT06DateString(data, 0)).getTime());
			msg.setDateTime(DateTimeUtil.fixGpsTimeReset(msg.getDateTime()));
			//速度
			msg.setSpeed(parseIntFromBytes(data, 14, 1));
			//方向
			msg.setDirection(parseIntFromBytes(data, 15, 2)& 0x3ff);			
		
			//纬度
			if ((parseIntFromBytes(data, 20, 4) & 0x2)==0) {
				msg.setLat(-Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 6, 4))*1.0)/(30000 *60), 6)));
			}else {
				msg.setLat(Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 6, 4))*1.0)/(30000 *60), 6)));
			}
			//经度 
			if ((parseIntFromBytes(data, 20, 4) & 0x4)!=0) {
				msg.setLon(Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 10, 4))*1.0)/(30000 *60), 6)));
			}else {
				msg.setLon(-Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 10, 4))*1.0)/(30000 *60), 6)));
			}
			//定位状态
			msg.setPointed((parseIntFromBytes(data, 20, 4)& 0x1)!= 0);		
			
			parseLocationMsgStatus(msg, parseIntFromBytes(data, 16, 1));
			
			return msg;
	}
	
	private static void parseLocationMsgStatus(LocationMsg msg,int status) {
		
		if (BitOperator.getBitAt(status, 6)==1) { //位0acc不起作用
			
			if (BitOperator.getBitAt(status, 7)==1) {
				msg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Acc_On_Stop+"");
			}else {
				msg.getExData().put(LocationEumDef.Ext_Acc_Status, LocationEumDef.Ext_Acc_Off+"");
			}
		}
	}
	
	//心跳包
	public StatusMsg parseHeartMsg(PackageData packageData) {
			StatusMsg statusMsg = new StatusMsg();
			byte[] data = packageData.getMsgBodyBytes();
		    statusMsg.setGsmLevel(packageData.getMsgHeader().getGsm());
		    statusMsg.setVoltageClass(packageData.getMsgHeader().getVol());
		    statusMsg.getExData().put(LocationEumDef.Ext_Power_Percent, (statusMsg.getVoltageClass()/6 * 100)+"");
		    statusMsg.setPointed(parseIntFromBytes(data, 0, 1)==0?false:true);
			return statusMsg;
	}	

//	//终端地址请求包
//	public  LocationMsg parseGPStoAddress(PackageData packageData) {
//		byte[] data = packageData.getMsgBodyBytes();
//		LocationMsg address = new LocationMsg();
//		address.setDateTime(DateTimeUtil.StringToDateTime(parseGT06DateString(data, 0)).getTime());	
//		address.setSpeed(parseIntFromBytes(data, 15, 1));
//		//方向
//		address.setDirection(parseIntFromBytes(data, 16, 2)& 0x3ff);
//		//定位状态
//		address.setPointed((parseIntFromBytes(data, 16, 2)& 0x1000)!= 0);
//		//纬度
//		if ((parseIntFromBytes(data, 16, 2) & 0x400)==0) {
//			address.setLat(-Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 7, 4))*1.0)/(30000 *60), 6)));
//		}else {
//			address.setLat(Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 7, 4))*1.0)/(30000 *60), 6)));
//		}
//		//经度 
//		if ((parseIntFromBytes(data, 16, 2) & 0x800) ==0) {
//			address.setLon(Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 11, 4))*1.0)/(30000 *60), 6)));
//		}else {
//			address.setLon(-Double.parseDouble(NumberUtils.numFormat(((parseIntFromBytes(data, 11, 4))*1.0)/(30000 *60), 6)));
//		}
//		
//		return address;
//		
//	}
	
	//解析终端指令回复
	public TerminalReplyMsg parseReplyMsg(PackageData packageData) {
			byte[] data = packageData.getMsgBodyBytes();
			TerminalReplyMsg ret = new TerminalReplyMsg();
			ret.setDownFolwId(parseIntFromBytes(data, 0, 4));	
			//0x01 ASCLL编码   0x02 UFT16-BE编码
			ret.setEnCode(parseIntFromBytes(data, 4, 1));
	//		if (ret.getEnCode()==0x01) {
				ret.setResult(parseASCLLStringFromBytes(data, 5, data.length-5));
	//		}else {
	//			ret.setResult(parseUTF16StringFromBytes(data, 5, data.length-5));
	//		}
		return ret;
		
	}
	
	public IpMsg parseIpMsg(PackageData packageData) throws UnknownHostException {
		IpMsg ipMsg = new IpMsg();
		ipMsg.setServerIp(InetAddress.getByName(concoxConfig.getIp()));
		ipMsg.setFlowId(packageData.getMsgHeader().getFlowId());
		ipMsg.setServerPort(concoxConfig.getPort());
		return ipMsg;
	}

}
