/**
 * 
 */
package com.swd.ljdw.protocol.protoKKS.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.common.MsgProcessServiceBase;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.constant.TerControlConstant;
import com.swd.ljdw.protocol.pojo.*;
import com.swd.ljdw.protocol.protoKKS.common.PacketConstant;
import com.swd.ljdw.protocol.protoKKS.entity.MsgHeader;
import com.swd.ljdw.protocol.protoKKS.entity.PackageData;
import com.swd.ljdw.protocol.protoKKS.entity.request.IpMsg;
import com.swd.ljdw.protocol.protoKKS.entity.request.LocationMsg;
import com.swd.ljdw.protocol.protoKKS.entity.request.StatusMsg;
import com.swd.ljdw.protocol.protoKKS.entity.request.TerminalReplyMsg;
import com.swd.ljdw.protocol.service.MQProducer;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import com.swd.ljdw.protocol.util.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 *  @author gsb
 *
 * @date 2020年4月1日  
 */
@Slf4j
@Component("msgProcessServiceKKS")
public class MsgProcessServiceImpl extends MsgProcessServiceBase implements MsgProcessService {
	
	@Autowired
	private MsgDecoder msgDecoder;
	@Autowired 
	private MsgEncoder msgEncoder;
	@Autowired
	private MQProducer mQProducer;
	@Autowired
	private SessionManageService sessionManageService;
	@Autowired
	private RedisService redisService;
	@Autowired
	private TerminalService terminalService;
	
