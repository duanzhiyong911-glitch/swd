package com.swd.ljdw.protocol.protoTK.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.common.MsgProcessServiceBase;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.constant.TerControlCmd;
import com.swd.ljdw.protocol.constant.TerControlConstant;
import com.swd.ljdw.protocol.pojo.MqMsg;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.pojo.Session;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.protoTK.common.PacketCmd;
import com.swd.ljdw.protocol.protoTK.common.PacketConstant;
import com.swd.ljdw.protocol.protoTK.entity.PackageData;
import com.swd.ljdw.protocol.protoTK.entity.request.LocationMsg;
import com.swd.ljdw.protocol.protoTK.entity.request.LoginMsg;
import com.swd.ljdw.protocol.protoTK.entity.request.TerminalReplyMsg;
import com.swd.ljdw.protocol.service.MQProducer;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import com.swd.ljdw.protocol.util.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service("msgProcessServiceTK")
public class MsgProcessServiceImpl extends MsgProcessServiceBase implements MsgProcessService{

	@Autowired
	private SessionManageService sessionManageService;
	@Autowired
	private MQProducer mQProducerService;
	@Autowired
    private MsgEncoder msgEncoder;
	@Autowired
	private MsgDecoder msgDecoder;
	@Autowired
	private RedisService redisService;
	@Autowired
	private TerminalService terminalService;
	
	@Override
	public void processPackageData(PackageData pkg) {
		Session session = pkg.getSession();
		String imei = session.getImei();
		String pkgMsg = pkg.getMsgBodyStr();
		int pkgLen = pkgMsg.length();
		//首次连接，登录包的session中无imei
		if(pkgLen != PacketConstant.CMD_LOGIN_LEN) {
			if(StringUtil.isBlank(imei)) {
				log.warn("非登录包，imei为空");
				return;
			}
			PlatformFlagContext.set(terminalService.getPlatformFlag(imei));
			if(!isTerminalExist(imei)) {
				log.warn("平台未添加imei=[{}]",imei);
				sessionManageService.delChannelById(session.getChannelId());
				return;
			}
			//log.info("激活队列:设备上报:{}:时间{}",imei,DateTimeUtil.getNowTime());
			updateTerminalStatus(imei);
		}

		if (PacketConstant.CMD_LOGIN_LEN == pkgLen) {
			log.info(">>>>>[终端登录],imei={},package=[{}]", imei, pkgMsg);
			try {
				LoginMsg msg = msgDecoder.toLoginMsg(pkg);
				//登录包中获取imei处理session；单独进行状态更新
				imei = msg.getImei();
				PlatformFlagContext.set(terminalService.getPlatformFlag(imei));
				if(!isTerminalExist(imei)) {
					log.warn("平台未添加imei=[{}]",imei);
					sessionManageService.delChannelById(session.getChannelId());
					return;
				}
				sessionManageService.addIMEI(session.getChannelId(), imei);
				//log.info("激活队列:设备上报:{}:时间{}",imei,DateTimeUtil.getNowTime());
				updateTerminalStatus(imei);
				updateTerminalProtoName(imei, AttributeUtil.getProtocolName(session.getCtx()));
				//>>>>>>>>>>>>>>>>>>>>>>>>>>>>>
				processLoginMsg(msg);
				log.debug("<<<<<[终端登录],imei={}", imei);
			} catch (Exception e) {
				log.error("<<<<<[终端登录]处理错误,imei=[{}],package=[{}]", imei, pkgMsg);
				throw new RuntimeException(e);
			}
		}else if(PacketConstant.CMD_HEART_LEN == pkgLen){
			log.info(">>>>>[终端心跳],imei=[{}],package=[{}]", imei, pkgMsg);
			try {
				processHeartBeatMsg(pkg);
				log.debug("<<<<<[终端心跳],imei={}", imei);
			} catch (Exception e) {
				log.error("<<<<<[终端心跳]处理错误,imei=[{}],package=[{}]", imei, pkgMsg);
				throw new RuntimeException(e);
			}
		}else if(pkgLen >= PacketConstant.CMD_DATA_MIN_LEN){
		//GPS数据包；指令回复
			log.info(">>>>>[位置信息]imei=[{}],package=[{}]", imei, pkgMsg);
			try {
				LocationMsg locationMsg = msgDecoder.toLocationMsg(pkg);
				locationMsg.setImei(imei);
				processLocationMsg(locationMsg);
				log.debug("<<<<<[位置信息],data={}", JSON.toJSONString(locationMsg) );
			} catch (Exception e) {
				log.error("<<<<<[位置信息]处理错误,imei=[{}],package=[{}]", imei, pkgMsg);
				throw new RuntimeException(e);
			}
		}else {
			log.error(">>>>>>[未知消息类型],imei=[{}],package=[{}]", imei, pkgMsg);
		}
		
	}

