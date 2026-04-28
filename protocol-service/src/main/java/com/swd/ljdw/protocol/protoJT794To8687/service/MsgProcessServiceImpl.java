package com.swd.ljdw.protocol.protoJT794To8687.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.common.MsgProcessServiceBase;
import com.swd.ljdw.protocol.constant.*;
import com.swd.ljdw.protocol.pojo.*;
import com.swd.ljdw.protocol.protoJT794.common.ResponseConstant;
import com.swd.ljdw.protocol.protoJT794.entity.MsgHeader;
import com.swd.ljdw.protocol.protoJT794.entity.PackageData;
import com.swd.ljdw.protocol.protoJT794.entity.request.*;
import com.swd.ljdw.protocol.protoJT794.entity.response.RegisterReplyMsg;
import com.swd.ljdw.protocol.protoJT794.entity.response.ServerReplyMsg;
import com.swd.ljdw.protocol.protoJT794To8687.common.PacketConstant;
import com.swd.ljdw.protocol.service.MQProducer;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import com.swd.ljdw.protocol.util.*;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service("msgProcessServiceJT794To8687")
public class MsgProcessServiceImpl extends MsgProcessServiceBase implements MsgProcessService {
	
	@Autowired
	private SessionManageService sessionManageService;
	@Autowired
	private TerminalService terminalService;
	@Autowired
	private MQProducer mQProducerService;
	@Autowired
    private MsgEncoder msgEncoder;
	@Autowired
	private MsgDecoder msgDecoder;
	@Autowired
	private RedisService redisService;
	
