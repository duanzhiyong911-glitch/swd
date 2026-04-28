package com.swd.ljdw.protocol.protoBSJS15.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.common.MsgProcessServiceBase;
import com.swd.ljdw.protocol.constant.CacheData;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.constant.TerControlConstant;
import com.swd.ljdw.protocol.pojo.*;
import com.swd.ljdw.protocol.protoBSJS15.common.PacketConstant;
import com.swd.ljdw.protocol.protoBSJS15.entity.MsgHeader;
import com.swd.ljdw.protocol.protoBSJS15.entity.PackageData;
import com.swd.ljdw.protocol.protoBSJS15.entity.request.LoginMsg;
import com.swd.ljdw.protocol.protoBSJS15.entity.request.*;
import com.swd.ljdw.protocol.service.MQProducer;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import com.swd.ljdw.protocol.util.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Slf4j
@Service("msgProcessServiceBSJ")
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
			log.info(">>>>>[终端登录]package=[{}]", HexStringUtils.splitHexString(pkg.getOriginalBytes()));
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
		}else if(PacketConstant.CMD_POS == msgId){
		//0x22	GPS数据包	否
			log.info(">>>>>[位置信息]imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				LocationMsg locationMsg = msgDecoder.toLocationMsg(pkg);
				locationMsg.setImei(imei);
				processLocationMsg(locationMsg);
				log.debug("<<<<<[位置信息],data={}", JSON.toJSONString(locationMsg) );
			} catch (Exception e) {
				log.error("<<<<<[位置信息]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if(PacketConstant.CMD_ALARM == msgId){
		//0x26	报警数据包	是
			log.info(">>>>>[报警信息]imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				LocationMsg locationMsg = msgDecoder.alarmToLocationMsg(pkg);
				locationMsg.setImei(imei);
				processAlarmMsg(locationMsg);
				log.debug("<<<<<[报警信息],data={}", JSON.toJSONString(locationMsg) );
			} catch (Exception e) {
				log.error("<<<<<[报警信息]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if(PacketConstant.CMD_STATUS == msgId){
		//0x19	心跳数据包	是
			log.info(">>>>>[终端心跳]imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				StatusMsg statusMsg = msgDecoder.heartBeatToStatusMsg(pkg);
				statusMsg.setImei(imei);
				processHeartBeatMsg(statusMsg);
				log.debug("<<<<<[终端心跳],imei=[{}]", imei);
			} catch (Exception e) {
				log.error("<<<<<[终端心跳]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if(PacketConstant.CMD_STRING == msgId){
		//0x15 指令回复 回复终端
			log.info(">>>>>[终端回复],imei=[{}]", imei);
			try {
				TerminalReplyMsg msg = msgDecoder.toTerminalRespMsg(pkg);
				msg.setImei(imei);
				processCmdReplyMsg(msg);
				log.debug("<<<<<[终端回复],data={}", JSON.toJSONString(msg) );
			} catch (Exception e) {
				log.error("<<<<<[终端回复]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			} 
		}else if (PacketConstant.CMD_VOICE == msgId) {
		//录音数据上传
			log.info(">>>>>[录音数据回传],imei=[{}]", imei);
			try {
				VoiceMsg msg = msgDecoder.toTerminalVoiceMsg(pkg);
				msg.setImei(imei);
				processVoiceMsg(msg);
				log.debug("<<<<<[录音数据回传],imei=[{}]", imei);
			} catch (Exception e) {
				log.error("<<<<<[录音数据回传]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else {
			log.error(">>>>>>[未知消息类型],imei=[{}],mgsId=[{}],package=[{}]", imei, msgId, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
		}
	}

	@Override
	 public void processLoginMsg(LoginMsg msg) throws Exception {
	        byte[] bs = msgEncoder.encodeServerCommonRespMsg(msg.getPkgData());
	        sendClient(msg.getPkgData().getSession(), bs);
	 }
	 
	@Override
	public void processLocationMsg(LocationMsg msg) throws Exception {
		sendPositonMsg(msg);
	}

	private void sendPositonMsg(LocationMsg locationMsg) {
		//处理时间翻转问题
		locationMsg.setLongTime(DateTimeUtil.fixGpsTimeReset(locationMsg.getLongTime()));
		Position position = new Position();
		position.setImei(locationMsg.getImei());
		position.setLongTime(locationMsg.getLongTime());
		position.setPointDt(DateTimeUtil.getUTCTime(locationMsg.getLongTime()));
		position.setLon(locationMsg.getLongitude());
		position.setLat(locationMsg.getLatitude());
		position.setDir(locationMsg.getDirection());
		position.setStatus(PositionUtil.statusSet2String(locationMsg.getStatusSet()));
		position.setSpeed(locationMsg.getSpeed());
		position.setPointType(locationMsg.getLocateType());
		position.setAlarmSet(locationMsg.getAlarmSet());
		position.setExDataMap(locationMsg.getExDataMap());
		if (Objects.equals(LocationEumDef.POINT_TYPE_CELL,locationMsg.getLocateType())) {
			LbsInfo lbsInfoDTO = new LbsInfo();
			lbsInfoDTO.setLac(locationMsg.getLac());
			lbsInfoDTO.setMcc(locationMsg.getMcc());
			lbsInfoDTO.setMnc(locationMsg.getMnc());
			lbsInfoDTO.setCellId(locationMsg.getCi());
			position.setLbsInfo(lbsInfoDTO);
		}
        log.debug("位置信息:{}", JSON.toJSONString(position, true));
        //定位数据发送网关数据解析模块
    	mQProducerService.sendPositionMsg(position);
	}
	
	@Override
	public void processAlarmMsg(LocationMsg msg) throws Exception {
		sendPositonMsg(msg);
        byte[] bs = msgEncoder.encodeServerCommonRespMsg(msg.getPkgData());
        sendClient(msg.getPkgData().getSession(), bs);
	}

	@Override
	public void processHeartBeatMsg(StatusMsg msg) throws Exception {
    	TerminalStatus terStatus = new TerminalStatus();
    	terStatus.setImei(msg.getImei());
    	terStatus.setAlarmSet(msg.getAlarmSet());
    	terStatus.setExDataMap(msg.getExDataMap());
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
			log.debug("<<<<<[下发指令],data={}", HexStringUtils.splitHexString(msg));
		} catch (Exception e) {
			log.error("<<<<<[下发指令]处理错误,imei={},msgId={},package={}", terControl.getImei(), HexStringUtils.splitHexString(msg));
			throw new RuntimeException(e);
		} 
    }
    
	@Override
    public void processCmdReplyMsg(TerminalReplyMsg msg) throws Exception {
		log.debug(">>>>>[终端回复指令],imei={}", msg.getImei());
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
    	log.debug("<<<<<[终端回复指令],data={}", msg.getResult());
    }

	@Override
	public void processVoiceMsg(VoiceMsg voiceMsg) throws Exception {
		String imei = voiceMsg.getImei();
		int voiceSeqId = voiceMsg.getVoiceSeqId();
		Voice voiceCache = CacheData.voiceCache.get(imei);
		if(voiceSeqId==0) {
			if(voiceCache!=null) {
				log.warn("imei=[{}],录音数据首包，删除顺序异常内容=[{}]=",imei,HexStringUtils.splitHexString(voiceMsg.getVoiceContent()));
				CacheData.voiceCache.remove(imei);
			}
			voiceCache = new Voice();
			voiceCache.setImei(voiceMsg.getImei());
			voiceCache.setVoiceSeqId(voiceSeqId);
			voiceCache.setVoiceContent(voiceMsg.getVoiceContent());
			CacheData.voiceCache.put(imei, voiceCache);
		}else {
			if(voiceSeqId<voiceCache.getVoiceSeqId()) {
				log.warn("imei=[{}],录音ID=[{}],数据包顺序异常[{}]大于[{}]",imei,voiceMsg.getImei(),voiceSeqId,voiceCache.getVoiceSeqId());
			}
			voiceCache.setVoiceSeqId(voiceSeqId);
			voiceCache.setVoiceContent(BitOperator.concatAll(voiceCache.getVoiceContent(), voiceMsg.getVoiceContent()));
		}

		//log.info("imei=[{}],子包顺序=[{}],十六进制内容=[{}]",imei,voiceSeqId,HexStringUtils.splitHexString(voiceMsg.getVoiceContent()));
		if(voiceSeqId == voiceMsg.getTotalSeqCount() -1) {
			log.debug("imei=[{}],录音全部十六进制内容=[{}]", imei, HexStringUtils.splitHexString(BitOperator.concatAll(voiceCache.getVoiceContent())));
			String uuid = StringUtil.getUUID();
			String key = RedisConstant.GATEWAY_VOICE+voiceMsg.getImei()+"."+uuid;
			redisService.addVoice(key, JSONObject.toJSONString(voiceCache.getVoiceContent()), RedisConstant.GATEWAY_VOICE_TIMEOUT);
			Voice voice = new Voice();
			voice.setVoiceId(uuid);
			voice.setImei(voiceMsg.getImei());
			voice.setRecTime(DateTimeUtil.getUTCNowTime());
			voice.setState(0);
	    	mQProducerService.sendVoiceMsg(voice);
			CacheData.voiceCache.remove(imei);
		}
		
        byte[] bs = msgEncoder.encodeVoiceRespMsg(voiceMsg.getPkgData());
        sendClient(voiceMsg.getPkgData().getSession(), bs);
	}
	
}