	@Override
	public void processPackageData(PackageData pkg) {
		
		MsgHeader header = pkg.getMsgHeader();
		int msgId = header.getMsgId();
		int flowId = header.getFlowId();
		String imei = header.getImei();
		PlatformFlagContext.set(terminalService.getPlatformFlag(imei));
		Session session = pkg.getSession();
		if (PacketConstant.CMD_IP != msgId) {
			if (!isTerminalExist(imei)) {
				log.warn("平台未添加imei={}", imei);
				sessionManageService.delChannelById(session.getChannelId());
				return;
			}
			sessionManageService.addIMEI(session.getChannelId(), imei);
			//log.info("激活队列:设备上报:{}:时间{}",imei,DateTimeUtil.getNowTime());
			updateTerminalStatus(imei);
			updateTerminalProtoName(imei, AttributeUtil.getProtocolName(session.getCtx()));
		}

		if (PacketConstant.CMD_GPS == msgId) {
			//0x22
			log.info(">>>>>>[位置信息]-0x22，imei={}，flowId={},orgin={}", imei,flowId,HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				LocationMsg msg = msgDecoder.parseLocationMsg(pkg);
				msg.setImei(imei);
				msg.setPackageData(pkg);
				processLocationMgs(msg);
				log.debug("<<<<<<<<[位置信息]-0x22,data={},orgin={}", JSON.toJSONString(msg),HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			} catch (Exception e) {
			    log.error("<<<<<<<[位置信息]-0x22 ,imei={} orgin={}", imei,HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			    throw new RuntimeException(e);
			}
		}else if (PacketConstant.CMD_HEART == msgId) {
			//0x23
			log.info(">>>>>>[心跳信息],imei={},flowId={},orgin={}", imei,flowId,HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				StatusMsg msg = msgDecoder.parseHeartMsg(pkg);
				msg.setImei(imei);
				msg.setPackageData(pkg);
				processHeartBeatMsg(msg);
				log.debug("<<<<<<<<[心跳信息],imei={},flowId={}", imei,flowId);
			} catch (Exception e) {
				log.error("<<<<<<<[终端心跳]处理错误,imei={},msgId={},package={}", imei,Integer.toHexString(msgId),HexStringUtils.toHexString(pkg.getOriginalBytes()));
			    throw new RuntimeException(e);
			}
		}else if (PacketConstant.CMD_ADDRESS == msgId) {
			//0x21 指令回复 （新）
			log.info(">>>>>>>[指令回复]-0x21,imei={},flowId={},orgin={}", imei,flowId,HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				TerminalReplyMsg msg = msgDecoder.parseReplyMsg(pkg);
				msg.setImei(imei);
				msg.setPackageData(pkg);
				processCmdReplyMsg(msg);
				log.debug("<<<<<<<[指令回复]-0x21,imei={},package={}", imei,JSON.toJSONString(msg));
			} catch (Exception e) {
				log.error("<<<<<<<[指令回复]处理错误-0x21,imei={} orgin={}", imei,HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
			
		}else if (PacketConstant.CMD_ORDER_ADDRESS==msgId) {
			//0x15 指令回复 （新）
			log.info(">>>>>>>[指令回复]-0x15,imei={},flowId={},orgin={}", imei,flowId,HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				TerminalReplyMsg msg = msgDecoder.parseReplyMsg(pkg);
				msg.setImei(imei);
				msg.setPackageData(pkg);
				processCmdReplyMsg(msg);
				log.debug("<<<<<<<[指令回复]-0x15,imei={},package={}", imei,JSON.toJSONString(msg));
			} catch (Exception e) {
				log.error("<<<<<<<[指令回复]处理错误-0x15,imei={} orgin={}", imei,HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if (PacketConstant.CMD_HEART == msgId) {
			//0x1A
			log.info(">>>>>>>[心跳信息]-0x1A,imei={},orgin-{}", imei,HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				StatusMsg msg = msgDecoder.parseHeartMsg(pkg);
				msg.setImei(imei);
				msg.setPackageData(pkg);
				processHeartBeatMsg(msg);
				log.debug("<<<<<<[心跳信息]-0x1A,imei={},package={}", imei,JSON.toJSONString(msg));
			} catch (Exception e) {
				log.error("<<<<<<<[心跳信息]-0x1A,imei={},orgin={}", imei,HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		} else if (PacketConstant.CMD_IP == msgId) {
			log.info(">>>>>>>[ip请求]-0x00,imei={},orgin-{}",imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				IpMsg ipMsg = msgDecoder.parseIpMsg(pkg);
				ipMsg.setImei(imei);
				ipMsg.setPackageData(pkg);
				processIpMsg(ipMsg);
				log.debug("<<<<<<[ip请求]-0x00,imei={},package={}", imei,JSON.toJSONString(ipMsg));
			} catch (Exception e) {
				log.error("<<<<<<<[ip请求]-0x00,imei={},orgin-{}",imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			}
		} else {
			log.debug("未知指令={}",msgId);
		}
		
	}

	@Override
	public void processIpMsg(IpMsg ipMsg) throws Exception {
		byte[] bytes = msgEncoder.encodeIpRespMsg(ipMsg);
		sendClient(ipMsg.getPackageData().getSession(), bytes);
	}

	@Override
	public void processLocationMgs(LocationMsg msg) throws Exception {
		
		sendPositionMsg(msg);
		byte[] bs = msgEncoder.encodeServerCommonRespMsg(msg.getPackageData(), PacketConstant.CMD_GPS);
		sendClient(msg.getPackageData().getSession(), bs);
		
	}

	@Override
	public void processHeartBeatMsg(StatusMsg msg) throws Exception {
		
		TerminalStatus  status = new TerminalStatus();
		status.setExDataMap(msg.getExData());
		status.setImei(msg.getImei());
		mQProducer.sendStatusMsg(status);
		byte[] bs = msgEncoder.doHeartEncode(PacketConstant.CMD_HEART);
		sendClient(msg.getPackageData().getSession(), bs);
		 
	}

	@Override
	public void processCmdReplyMsg(TerminalReplyMsg msg) throws Exception {
		String imei = msg.getImei();
		String serNO = redisService.get(RedisConstant.Order+imei+"."+msg.getDownFolwId());
		if (StringUtil.isBlank(serNO)) {
			log.warn("终端回复已超时:{}", JSONObject.toJSONString(msg,true));
		    return;
		}
		JSONObject dataObject = new JSONObject();
		dataObject.put("controlRet", TerControlConstant.CONTROL_RET_RSP_SUCC);
		dataObject.put("controlRspData", msg.getResult());
		dataObject.put("imei", imei);
		mQProducer.sendCmdReplyMsg(dataObject, serNO);
		
	}

	@Override
	protected void doProcessCmdDown(TerControl terControl, MqMsg mqMsg) throws Exception {
		log.info(">>>>>>[下发指令]，imei={}", terControl.getImei());
		byte[] msg = new byte[0];
		try {
			String imei = terControl.getImei();
			Long downFlowId = redisService.increOne(RedisConstant.SerNo+imei);
			msg = msgEncoder.enCodeTerControlMsg(terControl, downFlowId.intValue());
			sendCmdDown(terControl, mqMsg, downFlowId, msg);
			log.debug("<<<<<<<<[下发指令],data={}", HexStringUtils.toHexString(msg));
		} catch (Exception e) {
			log.error("<<<<<<<[下发指令]处理错误，imei={},package={}", terControl.getImei(),HexStringUtils.toHexString(msg));
			throw new RuntimeException(e);		
		}	
		
	}
		
	public void sendPositionMsg(LocationMsg locationMsg) {
		Position position = new Position();
		position.setImei(locationMsg.getImei());
		position.setLongTime(locationMsg.getDateTime());
		position.setPointDt(DateTimeUtil.getUTCTime(locationMsg.getDateTime()));
		position.setLon(locationMsg.getLon());
		position.setLat(locationMsg.getLat());
		position.setDir(locationMsg.getDirection());
		position.setStatus(PositionUtil.statusSet2String(locationMsg.getStatusCode()));
		position.setSpeed(locationMsg.getSpeed());
		position.setAltitude(0);
		position.setIsPointed(locationMsg.getPointed());
		//待开发基站定位
		position.setPointType(locationMsg.getPointed()?LocationEumDef.POINT_TYPE_GPS:LocationEumDef.POINT_TYPE_UNKNOWN);
		position.setAlarmSet(locationMsg.getAlarmTypes());
		position.setExDataMap(locationMsg.getExData());
		log.debug("位置信息:{}", JSON.toJSONString(position, true));
		//定位数据发送网关数据解析模块
		mQProducer.sendPositionMsg(position);
		
	 }

}