	//处理业务逻辑
	@Override
	public void processPackageData(ChannelHandlerContext ctx, PackageData pkg) {
		MsgHeader header = pkg.getMsgHeader();
		int msgId = header.getMsgId();
		String imei = PacketConstant.phoneToImei(header.getTerminalPhone());
		PlatformFlagContext.set(terminalService.getPlatformFlag(imei));
		Session session = pkg.getSession();
		if(!isTerminalExist(imei)) {
			log.warn("平台未添加imei=[{}]",imei);
			sessionManageService.delChannelById(session.getChannelId());
			return;
		}

		sessionManageService.addIMEI(session.getChannelId(), imei);
		//log.info("激活队列:设备上报:{}:时间{}",imei,DateTimeUtil.getNowTime());
		updateTerminalStatus(imei);
		updateTerminalProtoName(imei, AttributeUtil.getProtocolName(session.getCtx()));

		if (PacketConstant.MSG_ID_TERMINAL_REGISTER == msgId) {
		//终端注册 ==> 终端注册应答
			log.info(">>>>>[终端注册],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				RegisterMsg msg = msgDecoder.toTerminalRegisterMsg(pkg);
				processRegisterMsg(msg);
				log.debug("<<<<<[终端注册],imei={}", imei);
			} catch (Exception e) {
				log.error("<<<<<[终端注册]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if (PacketConstant.MSG_ID_TERMINAL_AUTHENTICATION == msgId) {
		//终端鉴权 ==> 平台通用应答
			log.info(">>>>>[终端鉴权],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				AuthenticationMsg authenticationMsg = new AuthenticationMsg();
				authenticationMsg.setPkgData(pkg);
//				authenticationMsg.setAuthCode(new String(pkg.getMsgBodyBytes(), PacketShare.STRING_GBK));
				//authCode就是imei
				authenticationMsg.setAuthCode(imei);
				processAuthMsg(authenticationMsg);
				log.debug("<<<<<[终端鉴权],imei={}", imei);
			} catch (Exception e) {
				log.error("<<<<<[终端鉴权]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if (PacketConstant.MSG_ID_TERMINAL_HEART_BEAT == msgId) {
		//终端心跳-消息体为空 ==> 平台通用应答
			log.info(">>>>>[终端心跳],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				processHeartBeatMsg(pkg);
				log.debug("<<<<<[终端心跳],imei={}", imei);
			} catch (Exception e) {
				log.error("<<<<<[终端心跳]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}

		}else if (PacketConstant.MSG_ID_TERMINAL_LOG_OUT == msgId) {
		//终端注销-消息体为空 ==> 平台通用应答
			log.info(">>>>>[终端注销],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				processLogoutMsg(pkg);
				log.debug("<<<<<[终端注销],imei={}", imei);
			} catch (Exception e) {
				log.error("<<<<<[终端注销]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if (PacketConstant.MSG_ID_TERMINAL_LOCATION_INFO_UPLOAD == msgId) {
		//位置信息汇报 ==> 平台通用应答
			log.info(">>>>>[位置信息],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				LocationMsg locationMsg = msgDecoder.toLocationMsg(pkg);
				locationMsg.setImei(imei);
				locationMsg.setPkgData(pkg);
				processLocationMsg(ctx, locationMsg);
			} catch (Exception e) {
				log.error("<<<<<[位置信息]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if (PacketConstant.POS_BAT_UP == msgId) {
		//位置信息批量上传汇报
			log.info(">>>>>[批量位置信息],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				LocationBatchMsg locationBatch = msgDecoder.toLocationInfoUploadBatchMsg(pkg);
				processLocationInfoBatchMsg(ctx, locationBatch);
			} catch (Exception e) {
				log.error("<<<<<[批量位置信息]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if (PacketConstant.MSG_ID_TERMINAL_COMMON_RESP == msgId) {
		//处理终端回复
			log.info(">>>>>[终端回复],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				TerminalReplyMsg msg = msgDecoder.toTerminalRespMsg(pkg);
				processCmdReplyMsg_01(msg);
				log.debug("<<<<<[终端回复],data={}", JSON.toJSONString(msg) );
			} catch (Exception e) {
				log.error("<<<<<[终端回复]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if ((PacketConstant.CMD_COMMON_RESP_XYR == msgId && isXyrTerminal(imei))) {
			//处理终端文本指令回复 0x0701
			log.info(">>>>>[XYR终端文本指令回复],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				TerminalReplyMsg msg = msgDecoder.toTerminalRespMsg_XYR(pkg);
				processCmdReplyMsg_XYR(imei, msg);
				log.debug("<<<<<[XYR终端文本指令回复],data={}", JSON.toJSONString(msg) );
			} catch (Exception e) {
				log.error("<<<<<[XYR终端文本指令回复]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if (PacketConstant.TER_VOICE_UP == msgId) {
		//录音数据上传
			log.info(">>>>>[录音数据回传],imei=[{}]", imei);
			try {
				VoiceMsg msg = msgDecoder.toTerminalVoiceMsg(pkg);
				processVoiceMsg(msg);
			} catch (Exception e) {
				log.error("<<<<<[录音数据回传]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if (PacketConstant.MSG_ID_TERMINAL_PARAM_QUERY_RESP==msgId) {
			log.info("[终端查询参数],imei={},package=[{}]",imei,HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				TerminalReplyMsg msg = msgDecoder.toParamRespMsg(pkg);
				processCmdReplyMsg(msg);
				log.debug("[终端查询参数]，data={}", JSON.toJSON(msg));
			} catch (Exception e) {
				log.error("<<<<<[终端查询参数]处理错误,imei={},package={}", imei,HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				e.printStackTrace();
			   throw new RuntimeException(e);
			}
		}else if (PacketConstant.MSG_ID_TERMINAL_STRING_RESP_90 == msgId) {
			//处理终端回复 0x09
			log.info(">>>>>[终端回复]-0x0900,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				TerminalReplyMsg msg = msgDecoder.toTerminalRespMsg_90(pkg);
				processCmdReplyMsg(msg);
				log.debug("<<<<<[终端回复]-0x0900,data={}", JSON.toJSONString(msg) );
			} catch (Exception e) {
				log.error("<<<<<[终端回复]-0x0900,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		} else if (PacketConstant.MSG_ID_TERMINAL_STRING_RESP_6006 == msgId) {
			//处理终端回复 0x6006
			log.info(">>>>>[终端回复]-0x6006,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				TerminalReplyMsg msg = msgDecoder.toTerminalRespMsg_6006(pkg);
				processCmdReplyMsg_6006(msg);
				log.debug("<<<<<[终端回复]-0x6006,data={}", JSON.toJSONString(msg));
			} catch (Exception e) {
				log.error("<<<<<[终端回复]-0x6006,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if (PacketConstant.TER_MULTIMEDIA_EVENT_INFORMATION_UPLOAD == msgId) {
			log.info(">>>>>[多媒体事件信息上传]-0x0800,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				processMultimediaEventInfo(pkg);
			} catch (Exception e) {
				log.error("<<<<<[多媒体事件信息上传]-0x0800,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}
		else {
			log.error(">>>>>>[未知消息类型],imei=[{}],msgId=[{}],package=[{}]", imei, msgId, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
		}
	}
	/**
	 * 判断是否为XYR设备
	 * @param imei
	 * @return
	 */
	private boolean isXyrTerminal(String imei) {
		Terminal ter = terminalService.getTypeByImei(imei);
		return MachineTypeEnum.XYR_JT808_2013_LIST.contains(ter.getMachineTypeId());
	}
	private void processMultimediaEventInfo(PackageData pkg) throws Exception {
		MsgHeader reqHeader = pkg.getMsgHeader();
		int flowId = pkg.getMsgHeader().getFlowId();
		ServerReplyMsg respMsgBody = new ServerReplyMsg(flowId, reqHeader.getMsgId(), ResponseConstant.SUCCESS);
		byte[] bs = msgEncoder.encodeServerCommonRespMsg(pkg, respMsgBody, flowId);
		sendClient(pkg.getSession(), bs);
	}

	@Override
    public void processRegisterMsg(RegisterMsg msg) throws Exception {
        MsgHeader header = msg.getPkgData().getMsgHeader();
        String imei = PacketConstant.phoneToImei(header.getTerminalPhone());
        Terminal ter = terminalService.getTypeByImei(imei);
        byte replyCode = 0;
        String token = "";
		if (ter != null) {
			replyCode = ResponseConstant.REG_SUCCESS;
			token = imei;
		} else {
			replyCode = ResponseConstant.REG_TERMINAL_NOT_FOUND;
			log.warn("终端:[{}]登录被拒绝，平台未添加", imei);
		}

        RegisterReplyMsg respMsgBody = new RegisterReplyMsg();
        int flowId = header.getFlowId();
        respMsgBody.setReplyCode(replyCode);
        respMsgBody.setReplyFlowId(flowId);
        respMsgBody.setReplyToken(token);

        byte[] bs = msgEncoder.encodeTerminalRegisterResp(msg, respMsgBody, flowId);
		log.info("<<<<<[终端注册回复],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(bs));
        sendClient(msg.getPkgData().getSession(), bs);
    }

	@Override
    public void processAuthMsg(AuthenticationMsg msg) throws Exception {
        String imei = msg.getAuthCode();
        Terminal ter = terminalService.getTypeByImei(imei);
        byte replyCode = 0;
		if (ter != null) {
			replyCode = ResponseConstant.SUCCESS;
		} else {
			replyCode = ResponseConstant.FAILURE;
			log.warn("终端:[{}]鉴权被拒绝，平台未添加", imei);
		}

        ServerReplyMsg respMsgBody = new ServerReplyMsg();
        MsgHeader header = msg.getPkgData().getMsgHeader();
        int flowId = header.getFlowId();
        respMsgBody.setReplyCode(replyCode);
        respMsgBody.setReplyFlowId(header.getFlowId());
        respMsgBody.setReplyId(header.getMsgId());
        byte[] bs = msgEncoder.encodeServerCommonRespMsg(msg.getPkgData(), respMsgBody, flowId);
		log.info("<<<<<[终端鉴权回复],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(bs));
        sendClient(msg.getPkgData().getSession(),bs);
    }

	@Override
    public void processHeartBeatMsg(PackageData pkg) throws Exception {
        MsgHeader reqHeader = pkg.getMsgHeader();
        int flowId = pkg.getMsgHeader().getFlowId();
        ServerReplyMsg respMsgBody = new ServerReplyMsg(flowId, reqHeader.getMsgId(), ResponseConstant.SUCCESS);
        byte[] bs = msgEncoder.encodeServerCommonRespMsg(pkg, respMsgBody, flowId);
        sendClient(pkg.getSession(), bs);
    }

	@Override
    public void processLogoutMsg(PackageData pkg) throws Exception {
        String imei = PacketConstant.phoneToImei(pkg.getMsgHeader().getTerminalPhone());
		Terminal terminal = new Terminal();
		terminal.setImei(imei);
    	mQProducerService.sendOfflineMsg(terminal);

		terminalService.delOnlineCacheByImei(imei);

        MsgHeader reqHeader = pkg.getMsgHeader();
        int flowId = reqHeader.getFlowId();
        ServerReplyMsg respMsgBody = new ServerReplyMsg(flowId, reqHeader.getMsgId(), ResponseConstant.SUCCESS);
        byte[] bs = msgEncoder.encodeServerCommonRespMsg(pkg, respMsgBody, flowId);
		log.info("<<<<<[终端注销回复],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(bs));
        sendClient(pkg.getSession(), bs);
        sessionManageService.delChannelById(pkg.getSession().getChannelId());
    }

	public void processLocationInfoBatchMsg(ChannelHandlerContext ctx, LocationBatchMsg locationBatchMsg) throws Exception {
		Integer platformFlag = PlatformFlagContext.get();
		ctx.channel().eventLoop().submit(() -> {
			try {
				PlatformFlagContext.set(platformFlag);
				sendBatchPositionMsg(locationBatchMsg.getLocationInfoMsg());
			} finally {
				PlatformFlagContext.reset();
			}
		});
    	//回复终端
        MsgHeader reqHeader = locationBatchMsg.getPkgData().getMsgHeader();
        int flowId = reqHeader.getFlowId();
        ServerReplyMsg respMsgBody = new ServerReplyMsg(flowId, reqHeader.getMsgId(), ResponseConstant.SUCCESS);
        byte[] bs = msgEncoder.encodeServerCommonRespMsg(locationBatchMsg.getPkgData(), respMsgBody, flowId);
        sendClient(locationBatchMsg.getPkgData().getSession(), bs);
	}

	private void sendPositonMsg(LocationMsg locationMsg) {
		Position position = generatePosition(locationMsg);
		//定位数据发送网关数据解析模块
		mQProducerService.sendPositionMsg(position);
	}

	private void sendBatchPositionMsg(List<LocationMsg> locationMsgList) {
		List<Position> positionList = new ArrayList<>();
		for (LocationMsg locationMsg : locationMsgList) {
			positionList.add(generatePosition(locationMsg));
		}
		//定位数据发送网关数据解析模块
		mQProducerService.sendBatchPositionMsg(positionList);
	}

	private Position generatePosition(LocationMsg locationMsg) {
		Position position = new Position();
		position.setImei(locationMsg.getImei());
		position.setLongTime(locationMsg.getLongTime());
		position.setPointDt(DateTimeUtil.getUTCTime(locationMsg.getLongTime()));
		position.setLon(locationMsg.getLongitude());
		position.setLat(locationMsg.getLatitude());
		position.setDir(locationMsg.getDirection());
		position.setSpeed(locationMsg.getSpeed());
		position.setAltitude(locationMsg.getHigh());
		position.setPointType(locationMsg.getLocateType());
		if (LocationEumDef.POINT_TYPE_CELL.equals(position.getPointType())) {
			LbsInfo lbsInfo = new LbsInfo();
			lbsInfo.setMcc(locationMsg.getMcc());
			lbsInfo.setMnc(locationMsg.getMnc());
			lbsInfo.setLac(locationMsg.getLac());
			lbsInfo.setCellId(locationMsg.getCellid());
			position.setLbsInfo(lbsInfo);
		}
		if (LocationEumDef.POINT_TYPE_WIFI.equals(position.getPointType())) {
			position.setWifiInfoList(locationMsg.getWifiInfoList());
		}

		//position.setWifiInfoList(locationMsg.getWifiInfoList());
		position.setAlarmSet(locationMsg.getAlarmSet());
		position.setExDataMap(locationMsg.getExDataMap());
		position.setStatus(PositionUtil.statusSet2String(locationMsg.getStatusSet()));
		return position;
	}

	private void sendIccidMsg(LocationMsg locationMsg) {
		if (StringUtil.isNotBlank(locationMsg.getIccid())) {
			TerminalStatus terStatus = new TerminalStatus();
			terStatus.setImei(locationMsg.getImei());
			terStatus.setIccid(locationMsg.getIccid());
			//状态数据发送网关数据解析模块
			mQProducerService.sendStatusMsg(terStatus);
		}
	}
	@Override
    public void processLocationMsg(ChannelHandlerContext ctx, LocationMsg locationMsg) throws Exception {
		Integer platformFlag = PlatformFlagContext.get();
		ctx.channel().eventLoop().submit(() -> {
			try {
				PlatformFlagContext.set(platformFlag);
				sendPositonMsg(locationMsg);
				//S105L扩展字段上报ICCID
				sendIccidMsg(locationMsg);
			} finally {
				PlatformFlagContext.reset();
			}
		});

    	//回复终端
        MsgHeader reqHeader = locationMsg.getPkgData().getMsgHeader();
        int flowId = reqHeader.getFlowId();
		// 位置信息包 针对S105L 若含报警信息，则回复 确认报警处理 4
		byte replyCode = ResponseConstant.SUCCESS;
		if (!locationMsg.getAlarmSet().isEmpty()) {
			Terminal ter = terminalService.getTypeByImei(locationMsg.getImei());
			if (MachineTypeEnum.S105L.equalByMachineId(ter.getMachineTypeId())
					||MachineTypeEnum.R12L.equalByMachineId(ter.getMachineTypeId())
					||MachineTypeEnum.R16L.equalByMachineId(ter.getMachineTypeId())
					||MachineTypeEnum.S718L.equalByMachineId(ter.getMachineTypeId())
					||MachineTypeEnum.S708L.equalByMachineId(ter.getMachineTypeId())
					||MachineTypeEnum.V8S.equalByMachineId(ter.getMachineTypeId())
					||MachineTypeEnum.R12LS.equalByMachineId(ter.getMachineTypeId())
					||MachineTypeEnum.C8.equalByMachineId(ter.getMachineTypeId())) {
				replyCode = ResponseConstant.WARNNING_MSG_ACK;
			}
		}
		ServerReplyMsg respMsgBody = new ServerReplyMsg(flowId, reqHeader.getMsgId(), replyCode);

		byte[] bs = msgEncoder.encodeServerCommonRespMsg(locationMsg.getPkgData(), respMsgBody, flowId);
        sendClient(locationMsg.getPkgData().getSession(), bs);
    }

	@Override
	public void processVoiceMsg(VoiceMsg voiceMsg) throws Exception {
		MsgHeader header = voiceMsg.getPkgData().getMsgHeader();
		if(!header.isHasSubPackage()) {
			log.debug("录音全部十六进制内容=[{}]"+HexStringUtils.toHexString(BitOperator.concatAll(voiceMsg.getVoiceContent())));
			String uuid = StringUtil.getUUID();
			String key = RedisConstant.GATEWAY_VOICE+voiceMsg.getImei()+"."+uuid;
			redisService.addVoice(key, JSONObject.toJSONString(voiceMsg.getVoiceContent()), RedisConstant.GATEWAY_VOICE_TIMEOUT);

			Voice voice = new Voice();
			voice.setVoiceId(uuid);
			voice.setImei(voiceMsg.getImei());
			voice.setRecTime(DateTimeUtil.getUTCNowTime());
			voice.setState(0);
	    	mQProducerService.sendVoiceMsg(voice);
		}else {
			//如果数据顺序有异常，使用byte[][]二维数组处理录音内容
			String imei = voiceMsg.getImei();
			int subPkgSeq = header.getSubPackageSeq();
			Voice voiceCache = CacheData.voiceCache.get(imei);
			if(subPkgSeq==1) {
				if(voiceCache!=null) {
					log.warn("imei=[{}],录音数据首包，删除顺序异常内容", imei);
					CacheData.voiceCache.remove(imei);
				}
				voiceCache = new Voice();
				voiceCache.setImei(voiceMsg.getImei());
				voiceCache.setVoiceSeqId(subPkgSeq);
				voiceCache.setVoiceContent(voiceMsg.getVoiceContent());
				CacheData.voiceCache.put(imei, voiceCache);
			}else {
				if(subPkgSeq<voiceCache.getVoiceSeqId()) {
					log.warn("录音ID=[{}],数据包顺序异常[{}]大于[{}]",voiceMsg.getImei(),subPkgSeq,voiceCache.getVoiceSeqId());
				}
				voiceCache.setVoiceSeqId(subPkgSeq);
				voiceCache.setVoiceContent(BitOperator.concatAll(voiceCache.getVoiceContent(), voiceMsg.getVoiceContent()));
			}

			//log.info("子包顺序=[{}],十六进制内容=[{}]",header.getSubPackageSeq(),HexStringUtils.toHexString(voiceMsg.getVoiceContent()));
			if(subPkgSeq == header.getTotalSubPackage()) {
				log.debug("录音全部十六进制内容=[{}]"+HexStringUtils.splitHexString(BitOperator.concatAll(voiceCache.getVoiceContent())));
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
		}
    	//回复终端
        int flowId = header.getFlowId();
        ServerReplyMsg respMsgBody = new ServerReplyMsg(flowId, header.getMsgId(), ResponseConstant.SUCCESS);
        byte[] bs = msgEncoder.encodeServerCommonRespMsg(voiceMsg.getPkgData(), respMsgBody, flowId);
        sendClient(voiceMsg.getPkgData().getSession(), bs);
	}

	@Override
	protected void doProcessCmdDown(TerControl terControl, MqMsg mqMsg) throws Exception {
		/**获取设备的型号*/
		String imei = terControl.getImei();
		log.debug(">>>>>>>>[下发指令]，imei={}", terControl.getImei());
		int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
		Long downFlowId = redisService.increOne(RedisConstant.SerNo+imei);
		if (MachineTypeEnum.S19.equalByMachineId(machineTypeId)) { //S19设备下发指令做兼容处理
			byte[] msg = msgEncoder.encodeTerControlSpecilMsg(terControl, downFlowId.intValue());
			sendCmdDown(terControl, mqMsg, downFlowId, msg);
			log.debug("<<<<<<<<[下发指令],imei={},data={}", imei, HexStringUtils.splitHexString(msg));

			if (terControl.getControlName().startsWith(TerControlCmd.TIMER_CLOCK_WAKE)||terControl.getControlName().startsWith(TerControlCmd.TIMER_INTERVAL_UPLOAD)) {
				log.debug(">>>>>>>>[下发副指令]，imei={}", terControl.getImei());
				//闹钟模式或者定时定位模式需要同时下发此指令
				MqMsg mqMsg_ex = new MqMsg();
				mqMsg_ex.setSerNo(StringUtil.getUUID());
				Long downFlowId_ex = redisService.increOne(RedisConstant.SerNo+imei);
				sendCmdDown(terControl, mqMsg_ex, downFlowId_ex, PacketConstant.COMMON_DATA, false);
				log.debug("<<<<<<<<[下发副指令],imei={},data={}", imei, HexStringUtils.splitHexString(msg));
			}
		}else {
			byte[] msg = msgEncoder.encodeTerControlMsg(terControl, downFlowId.intValue());
			sendCmdDown(terControl, mqMsg, downFlowId, msg);
			log.debug("<<<<<<<<[下发指令],imei={},data={}", imei, HexStringUtils.splitHexString(msg));

			if (((MachineTypeEnum.S15L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.W15L.equalByMachineId(machineTypeId))
					&& TerControlCmd.CHECK_VERSION.equals(terControl.getControlName()))
				|| ((MachineTypeEnum.S105L.equalByMachineId(machineTypeId)
					||MachineTypeEnum.R12L.equalByMachineId(machineTypeId)
					||MachineTypeEnum.R12LS.equalByMachineId(machineTypeId)
					||MachineTypeEnum.C8.equalByMachineId(machineTypeId))
					&& TerControlCmd.CHECK_STATUS.equals(terControl.getControlName()))) {
				redisService.add(RedisConstant.ORDER_DELAY_SER_NO + imei, mqMsg.getSerNo(), RedisConstant.DownFlowIdSec);
				log.debug("<<<<<<<<[下发指令],imei={},terControl={},mqMsg={},缓存记录值={}", imei, JSONObject.toJSONString(terControl), JSONObject.toJSONString(mqMsg), redisService.get(RedisConstant.ORDER_DELAY_SER_NO + imei));
			}

			if (MachineTypeEnum.S706L.equalByMachineId(machineTypeId)
					||MachineTypeEnum.V8S.equalByMachineId(machineTypeId)
					||MachineTypeEnum.S718L.equalByMachineId(machineTypeId)
					||MachineTypeEnum.S708L.equalByMachineId(machineTypeId)
					||MachineTypeEnum.S21L.equalByMachineId(machineTypeId)
					||MachineTypeEnum.R16L.equalByMachineId(machineTypeId)
					|| MachineTypeEnum.S716L.equalByMachineId(machineTypeId)
					||MachineTypeEnum.I1.equalByMachineId(machineTypeId)
					||MachineTypeEnum.i1.equalByMachineId(machineTypeId)
					||MachineTypeEnum.CX11.equalByMachineId(machineTypeId)
					||MachineTypeEnum.IX106.equalByMachineId(machineTypeId)
					||MachineTypeEnum.IX608.equalByMachineId(machineTypeId)
					||MachineTypeEnum.IX609.equalByMachineId(machineTypeId)
					||MachineTypeEnum.iX103.equalByMachineId(machineTypeId)
					||MachineTypeEnum.CX601.equalByMachineId(machineTypeId)
					||MachineTypeEnum.CX306.equalByMachineId(machineTypeId)
					||MachineTypeEnum.CX301.equalByMachineId(machineTypeId)
			) {
				redisService.add(RedisConstant.ORDER_DELAY_SER_NO + imei, mqMsg.getSerNo(), RedisConstant.DownFlowIdSec);
				log.debug("<<<<<<<<[指令下发],imei={},terControl={},mqMsg={},缓存记录值={}", imei, JSONObject.toJSONString(terControl), JSONObject.toJSONString(mqMsg), redisService.get(RedisConstant.ORDER_DELAY_SER_NO + imei));
			}

			if (MachineTypeEnum.XYR_JT808_2013_LIST.contains(machineTypeId)) {
				// 30s超时
				redisService.add(RedisConstant.ORDER_DELAY_SER_NO + imei, mqMsg.getSerNo(), RedisConstant.DownFlowIdSec30);
				log.debug("<<<<<<<<[指令下发],imei={},terControl={},mqMsg={},缓存记录值={}", imei, JSONObject.toJSONString(terControl), JSONObject.toJSONString(mqMsg), redisService.get(RedisConstant.ORDER_DELAY_SER_NO + imei));
			}

		}
    }


	@Override
	public void processCmdReplyMsg(TerminalReplyMsg msg) throws Exception {
		String imei = PacketConstant.phoneToImei(msg.getPkgData().getMsgHeader().getTerminalPhone());
		Terminal ter = terminalService.getTypeByImei(imei);
		Integer machineTypeId = ter.getMachineTypeId();
		String serNo;
		if (MachineTypeEnum.V8S.equalByMachineId(machineTypeId)
				||MachineTypeEnum.S718L.equalByMachineId(machineTypeId)
				||MachineTypeEnum.S708L.equalByMachineId(machineTypeId)) {
			serNo = redisService.get(RedisConstant.ORDER_DELAY_SER_NO + imei);
		} else {
			serNo = redisService.get(RedisConstant.Order + imei + "." + msg.getDownFlowId());
		}
		if(StringUtil.isBlank(serNo)) {
			log.warn("终端回复已超时:{}", JSON.toJSONString(msg, true));
			return;
		}

		JSONObject data = new JSONObject();
		data.put("controlRet", TerControlConstant.CONTROL_RET_RSP_FAIL);
		if(TerControlConstant.TER_RESULT_OK==msg.getResult()){
			data.put("controlRet", TerControlConstant.CONTROL_RET_RSP_SUCC);
		}
		data.put("controlRspData", StringUtil.isBlank(msg.getData()) ? "" : msg.getData());
		data.put("imei", imei);

		mQProducerService.sendCmdReplyMsg(data, serNo);
	}

	@Override
	public void processCmdReplyMsg_01(TerminalReplyMsg msg) throws Exception {
		String imei = PacketConstant.phoneToImei(msg.getPkgData().getMsgHeader().getTerminalPhone());
		String serNo = redisService.get(RedisConstant.Order+imei+"."+msg.getDownFlowId());
		if(StringUtil.isBlank(serNo)) {
			log.warn("终端回复已超时:{}", JSON.toJSONString(msg, true));
			return;
		}
		Terminal ter = terminalService.getTypeByImei(imei);

		String delaySeqNo = redisService.get(RedisConstant.ORDER_DELAY_SER_NO + imei);

		//S15L、W15L的查询版本指令，指令回复里不带内容，后续会继续上报协议id为0x6006的文本回复，里面才有查询内容
		//所以收到指令回复时，将此指令的唯一标识seqNo存到redis，等收到0x6006内容回复后再告诉web执行结果
		if (StringUtil.isNotBlank(delaySeqNo) && (MachineTypeEnum.S15L.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.W15L.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.S105L.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.R12L.equalByMachineId(ter.getMachineTypeId())
				||MachineTypeEnum.R16L.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.V8S.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.R12LS.equalByMachineId(ter.getMachineTypeId()))
				|| MachineTypeEnum.C8.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.XYR_JT808_2013_LIST.contains(ter.getMachineTypeId())) {
			//0：成功/确认；1：失败；2：消息有误；3：不支持
			if (TerControlConstant.TER_RESULT_OK == msg.getResult()) {
				log.debug("终端回复0x0001，执行成功，延迟回复web，msg={}，需延迟处理的seqNo", JSONObject.toJSONString(msg), delaySeqNo);
				return;
			} else {
				redisService.del(RedisConstant.ORDER_DELAY_SER_NO + imei);
				log.debug("终端回复0x0001，执行失败，删掉缓存中延迟处理的seqNo,msg={}", JSONObject.toJSONString(msg));
			}
		}

		JSONObject data = new JSONObject();
		data.put("controlRet", TerControlConstant.CONTROL_RET_RSP_FAIL);
		if(TerControlConstant.TER_RESULT_OK==msg.getResult()){
			data.put("controlRet", TerControlConstant.CONTROL_RET_RSP_SUCC);
		}
		data.put("controlRspData", "");
		data.put("imei", imei);
		mQProducerService.sendCmdReplyMsg(data, serNo);
	}

	@Override
	public void processCmdReplyMsg_6006(TerminalReplyMsg msg) throws Exception {
		String imei = PacketConstant.phoneToImei(msg.getPkgData().getMsgHeader().getTerminalPhone());
		Terminal ter = terminalService.getTypeByImei(imei);
		if (!MachineTypeEnum.S15L.equalByMachineId(ter.getMachineTypeId())
				&& !MachineTypeEnum.W15L.equalByMachineId(ter.getMachineTypeId())
				&& !MachineTypeEnum.S105L.equalByMachineId(ter.getMachineTypeId())
				&& !MachineTypeEnum.R12L.equalByMachineId(ter.getMachineTypeId())
				&& !MachineTypeEnum.R16L.equalByMachineId(ter.getMachineTypeId())
				&& !MachineTypeEnum.R12LS.equalByMachineId(ter.getMachineTypeId())
				&& !MachineTypeEnum.S706L.equalByMachineId(ter.getMachineTypeId())
				&& !MachineTypeEnum.S716L.equalByMachineId(ter.getMachineTypeId())
				&& !MachineTypeEnum.C8.equalByMachineId(ter.getMachineTypeId())) {
			return;
		}

		String serNo = redisService.get(RedisConstant.ORDER_DELAY_SER_NO + imei);
		if (StringUtil.isBlank(serNo)) {
			log.warn("0x6006终端回复已超时:{}", JSON.toJSONString(msg, true));
			return;
		}
		JSONObject data = new JSONObject();
		data.put("controlRet", TerControlConstant.CONTROL_RET_RSP_SUCC);
		data.put("controlRspData", msg.getData());
		data.put("imei", imei);
		mQProducerService.sendCmdReplyMsg(data, serNo);
	}

	private void processCmdReplyMsg_XYR(String imei, TerminalReplyMsg msg) {
		String serNo = redisService.get(RedisConstant.ORDER_DELAY_SER_NO + imei);
		if (StringUtil.isBlank(serNo)) {
			log.warn("0x0701终端回复已超时:{}", JSON.toJSONString(msg, true));
			return;
		}
		JSONObject data = new JSONObject();
		data.put("controlRet", TerControlConstant.CONTROL_RET_RSP_SUCC);
		data.put("controlRspData", msg.getData());
		data.put("imei", imei);
		mQProducerService.sendCmdReplyMsg(data, serNo);
	}

}
