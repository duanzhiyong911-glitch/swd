package com.swd.ljdw.protocol.protoBSJS05.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.common.MsgProcessServiceBase;
import com.swd.ljdw.protocol.constant.*;
import com.swd.ljdw.protocol.pojo.*;
import com.swd.ljdw.protocol.protoBSJS05.common.PacketConstant;
import com.swd.ljdw.protocol.protoBSJS05.entity.MsgHeader;
import com.swd.ljdw.protocol.protoBSJS05.entity.PackageData;
import com.swd.ljdw.protocol.protoBSJS05.entity.request.LocationMsg;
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
@Service("msgProcessServiceBSJA5")
public class MsgProcessServiceImpl extends MsgProcessServiceBase implements MsgProcessService{
	@Autowired
	private SessionManageService sessionManageService;
	@Autowired
	private MQProducer mqProducerService;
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
		String imei = header.getImei();
		PlatformFlagContext.set(terminalService.getPlatformFlag(imei));
		Session session = pkg.getSession();
		if(!isTerminalExist(imei)) {
			log.warn("平台未添加imei=[{}]",imei);
			sessionManageService.delChannelById(session.getChannelId());
			return;
		}
		
		sessionManageService.addIMEI(session.getChannelId(), imei);
		//log.info("激活队列:设备上报:{}:时间{}",imei,DateTimeUtil.getNowTime());
		updateTerminalStatusOnly(imei);
		updateTerminalProtoName(imei, AttributeUtil.getProtocolName(session.getCtx()));
		
