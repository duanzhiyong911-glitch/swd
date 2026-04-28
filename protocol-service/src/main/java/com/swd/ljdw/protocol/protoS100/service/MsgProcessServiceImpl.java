/**
 * 
 */
package com.swd.ljdw.protocol.protoS100.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.common.MsgProcessServiceBase;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.constant.TerControlConstant;
import com.swd.ljdw.protocol.pojo.*;
import com.swd.ljdw.protocol.protoS100.common.PackageConstant;
import com.swd.ljdw.protocol.protoS100.entity.MsgHeader;
import com.swd.ljdw.protocol.protoS100.entity.PackageData;
import com.swd.ljdw.protocol.protoS100.entity.request.LoginMsg;
import com.swd.ljdw.protocol.protoS100.entity.request.*;
import com.swd.ljdw.protocol.service.MQProducer;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import com.swd.ljdw.protocol.util.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Arrays;

/**
 *  @author gsb
 *
 * @date 2020年5月13日  
 */
@Slf4j
@Service("msgprocessServiceS100")
public class MsgProcessServiceImpl extends MsgProcessServiceBase implements MsgprocessService{

	@Autowired
	private MsgDecoder msgDecoder;
	@Autowired
	private MsgEncoder msgEncoder;
	@Autowired
	private MQProducer mqproducer;
	@Autowired
	private SessionManageService sessionManageService;
	@Autowired
	private RedisService redisService;
	@Autowired
	private TerminalService terminalService;
	
