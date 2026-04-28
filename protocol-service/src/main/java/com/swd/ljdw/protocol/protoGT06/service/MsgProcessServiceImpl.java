/**
 *
 */
package com.swd.ljdw.protocol.protoGT06.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.common.MsgProcessServiceBase;
import com.swd.ljdw.protocol.constant.*;
import com.swd.ljdw.protocol.pojo.*;
import com.swd.ljdw.protocol.protoGT06.common.PackageConstant;
import com.swd.ljdw.protocol.protoGT06.entity.MsgHeader;
import com.swd.ljdw.protocol.protoGT06.entity.PackageData;
import com.swd.ljdw.protocol.protoGT06.entity.request.LoginMsg;
import com.swd.ljdw.protocol.protoGT06.entity.request.*;
import com.swd.ljdw.protocol.protoGT06.server.codec.AttachParser;
import com.swd.ljdw.protocol.service.MQProducer;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import com.swd.ljdw.protocol.util.*;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.util.ReferenceCountUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.skywalking.apm.toolkit.trace.Trace;
import org.apache.skywalking.apm.toolkit.trace.TraceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;

import static com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant.C8_FORTIFY_RBY;
import static com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant.C8_WITHDRAW_A_GARRISON_RBY;
import static com.swd.ljdw.protocol.util.BitOperator.parseIntFromBytes;

/**
 *  @author gsb
 *
 * @date 2020年3月16日
 */
@Slf4j
@Service("msgProcessServiceGT06")
public class MsgProcessServiceImpl extends MsgProcessServiceBase implements MsgProcessService {

	@Autowired
	private MsgDecoder msgDecoder;
	@Autowired
	private MsgEncoder msgEncoder;
	@Autowired
	private MQProducer mqProductService;
	@Autowired
	private SessionManageService sessionManageService;
	@Autowired
	private RedisService redisService;
	@Autowired
	private TerminalService terminalService;