		if (PacketConstant.CMD_POS == msgId || PacketConstant.CMD_POS_SUPPLEMENTARY == msgId) {
			//定位包 回复终端
			log.info(">>>>>[位置信息],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				LocationMsg locationMsg = msgDecoder.toLocationMsg(pkg);
				processLocationMsg(locationMsg);
				log.debug("<<<<<[位置信息],data={}", JSON.toJSONString(locationMsg) );
			} catch (Exception e) {
				log.error("<<<<<[位置信息]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if(PacketConstant.CMD_ORDER_RSP == msgId) {
			//指令回复 包内容即定位数据
			log.info(">>>>>[终端回复],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				LocationMsg msg = msgDecoder.toLocationMsg(pkg);
				processCmdReplyMsg(msg);
				log.debug("<<<<<[终端回复],data={}", JSON.toJSONString(msg) );
			} catch (Exception e) {
				log.error("<<<<<[终端回复]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			} 
		}else if(PacketConstant.CMD_WIFI_CHECK == msgId && isXyrTerminal(imei)){
			// 申请解析WIFI数据
			log.info(">>>>>[申请解析WIFI数据],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				LocationMsg msg = msgDecoder.toLocationMsg(pkg);
				// todo
				log.debug("<<<<<[申请解析WIFI数据],imei={}", imei);
			} catch (Exception e) {
				log.error("<<<<<[申请解析WIFI数据]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if(PacketConstant.CMD_WIFI_BASESTATION_CHECK == msgId && isXyrTerminal(imei)){
			// 申请解析WIFI数据和基站数据
			log.info(">>>>>[申请解析WIFI数据和基站数据],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				LocationMsg msg = msgDecoder.toLocationMsg(pkg);
				// todo
				log.debug("<<<<<[申请解析WIFI数据和基站数据],imei={}", imei);
			} catch (Exception e) {
				log.error("<<<<<[申请解析WIFI数据和基站数据]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if(PacketConstant.CMD_GET_TIME == msgId){
			log.info(">>>>>[校时信息],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				LocationMsg msg = msgDecoder.toLocationMsg(pkg);
				processSyncTimeMsg(msg);
				log.debug("<<<<<[校时信息],imei={}", imei);
			} catch (Exception e) {
				log.error("<<<<<[校时信息]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if(PacketConstant.CMD_SETPARAM_CHECK == msgId){
			log.info(">>>>>[离线指令],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				//处理离线指令
				terminalService.sendOfflineCmd(imei);
				log.debug("<<<<<[离线指令],imei={}", imei);
			} catch (Exception e) {
				log.error("<<<<<[离线指令]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else {
			log.error(">>>>>>[未知消息类型],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
		}
	}
	
	@Override
	public void processSyncTimeMsg(LocationMsg msg) throws Exception {
		sendPositionMsg(msg);
		sendIccidMsg(msg);
    	//回复终端
        byte[] bs = msgEncoder.encodeSyncTimeRespMsg(msg.getPkgData());
        sendClient(msg.getPkgData().getSession(), bs);
	}

	/**
	 * 判断是否为XYR设备
	 * @param imei
	 * @return
	 */
	private boolean isXyrTerminal(String imei) {
		Terminal ter = terminalService.getTypeByImei(imei);
		return MachineTypeEnum.XYR_BSJS05_LIST.contains(ter.getMachineTypeId());
	}

	private void sendPositionMsg(LocationMsg locationMsg) {
		//处理时间翻转问题
		locationMsg.setLongTime(DateTimeUtil.fixGpsTimeReset(locationMsg.getLongTime()));
		Position position = new Position();
		position.setImei(locationMsg.getImei());
		position.setLongTime(locationMsg.getLongTime());
		position.setPointDt(DateTimeUtil.getUTCTime(locationMsg.getLongTime()));
		position.setLon(locationMsg.getLongitude());
		position.setLat(locationMsg.getLatitude());
		position.setPointType(locationMsg.getLocateType());
		if (Objects.equals(locationMsg.getLocateType(), LocationEumDef.POINT_TYPE_CELL)) {
			LbsInfo lbsInfo = new LbsInfo();
			lbsInfo.setMcc(locationMsg.getMcc());
			lbsInfo.setMnc(locationMsg.getMnc());
			lbsInfo.setLac(locationMsg.getLac());
			lbsInfo.setCellId(locationMsg.getCellid());
			position.setLbsInfo(lbsInfo);
		}
		if (Objects.equals(locationMsg.getLocateType(), LocationEumDef.POINT_TYPE_WIFI)) {
			position.setWifiInfoList(locationMsg.getWifiInfoList());
		}
		position.setDir(locationMsg.getDirection());
		position.setSpeed(locationMsg.getSpeed());
		position.setAlarmSet(locationMsg.getAlarmSet());
		position.setExDataMap(locationMsg.getExDataMap());
		position.setStatus(PositionUtil.statusSet2String(locationMsg.getStatusSet()));
        log.debug("位置信息:{}", JSON.toJSONString(position, true));
        //定位数据发送网关数据解析模块
    	mqProducerService.sendPositionMsg(position);
	}
	
	@Override
	public void processLocationMsg(LocationMsg locationMsg) throws Exception {
		sendPositionMsg(locationMsg);
		sendIccidMsg(locationMsg);
    	//回复终端
        byte[] bs = msgEncoder.encodeServerCommonRespMsg(locationMsg.getPkgData());
        sendClient(locationMsg.getPkgData().getSession(), bs);
	}

	private void sendIccidMsg(LocationMsg locationMsg) {
		if (StringUtil.isNotBlank(locationMsg.getIccid())) {
			TerminalStatus terStatus = new TerminalStatus();
			terStatus.setImei(locationMsg.getImei());
			terStatus.setIccid(locationMsg.getIccid());
			//状态数据发送网关数据解析模块
			mqProducerService.sendStatusMsg(terStatus);
		}
	}

	@Override
	protected void doProcessCmdDown(TerControl terControl, MqMsg mqMsg) throws Exception {
		log.debug(">>>>>[下发指令],imei={}", terControl.getImei());
		byte[] msg = new byte[0];
		try {
        	Long downFlowId = PacketShare.ZERO_FLOW_ID;
        	msg = msgEncoder.encodeTerControlMsg(terControl);
        	sendCmdDown(terControl, mqMsg, downFlowId, msg);
			log.debug("<<<<<[下发指令],data={}", HexStringUtils.toHexString(msg));
		} catch (Exception e) {
			log.error("<<<<<[下发指令]处理错误,imei={},package={}", terControl.getImei(), HexStringUtils.toHexString(msg));
			throw new RuntimeException(e);
		} 
	}
	
	@Override
	public void processCmdReplyMsg(LocationMsg msg) throws Exception {
		processLocationMsg(msg);
		
    	String imei = msg.getImei();
    	String serNo = redisService.get(RedisConstant.Order+imei+"."+PacketShare.ZERO_FLOW_ID);
    	if(StringUtil.isBlank(serNo)) {
    		log.warn("终端回复已超时:{}", JSON.toJSONString(msg, true));
    		return;
    	}
    	
    	JSONObject data = new JSONObject();
    	data.put("imei", imei);
    	data.put("controlRet", TerControlConstant.CONTROL_RET_RSP_SUCC);
    	data.put("controlRspData", "");
    	mqProducerService.sendCmdReplyMsg(data, serNo);
	}

}