	@Override
	public void processPacketData(PackageData pkg) {
		MsgHeader msgHeader = pkg.getMsgHeader();
		int msgId = msgHeader.getMsgId();
		String imei = msgHeader.getImei();

		Session session = pkg.getSession();
		PlatformFlagContext.set(terminalService.getPlatformFlag(imei));
		if (!isTerminalExist(imei)) {
			log.warn("平台未添加imei={}", imei);
			sessionManageService.delChannelById(session.getChannelId());
		  return;
		}
		sessionManageService.addIMEI(session.getChannelId(), imei);
		//log.info("激活队列:设备上报:{}:时间{}",imei,DateTimeUtil.getNowTime());
		updateTerminalStatus(imei);
		updateTerminalProtoName(imei, AttributeUtil.getProtocolName(session.getCtx()));
		
		if (PackageConstant.CMD_LOGIN == msgId) {
			//0x01登录数据
			log.info(">>>>>>>>>[终端登录],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				LoginMsg msg = msgDecoder.toLoginMsg(pkg); 				
				processLoginData(msg);
				log.debug("<<<<<<<<[终端登录],imei=[{}],orgin={}", imei,HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			} catch (Exception e) {
				log.error("<<<<<<<<[终端登录]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			    throw new RuntimeException(e);
			}
		}else if (PackageConstant.CMD_STATUS == msgId) {
//			0x02心跳包
			log.info(">>>>>>>>[心跳信息]imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				StatusMsg msg = msgDecoder.parseStatusMsg(pkg);
				msg.setPkg(pkg);
				processHeartBeatData(msg);
				log.debug("<<<<<<<<<<[心跳信息],data={}", JSON.toJSONString(msg));
			} catch (Exception e) {
				log.error("<<<<<<<<[心跳信息]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			    throw new RuntimeException(e);
			}
		}else if (PackageConstant.CMD_POSITION_EX == msgId) {//0x10
			log.info(">>>>>>>[位置信息]imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			
			try {
				LocationMsg msg = msgDecoder.parseLocationMsg(pkg);
				msg.setPkg(pkg);
				processLoactionData(msg);
				log.debug("<<<<<<<<[位置信息],data={}", JSON.toJSONString(msg));
			} catch (Exception e) {
				log.error("<<<<<<<[位置信息]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			    throw new RuntimeException(e);
			}
		}else if (PackageConstant.CMD_ALARM ==msgId) {
			log.info(">>>>>>>[报警信息]imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				LocationMsg msg = msgDecoder.parseAlarmMsg(pkg);
				processAlarmData(msg);
				log.debug("<<<<<<<<[报警信息],data={}", JSON.toJSONString(msg));
			} catch (Exception e) {
				log.error("<<<<<<<[报警信息]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			    throw new RuntimeException(e);
			}
		}else if (PackageConstant.CMD_POSITION == msgId) {
			log.info(">>>>>>[位置信息]-0x05-imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				LocationMsg msg = msgDecoder.parseLocation_ExMsg(pkg);
				msg.setPkg(pkg);
				processLoaction_EXData(msg);
				log.debug("<<<<<<<<[位置信息]-0x05,data={}", JSON.toJSONString(msg));
			} catch (Exception e) {
				log.error("<<<<<<<[位置信息]-0x05处理错误,imei=[{}],package=[{}]", imei,HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			    throw new RuntimeException(e);
			}
		}else if (PackageConstant.CMD_AGPS == msgId) {
			log.info(">>>>>>[请求Agps]imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
		    try {
				AgpsMsg msg= msgDecoder.parseAgpsMsg(pkg);
				msg.setPkg(pkg);
				processAhpsMsgData(msg);
				log.debug("<<<<<<<[请求Agps] data={}", JSON.toJSONString(msg));
			} catch (Exception e) {
				log.error("<<<<<<<[请求Agps]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			    throw new RuntimeException(e);
			}
		
		}else if (PackageConstant.CMD_CONCISE_POSITION == msgId) {
			log.info(">>>>>>>[精简位置报文]未处理imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
//			try {
//				LocationMsg msg = msgDecoder.parseConcisePosMsg(pkg);
//			} catch (Exception e) {
//			}
		}else if (PackageConstant.CMD_QUERY_PARAM == msgId) {
			log.info(">>>>>>[查询参数]imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
		    try {
				ParamMsg msg = msgDecoder.parseParamQueryMsg(pkg);
				msg.setPkg(pkg);
				msg.setImei(imei);
				processQueryParamData(msg);
				log.debug(">>>>>>>>[查询参数] data={}", JSON.toJSONString(msg));
			} catch (Exception e) {
				log.error(">>>>>>>>[查询参数]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			    throw new RuntimeException(e);
			}
			
		}else if (PackageConstant.CMD_SET_PARAM == msgId) {
			log.info(">>>>>>[设置参数]imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				ParamMsg msg = msgDecoder.parseParamSettingMsg(pkg);
				msg.setPkg(pkg);
				msg.setImei(imei);
				processSetParamData(msg);
				log.debug(">>>>>>>>[设置参数] data={}", JSON.toJSONString(msg));
			} catch (Exception e) {
				log.info(">>>>>>[设置参数]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
			
		}else if (PackageConstant.CMD_CONTROL_RSP == msgId) {
			log.info(">>>>>>[指令回复]imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				TerminalReplyMsg  msg = msgDecoder.parseTerminalReplyMsg(pkg);
				msg.setImei(imei);
				processControlRspData(msg);
				log.debug(">>>>>>>[指令回复],data={}", JSON.toJSONString(msg));
			} catch (Exception e) {
				log.error(">>>>>>>[指令回复],imei={},orgin={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			    throw new RuntimeException(e);
			}
			
		}else {
			log.debug("未知指令imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
		}
	}

	@Override
	protected void doProcessCmdDown(TerControl terControl, MqMsg mqMsg) throws Exception {
		String imei = terControl.getImei();
		byte[] msg = new byte[0];
		log.debug(">>>>>>>[下发指令],imei={}", imei);
		try {
//			long downFlowId = PacketShare.ZERO_FLOW_ID;
			Long serNo = redisService.increOne(RedisConstant.SerNo+terControl.getImei());
			long downFlowId = serNo%PacketShare.FLOW_ID_256;
		    msg = msgEncoder.enCodeTerControlMsg(terControl, downFlowId);
			sendCmdDown(terControl, mqMsg, downFlowId, msg);
			log.debug("<<<<<<<<[下发指令],imei={},data={}", imei, HexStringUtils.splitHexString(msg));
		} catch (Exception e) {
			log.error("<<<<<<<<[下发指令]处理错误,imei={},package={}", imei,JSON.toJSONString(msg));
		}
	}

	@Override
	public void processLoginData(LoginMsg msg) throws Exception {
		byte[] data = new byte[4+1];
		data = BitOperator.concatAll(Arrays.asList(
				 BitOperator.integerTo4Bytes(System.currentTimeMillis()/1000),
				 BitOperator.integerTo1Bytes(1)
				));
		byte[] bs = msgEncoder.encodeServerCommonRespMsg(data, PackageConstant.CMD_LOGIN_RSP);
		sendClient(msg.getPackageData().getSession(), bs);
	}

	@Override
	public void processLoactionData(LocationMsg msg) throws Exception {
		byte[] data = msg.getPointFlowId();
		byte[] bs = msgEncoder.encodeServerCommonRespMsg(data, PackageConstant.CMD_POSITION_EX_RSP);
		sendClient(msg.getPkg().getSession(), bs);
		sendPositionMsg(msg);
	}

	@Override
	public void processAlarmData(LocationMsg msg) throws Exception {
		byte[] bs = msgEncoder.encodeServerCommonRespMsg(null, PackageConstant.CMD_ALARM_RSP);
		sendClient(msg.getPkg().getSession(), bs);
		sendPositionMsg(msg);
	}
	
	@Override
	public void processHeartBeatData(StatusMsg msg) throws Exception {
		TerminalStatus terStatus = new TerminalStatus();
		terStatus.setImei(msg.getImei());
		terStatus.setExDataMap(msg.getExDataMap());
		//terStatus.setStatus(PositionUtil.statusStringSet2String(msg.getStatusSet()));
		//状态数据发送网关数据解析模块
		mqproducer.sendStatusMsg(terStatus);

		byte[] data = new byte[1];//默认值0
		byte[] bs = msgEncoder.encodeServerCommonRespMsg(data, PackageConstant.CMD_STATUS_RSP);
		sendClient(msg.getPkg().getSession(), bs);			
	}	
	
	@Override
	public void processLoaction_EXData(LocationMsg msg) throws Exception {	
		byte[] bs = msgEncoder.encodeServerCommonRespMsg(null, PackageConstant.CMD_ALARM_RSP);
		sendClient(msg.getPkg().getSession(), bs);
		sendPositionMsg(msg);
	}
	
	@Override
	public void processAhpsMsgData(AgpsMsg msg) throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void processConcisePosData(LocationMsg msg) throws Exception {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void processQueryParamData(ParamMsg msg) throws Exception {
		TerminalReplyMsg terMsg = new TerminalReplyMsg();
		terMsg.setImei(msg.getImei());
		terMsg.setPkgData(msg.getPkg());
		terMsg.setResult(msg.getOrder());
		terMsg.setDownFlowId(msg.getPkgSerNo());
		processControlRspData(terMsg);
	}

	@Override
	public void processSetParamData(ParamMsg msg) throws Exception {
		TerminalReplyMsg terMsg =  new TerminalReplyMsg();
		terMsg.setImei(msg.getImei());
		terMsg.setPkgData(msg.getPkg());
		terMsg.setResult(msg.getOrder());
		terMsg.setDownFlowId(msg.getPkgSerNo());
		processControlRspData(terMsg);
	}

	@Override
	public void processControlRspData(TerminalReplyMsg msg) throws Exception {
		String imei = msg.getImei();
		String serNO = redisService.get(RedisConstant.Order+imei+"."+msg.getDownFlowId());
		if (StringUtil.isBlank(serNO)) {
			log.warn("终端回复已超时={}", JSONObject.toJSONString(msg,true));
			return;
		}
		JSONObject dataObject = new JSONObject();
		dataObject.put("controlRet", TerControlConstant.CONTROL_RET_RSP_SUCC);
		dataObject.put("controlRspData", msg.getResult());
		mqproducer.sendCmdReplyMsg(dataObject, serNO);
	}
	
	public void sendPositionMsg(LocationMsg msg) {
		Position position = new Position();
		position.setImei(msg.getImei());
		position.setLongTime(msg.getDateTime());
		position.setPointDt(DateTimeUtil.getUTCTime(msg.getDateTime()));
		position.setLon(msg.getLon());
		position.setLat(msg.getLat());
		position.setDir(msg.getDir());
		position.setStatus(PositionUtil.statusSet2String(msg.getStatuSet()));
		position.setSpeed(msg.getSpeed().intValue());
		position.setIsPointed(msg.getPointed());
		position.setPointType(msg.getPointed()?LocationEumDef.POINT_TYPE_GPS:LocationEumDef.POINT_TYPE_UNKNOWN);
		position.setAlarmSet(msg.getAlarmsSet());
		position.setExDataMap(msg.getExData());
		//发送到数据解析模块
		mqproducer.sendPositionMsg(position);
	}	
	
}