	@Override
	public void processPackageData(PackageData pkg) {
		String traceId = TraceContext.traceId();
		MsgHeader header = pkg.getMsgHeader();
		int msgId = header.getMsgId();
		int flowId = header.getFlowId();
		Session session = pkg.getSession();
		String imei= session.getImei();
		//首次连接，登录包的session中无imei
		boolean online = false;
		if (PackageConstant.CMD_LOGIN != msgId) {
			if (StringUtil.isBlank(imei)) {
				log.warn("非登录包，imei为空");
				return;
			}
			PlatformFlagContext.set(terminalService.getPlatformFlag(imei));
			if (!isTerminalExist(imei)) {
				log.warn("平台未添加imei={}",imei);
				sessionManageService.delChannelById(session.getChannelId());
				return;
			}

			online = updateLastPosTime(imei);
			if (online) {
				//log.info("激活队列:设备上报:{}:时间{}",imei,DateTimeUtil.getNowTime());
				updateTerminalStatus(imei);
			} else { // 进入此分支代表处于远程关机状态
				log.info("处于远程关机状态,imei={}", imei);
				terminalService.updateCmdSendQueue(imei);//绑定终端下发指令的队列
				terminalService.sendOfflineCmd(imei);//处理离线指令
			}

		}
		if (PackageConstant.CMD_LOGIN == msgId) {
			//0x01 登录数据
			log.info(">>>>>>>>>[终端登录],imei={},orgin={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));

			try {
				LoginMsg msg = msgDecoder.toLoginMsg(pkg);
				if (msg == null) {
					log.debug(">>>>>>>>>[终端登录],未解析到imei,orgin={}", HexStringUtils.splitHexString(pkg.getOriginalBytes()));
					return;
				}
				//登录包中获取imei处理session。单独进行状态更新
				imei = msg.getImei();
				PlatformFlagContext.set(terminalService.getPlatformFlag(imei));
				if (!isTerminalExist(imei)) {
					log.warn("平台未添加imei={}",imei);
					sessionManageService.delChannelById(session.getChannelId());
					return;
				}
				session.setImei(imei);
				sessionManageService.addIMEI(session.getChannelId(), imei);
				//updateTerminalStatus(imei);
				if (updateLastPosTime(imei)) {
					//log.info("激活队列:设备上报:{}:时间{}",imei,DateTimeUtil.getNowTime());
					updateTerminalStatus(imei);
				} else {
					terminalService.updateCmdSendQueue(imei);//绑定终端下发指令的队列
					terminalService.sendOfflineCmd(imei);//处理离线指令
				}
				updateTerminalProtoName(imei, AttributeUtil.getProtocolName(session.getCtx()));
				//>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>
				processLoginMsg(msg);
				log.debug("<<<<<<[终端登录]，imei={},flowId={},loginMsg={},orgin={}", imei,flowId,JSONObject.toJSONString(msg),HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			} catch (Exception e) {
				log.error("<<<<<<[终端登录]处理错误,imei={},msgId={},package={}", imei, Integer.toHexString(msgId),HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if (PackageConstant.CMD_POS_EX == msgId || PackageConstant.CMD_POS == msgId) {
			//0x12   0x22 定位数据包
			log.info(">>>>>>>[位置信息],imei={},flowId={},orgin={},traceId=[{}]",imei,flowId,HexStringUtils.splitHexString(pkg.getOriginalBytes()), traceId);
			if (isS16LRemoteOffline(online, imei)) {
				return;
			}
			try {
				LocationMsg locationMsg = msgDecoder.statusToLocationMsg(pkg);
				locationMsg.setImei(imei);
				locationMsg.setPackageData(pkg);
				processLocationMsg(locationMsg);
				log.debug("<<<<<<<[位置信息],data={},orgin={}",JSON.toJSONString(locationMsg),HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			} catch (Exception e) {
				log.error("<<<<<<<<<[位置信息]处理错误,imei={},msgId={},package={}",imei,Integer.toHexString(msgId),HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}

		}else if (PackageConstant.CMD_STATUS==msgId) {
			Channel channel = pkg.getSession().getCtx().channel();
			InetSocketAddress socketAddress = (InetSocketAddress ) channel.remoteAddress();
			String hostAddress = socketAddress.getAddress().getHostAddress();
			//0x13  心跳包数据 状态信息
			log.info(">>>>>>>>[终端心跳],imei={},flowId={},ip:{},orgin={}", imei, flowId ,hostAddress,HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				StatusMsg statusMsg = msgDecoder.heartBeatToStatusMsg(pkg);

				handleOfflineRemoteOn(imei, statusMsg);

				processHeartBeatMsg(statusMsg);
				log.debug("<<<<<<<<<[终端心跳],imei={},flowId={}", imei, flowId);
			} catch (Exception e) {
				log.error("<<<<<<<[终端心跳]处理错误,imei={}, flowId={}, package={}", imei, flowId, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if (PackageConstant.CMD_ALARM == msgId || PackageConstant.CMD_ALARM_EX==msgId|| PackageConstant.CMD_ALARM_A3==msgId) {
			Terminal ter = terminalService.getTypeByImei(imei);
			try {
				if (PackageConstant.CMD_ALARM_A3 == msgId && (MachineTypeEnum.G21L.equalByMachineId(ter.getMachineTypeId())
				||MachineTypeEnum.W18LE.equalByMachineId(ter.getMachineTypeId())
				||MachineTypeEnum.W21L.equalByMachineId(ter.getMachineTypeId())
				||MachineTypeEnum.W20L.equalByMachineId(ter.getMachineTypeId()))) {
					log.info(">>>>>>>>[终端心跳],imei={},flowId={},orgin={}", imei, flowId, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
					StatusMsg statusMsg = msgDecoder.heartBeatToStatusMsg_EX_A3(pkg,ter.getMachineTypeId());
					processHeartBeatMsg_EX_A3_13(statusMsg);
					log.debug("<<<<<<<<<[终端心跳],imei={},flowId={}", imei, flowId);
					return;
				}
				//0x16  0x26 报警数据包
				log.info(">>>>>>[报警信息],imei={},flowId={},orgin={}", imei,flowId,HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				if (isS16LRemoteOffline(online, imei)) {
					return;
				}

				LocationMsg locationMsg = msgDecoder.alarmToLocAlarmMsg(pkg);
				locationMsg.setImei(imei);
				locationMsg.setPackageData(pkg);
				processAlarmMsg(locationMsg);
				log.debug("<<<<<<<<[报警信息],imei={},flowId={},locationMsg={}",imei,flowId,JSONObject.toJSONString(locationMsg));
			} catch (Exception e) {
				log.error("<<<<<<<[报警信息]处理错误,imei={},msgId={},package={}", imei,Integer.toHexString(msgId),HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if (PackageConstant.CMD_TER_INFO_EX_UP == msgId) {
			Terminal ter = terminalService.getTypeByImei(imei);
			if (MachineTypeEnum.W20L.equalByMachineId(ter.getMachineTypeId())){
				log.info(">>>>>>>>[终端信息],imei={},flowId={},orgin={}", imei, flowId, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				msgDecoder.parseSatelliteModule(pkg,ter.getMachineTypeId());
				log.debug("<<<<<<<<<[终端信息],imei={},flowId={}", imei, flowId);
				return;
			}
			//终端信息0x94 0x0A：iccid上报, 0x0B：录音包标识, 0xAA：CANBUS数据
			log.info(">>>>>>>[终端信息上报],imei={},flowId={},orgin={}", imei,flowId,HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			if (isS16LRemoteOffline(online, imei)) {
				return;
			}
			try {
				processTerInfoExtMsg(pkg);
				log.debug("<<<<<<<<[终端信息],imei={},flowId={}",imei,flowId);
			} catch (Exception e) {
				log.error("<<<<<<<[终端信息]处理错误,imei={},msgId={}.pkgData={}", imei,Integer.toHexString(msgId),HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if (PackageConstant.CMD_VOICE_UPLOAD_EX == msgId) {
			//录音信息0x8D
			log.info(">>>>>>>[录音数据回传],imei={}", imei);
			if (isS16LRemoteOffline(online, imei)) {
				return;
			}
			redisService.add(RedisConstant.VOICE_RECORDING_KEY + imei, RedisConstant.VOICE_RECORDING);
			try {
				VoiceMsg msg = msgDecoder.toTerminalVoceMsg8D(pkg);
				msg.setImei(imei);
				msg.setPackageData(pkg);
				processVoiceMsg(msg);
				log.info(">>>>>>>[录音数据回传],imei={},序列号={}", imei, msg.getVoiceSeqId());
				log.debug("<<<<<<<<[录音信息],imei={},data={}",imei,HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			} catch (Exception e) {
				log.error("<<<<<<<<<[录音信息]处理错误,imei={},msgId={},package={}", imei,Integer.toHexString(msgId),HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if (PackageConstant.CMD_BIG_VOICE_UPLOAD_EX == msgId) {
			//录音信息0x8F
			log.info(">>>>>>>[大文件录音数据回传],imei={}", imei);
			if (isS16LRemoteOffline(online, imei)) {
				return;
			}
			redisService.add(RedisConstant.VOICE_RECORDING_KEY + imei, RedisConstant.VOICE_RECORDING);
			try {
				VoiceMsg msg = msgDecoder.toTerminalVoceMsg8F(pkg);
				msg.setImei(imei);
				msg.setPackageData(pkg);
				processVoiceMsg(msg);
				log.debug("<<<<<<<<[大文件录音信息],imei={},data={}",imei,HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			} catch (Exception e) {
				log.error("<<<<<<<<<[大文件录音信息]处理错误,imei={},msgId={},package={}", imei,Integer.toHexString(msgId),HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if(PackageConstant.CMD_VOICE_PKGCNT_UP == msgId){
			//录音数据申请上传
			log.info(">>>>>>>>>>[录音数据申请],imei={},orgin={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			if (isS16LRemoteOffline(online, imei)) {
				return;
			}

			try {
				if (isG05AMachineType(imei)) {
					LocationMsg locationMsg = msgDecoder.parseLocation_31Msg(pkg);
					locationMsg.setImei(imei);
					locationMsg.setPackageData(pkg);
					processLocationMsg(locationMsg);
					log.debug("<<<<<<<[位置信息],data={},orgin={}",JSON.toJSONString(locationMsg),HexStringUtils.splitHexString(pkg.getOriginalBytes()));
					return;
				}
			} catch (Exception e) {
				log.error("<<<<<<<<<[位置信息]处理错误,imei={},msgId={},package={}", imei, Integer.toHexString(msgId), HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}

			redisService.add(RedisConstant.VOICE_RECORDING_KEY + imei, RedisConstant.VOICE_RECORDING);
			try {
				VoiceMsg msg = msgDecoder.toTerminalVoicePkgCntPkg(pkg);
				msg.setImei(imei);
				msg.setPackageData(pkg);
				processVoiceStartMsg(msg);
				log.debug("<<<<<<<<[录音数据申请]，imei={},flowId={}", imei,flowId);
			} catch (Exception e) {
				log.error("<<<<<[分包录音数据]处理错误,imei={},msgId={},pkgData={}", imei,Integer.toHexString(msgId),HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if (PackageConstant.CMD_VOICE_PKG_DATA_UP == msgId) {

			Terminal ter = terminalService.getTypeByImei(imei);
			Integer machineTypeId = ter.getMachineTypeId();

			// 4G28,GX02,4G107,G05A处理报警数据包报文
			if (MachineTypeEnum._4G28.equals(machineTypeId)
					|| MachineTypeEnum.GX02.equals(machineTypeId)
					|| MachineTypeEnum._4G107.equals(machineTypeId)
					|| MachineTypeEnum.G05A.equals(machineTypeId)) {
				try {
					log.info(">>>>>>[报警信息],imei={},flowId={},orgin={}", imei, flowId, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
					LocationMsg locationMsg = msgDecoder.alarmToLocAlarmMsg(pkg);
					locationMsg.setImei(imei);
					locationMsg.setPackageData(pkg);
					processAlarmMsg(locationMsg);
					return;
				} catch (Exception e) {
					log.error("<<<<<<<[报警信息]处理错误,imei={},msgId={},package={}", imei, Integer.toHexString(msgId), HexStringUtils.splitHexString(pkg.getOriginalBytes()));
					throw new RuntimeException(e);
				}
			}

			//录音分包数据上传
			log.info(">>>>>>>>>>[分包录音数据上传],imei={}",imei);
			log.debug(">>>>>>>>>>[分包录音数据上传],imei={},orgin={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			if (isS16LRemoteOffline(online, imei)) {
				return;
			}
			redisService.add(RedisConstant.VOICE_RECORDING_KEY + imei, RedisConstant.VOICE_RECORDING);
			try {
				VoiceMsg msg = msgDecoder.toTerMinalVoicePkg(pkg);
				msg.setImei(imei);
				msg.setPackageData(pkg);
				processVoiceUploadMsg(msg);
				log.debug("<<<<<<<<[分包录音数据]，imei={},flowId={}", imei,flowId);
			} catch (Exception e) {
				log.error("<<<<<[分包录音数据]处理错误,imei={},msgId={},pkgData={}", imei,Integer.toHexString(msgId),HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if (PackageConstant.CMD_VOICE_CONFIRM == msgId) {
			Terminal ter = terminalService.getTypeByImei(imei);
			Integer machineTypeId = ter.getMachineTypeId();

			// 4G28,GX02,4G107,G05A处理WIFi数据包报文
			if (MachineTypeEnum._4G28.equals(machineTypeId)
					|| MachineTypeEnum.GX02.equals(machineTypeId)
					|| MachineTypeEnum._4G107.equals(machineTypeId)
					|| MachineTypeEnum.G05A.equals(machineTypeId)) {
				try {
					log.info(">>>>>>>>>>[WIFi数据包],imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
					LocationMsg locationMsg = msgDecoder.wifiInfoParse(pkg);
					locationMsg.setImei(imei);
					locationMsg.setPackageData(pkg);
					processLocationMsg(locationMsg);
					return;
				} catch (Exception e) {
					log.error("<<<<<<<[WIFi数据包]处理错误,imei={},flowId={},package={}", imei, Integer.toHexString(msgId), HexStringUtils.splitHexString(pkg.getOriginalBytes()));
					throw new RuntimeException(e);
				}
			}

			//录音确认包
			log.info(">>>>>>>>>>[录音确认],imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			if (isS16LRemoteOffline(online, ter)) {
				return;
			}
			redisService.add(RedisConstant.VOICE_RECORDING_KEY + imei, RedisConstant.VOICE_RECORDING);
			try {
				processVoiceEndMsg(imei,pkg);
				log.debug("<<<<<<<<[录音确认],imei={}",imei);
			} catch (Exception e) {
				log.error("<<<<<<<[录音确认]处理错误,imei={},flowId={},package={}", imei,Integer.toHexString(msgId),HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		} else if (PackageConstant.LBS_INFO == msgId) {
			log.info(">>>>>>>>>>[LBS信息],imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				LocationMsg locationMsg = msgDecoder.wifiLBSParse(pkg);
				locationMsg.setImei(imei);
				locationMsg.setPackageData(pkg);
				processLocationMsg(locationMsg);
				return;
			} catch (Exception e) {
				log.error("<<<<<<<[LBS信息]处理错误,imei={},flowId={},package={}", imei, Integer.toHexString(msgId), HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}

		} else if (PackageConstant.CMD_STRING==msgId) {
			//0x80指令回复 回复终端
			log.info(">>>>>>>>>>[终端回复]-0x15,imei={},package={}",imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				Terminal typeByImei = terminalService.getTypeByImei(imei);
				TerminalReplyMsg msg = msgDecoder.toTerminalReplyMsg15(pkg);
				msg.setImei(imei);
				if (MachineTypeEnum.C7.equalByMachineId(typeByImei.getMachineTypeId())) {
					int downFlowId = msg.getDownFlowId();
					typeByImei.setImei(imei);
					String controlName = redisService.get(RedisConstant.OrderControl + imei + "." + downFlowId);
					checkSettingStatus(controlName,typeByImei,msg);
				}
				processCmdReplyMsg(msg);
				// 检查是否需触发录音合并事件
//				checkMergeVoiceRecoverCommand(msg,imei);
				log.debug("<<<<<<<<[终端回复],data={}", JSON.toJSONString(msg));
			} catch (Exception e) {
				log.error("<<<<<<[终端回复]处理错误,imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if (PackageConstant.CMD_STRING_EX == msgId) { //以0x21开头指令回复  回复指令都以7979开头
			log.info(">>>>>>>>>>[终端回复]-0x21,imei={}",imei);
			try {
				TerminalReplyMsg msg = msgDecoder.toTerminalReplyMsg21(pkg);
				msg.setImei(imei);
				processCmdReplyMsg_EX(msg);
				log.debug("<<<<<<<<[终端回复]-0x21,data={}", JSON.toJSONString(msg));
			} catch (Exception e) {
				log.error("<<<<<<[终端回复]0x21-处理错误,imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if (PackageConstant.CMD_STRING_81 ==msgId) {
			log.info(">>>>>>>>>>[终端回复]-0x81,imei-{},flowId={},package={}",imei,header.getFlowId(), HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				TerminalReplyMsg msg = msgDecoder.toTerminalReplyMsg81(pkg);
				msg.setImei(imei);
				processCmdReplyMsg(msg);
				log.debug("<<<<<<<<[终端回复]-0x81,data={}", JSON.toJSONString(msg));
			} catch (Exception e) {
				log.error("<<<<<<[终端回复]0x81-处理错误,imei={},msgId={},package={}", imei,Integer.toHexString(msgId),HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if (PackageConstant.CMD_STATUS_EX == msgId) {//0x23
			//0x23  心跳包数据 状态信息
			log.info(">>>>>>>>[终端心跳]-0x23, imei={}, flowId={}, orgin={}", imei, flowId, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				StatusMsg statusMsg = msgDecoder.heartBeatToStatusMsg_EX(pkg);
				handleOfflineRemoteOn(imei, statusMsg);
				processHeartBeatMsg(statusMsg);
				log.debug("<<<<<<<<<[终端心跳]-0x23,imei={},flowId={}", imei,flowId);
			} catch (Exception e) {
				log.error("<<<<<<<[终端心跳]-0x23处理错误,imei={},flowId={},package={}", imei, flowId,HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}

		} else if (PackageConstant.CMD_STATUS_EX_36 == msgId) {
			//0x36  心跳包数据 状态信息
			log.info(">>>>>>>>[终端心跳]-0x36, imei={}, flowId={}, orgin={}", imei, flowId, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				StatusMsg statusMsg = msgDecoder.heartBeatToStatusMsg_EX_36(pkg);
				//S16L进入远程关机模式时上报此类型的心跳包
				handleS16LRemoteOn(statusMsg.getImei());
				processHeartBeatMsg(statusMsg);
				log.debug("<<<<<<<<<[终端心跳]-0x36,imei={},flowId={}", imei, flowId);
			} catch (Exception e) {
				log.error("<<<<<<<[终端心跳]-0x36处理错误,imei={},flowId={},package={}", imei, flowId, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}

		}else if(PackageConstant.CMD_STATUS_EX_B3 == msgId ) {
			// 0xB3  状态扩展包数据
			log.info(">>>>>>>>[终端心跳]-0xB3, imei={}, flowId={}, orgin={}", imei, flowId, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try{
				StatusMsg statusMsg = msgDecoder.heartBeatToStatusMsgEXB3(pkg);
				processHeartBeatMsg(statusMsg);
			} catch (Exception e) {
				log.error("<<<<<<<[终端心跳]-0xB3处理错误,imei={},flowId={},package={}", imei, flowId,HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		}else if (PackageConstant.CMD_POS10 == msgId || PackageConstant.CMD_POSA0 == msgId) {
			//0x10 定位数据包
			log.info(">>>>>>>[位置信息]-0x10,imei={},flowId={},orgin={}",imei,flowId,HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			if (isS16LRemoteOffline(online, imei)) {
				return;
			}
			try {
				LocationMsg locationMsg = msgDecoder.parseLocationEX_10Msg(pkg);
				locationMsg.setImei(imei);
				locationMsg.setPackageData(pkg);
				processLocationMsg(locationMsg);

				try {
					rfidHandle(pkg, header,locationMsg);
				}catch (Exception e){
					log.error("<<<<<<<<<[rfid]处理错误-0xA0-附加id-0x09,imei={},msgId={},package={}",imei,Integer.toHexString(msgId),HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				}
				log.debug("<<<<<<<[位置信息]-0x10,data={},orgin={}",JSON.toJSONString(locationMsg),HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			} catch (Exception e) {
				log.error("<<<<<<<<<[位置信息]处理错误-0x10,imei={},msgId={},package={}",imei,Integer.toHexString(msgId),HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		} else if (PackageConstant.CMD_POS_LBS == msgId || PackageConstant.CMD_POS_LBS_2C == msgId) {
			//0x18 多基站定位数据包
			log.info(">>>>>>>[多基站定位信息]-{},imei={},flowId={},orgin={}", msgId, imei, flowId, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			if (isS16LRemoteOffline(online, imei)) {
				return;
			}
			try {
				LocationMsg locationMsg = msgDecoder.parseLocationMsg_LBS(pkg,msgId);
				locationMsg.setImei(imei);
				locationMsg.setPackageData(pkg);
				processLocationMsg(locationMsg);
				log.debug("<<<<<<<[多基站定位信息]-{},data={},orgin={}", msgId, JSON.toJSONString(locationMsg), HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			} catch (Exception e) {
				log.error("<<<<<<<<<[多基站定位信息]处理错误-{},imei={},msgId={},package={}", msgId, imei, Integer.toHexString(msgId), HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		} else if (PackageConstant.CMD_POS_LBS_4G == msgId) {
			//0x19 多基站定位数据包
			log.info(">>>>>>>[多基站定位信息]-{},imei={},flowId={},orgin={}", msgId, imei, flowId, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				LocationMsg locationMsg = msgDecoder.parseLocationMsg_LBS_4G(pkg,msgId);
				locationMsg.setImei(imei);
				locationMsg.setPackageData(pkg);
				processLocationMsg(locationMsg);
				log.debug("<<<<<<<[多基站定位信息]-{},data={},orgin={}", msgId, JSON.toJSONString(locationMsg), HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			} catch (Exception e) {
				log.error("<<<<<<<<<[多基站定位信息]处理错误-{},imei={},msgId={},package={}", msgId, imei, Integer.toHexString(msgId), HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		} else if (PackageConstant.CMD_POS_WIFI == msgId) {
			//0xF3 wifi定位数据包
			log.info(">>>>>>>[wifi定位信息]-0xF3,imei={},flowId={},orgin={}", imei, flowId, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			if (isS16LRemoteOffline(online, imei)) {
				return;
			}
			try {
				LocationMsg locationMsg = msgDecoder.parseLocationMsg_Wifi(pkg);
				locationMsg.setImei(imei);
				locationMsg.setPackageData(pkg);
				processLocationMsg(locationMsg);
				log.debug("<<<<<<<[wifi定位信息]-0xF3,data={},orgin={}", JSON.toJSONString(locationMsg), HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			} catch (Exception e) {
				log.error("<<<<<<<<<[wifi定位信息]处理错误-0xF3,imei={},msgId={},package={}", imei, Integer.toHexString(msgId), HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		} else if(PackageConstant.CMD_GET_TIME == msgId){
			log.info(">>>>>>>[校时信息]-0x1F,imei={},flowId={},orgin={}", imei, flowId, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			if (isS16LRemoteOffline(online, imei)) {
				return;
			}
			try {
				processSyncTimeMsg(pkg);
				log.debug("<<<<<<<[校时信息],imei={}", imei);
			} catch (Exception e) {
				log.error("<<<<<<<[校时信息]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		} else if (PackageConstant.CMD_PUNCH_IN_OUT == msgId) {
			//0xB0 上/下班打卡GPS+WIFI+LBS信息包
			log.info(">>>>>>[上下班打卡信息],imei={},flowId={},orgin={}", imei, flowId, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			if (isS16LRemoteOffline(online, imei)) {
				return;
			}
			try {
				StatusMsg statusMsg = msgDecoder.punchToStatusMsg(pkg);
				processPunchAlarmMsg(statusMsg);
				log.debug("<<<<<<<<[上下班打卡信息],imei={},flowId={},locationMsg={}", imei, flowId, JSONObject.toJSONString(statusMsg));
			} catch (Exception e) {
				log.error("<<<<<<<[上下班打卡信息]处理错误,imei={},msgId={},package={}", imei, Integer.toHexString(msgId), HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		} else if (PackageConstant.CMD_POS_LBS_A1 == msgId) {
			//0xA1 多基站定位数据包
			log.info(">>>>>>>[多基站定位信息]-0xA1,imei={},flowId={},orgin={}", msgId, imei, flowId, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			if (isS16LRemoteOffline(online, imei)) {
				return;
			}
			try {
				LocationMsg locationMsg = msgDecoder.parseLocationMsg_LBS_A1(pkg);
				locationMsg.setPackageData(pkg);
				processLocationMsg(locationMsg);
				log.debug("<<<<<<<[多基站定位信息]-0xA1,data={},orgin={}", msgId, JSON.toJSONString(locationMsg), HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			} catch (Exception e) {
				log.error("<<<<<<<<<[多基站定位信息]处理错误-0xA1,imei={},msgId={},package={}", msgId, imei, Integer.toHexString(msgId), HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		} else if (PackageConstant.CMD_POS_WIFI_A2 == msgId) {
			//0xA2 wifi定位数据包
			log.info(">>>>>>>[wifi定位信息]-0xA2,imei={},flowId={},orgin={}", imei, flowId, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			if (isS16LRemoteOffline(online, imei)) {
				return;
			}
			try {
				LocationMsg locationMsg = msgDecoder.parseLocationMsg_Wifi_A2(pkg);
				locationMsg.setPackageData(pkg);
				processLocationMsg(locationMsg);
				log.debug("<<<<<<<[wifi定位信息]-0xA2,data={},orgin={}", JSON.toJSONString(locationMsg), HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			} catch (Exception e) {
				log.error("<<<<<<<<<[wifi定位信息]处理错误-0xA2,imei={},msgId={},package={}", imei, Integer.toHexString(msgId), HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		} else if (PackageConstant.CMD_ALARM_A5 == msgId) {
			log.info(">>>>>>[报警信息]-0xA5,imei={},flowId={},orgin={}", imei, flowId, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			if (isS16LRemoteOffline(online, imei)) {
				return;
			}
			try {
				StatusMsg statusMsg = msgDecoder.alarmToLocAlarmMsg_A5(pkg);
				statusMsg.setImei(imei);
				statusMsg.setPkgData(pkg);
				processAlarmMsg(statusMsg);
				log.debug("<<<<<<<<[报警信息]-0xA5,imei={},flowId={},StatusMsg={}", imei, flowId, JSONObject.toJSONString(statusMsg));
			} catch (Exception e) {
				log.error("<<<<<<<[报警信息]-0xA5处理错误,imei={},msgId={},package={}", imei, Integer.toHexString(msgId), HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		} else if (PackageConstant.CMD_RFID_PKG == msgId) {
			log.info(">>>>>>[rfid]-0x30,imei={},flowId={},orgin={}", imei, flowId, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
			try {
				PunchMsg punchMsg = msgDecoder.parsePunchMsg(pkg, imei);
				processPunchMsg(pkg, punchMsg);
			} catch (Exception e) {
				log.error("<<<<<<<[rfid]-0x30处理错误,imei={},msgId={},package={}", imei, Integer.toHexString(msgId), HexStringUtils.splitHexString(pkg.getOriginalBytes()));
				throw new RuntimeException(e);
			}
		} else{
			log.debug("<<<<<<<<<未知指令={}，orgin={}", msgId, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
		}

	}
	private boolean isG05AMachineType(String imei) {
		Terminal typeByImei = terminalService.getTypeByImei(imei);
		if (MachineTypeEnum.G05A.equals(typeByImei.getMachineTypeId())){
			return true;
		}
		return false;
	}

	private void processPunchMsg(PackageData packageData,PunchMsg punchMsg) throws Exception {
		byte[] bs = msgEncoder.encodeServerCommonRespMsg(packageData, PackageConstant.CMD_RFID_PKG);
		sendResponseToClient(packageData.getSession(), bs);
		mqProductService.sendPunchMsg(punchMsg);
	}

	private void rfidHandle(PackageData pkg, MsgHeader header,LocationMsg locationMsg) {
		//仅支持的型号走RFID解析（G30L）
		if (!MachineTypeEnum.RFID_DECODE_MACHINE_IDS.contains(locationMsg.getMachineTypdId())) {
			return;
		}
		//0x1C固定前面长度（协议号：占用1byte+内容）
		int i = header.getMsgBodyLength() - 0x1C - 1;
		//附加信息的数据
		byte[] tmp = new byte[i];
		byte[] msgBodyBytes = pkg.getMsgBodyBytes();
		System.arraycopy(msgBodyBytes, 27, tmp, 0, i);
		log.info("rfidHandle打卡imei{},原报文{}",locationMsg.getImei(),HexStringUtils.toHexString(tmp));

		ByteBuf byteBuf = null;
		ByteBuf byteBuf1 = null;
		try {
			byteBuf = Unpooled.copiedBuffer(tmp);
			byte b = byteBuf.readByte();
			for (int j = 0; j < b;j++){
				byte attchId = byteBuf.readByte();//附加数据id
				byte attchLength = byteBuf.readByte();//数据长度
				byteBuf1 = byteBuf.readBytes(attchLength);
				log.info("G30L-rfid-打卡imei{},attchId{},attchLength{}",locationMsg.getImei(),attchId,attchLength);
				if (attchId == 0x09){
					byte handleMode = byteBuf1.readByte();//操作模式
					CharSequence rfid = byteBuf1.readCharSequence(attchLength - 1, StandardCharsets.UTF_8);
					if (handleMode == 0x00){
						PunchMsg punchMsg = new PunchMsg();
						punchMsg.setImei(locationMsg.getImei());
						punchMsg.setPunchMethod(1);
						punchMsg.setPunchStatus(1);
						punchMsg.setPunchType(1);
						punchMsg.setCardNumber(Objects.toString(rfid));
						punchMsg.setReusePos(locationMsg.getPointed());
						punchMsg.setPunchTime(DateTimeUtil.timeStampDate(locationMsg.getDateTime()));
						if (locationMsg.getPointed()){
							punchMsg.setLat(locationMsg.getLat());
							punchMsg.setLon(locationMsg.getLon());
						}
						mqProductService.sendPunchMsg(punchMsg);
					}

				}

			}
		}finally {
			ReferenceCountUtil.release(byteBuf);
			ReferenceCountUtil.release(byteBuf1);
		}
	}

	private void checkSettingStatus(String controlName, Terminal typeByImei, TerminalReplyMsg msg) {
		String imei = typeByImei.getImei();
		if(StringUtil.isEmpty(controlName)){
			return;
		}
		// 上一个定位报
		String last_pos = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_TER_LAST_POS);
		Position lastPosition = JSONObject.parseObject(last_pos, Position.class);
		String statusLock = String.valueOf(PositionStatus.STATUS_LOCK);
		String statusUnlock = String.valueOf(PositionStatus.STATUS_UNLOCK);
		boolean fortify = false;
		boolean withdraw = false;
		// 特殊处理C7设防指令
		if (MachineTypeEnum.C7.equalByMachineId(typeByImei.getMachineTypeId())){
			fortify = C8_FORTIFY_RBY.equals(controlName);
		}
		// 设防处理
		if (fortify){
			String result = msg.getResult();
			if(StringUtil.isNotEmpty(result)|| result.toLowerCase().contains("success")){
				if (lastPosition.getStatus().contains(statusUnlock)){
					String replace = lastPosition.getStatus().replace(statusUnlock, statusLock);
					lastPosition.setStatus(replace);
				}
				if (!lastPosition.getStatus().contains(statusLock)){
					lastPosition.addStatus(statusLock);
				}
				// 设防撤防最终状态
				redisService.set(RedisConstant.STATUS_LOCK_KEY, imei,statusLock);
				log.info("设备:{},设置状态为设防:{}", imei,statusLock);
			}
		}

		// 设置撤防状态
		if (MachineTypeEnum.C7.equalByMachineId(typeByImei.getMachineTypeId())){
			withdraw = C8_WITHDRAW_A_GARRISON_RBY.equals(controlName);
		}
		if (withdraw){
			String result = msg.getResult();
			if(StringUtil.isNotEmpty(result)|| result.toLowerCase().contains("success")){
				if (lastPosition.getStatus().contains(statusLock)){
					String replace = lastPosition.getStatus().replace(statusLock, statusUnlock);
					lastPosition.setStatus(replace);
				}
				if (!lastPosition.getStatus().contains(statusUnlock)){
					lastPosition.addStatus(statusUnlock);
				}
				// 设防撤防最终状态
				redisService.set(RedisConstant.STATUS_LOCK_KEY, imei,statusUnlock);
				log.info("设备:{},设置状态为撤防:{}", imei,statusUnlock);
			}
		}

		if (!Objects.isNull(lastPosition)){
			// 更新缓存
			redisService.set(RedisConstant.TERMINAL_IMEI_HEAD+lastPosition.getImei(), RedisConstant.REDIS_TER_LAST_POS, JSONObject.toJSONString(lastPosition));
		}
	}

	private boolean isS16LRemoteOffline(boolean online, String imei) {
		Terminal ter = terminalService.getTypeByImei(imei);
		if (Objects.isNull(ter)) {
			return false;
		}
		return !online && (MachineTypeEnum.S16L.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.S16LA.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.G416.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.G417.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.S16LB.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.S16LD.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.CD11.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.CD12.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.CD15.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.CD17.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.CD18.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.S16LX.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.S16LZ.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.S16LP.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.S16LQ.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.F16L.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.F16LA.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.F16LB.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.F16LD.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.F16LX.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.F16LZ.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.F16LP.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.F16LQ.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.TR11.equalByMachineId(ter.getMachineTypeId()));
	}


	private boolean isS16LRemoteOffline(boolean online, Terminal ter) {
		if (Objects.isNull(ter)) {
			return false;
		}

		return !online && (MachineTypeEnum.S16L.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.S16LA.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.G416.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.G417.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.S16LB.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.S16LD.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.CD11.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.CD12.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.CD15.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.CD17.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.CD18.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.S16LX.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.S16LZ.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.S16LP.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.S16LQ.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.F16L.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.F16LA.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.F16LB.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.F16LD.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.F16LX.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.F16LZ.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.F16LP.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.F16LQ.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.TR11.equalByMachineId(ter.getMachineTypeId()));
	}

	private void handleOfflineRemoteOn(String imei, StatusMsg statusMsg) {
		int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
		//若工作模式与Redis的值不一致，更新Redis
		if (MachineTypeEnum.S11.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.W15LE.equalByMachineId(machineTypeId)) {
			log.info("[终端心跳],imei={},解析结果statusMsg={}", imei, JSONObject.toJSONString(statusMsg));

			String oldWorkMode = terminalService.getWorkMode(imei);
			terminalService.updateWorkMode(imei, statusMsg.getWorkMode().toString());
			if (RedisConstant.REDIS_TER_WORK_MODE_REMOTE_OFF.equals(oldWorkMode)
					&& !RedisConstant.REDIS_TER_WORK_MODE_REMOTE_OFF.equals(terminalService.getWorkMode(imei))) {
				log.info("[终端心跳],imei={},S11、W15L-E从远程关机变为开机状态时，立马上线。oldWorkMode={}", imei, oldWorkMode);
				terminalService.updatePacketTimeAndActiveTime(imei);//更新最新通讯时间及首次激活
				terminalService.updateOnline(imei);//更新在线状态及统计
			}
		} else if (MachineTypeEnum.S16L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S420L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LA.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G416.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.G417.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LB.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LD.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LX.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LZ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LP.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LQ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16L.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LA.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LB.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LD.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LX.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LZ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LP.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.F16LQ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD11.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD12.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD15.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD17.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD18.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.TR11.equalByMachineId(machineTypeId)) {
			String oldStatus = terminalService.getTerRemoteOfflineStatus(imei);
			if (StringUtil.isBlank(oldStatus)) {
				log.info("imei={},缓存的远程开关机状态值为空，更新redis", imei);
				terminalService.updateTerRemoteOfflineStatus(imei, RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_NO);
				return;
			}
			//缓存上的状态是远程关机，则更新为开机，让设备上线
			if (RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_YES.equals(oldStatus)) {
				terminalService.updateTerRemoteOfflineStatus(imei, RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_NO);
				log.info("[终端心跳],imei={},S16L从远程关机变为开机状态时，立马上线。oldStatus={}", imei, oldStatus);
				terminalService.updatePacketTimeAndActiveTime(imei);//更新最新通讯时间及首次激活
				terminalService.updateOnline(imei);//更新在线状态及统计
			}
		}
	}

	private void handleS16LRemoteOn(String imei) {
		int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
		//若工作模式与Redis的值不一致，更新Redis
		if (!MachineTypeEnum.S16L.equalByMachineId(machineTypeId)
				&& !MachineTypeEnum.S420L.equalByMachineId(machineTypeId)
				&& !MachineTypeEnum.S16LA.equalByMachineId(machineTypeId)
				&& !MachineTypeEnum.G416.equalByMachineId(machineTypeId)
				&& !MachineTypeEnum.G417.equalByMachineId(machineTypeId)
				&& !MachineTypeEnum.S16LB.equalByMachineId(machineTypeId)
				&& !MachineTypeEnum.S16LD.equalByMachineId(machineTypeId)
				&& !MachineTypeEnum.S16LX.equalByMachineId(machineTypeId)
				&& !MachineTypeEnum.S16LZ.equalByMachineId(machineTypeId)
				&& !MachineTypeEnum.S16LP.equalByMachineId(machineTypeId)
				&& !MachineTypeEnum.S16LQ.equalByMachineId(machineTypeId)
				&& !MachineTypeEnum.F16L.equalByMachineId(machineTypeId)
				&& !MachineTypeEnum.F16LA.equalByMachineId(machineTypeId)
				&& !MachineTypeEnum.F16LB.equalByMachineId(machineTypeId)
				&& !MachineTypeEnum.F16LD.equalByMachineId(machineTypeId)
				&& !MachineTypeEnum.F16LX.equalByMachineId(machineTypeId)
				&& !MachineTypeEnum.F16LZ.equalByMachineId(machineTypeId)
				&& !MachineTypeEnum.F16LP.equalByMachineId(machineTypeId)
				&& !MachineTypeEnum.F16LQ.equalByMachineId(machineTypeId)
				&& !MachineTypeEnum.CD11.equalByMachineId(machineTypeId)
				&& !MachineTypeEnum.CD12.equalByMachineId(machineTypeId)
				&& !MachineTypeEnum.CD15.equalByMachineId(machineTypeId)
				&& !MachineTypeEnum.CD17.equalByMachineId(machineTypeId)
				&& !MachineTypeEnum.CD18.equalByMachineId(machineTypeId)
				&& !MachineTypeEnum.TR11.equalByMachineId(machineTypeId)) {
			return;
		}

		String oldStatus = terminalService.getTerRemoteOfflineStatus(imei);
		//更新为远程关机，让设备离线
		if (StringUtil.isBlank(oldStatus) || RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_NO.equals(oldStatus)) {
			terminalService.updateTerRemoteOfflineStatus(imei, RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_YES);
			terminalService.delOnlineCacheByImei(imei);
		}

	}
	private boolean updateLastPosTime(String imei) {
		Terminal ter = terminalService.getTypeByImei(imei);
		if (ter == null) {
			log.warn("设备型号未添加imei={}", imei);
			return true;
		}

		if (MachineTypeEnum.S11.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.W15LE.equalByMachineId(ter.getMachineTypeId())) {
			String workMode = terminalService.getWorkMode(imei);
			//工作模式等于4，设备假离线
			//发送远程开机指令后，心跳包上报的工作模式值等于0，此时设备上线
			if (RedisConstant.REDIS_TER_WORK_MODE_REMOTE_OFF.equals(workMode)) {
				log.debug("S11、W15L-E设备处于远程关机状态，imei={}，workMode={}", imei, workMode);
				return false;
			}
		} else if (MachineTypeEnum.S16L.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.S420L.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.S16LA.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.G416.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.G417.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.S16LB.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.S16LD.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.S16LX.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.S16LZ.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.S16LP.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.S16LQ.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.F16L.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.F16LA.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.F16LB.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.F16LD.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.F16LX.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.F16LZ.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.F16LP.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.F16LQ.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.CD11.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.CD12.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.CD15.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.CD17.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.CD18.equalByMachineId(ter.getMachineTypeId())
				|| MachineTypeEnum.TR11.equalByMachineId(ter.getMachineTypeId())) {
			String remoteOfflineStatus = terminalService.getTerRemoteOfflineStatus(imei);
			log.debug("S16L缓存远程关机状态，imei={}，remoteOfflineStatus={}", imei, remoteOfflineStatus);

			if (StringUtil.isNotBlank(remoteOfflineStatus) && RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_YES.equals(remoteOfflineStatus)) {
				log.debug("S16L设备处于远程关机状态，imei={}，remoteOfflineStatus={}", imei, remoteOfflineStatus);
				return false;
			}
		}
		return true;
	}

	@Override
	public void processLoginMsg(LoginMsg msg) throws Exception {
		byte[] bs = msgEncoder.encodeServerCommonRespMsg(msg.getPackageData());
		log.debug("<<<<<<<<[登录包回复内容],imei={},data={}", msg.getImei(), HexStringUtils.splitHexString(bs));
		sendResponseToClient(msg.getPackageData().getSession(), bs);
	}

	@Override
	public void processLocationMsg(LocationMsg msg) throws Exception {
		sendPositionMsg(msg);
	}

	@Override
	public void processAlarmMsg(LocationMsg msg) throws Exception {
		sendPositionMsg(msg);
		byte[] bs;
		//S309 S309L SOS报警才需要回复终端
		if ((MachineTypeEnum.S309.equalByMachineId(msg.getMachineTypdId())
				|| MachineTypeEnum.S309L.equalByMachineId(msg.getMachineTypdId()))
				&& msg.getAlarmTypes() != null
				&& msg.getAlarmTypes().contains(AlarmTypeConstant.ALARM_TYPE_SOS)) {
			bs = msgEncoder.encodeSOSAlarmRespMsg(msg);
		} else if ((MachineTypeEnum.S16L.equalByMachineId(msg.getMachineTypdId())
				|| MachineTypeEnum.S420L.equalByMachineId(msg.getMachineTypdId())
				|| MachineTypeEnum.S16LA.equalByMachineId(msg.getMachineTypdId())
				|| MachineTypeEnum.G416.equalByMachineId(msg.getMachineTypdId())
				|| MachineTypeEnum.G417.equalByMachineId(msg.getMachineTypdId())
				|| MachineTypeEnum.S16LB.equalByMachineId(msg.getMachineTypdId())
				|| MachineTypeEnum.S16LD.equalByMachineId(msg.getMachineTypdId())
				|| MachineTypeEnum.S16LX.equalByMachineId(msg.getMachineTypdId())
				|| MachineTypeEnum.S16LZ.equalByMachineId(msg.getMachineTypdId())
				|| MachineTypeEnum.S16LP.equalByMachineId(msg.getMachineTypdId())
				|| MachineTypeEnum.S16LQ.equalByMachineId(msg.getMachineTypdId())
				|| MachineTypeEnum.F16L.equalByMachineId(msg.getMachineTypdId())
				|| MachineTypeEnum.F16LA.equalByMachineId(msg.getMachineTypdId())
				|| MachineTypeEnum.F16LB.equalByMachineId(msg.getMachineTypdId())
				|| MachineTypeEnum.F16LD.equalByMachineId(msg.getMachineTypdId())
				|| MachineTypeEnum.F16LX.equalByMachineId(msg.getMachineTypdId())
				|| MachineTypeEnum.F16LZ.equalByMachineId(msg.getMachineTypdId())
				|| MachineTypeEnum.F16LP.equalByMachineId(msg.getMachineTypdId())
				|| MachineTypeEnum.F16LQ.equalByMachineId(msg.getMachineTypdId())
				|| MachineTypeEnum.CD11.equalByMachineId(msg.getMachineTypdId())
				|| MachineTypeEnum.CD12.equalByMachineId(msg.getMachineTypdId())
				|| MachineTypeEnum.CD15.equalByMachineId(msg.getMachineTypdId())
				|| MachineTypeEnum.CD17.equalByMachineId(msg.getMachineTypdId())
				|| MachineTypeEnum.CD18.equalByMachineId(msg.getMachineTypdId())
				|| MachineTypeEnum.TR11.equalByMachineId(msg.getMachineTypdId()))
				&& msg.getAlarmTypes() != null) {
			bs = msgEncoder.encodeServerCommonRespMsg(msg.getPackageData(), PackageConstant.CMD_ALARM);
		} else {
			bs = msgEncoder.encodeServerCommonRespMsg(msg.getPackageData());
		}
		log.debug("<<<<<<<<[报警包回复内容],imei={},data={}", msg.getImei(), HexStringUtils.splitHexString(bs));
		sendResponseToClient(msg.getPackageData().getSession(), bs);
	}


	@Override
	public void processHeartBeatMsg(StatusMsg msg) throws Exception {
		TerminalStatus terStatus = new TerminalStatus();
		terStatus.setImei(msg.getImei());
		terStatus.setExDataMap(msg.getExDataMap());
		String acc = msg.getExDataMap().get(LocationEumDef.Ext_Acc_Status);
		if (StringUtil.isNotBlank(acc)&& acc.equals("1")) {
			msg.getStatuSet().add(PositionStatus.STATUS_ACCON);
		}
		terStatus.setStatus(PositionUtil.statusSet2String(msg.getStatuSet()));
		//状态数据发送网关数据解析模块
		mqProductService.sendStatusMsg(terStatus);
		byte[] bs = msgEncoder.encodeServerCommonRespMsg(msg.getPkgData());
		sendResponseToClient(msg.getPkgData().getSession(), bs);
	}

	/**
	 * 接收0xA3心跳包，回复0x13
	 * 该方法支持型号：G21L
	 */
	@Override
	public void processHeartBeatMsg_EX_A3_13(StatusMsg msg) throws Exception {
		TerminalStatus terStatus = new TerminalStatus();
		terStatus.setImei(msg.getImei());
		terStatus.setExDataMap(msg.getExDataMap());
		String acc = msg.getExDataMap().get(LocationEumDef.Ext_Acc_Status);
		if (StringUtil.isNotBlank(acc)&& acc.equals("1")) {
			msg.getStatuSet().add(PositionStatus.STATUS_ACCON);
		}
		terStatus.setStatus(PositionUtil.statusSet2String(msg.getStatuSet()));
		//状态数据发送网关数据解析模块
		mqProductService.sendStatusMsg(terStatus);
		byte[] bs = msgEncoder.encodeServerCommonRespMsg(msg.getPkgData(), PackageConstant.CMD_STATUS);
		sendResponseToClient(msg.getPkgData().getSession(), bs);
	}

	public void processVoiceStartMsg(VoiceMsg voiceMsg) throws Exception {
		String imei = voiceMsg.getImei();
		int pkgCnt = voiceMsg.getPackageCount();
		Voice voiceCache = CacheData.voiceCache.get(imei);
		if(voiceCache!=null) {
			log.warn("录音数据首包，删除顺序异常内容=[{}]=",voiceCache);
			CacheData.voiceCache.remove(imei);
		}
		if(pkgCnt>512) {
			throw new RuntimeException("录音数据包过多pkgCnt="+pkgCnt);
		}
		List<byte[]> voiceList = new ArrayList<>(pkgCnt);
		for(int i=0;i<pkgCnt;i++) {
			voiceList.add(null);
		}
		voiceCache = new Voice();
		voiceCache.setImei(voiceMsg.getImei());
		voiceCache.setPackageCount(pkgCnt);
		voiceCache.setVoiceListContent(voiceList);
		CacheData.voiceCache.put(imei, voiceCache);
		byte[] bs = msgEncoder.encodeVoiceStartRespMsg(voiceMsg.getPackageData());
		sendResponseToClient(voiceMsg.getPackageData().getSession(), bs);
	}

	public void processVoiceUploadMsg(VoiceMsg voiceMsg) throws Exception {
		String imei = voiceMsg.getImei();
		int voiceSeqId = voiceMsg.getVoiceSeqId();
		log.debug("子包顺序=[{}],十六进制内容=[{}]",voiceSeqId,HexStringUtils.splitHexString(voiceMsg.getVoiceContent()));

		Voice voiceCache = CacheData.voiceCache.get(imei);
		voiceCache.getVoiceListContent().set(voiceSeqId, voiceMsg.getVoiceContent());
		byte[] bs = msgEncoder.encodeVoiceUploadRespMsg(voiceMsg);
		sendResponseToClient(voiceMsg.getPackageData().getSession(), bs);
	}

	public void processVoiceEndMsg(String imei, PackageData pkgData) throws Exception {
		Voice voiceCache = CacheData.voiceCache.get(imei);
		int pkgCnt = voiceCache.getPackageCount();
		int pkgCounter = 0;
		List<byte[]> voiceList = voiceCache.getVoiceListContent();
		int byteCnt = (int)Math.ceil(pkgCnt/8d);
		List<byte[]> byteList = new ArrayList<>(byteCnt);
		StringBuilder strBuilder = new StringBuilder();
		//遍历所有数据包，通过比特位回复分包是否收到
		for(int i=0;i<byteCnt*8;i++) {
			if(i>pkgCnt-1) {
				strBuilder.append(0);
			}else {
				byte[] voiceByte = voiceList.get(i);
				if(null==voiceByte) {
					strBuilder.append(0);
				}else {
					strBuilder.append(1);
					pkgCounter++;
				}
			}
			if(strBuilder.length()%8==0) {
				byteList.add(BitOperator.integerTo1Bytes(Integer.parseInt(strBuilder.toString(), 2)));
				strBuilder = new StringBuilder();
			}
		}
		byte[] seqBytes = BitOperator.concatAll(byteList);
		if(pkgCnt==pkgCounter) {
			String uuid = StringUtil.getUUID();
			String key = RedisConstant.GATEWAY_VOICE+imei+"."+uuid;
			redisService.addVoice(key, JSONObject.toJSONString(BitOperator.concatAll(voiceList)), RedisConstant.GATEWAY_VOICE_TIMEOUT);
			Voice voice = new Voice();
			voice.setVoiceId(uuid);
			voice.setImei(imei);
			voice.setRecTime(DateTimeUtil.getUTCNowTime());
			voice.setState(0);
			mqProductService.sendVoiceMsg(voice);
			CacheData.voiceCache.remove(imei);
		}
		byte[] bs = msgEncoder.encodeVoiceEndRespMsg(pkgData, pkgCnt, pkgCounter, seqBytes);
		log.debug("录音确认回复,imei={},data={}", imei, HexStringUtils.splitHexString(bs));
		sendResponseToClient(pkgData.getSession(), bs);
	}

	@Override
	public void processVoiceMsg(VoiceMsg voiceMsg) throws Exception {
		String imei = voiceMsg.getImei();
		int voiceSeqId = voiceMsg.getVoiceSeqId();
		Voice voiceCache = CacheData.voiceCache.get(imei);
		if(voiceSeqId==1) {
			if(voiceCache!=null) {
				log.warn("录音数据首包，删除顺序异常内容=[{}]=",voiceCache);
				CacheData.voiceCache.remove(imei);
			}
			voiceCache = new Voice();
			voiceCache.setImei(voiceMsg.getImei());
			voiceCache.setVoiceSeqId(voiceSeqId);
			voiceCache.setVoiceContent(voiceMsg.getVoiceContent());
			CacheData.voiceCache.put(imei, voiceCache);
		}else {
			if(voiceSeqId<voiceCache.getVoiceSeqId()) {
				log.warn("录音ID=[{}],数据包顺序异常[{}]小于等于[{}]",voiceMsg.getImei(),voiceSeqId,voiceCache.getVoiceSeqId());
			}
			voiceCache.setVoiceSeqId(voiceSeqId);
			voiceCache.setVoiceContent(BitOperator.concatAll(voiceCache.getVoiceContent(), voiceMsg.getVoiceContent()));
		}

		//log.info("子包顺序=[{}],十六进制内容=[{}]",voiceSeqId,HexStringUtils.splitHexString(voiceMsg.getVoiceContent()));
		if(voiceSeqId == voiceMsg.getPackageCount()) {
			log.debug("录音全部十六进制内容=[{}]", HexStringUtils.splitHexString(BitOperator.concatAll(voiceCache.getVoiceContent())));
			String uuid = StringUtil.getUUID();
			String key = RedisConstant.GATEWAY_VOICE+voiceMsg.getImei()+"."+uuid;
			redisService.addVoice(key, JSONObject.toJSONString(voiceCache.getVoiceContent()), RedisConstant.GATEWAY_VOICE_TIMEOUT);
			Voice voice = new Voice();
			voice.setVoiceId(uuid);
			voice.setImei(voiceMsg.getImei());
			voice.setRecTime(DateTimeUtil.getUTCNowTime());
			voice.setState(0);
			Terminal typeByImei = terminalService.getTypeByImei(imei);
			if (MachineTypeEnum.TR11.equalByMachineId(typeByImei.getMachineTypeId())){
				mqProductService.sendMergeVoiceMsg(voice);
			} else {
				mqProductService.sendVoiceMsg(voice);
			}
			CacheData.voiceCache.remove(imei);
		}

		byte[] bs = msgEncoder.encodeVocidControlMsg(voiceMsg.getPackageData());
		sendResponseToClient(voiceMsg.getPackageData().getSession(), bs);
	}

	@Override
	protected void doProcessCmdDown(TerControl terControl, MqMsg mqMsg) throws Exception {
		String controlName = terControl.getControlName();
		String imei = terControl.getImei();
		if (!updateLastPosTime(imei) && !TerControlCmd.REMOTE_ON.equals(controlName) && !TerControlCmd.REMOTE_ON_S16L.equals(controlName)) {
			log.info(">>>>>>>>[下发指令]设备处于远程关机状态，下发的指令不是“远程开机”，丢弃该指令，imei={},controlName={}", imei, controlName);
			return;
		}
		log.debug(">>>>>>>>[下发指令]，imei={}", imei);
		if (StringUtil.isBlank(controlName)) {
			return;
		}
		List<TerControl> terControlList = new LinkedList<>();
		int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
		// S309、S309L开启时间段模式/打卡模式时需关闭另一个模式
		if(MachineTypeEnum.S309.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S309L.equalByMachineId(machineTypeId)) {
			if (controlName.startsWith(TerControlCmd.PERIOD_ON_PREFIX)) {
				TerControl workOff = new TerControl();
				workOff.setImei(imei);
				workOff.setControlName(TerControlCmd.WORKSW_OFF);
				workOff.setWebCmd(false);
				terControlList.add(workOff);
			} else if (Objects.equals(TerControlCmd.WORKSW_ON, controlName)) {
				TerControl periodOff = new TerControl();
				periodOff.setImei(imei);
				periodOff.setControlName(TerControlCmd.PERIOD_OFF);
				periodOff.setWebCmd(false);
				terControlList.add(periodOff);
			}
		}
		terControlList.add(terControl);

		boolean sendCmdDown = true;
		for (int index = 0; index < terControlList.size() && sendCmdDown; index++) {
			TerControl curTerControl = terControlList.get(index);
			MqMsg curMqMsg;
			if (index + 1 == terControlList.size()) {
				// 最后一条指令
				curMqMsg = mqMsg;
			} else {
				curMqMsg = new MqMsg();
				curMqMsg.setSerNo(StringUtil.getUUID());
			}
			sendCmdDown = doProcessSingleCmdDown(curTerControl, curMqMsg);
		}
	}

	private boolean doProcessSingleCmdDown(TerControl terControl, MqMsg mqMsg) {
		byte[] msg = new byte[0];
		try {
			String imei = terControl.getImei();
			Long downFlowId = redisService.increOne(RedisConstant.SerNo+imei);
			msg = msgEncoder.encodeTerControlMsg(terControl, downFlowId.intValue());
			Terminal typeByImei = terminalService.getTypeByImei(imei);
			if (MachineTypeEnum.C7.equalByMachineId(typeByImei.getMachineTypeId())){
				redisService.add(RedisConstant.OrderControl+imei+"."+downFlowId, terControl.getControlName(), RedisConstant.DownFlowIdSec);
			}
			boolean sendCmdDown = sendCmdDown(terControl, mqMsg, downFlowId, msg, Objects.isNull(terControl.getWebCmd()) || terControl.getWebCmd());
			log.debug("<<<<<<<<[下发指令],imei={},data={}", imei, HexStringUtils.splitHexString(msg));
			return sendCmdDown;
		} catch (Exception e) {
			log.error("<<<<<<<[下发指令]处理错误，imei={},data={}", terControl.getImei(), HexStringUtils.splitHexString(msg));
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
		position.setStatus(PositionUtil.statusSet2String(locationMsg.getStatuSet()));
		position.setSpeed(locationMsg.getSpeed());
		position.setAltitude(0);
		position.setIsPointed(locationMsg.getPointed());
		//待开发基站定位
		position.setPointType(locationMsg.getPointType() == null ? (locationMsg.getPointed() ? LocationEumDef.POINT_TYPE_GPS : LocationEumDef.POINT_TYPE_UNKNOWN) : locationMsg.getPointType());
		if (LocationEumDef.POINT_TYPE_CELL.equals(position.getPointType())) {
			LbsInfo lbsInfo = new LbsInfo();
			lbsInfo.setMcc(locationMsg.getMcc());
			lbsInfo.setMnc(locationMsg.getMnc());
			lbsInfo.setLac(locationMsg.getLac());
			lbsInfo.setCellId(locationMsg.getCellid());
			position.setLbsInfo(lbsInfo);
		} else if (LocationEumDef.POINT_TYPE_WIFI.equals(position.getPointType())) {
			position.setWifiInfoList(locationMsg.getWifiInfoList());
		}
		position.setAlarmSet(locationMsg.getAlarmTypes());
		position.setExDataMap(locationMsg.getExData());
		log.debug("位置信息:{}", JSON.toJSONString(position, true));
		//定位数据发送网关数据解析模块
		mqProductService.sendPositionMsg(position);



	}

	public void sendBluetoothPositionMsg(LocationMsg locationMsg) {
		Position position = new Position();
		position.setImei(locationMsg.getImei());
		position.setLongTime(locationMsg.getDateTime());
		position.setPointDt(DateTimeUtil.getUTCTime(locationMsg.getDateTime()));
		position.setLon(locationMsg.getLon());
		position.setLat(locationMsg.getLat());
		position.setDir(locationMsg.getDirection());
		position.setStatus(PositionUtil.statusSet2String(locationMsg.getStatuSet()));
		position.setSpeed(locationMsg.getSpeed());
		position.setAltitude(0);
		position.setIsPointed(locationMsg.getPointed());
		//待开发基站定位
		position.setPointType(locationMsg.getPointType() == null ? (locationMsg.getPointed() ? LocationEumDef.POINT_TYPE_GPS : LocationEumDef.POINT_TYPE_UNKNOWN) : locationMsg.getPointType());
		if (LocationEumDef.POINT_TYPE_CELL.equals(position.getPointType())) {
			LbsInfo lbsInfo = new LbsInfo();
			lbsInfo.setMcc(locationMsg.getMcc());
			lbsInfo.setMnc(locationMsg.getMnc());
			lbsInfo.setLac(locationMsg.getLac());
			lbsInfo.setCellId(locationMsg.getCellid());
			position.setLbsInfo(lbsInfo);
		} else if (LocationEumDef.POINT_TYPE_WIFI.equals(position.getPointType())) {
			position.setWifiInfoList(locationMsg.getWifiInfoList());
		}
		position.setAlarmSet(locationMsg.getAlarmTypes());
		position.setExDataMap(locationMsg.getExData());
		log.debug("位置信息:{}", JSON.toJSONString(position, true));
		//定位数据发送网关数据解析模块
		mqProductService.sendBluetoothPositionMsg(position);
	}

	@Override
	public void processCmdReplyMsg_EX(TerminalReplyMsg msg) throws Exception {
		String imei = msg.getImei();
		String serNO = redisService.get(RedisConstant.Order+imei+"."+msg.getDownFlowId());
		if (StringUtil.isBlank(serNO)) {
			log.warn("终端回复已超时:{}", JSONObject.toJSONString(msg,true));
			return;
		}
		JSONObject dataObject = new JSONObject();
		dataObject.put("imei", imei);
		dataObject.put("controlRet", TerControlConstant.CONTROL_RET_RSP_SUCC);
		dataObject.put("controlRspData", msg.getResult());
		mqProductService.sendCmdReplyMsg(dataObject, serNO);

	}

	@Override
	public void processCmdReplyMsg(TerminalReplyMsg msg)
			throws Exception {
		String imei = msg.getImei();
		String serNO = redisService.get(RedisConstant.Order+imei+"."+msg.getDownFlowId());
		if (StringUtil.isBlank(serNO)) {
			log.warn("终端回复已超时:{}", JSONObject.toJSONString(msg,true));
			return;
		}
		JSONObject dataObject = new JSONObject();
		dataObject.put("imei", imei);

		int machineTypeId = terminalService.getTypeByImei(msg.getImei()).getMachineTypeId();
		if (MachineTypeEnum.S309.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S309L.equalByMachineId(machineTypeId)) {
			dataObject.put("controlRet", msg.getResult().contains("失败") || msg.getResult().contains("error") || msg.getResult().contains("fail") ? TerControlConstant.CONTROL_RET_RSP_FAIL : TerControlConstant.CONTROL_RET_RSP_SUCC);
		} else {
			dataObject.put("controlRet", TerControlConstant.CONTROL_RET_RSP_SUCC);
		}
		dataObject.put("controlRspData", msg.getResult());
		mqProductService.sendCmdReplyMsg(dataObject, serNO);
	}

	@Override
	public void processTerInfoExtMsg(PackageData pkg) throws Exception {
		byte[] bodyBytes = pkg.getMsgBodyBytes();
		int subMsgId = parseIntFromBytes(bodyBytes, 0, 1);
		String imei = pkg.getSession().getImei();
		int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
		boolean a = MachineTypeEnum.S16LD.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LX.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LZ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LP.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.S16LQ.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD11.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD12.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD15.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD17.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.CD18.equalByMachineId(machineTypeId)
				|| MachineTypeEnum.TR11.equalByMachineId(machineTypeId);
		if(0x0A == subMsgId) {
			String iccid = HexStringUtils.toHexString(BitOperator.getByteRange(bodyBytes, 17, 10)).replace("-", "");
			log.info("[终端信息-0x0A-ICCID]，设备ICCID=[{}]",iccid);
			TerminalStatus tersStatus = new TerminalStatus();
			tersStatus.setImei(imei);
			tersStatus.setIccid(iccid);
			//状态数据发送网关数据解析模块
			mqProductService.sendStatusMsg(tersStatus);
		}else if (0x0B == subMsgId && a){
			//获取录音包信息
			byte[] byteRange = BitOperator.getByteRange(bodyBytes, 10, 4);
			int intFromBytes = parseIntFromBytes(byteRange, 0, 4);
			log.info("[终端信息-0x0B-录音包信息]，录音包信息={},---{}",HexStringUtils.toHexString(byteRange),intFromBytes);
            //存在声音包
            if (intFromBytes >= 80){
                CacheData.voiceIdentification.put(imei, 1);
            }else {
                //空包
                CacheData.voiceIdentification.put(imei, 2);
            }
		} else if (PackageConstant.CMD_TER_INFO_SUB_EX_CAN == subMsgId) {
			if (!MachineTypeEnum.G30L.equalByMachineId(machineTypeId)) {
				return;
			}
			// OBD数据流项总个数
			int attachInfoCount = parseIntFromBytes(bodyBytes, 1, 1);
			log.info("[终端信息-0xAA-CANBUS信息]，数据项总数={}，CAN信息={}", attachInfoCount, HexStringUtils.toHexString(bodyBytes));
			TerminalStatus terminalStatus = new TerminalStatus();
			terminalStatus.setImei(imei);
			int startIndex = 2;
			for (int i = 0; i < attachInfoCount; i++) {
				int attachId = parseIntFromBytes(bodyBytes, startIndex, 1);
				// 硬件采用非标准的TLV格式，需要平台按照协议匹配tag对应的字节长度
				int attachLength = AttachParser.getLength(attachId);
				startIndex += 1;
				byte[] attachInfoByteArr = BitOperator.getByteRange(bodyBytes, startIndex, attachLength);
				startIndex += attachLength;
				AttachInfo attachInfo = new AttachInfo(attachId, attachLength, attachInfoByteArr);
				AttachParser.getFunction(attachId).apply(attachInfo, terminalStatus);
			}
			// 有vin码解析的情况单独缓存到ter.imei vin里
			Map<String, String> exDataMap = terminalStatus.getExDataMap();
			if (MapUtils.isNotEmpty(exDataMap) && Objects.nonNull(exDataMap.get(LocationEumDef.EXT_VIN))) {
				terminalService.updateTerVin(imei, exDataMap.get(LocationEumDef.EXT_VIN));
			}
			//状态数据发送网关数据解析模块
			mqProductService.sendStatusMsg(terminalStatus);
		} else if (PackageConstant.CMD_TER_BLUETOOTH_ID == subMsgId) {
			Terminal terminal = terminalService.getTypeByImei(imei);
			if (!MachineTypeEnum.BLUETOOTH_MACHINE_LIST.contains(terminal.getMachineTypeId())){
				return;
			}
			LocationMsg locationMsg = msgDecoder.bluetoothInfoDecoder(bodyBytes);
			locationMsg.setMachineTypdId(machineTypeId);
			locationMsg.setImei(imei);
			locationMsg.setPackageData(pkg);
			sendBluetoothPositionMsg(locationMsg);
		}
		//不用应答
	}

	@Override
	public void processSyncTimeMsg(PackageData pkg) throws Exception {
		//回复终端
		byte[] bs = msgEncoder.encodeSyncTimeRespMsg(pkg);
		sendResponseToClient(pkg.getSession(), bs);
	}

	@Override
	public void processPunchAlarmMsg(StatusMsg msg) throws Exception {
		String punchStatus = msg.getExDataMap().get(LocationEumDef.Ext_PUNCH_IN_OUT_STATUS);
		if (StringUtil.isBlank(punchStatus) || (!LocationEumDef.Ext_PUNCH_IN.equals(punchStatus) && !LocationEumDef.Ext_PUNCH_OUT.equals(punchStatus))) {
			log.warn("上下班打卡信息包不包含打卡信息:{}", JSONObject.toJSONString(msg, true));
			return;
		}
		TerminalStatus terStatus = new TerminalStatus();
		terStatus.setImei(msg.getImei());
		terStatus.setExDataMap(msg.getExDataMap());
		//状态数据发送网关数据解析模块
		mqProductService.sendStatusMsg(terStatus);
		byte[] bs = msgEncoder.encodePunchRespMsg(msg);
		log.debug("<<<<<<<<[上下班打卡回复内容],imei={},data={}", msg.getImei(), HexStringUtils.splitHexString(bs));
		sendResponseToClient(msg.getPkgData().getSession(), bs);
	}

	@Override
	public void processAlarmMsg(StatusMsg msg) throws Exception {
		if (msg.getAlarmSet() == null || msg.getAlarmSet().size() <= 0) {
			return;
		}
		String imei = msg.getImei();
		int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
		TerminalStatus terStatus = new TerminalStatus();
		terStatus.setImei(imei);
		terStatus.setAlarmSet(msg.getAlarmSet());

		//状态数据发送网关数据解析模块
		mqProductService.sendStatusMsg(terStatus);
		byte[] bs;
		if (MachineTypeEnum.G21L.equalByMachineId(machineTypeId)) {
			bs = msgEncoder.encodeServerCommonRespMsg(msg.getPkgData(), PackageConstant.CMD_ALARM_EX);
		} else {
			bs = msgEncoder.encodeServerCommonRespMsg(msg.getPkgData(), PackageConstant.CMD_ALARM);
		}
		sendResponseToClient(msg.getPkgData().getSession(), bs);
	}

}
