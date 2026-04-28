package com.swd.ljdw.protocol.protoGM03.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.common.MsgProcessServiceBase;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.PositionStatus;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.constant.TerControlConstant;
import com.swd.ljdw.protocol.pojo.*;
import com.swd.ljdw.protocol.protoGM03.common.PacketConstant;
import com.swd.ljdw.protocol.protoGM03.entity.MsgHeader;
import com.swd.ljdw.protocol.protoGM03.entity.PackageData;
import com.swd.ljdw.protocol.protoGM03.entity.request.LocationMsg;
import com.swd.ljdw.protocol.protoGM03.entity.request.LoginMsg;
import com.swd.ljdw.protocol.protoGM03.entity.request.StatusMsg;
import com.swd.ljdw.protocol.protoGM03.entity.request.TerminalReplyMsg;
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
@Service("msgProcessServiceGM03")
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
	
	//处理业务逻辑
	@Override
	public void processPackageData(PackageData pkg) {
		MsgHeader header = pkg.getMsgHeader();
		int msgId = header.getMsgId();
		Session session = pkg.getSession();
		String imei = session.getImei();
		//首次连接，登录包的session中无imei
		if(PacketConstant.CMD_LOGIN != msgId) {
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

		if (PacketConstant.CMD_LOGIN == msgId) {
		//0x01	登陆数据包	是
			log.info(">>>>>[终端登录],package=[{}]", HexStringUtils.splitHexString(pkg.getOriginalBytes()));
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
				session.setImei(imei);
				sessionManageService.addIMEI(session.getChannelId(), imei);
				//log.info("激活队列:设备上报:{}:时间{}",imei,DateTimeUtil.getNowTime());
				updateTerminalStatus(imei);
				updateTerminalProtoName(imei, AttributeUtil.getProtocolName(session.getCtx()));
				//>>>>>>>>>>>>>>>>>>>>>>>>>>>>>
				processLoginMsg(msg);
				log.debug("<<<<<[终端登录],imei={}", imei);
			} catch (Exception e) {
				log.error("<<<<<[终端登录]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if(PacketConstant.CMD_GPS_INFO == msgId){
		//0x02	GPS数据包	否
			log.info(">>>>>[位置信息],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				LocationMsg locationMsg = msgDecoder.toLocationMsg(pkg);
				locationMsg.setImei(imei);
				processLocationMsg(locationMsg);
				log.debug("<<<<<[位置信息],data={}", JSON.toJSONString(locationMsg) );
			} catch (Exception e) {
				log.error("<<<<<[位置信息]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if(PacketConstant.CMD_HEART == msgId){
		//0x03	心跳数据包	是
			log.info(">>>>>[终端心跳],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				StatusMsg statusMsg = msgDecoder.heartBeatToStatusMsg(pkg);
				statusMsg.setImei(imei);
				processHeartBeatMsg(statusMsg);
				log.debug("<<<<<[终端心跳],imei={}", imei);
			} catch (Exception e) {
				log.error("<<<<<[终端心跳]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if(PacketConstant.CMD_ALARM == msgId){
		//0x04	报警数据包	是
			log.info(">>>>>[报警信息],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				LocationMsg locationMsg = msgDecoder.alarmToLocationMsg(pkg);
				locationMsg.setImei(imei);
				processAlarmMsg(locationMsg);
				log.debug("<<<<<[报警信息],data={}", JSON.toJSONString(locationMsg) );
			} catch (Exception e) {
				log.error("<<<<<[报警信息]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if(PacketConstant.CMD_TER_STATUS == msgId) {
		//0x05	终端状态包	是
			log.info(">>>>>[状态信息],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				LocationMsg locationMsg = msgDecoder.statusToLocationMsg(pkg);
				locationMsg.setImei(imei);
				locationMsg.setPkgData(pkg);
				processStatusMsg(locationMsg);
				log.debug("<<<<<[状态信息],data={}", JSON.toJSONString(locationMsg) );
			} catch (Exception e) {
				log.error("<<<<<[状态信息]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if(PacketConstant.CMD_SMS_UPLOAD == msgId){
		//0x06 短信指令上传服务器 回复	
			log.info(">>>>>[短信信息上传],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
		        byte[] bs = msgEncoder.encodeServerCommonRespMsg(pkg);
		        sendClient(session, bs);
				log.debug("<<<<<[短信信息上传],imei={}", imei);
			} catch (Exception e) {
				log.error("<<<<<[短信信息上传]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if(PacketConstant.CMD_HEART_EX == msgId){
		//0x07 心跳扩展 回复
			log.info(">>>>>[终端心跳扩展],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				StatusMsg statusMsg = msgDecoder.heartBeatExtToLocationMsg(pkg);
				statusMsg.setImei(imei);
				processHeartBeatMsg(statusMsg);
				log.debug("<<<<<[终端心跳扩展],imei={}", imei);
			} catch (Exception e) {
				log.error("<<<<<[终端心跳扩展]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if(PacketConstant.CMD_SYNC_TIME == msgId) {
		//0x08 校时
			log.info(">>>>>[校时信息],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				processSyncTimeMsg(pkg);
				log.debug("<<<<<[校时信息],imei={}", imei);
			} catch (Exception e) {
				log.error("<<<<<[校时信息]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if(PacketConstant.CMD_ICCID_UPLOAD == msgId) {
		//0x09 iccid更新
			log.info(">>>>>[ICCID信息],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				processIccidMsg(pkg);
				log.debug("<<<<<[ICCID信息],imei={}", imei);
			} catch (Exception e) {
				log.error("<<<<<[ICCID信息]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if(PacketConstant.CMD_ORDER == msgId){
		//0x80 指令回复 回复终端
			log.info(">>>>>[终端回复],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				TerminalReplyMsg msg = msgDecoder.toTerminalRespMsg(pkg);
				msg.setImei(imei);
				processCmdReplyMsg(msg);
				log.debug("<<<<<[终端回复],data={}", JSON.toJSONString(msg) );
			} catch (Exception e) {
				log.error("<<<<<[终端回复]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			} 
		}else if(PacketConstant.CMD_LBS_UPLOAD == msgId){
		//0x91 LBS数据包
			log.info(">>>>>[LBS数据包无需处理],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
		}else {
			log.error(">>>>>>[未知消息类型],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
		}
	}
	
	@Override
	public void processIccidMsg(PackageData pkg) throws Exception {
		 	String iccid = HexStringUtils.toHexString(BitOperator.getByteRange(pkg.getMsgBodyBytes(), 0, 10));
		 	log.debug("设备ICCID=[{}]", iccid);
		 	String imei = pkg.getSession().getImei();
	    	TerminalStatus terStatus = new TerminalStatus();
	    	terStatus.setImei(imei);
	    	terStatus.setIccid(iccid);
	        //状态数据发送网关数据解析模块
	    	mQProducerService.sendStatusMsg(terStatus);
	        byte[] bs = msgEncoder.encodeServerCommonRespMsg(pkg);
	        sendClient(pkg.getSession(), bs);
	 }
	 
	@Override
	 public void processSyncTimeMsg(PackageData pkg) throws Exception {
			log.debug("服务器时间=[{}]", DateTimeUtil.getUTCTime(
					BitOperator.byteToInteger(BitOperator.getByteRange(pkg.getMsgBodyBytes(), 0, 4))*1000L));
		 	Long currentTimeSecond = System.currentTimeMillis()/1000;
	        byte[] bs = msgEncoder.encodeSyncTimeRespMsg(pkg, currentTimeSecond.intValue());
	        sendClient(pkg.getSession(), bs);
	 }

	 @Override
	 public void processLoginMsg(LoginMsg msg) throws Exception {
	        byte[] bs = msgEncoder.encodeServerCommonRespMsg(msg.getPkgData());
	        sendClient(msg.getPkgData().getSession(), bs);
	 }
	 
	@Override
    public void processLocationMsg(LocationMsg locationMsg) throws Exception {
		sendPositonMsg(locationMsg);
    }
    
	@Override
    public void processAlarmMsg(LocationMsg msg) throws Exception {
		sendPositonMsg(msg);
        byte[] bs = msgEncoder.encodeServerCommonRespMsg(msg.getPkgData());
        sendClient(msg.getPkgData().getSession(), bs);
    }
    
	@Override
    public void processStatusMsg(LocationMsg msg) throws Exception {
         byte[] bs = msgEncoder.encodeServerCommonRespMsg(msg.getPkgData());
         sendClient(msg.getPkgData().getSession(), bs);
     }
    
	private void sendPositonMsg(LocationMsg locationMsg) {
		Position position = new Position();
		position.setImei(locationMsg.getImei());
		position.setLongTime(locationMsg.getLongTime());
		position.setPointDt(DateTimeUtil.getUTCTime(locationMsg.getLongTime()));
		position.setLon(locationMsg.getLongitude());
		position.setLat(locationMsg.getLatitude());
		position.setDir(locationMsg.getDirection());
		if(locationMsg.getAccState()) {
			position.setStatus(PositionStatus.STATUS_ACCON.toString());
		}
		position.setSpeed(locationMsg.getSpeed());
		position.setAltitude(0);
		position.setPointType(LocationEumDef.POINT_TYPE_GPS);
		position.setAlarmSet(locationMsg.getAlarmTypes());
		position.setExDataMap(locationMsg.getExData());
        log.debug("位置信息:{}", JSON.toJSONString(position, true));
        //定位数据发送网关数据解析模块
    	mQProducerService.sendPositionMsg(position);
	}
	
	@Override
    public void processHeartBeatMsg(StatusMsg msg) throws Exception {
    	TerminalStatus terStatus = new TerminalStatus();
    	terStatus.setImei(msg.getImei());
    	terStatus.setExDataMap(msg.getExDataMap());
    	terStatus.setStatus(PositionUtil.statusSet2String(msg.getStatusSet()));
        //状态数据发送网关数据解析模块
    	mQProducerService.sendStatusMsg(terStatus);
        byte[] bs = msgEncoder.encodeServerCommonRespMsg(msg.getPkgData());
        sendClient(msg.getPkgData().getSession(), bs);
    }
    
	@Override
    protected void doProcessCmdDown(TerControl terControl, MqMsg mqMsg) {
		log.debug(">>>>>[下发指令],imei={}", terControl.getImei());
		byte[] msg = new byte[0];
		try {
        	String imei = terControl.getImei();
        	Long downFlowId = redisService.increOne(RedisConstant.SerNo+imei);
        	msg = msgEncoder.encodeTerControlMsg(terControl, downFlowId.intValue());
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
    		log.warn("终端回复已超时:{}", JSON.toJSONString(msg, true));
    		return;
    	}
    	
    	JSONObject data = new JSONObject();
    	data.put("imei", imei);
    	data.put("controlRet", TerControlConstant.CONTROL_RET_RSP_SUCC);
    	data.put("controlRspData", msg.getResult());
    	mQProducerService.sendCmdReplyMsg(data, serNo);
    }
    
}