	@Override
	 public void processLoginMsg(LoginMsg msg) throws Exception {
	        byte[] bs = msgEncoder.encodeServerCommonRespMsg("LOAD");
	        sendClient(msg.getPkgData().getSession(), bs);
	 }
	
	@Override
	public void processHeartBeatMsg(PackageData pkg) throws Exception {
        byte[] bs = msgEncoder.encodeServerCommonRespMsg("ON");
        sendClient(pkg.getSession(), bs);
	}
	
	@Override
	public void processLocationMsg(LocationMsg msg) throws Exception {
		if(msg.getReplyMsg()!=null) {
			processCmdReplyMsg(msg.getReplyMsg());
		}
		
		sendPositonMsg(msg);
	}

	private void sendPositonMsg(LocationMsg locationMsg) {
		Position position = new Position();
		position.setImei(locationMsg.getImei());
		position.setLongTime(locationMsg.getLongTime());
		position.setPointDt(DateTimeUtil.getUTCTime(locationMsg.getLongTime()));
		position.setLon(locationMsg.getLongitude());
		position.setLat(locationMsg.getLatitude());
		position.setDir(locationMsg.getDirection());
		position.setStatus(PositionUtil.statusSet2String(locationMsg.getStatusSet()));
		position.setSpeed(locationMsg.getSpeed());
		position.setPointType(LocationEumDef.POINT_TYPE_GPS);
		position.setAlarmSet(locationMsg.getAlarmSet());
		position.setExDataMap(locationMsg.getExDataMap());
	    log.debug("位置信息:{}", JSON.toJSONString(position, true));
	    //定位数据发送网关数据解析模块
		mQProducerService.sendPositionMsg(position);
	}

	@Override
	protected void doProcessCmdDown(TerControl terControl, MqMsg mqMsg) {
		log.info(">>>>>[下发指令],imei={}", terControl.getImei());
		String controlName = terControl.getControlName();
		if(TerControlCmd.OIL_ELECTRICITY_OFF.equals(controlName)) {
			controlName = "109";
		}else if(TerControlCmd.OIL_ELECTRICITY_ON.equals(controlName)) {
			controlName = "110";
		}
		byte[] msg = new byte[0];
		try {
			//**,imei:359586018966098,102
			Long downFlowId = PacketCmd.cmdIdMap.get(terControl.getControlName());
			if(null==downFlowId) {
				downFlowId = Long.parseLong(terControl.getControlName());
			}
        	msg = msgEncoder.encodeTerControlMsg(terControl);
        	sendCmdDown(terControl, mqMsg, downFlowId, msg);
			log.debug("<<<<<[下发指令],data={}", HexStringUtils.toHexString(msg));
		} catch (Exception e) {
			log.error("<<<<<[下发指令]处理错误,imei={},msgId={},package={}", terControl.getImei(), HexStringUtils.toHexString(msg));
			throw new RuntimeException(e);
		} 
    }
    
	@Override
    public void processCmdReplyMsg(TerminalReplyMsg msg) throws Exception {
    	String imei = msg.getImei();
    	String serNo = redisService.get(RedisConstant.Order+imei+"."+msg.getDownFlowId());
    	if(StringUtil.isBlank(serNo)) {
    		if(msg.getDownFlowId()!=100) {//指令回复及定位数据返回keyword都是001
    			log.warn("终端回复已超时:{}", JSON.toJSONString(msg, true));
    		}
    		return;
    	}
    	
    	log.debug(">>>>>[终端回复],imei=[{}]", imei);
    	JSONObject data = new JSONObject();
    	data.put("controlRet", TerControlConstant.CONTROL_RET_RSP_SUCC);
    	data.put("controlRspData", msg.getResult());
    	data.put("imei", imei);
    	mQProducerService.sendCmdReplyMsg(data, serNo);
    	log.debug("<<<<<[终端回复],imei=[{}]", imei);
    }

}
