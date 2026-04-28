package com.swd.ljdw.protocol.protoJT794.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.common.MsgProcessServiceBase;
import com.swd.ljdw.protocol.constant.*;
import com.swd.ljdw.protocol.pojo.*;
import com.swd.ljdw.protocol.protoJT794.common.PacketConstant;
import com.swd.ljdw.protocol.protoJT794.common.ResponseConstant;
import com.swd.ljdw.protocol.protoJT794.entity.MsgHeader;
import com.swd.ljdw.protocol.protoJT794.entity.PackageData;
import com.swd.ljdw.protocol.protoJT794.entity.request.*;
import com.swd.ljdw.protocol.protoJT794.entity.response.RegisterReplyMsg;
import com.swd.ljdw.protocol.protoJT794.entity.response.ServerReplyMsg;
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
import org.springframework.util.ObjectUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.swd.ljdw.protocol.util.BitOperator.parseIntFromBytes;

@Slf4j
@Service("msgProcessServiceJT794")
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

        Session session = pkg.getSession();
        PlatformFlagContext.set(terminalService.getPlatformFlag(imei));
        if (!isTerminalExist(imei)) {
            log.warn("平台未添加imei=[{}]", imei);
            sessionManageService.delChannelById(session.getChannelId());
            return;
        }

        sessionManageService.addIMEI(session.getChannelId(), imei);
        boolean status = handleG480Status(imei);
        if (status){
            //log.info("激活队列:设备上报:{}:时间{}",imei,DateTimeUtil.getNowTime());
            updateTerminalStatus(imei);
            updateTerminalProtoName(imei, AttributeUtil.getProtocolName(session.getCtx()));
        }else {
            log.info("处于远程关机状态,imei={}", imei);
            terminalService.updateCmdSendQueue(imei);//绑定终端下发指令的队列
            terminalService.sendOfflineCmd(imei);//处理离线指令
        }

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
        } else if (PacketConstant.MSG_ID_TERMINAL_AUTHENTICATION == msgId) {
            //终端鉴权 ==> 平台通用应答
            log.info(">>>>>[终端鉴权],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                AuthenticationMsg authenticationMsg = new AuthenticationMsg();
                authenticationMsg.setPkgData(pkg);
                // authenticationMsg.setAuthCode(new String(pkg.getMsgBodyBytes(), PacketShare.STRING_GBK));
                authenticationMsg.setAuthCode(imei);
                processAuthMsg(authenticationMsg);
                log.debug("<<<<<[终端鉴权],imei={}", imei);
            } catch (Exception e) {
                log.error("<<<<<[终端鉴权]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PacketConstant.MSG_ID_TERMINAL_HEART_BEAT == msgId) {
            //终端心跳-消息体为空 ==> 平台通用应答
            log.info(">>>>>[终端心跳],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
                if (machineTypeId >= MachineTypeEnum.G12.getMachineTypeId() && machineTypeId <= MachineTypeEnum.G480P.getMachineTypeId()) {
                    StatusMsg statusMsg = msgDecoder.heartBeatToStatusMsg(pkg);
                    handleG480OnlineStatus(statusMsg.getImei());
                    processHeartBeatMsg(statusMsg);
                } else if(MachineTypeEnum.CX11.equalByMachineId(machineTypeId)
                        || MachineTypeEnum.IX106.equalByMachineId(machineTypeId)
                        || MachineTypeEnum.IX608.equalByMachineId(machineTypeId)
                        || MachineTypeEnum.IX609.equalByMachineId(machineTypeId)
                        || MachineTypeEnum.CX601.equalByMachineId(machineTypeId)
                        || MachineTypeEnum.iX103.equalByMachineId(machineTypeId)
                        || MachineTypeEnum.CX301.equalByMachineId(machineTypeId)
                        || MachineTypeEnum.CX306.equalByMachineId(machineTypeId)
                ) {
                    if(pkg.getMsgBodyBytes() != null){
                        processIX106HeartBeatMsg(pkg);
                    }else {
                        processHeartBeatMsg(pkg);
                    }
                }else {
                    processHeartBeatMsg(pkg);
                }
                log.debug("<<<<<[终端心跳],imei={}", imei);
            } catch (Exception e) {
                log.error("<<<<<[终端心跳]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }

        } else if (PacketConstant.FALSE_SHUTDOWN_MSG_ID_TERMINAL_HEART_BEAT == msgId) {
            //终端心跳-消息体为空 ==> 平台通用应答
            log.info(">>>>>[假关机心跳指令],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
                if (MachineTypeEnum.G480P.equalByMachineId(machineTypeId)
                        || MachineTypeEnum.G480D.equalByMachineId(machineTypeId)
                        || MachineTypeEnum.G480Q.equalByMachineId(machineTypeId)
                        || MachineTypeEnum.G480X.equalByMachineId(machineTypeId)
                        || MachineTypeEnum.G480Z.equalByMachineId(machineTypeId)) {
                    StatusMsg statusMsg = msgDecoder.falseShutdownHeartBeatToStatusMsg(pkg);
                    handleG480RemoteOn(statusMsg.getImei());
                    processHeartBeatMsg(statusMsg);
                } else {
                    processHeartBeatMsg(pkg);
                }
            } catch (Exception e) {
                log.error("<<<<<[假关机心跳指令]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PacketConstant.MSG_ID_TERMINAL_LOG_OUT == msgId) {
            //终端注销-消息体为空 ==> 平台通用应答
            log.info(">>>>>[终端注销],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                processLogoutMsg(pkg);
                log.debug("<<<<<[终端注销],imei={}", imei);
            } catch (Exception e) {
                log.error("<<<<<[终端注销]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PacketConstant.MSG_ID_TERMINAL_LOCATION_INFO_UPLOAD == msgId) {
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
        } else if (PacketConstant.POS_BAT_UP == msgId) {
            //位置信息批量上传汇报
            log.info(">>>>>[批量位置信息],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                LocationBatchMsg locationBatch = msgDecoder.toLocationInfoUploadBatchMsg(pkg);
                processLocationInfoBatchMsg(ctx, locationBatch);
            } catch (Exception e) {
                log.error("<<<<<[批量位置信息]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PacketConstant.MSG_ID_TERMINAL_COMMON_RESP == msgId) {
            //处理终端回复
            log.info(">>>>>[终端回复]-0x0001,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                TerminalReplyMsg msg = msgDecoder.toTerminalRespMsg(pkg);
                processCmdReplyMsg_01(msg);
                log.debug("<<<<<[终端回复]-0x0001,data={}", JSON.toJSONString(msg));
            } catch (Exception e) {
                log.error("<<<<<[终端回复]-0x0001 处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PacketConstant.CMD_SMS_RESP == msgId) {
            //处理终端回复 0x1300
            log.info(">>>>>[终端回复]-0x1300,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                TerminalReplyMsg msg = msgDecoder.toM3DTerminalRespMsg(pkg);
                processCmdReplyMsg(msg);
                log.debug("<<<<<[终端回复]-0x1300,data={}", JSON.toJSONString(msg));
            } catch (Exception e) {
                log.error("<<<<<[终端回复]-0x1300 处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        }  else if (PacketConstant.MSG_ID_TERMINAL_R12LC_COMMON_RESP == msgId) {
            //处理终端回复
            log.info(">>>>>[终端回复]-0x0304,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                TerminalReplyMsg msg = msgDecoder.toR12LCTerminalRespMsg(pkg);
                Terminal typeByImei = terminalService.getTypeByImei(imei);
                if (MachineTypeEnum.C8.equalByMachineId(typeByImei.getMachineTypeId())) {
                    int downFlowId = msg.getDownFlowId();
                    typeByImei.setImei(imei);
                    String controlName = redisService.get(RedisConstant.OrderControl + imei + "." + downFlowId);
                    checkSettingStatus(controlName,typeByImei,msg);
                }
                processCmdReplyMsg_R12LC(msg);
                log.debug("<<<<<[终端回复]-0x0304,data={}", JSON.toJSONString(msg));
            } catch (Exception e) {
                log.error("<<<<<[终端回复]-0x0304 处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PacketConstant.MSG_ID_TERMINAL_LOCATION_RESP == msgId){
            log.info(">>>>>[终端位置信息回复],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                TerminalReplyMsg msg = msgDecoder.toTerminalLocationRespMsg(pkg);
                msg.setMsgId(msgId);
                Terminal typeByImei = terminalService.getTypeByImei(imei);
                if (MachineTypeEnum.S28L.equalByMachineId(typeByImei.getMachineTypeId())){
                    LocationMsg locationMsg = msgDecoder.responseToLocationMsg(pkg);
                    locationMsg.setImei(imei);
                    locationMsg.setPkgData(pkg);
                    String respMsg = "Lat:#%s#,Lon:#%s#,Course:#%s#,Speed:#%s#,DataTime:#%s#";
                    respMsg = String.format(respMsg, locationMsg.getLatitude(), locationMsg.getLongitude(), locationMsg.getDirection(), locationMsg.getSpeed(), DateTimeUtil.getUTCTime(locationMsg.getLongTime()));
                    msg.setData(respMsg);
                    processLocationMsg(ctx, locationMsg);
                }
                processCmdLocationReplyMsg_G480(msg);
                log.debug("<<<<<[终端位置信息回复],data={}", JSON.toJSONString(msg));
            } catch (Exception e) {
                log.error("<<<<<[终端位置信息回复]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        }else if (PacketConstant.RESTING_CHARGE_UPDATE == msgId) {
            //M3D休眠电池电量更新 ==> 平台通用应答
            log.info(">>>>>[终端休眠电池电量更新],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                TerminalStatus msg = msgDecoder.toRestingChargeMsg(pkg);
                if (msg == null) {
                    log.debug("<<<<<[终端休眠电池电量更新信息,该类型设备无需解析],data={}", JSON.toJSONString(msg));
                    return;
                }
                // 回复终端，并发送MQ消息
                processRestingResponse(pkg, msg);
            } catch (Exception e) {
                log.error("<<<<<[终端休眠电池电量更新信息回复]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PacketConstant.TER_VOICE_UP == msgId) {
            //录音数据上传
            log.info(">>>>>[录音数据回传],imei=[{}]", imei);
            redisService.add(RedisConstant.VOICE_RECORDING_KEY + imei, RedisConstant.VOICE_RECORDING);
            try {
                VoiceMsg msg = msgDecoder.toTerminalVoiceMsg(pkg);
                processVoiceMsg(msg);
            } catch (Exception e) {
                log.error("<<<<<[录音数据回传]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PacketConstant.TER_VOICE_UP_G12 == msgId) {
            //录音数据上传
            log.info(">>>>>[录音数据回传],imei=[{}]", imei);
            redisService.add(RedisConstant.VOICE_RECORDING_KEY + imei, RedisConstant.VOICE_RECORDING);
            try {
                VoiceMsg msg = msgDecoder.toG12TerminalVoiceMsg(pkg);
                processG12VoiceMsg(msg);
            } catch (Exception e) {
                log.error("<<<<<[录音数据回传]处理错误,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PacketConstant.MSG_ID_TERMINAL_PARAM_QUERY_RESP == msgId) {
            log.info("[终端查询参数],imei={},package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                TerminalReplyMsg msg = msgDecoder.toParamRespMsg(pkg);
                processCmdReplyMsg(msg);
                log.debug("[终端查询参数]，data={}", JSON.toJSON(msg));
            } catch (Exception e) {
                log.error("<<<<<[终端查询参数]处理错误,imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                e.printStackTrace();
                throw new RuntimeException(e);
            }
        } else if (PacketConstant.MSG_ID_TERMINAL_STRING_RESP_07 == msgId) {
            try {
                if (isXyrTerminal(imei)) {
                    //处理终端文本指令回复 0x0701
                    log.info(">>>>>[XYR终端文本指令回复],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                    TerminalReplyMsg msg = msgDecoder.toTerminalRespMsg_XYR(pkg);
                    processCmdReplyMsg_XYR(imei, msg);
                    log.debug("<<<<<[XYR终端文本指令回复],data={}", JSON.toJSONString(msg));
                } else {
                    //处理终端回复 0x07
                    log.info(">>>>>[终端回复]-0x0701,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                    TerminalReplyMsg msg = msgDecoder.toTerminalRespMsg_07(pkg);
                    processCmdReplyMsg(msg);
                    log.debug("<<<<<[终端回复]-0x0701,data={}", JSON.toJSONString(msg));
                }
            } catch (Exception e) {
                log.error("<<<<<[终端回复]-0x0701,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PacketConstant.MSG_ID_TERMINAL_STRING_RESP_90 == msgId) {
            //处理终端回复 0x09
            log.info(">>>>>[终端回复]-0x0900,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                TerminalReplyMsg msg = msgDecoder.toTerminalRespMsg_90(pkg);
                processCmdReplyMsg(msg);
                log.debug("<<<<<[终端回复]-0x0900,data={}", JSON.toJSONString(msg));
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
        } else if (PacketConstant.TER_MULTIMEDIA_EVENT_INFORMATION_UPLOAD == msgId) {
            log.info(">>>>>[多媒体事件信息上传]-0x0800,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                processMultimediaEventInfo(pkg);
            } catch (Exception e) {
                log.error("<<<<<[多媒体事件信息上传]-0x0800,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PacketConstant.MSG_ID_TERMINAL_DEVICE_ATTRIBUTE == msgId) {
            log.info(">>>>>[查询终端属性应答]-0x0107,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                DeviceAttributeMsg deviceAttributeMsg = msgDecoder.toDeviceAttributeMsg(pkg);
                processDeviceAttributeInfo(pkg, deviceAttributeMsg);
            } catch (Exception e) {
                log.error("<<<<<[查询终端属性应答]处理异常-0x0107,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        }else if (PacketConstant.PARAMETER_INSTRUCTION == msgId){
            log.info(">>>>>[参数指令]-0x0FA0,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                ParameterInstructionMsg parameterInstructionMsg = msgDecoder.toDeviceParameterInstructionMsg(pkg);
                processParameterInstruction(parameterInstructionMsg);
            } catch (Exception e) {
                log.error("<<<<<[参数指令]处理异常-0x0107,imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }

        }else {
            log.error(">>>>>>[未知消息类型],imei=[{}],msgId=[{}],package=[{}]", imei, msgId, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
        }
    }

    private void processIX106HeartBeatMsg(PackageData pkg) throws Exception{
        byte[] msgBodyBytes = pkg.getMsgBodyBytes();
        // todo hzk 心跳包的电量解析？ 是否需要
        int power = parseIntFromBytes(msgBodyBytes, 0, 1);
        MsgHeader reqHeader = pkg.getMsgHeader();
        int flowId = pkg.getMsgHeader().getFlowId();
        ServerReplyMsg respMsgBody = new ServerReplyMsg(flowId, reqHeader.getMsgId(), ResponseConstant.SUCCESS);
        byte[] bs = msgEncoder.encodeServerCommonRespMsg(pkg, respMsgBody, flowId);
        sendClient(pkg.getSession(), bs);
    }

    // 发送休眠电池电量消息
    private void processRestingResponse(PackageData pkg, TerminalStatus msg) throws Exception {
        // 状态数据发送网关数据解析模块
        mQProducerService.sendStatusMsg(msg);

        // 回复终端
        MsgHeader reqHeader = pkg.getMsgHeader();
        int flowId = reqHeader.getFlowId();

        // 确认回复成功标识
        byte replyCode = ResponseConstant.SUCCESS;
        ServerReplyMsg respMsgBody = new ServerReplyMsg(flowId, reqHeader.getMsgId(), replyCode);
        byte[] bs = msgEncoder.encodeServerCommonRespMsg(pkg, respMsgBody, flowId);
        log.info("<<<<<[终端休眠电池电量更新信息回复],imei=[{}],package=[{}]", msg.getImei(), HexStringUtils.splitHexString(bs));
        sendClient(pkg.getSession(), bs);
    }

    private void checkSettingStatus(String controlName,Terminal typeByImei,TerminalReplyMsg msg) {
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
        // 特殊处理C8设防指令
        if (MachineTypeEnum.C8.equalByMachineId(typeByImei.getMachineTypeId())){
            fortify = PacketConstant.C8_FORTIFY_RBY.equals(controlName);
        }
        // 设防处理
        if (fortify){
            int result = msg.getResult();
            String data = msg.getData();
            if(result==0 || data.contains("OK")){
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
        if (MachineTypeEnum.C8.equalByMachineId(typeByImei.getMachineTypeId())){
            withdraw = PacketConstant.C8_WITHDRAW_A_GARRISON_RBY.equals(controlName);
        }
        if (withdraw){
            int result = msg.getResult();
            String data = msg.getData();
            if(result==0 || data.contains("OK")){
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

    private void processCmdReplyMsg_R12LC(TerminalReplyMsg msg) {
        String imei = PacketConstant.phoneToImei(msg.getPkgData().getMsgHeader().getTerminalPhone());
        String serNo = redisService.get(RedisConstant.Order + imei + "." + msg.getDownFlowId());
        if (StringUtil.isBlank(serNo)) {
            log.warn("终端回复已超时:{}", JSON.toJSONString(msg, true));
            return;
        }
        JSONObject data = new JSONObject();
        data.put("controlRet", TerControlConstant.CONTROL_RET_RSP_SUCC);
        data.put("controlRspData", StringUtil.isBlank(msg.getData()) ? "" : msg.getData());
        data.put("imei", imei);
        mQProducerService.sendCmdReplyMsg(data, serNo);
    }


    //处理状态队列信息
    private boolean handleG480Status(String imei) {
        int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
        if (MachineTypeEnum.G480P.equalByMachineId(machineTypeId)
                || MachineTypeEnum.G480D.equalByMachineId(machineTypeId)
                || MachineTypeEnum.G480Q.equalByMachineId(machineTypeId)
                || MachineTypeEnum.G480X.equalByMachineId(machineTypeId)
                || MachineTypeEnum.G480Z.equalByMachineId(machineTypeId)) {
            String remoteOfflineStatus = terminalService.getTerRemoteOfflineStatus(imei);
            log.debug("G480缓存远程关机状态，imei={}，remoteOfflineStatus={}", imei, remoteOfflineStatus);

            if (StringUtil.isNotBlank(remoteOfflineStatus) && RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_YES.equals(remoteOfflineStatus)) {
                log.debug("G480缓存处于远程关机状态，imei={}，remoteOfflineStatus={}", imei, remoteOfflineStatus);
                return false;
            }
        }


        return true;
    }


    /**
     * 更新立马上线
     */
    private void handleG480OnlineStatus(String imei) {
        int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
        //若工作模式与Redis的值不一致，更新Redis
        if (MachineTypeEnum.G480P.equalByMachineId(machineTypeId)
                || MachineTypeEnum.G480D.equalByMachineId(machineTypeId)
                || MachineTypeEnum.G480Q.equalByMachineId(machineTypeId)
                || MachineTypeEnum.G480X.equalByMachineId(machineTypeId)
                || MachineTypeEnum.G480Z.equalByMachineId(machineTypeId)) {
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


    //假离线心跳
    private void handleG480RemoteOn(String imei) {
        //若工作模式与Redis的值不一致，更新Redis

        String oldStatus = terminalService.getTerRemoteOfflineStatus(imei);
        //更新为远程关机，让设备离线
        if (StringUtil.isBlank(oldStatus) || RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_NO.equals(oldStatus)) {
            terminalService.updateTerRemoteOfflineStatus(imei, RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_YES);
            terminalService.delOnlineCacheByImei(imei);
        }

    }


    /**
     * 处理参数指令
     * @throws Exception
     */
    private void processParameterInstruction(ParameterInstructionMsg parameterInstructionMsg) throws Exception {
        LocationMsg locationMsg = new LocationMsg();
        locationMsg.setImei(parameterInstructionMsg.getImei());
        locationMsg.getExDataMap().put(LocationEumDef.Ext_Power_Percent,parameterInstructionMsg.getPower());
        locationMsg.getExDataMap().put(LocationEumDef.EXT_TERMINAL_CHARGING_STATUS,parameterInstructionMsg.getChargingStatus());
        locationMsg.setMovingStatus(parameterInstructionMsg.getMovingStatus());
        locationMsg.setMovingTime(parameterInstructionMsg.getMovingTime());
        sendStatusMsg(locationMsg);
        //回复终端
        MsgHeader reqHeader = parameterInstructionMsg.getPkgData().getMsgHeader();
        int flowId = reqHeader.getFlowId();
        byte replyCode = ResponseConstant.SUCCESS;
        ServerReplyMsg respMsgBody = new ServerReplyMsg(flowId, reqHeader.getMsgId(), replyCode);
        byte[] bs = msgEncoder.encodeServerCommonRespMsg(parameterInstructionMsg.getPkgData(), respMsgBody, flowId);
        log.info("<<<<<[参数指令],imei=[{}],package=[{}]", parameterInstructionMsg.getImei(), HexStringUtils.splitHexString(bs));
        sendClient(parameterInstructionMsg.getPkgData().getSession(), bs);
    }

    private void processDeviceAttributeInfo(PackageData pkg, DeviceAttributeMsg deviceAttributeMsg) throws Exception {
        //G480系列上报ICCID
        LocationMsg locationMsg = new LocationMsg();
        locationMsg.setImei(deviceAttributeMsg.getImei());
        locationMsg.setIccid(deviceAttributeMsg.getICCID());
        sendIccidMsg(locationMsg);
        //回复终端
        MsgHeader reqHeader = deviceAttributeMsg.getPkgData().getMsgHeader();
        int flowId = reqHeader.getFlowId();
        byte replyCode = ResponseConstant.SUCCESS;
        ServerReplyMsg respMsgBody = new ServerReplyMsg(flowId, reqHeader.getMsgId(), replyCode);
        byte[] bs = msgEncoder.encodeServerCommonRespMsg(deviceAttributeMsg.getPkgData(), respMsgBody, flowId);
        log.info("<<<<<[查询终端属性应答回复],imei=[{}],package=[{}]", deviceAttributeMsg.getImei(), HexStringUtils.splitHexString(bs));
        sendClient(deviceAttributeMsg.getPkgData().getSession(), bs);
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
            // R12L-C特殊处理，该标识用于consumer过滤定位，consumer
            if(MachineTypeEnum.R12LC.equalByMachineId(ter.getMachineTypeId())){
               log.info("设置登录标记imei：{}",imei);
               redisService.set(RedisConstant.LOGIN_SIGN_KEY,imei,RedisConstant.LOGIN_SIGN);
            }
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
        sendClient(msg.getPkgData().getSession(), bs);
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
    public void processHeartBeatMsg(StatusMsg msg) throws Exception {
        TerminalStatus terStatus = new TerminalStatus();
        terStatus.setImei(msg.getImei());
        terStatus.setExDataMap(msg.getExDataMap());
        //状态数据发送网关数据解析模块
        mQProducerService.sendStatusMsg(terStatus);
        MsgHeader reqHeader = msg.getPkgData().getMsgHeader();
        int flowId = msg.getPkgData().getMsgHeader().getFlowId();
        ServerReplyMsg respMsgBody = new ServerReplyMsg(flowId, reqHeader.getMsgId(), ResponseConstant.SUCCESS);
        byte[] bs = msgEncoder.encodeServerCommonRespMsg(msg.getPkgData(), respMsgBody, flowId);
        sendClient(msg.getPkgData().getSession(), bs);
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
        TerminalStatus terStatus = new TerminalStatus();
        String iccid = "";
        for (LocationMsg locationMsg : locationMsgList) {
            positionList.add(generatePosition(locationMsg));
            // 如果iccid存在且与当前不同，则更新
            if (StringUtil.isNotBlank(locationMsg.getIccid()) && !Objects.equals(iccid, locationMsg.getIccid())) {
                iccid = locationMsg.getIccid();
                terStatus.setImei(locationMsg.getImei());
                terStatus.setIccid(locationMsg.getIccid());
            }
        }
        //定位数据发送网关数据解析模块
        mQProducerService.sendBatchPositionMsg(positionList);
        // 如存在iccid，则发送状态信息
        if (StringUtil.isNotBlank(iccid)) {
            //扩展字段上报ICCID
            sendTerminalStatus(terStatus);
        }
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
        position.setOriginalTime(locationMsg.getOriginalTime());
        Integer locateType = locationMsg.getLocateType();
        position.setPointType(locateType);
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
            position.setHomeStatus(locationMsg.getHomeStatus());
        }
        //p2 不管gps，wifi定位都会有wifi信息
        position.setWifiInfoList(locationMsg.getWifiInfoList());
        position.setHomeStatus(locationMsg.getHomeStatus());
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

    private void sendTerminalStatus(TerminalStatus terStatus) {
        if (Objects.nonNull(terStatus)) {
            //状态数据发送网关数据解析模块
            mQProducerService.sendStatusMsg(terStatus);
        }
    }


    //发送状态队列
    private void sendStatusMsg(LocationMsg locationMsg) {
        TerminalStatus terStatus = new TerminalStatus();
        terStatus.setImei(locationMsg.getImei());
        terStatus.setExDataMap(locationMsg.getExDataMap());
        terStatus.setMovingStatus(locationMsg.getMovingStatus());
        terStatus.setMovingTime(locationMsg.getMovingTime());
        //状态数据发送网关数据解析模块
        mQProducerService.sendStatusMsg(terStatus);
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
                    || MachineTypeEnum.R12L.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.BD02A.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.BD02B.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.BD02.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.R16L.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.S718L.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.S708L.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.V8S.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.S21L.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.R12LS.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.S24L.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.S25L.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.S26L.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.P1.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.P3.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.I1.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.C8.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.M3D.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.i1.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.XMV8.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.CX11.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.P2.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.P5.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.IX106.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.IX608.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.IX609.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.CX601.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.iX103.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.CX306.equalByMachineId(ter.getMachineTypeId())
                    || MachineTypeEnum.CX301.equalByMachineId(ter.getMachineTypeId())
            ) {
                replyCode = ResponseConstant.WARNNING_MSG_ACK;
            }
        }
        ServerReplyMsg respMsgBody = new ServerReplyMsg(flowId, reqHeader.getMsgId(), replyCode);
        byte[] bs = msgEncoder.encodeServerCommonRespMsg(locationMsg.getPkgData(), respMsgBody, flowId);
        log.info("<<<<<[位置信息回复],imei=[{}],package=[{}]", locationMsg.getImei(), HexStringUtils.splitHexString(bs));
        sendClient(locationMsg.getPkgData().getSession(), bs);
    }

    @Override
    public void processVoiceMsg(VoiceMsg voiceMsg) throws Exception {
        MsgHeader header = voiceMsg.getPkgData().getMsgHeader();
        if (!header.isHasSubPackage()) {
            log.debug("录音全部十六进制内容=[{}]" + HexStringUtils.toHexString(BitOperator.concatAll(voiceMsg.getVoiceContent())));
            String uuid = StringUtil.getUUID();
            String key = RedisConstant.GATEWAY_VOICE + voiceMsg.getImei() + "." + uuid;
            redisService.addVoice(key, JSONObject.toJSONString(voiceMsg.getVoiceContent()), RedisConstant.GATEWAY_VOICE_TIMEOUT);

            Voice voice = new Voice();
            voice.setVoiceId(uuid);
            voice.setImei(voiceMsg.getImei());
            voice.setRecTime(DateTimeUtil.getUTCNowTime());
            voice.setState(0);
            mQProducerService.sendVoiceMsg(voice);
        } else {
            //如果数据顺序有异常，使用byte[][]二维数组处理录音内容
            String imei = voiceMsg.getImei();
            int subPkgSeq = header.getSubPackageSeq();
            Voice voiceCache = CacheData.voiceCache.get(imei);
            if (subPkgSeq == 1) {
                if (voiceCache != null) {
                    log.warn("录音数据首包，删除顺序异常内容=[{}]=", voiceCache);
                    CacheData.voiceCache.remove(imei);
                }
                voiceCache = new Voice();
                voiceCache.setImei(voiceMsg.getImei());
                voiceCache.setVoiceSeqId(subPkgSeq);
                voiceCache.setVoiceContent(voiceMsg.getVoiceContent());
                CacheData.voiceCache.put(imei, voiceCache);
            } else {
                if (subPkgSeq < voiceCache.getVoiceSeqId()) {
                    log.warn("录音ID=[{}],数据包顺序异常[{}]大于[{}]", voiceMsg.getImei(), subPkgSeq, voiceCache.getVoiceSeqId());
                }
                voiceCache.setVoiceSeqId(subPkgSeq);
                voiceCache.setVoiceContent(BitOperator.concatAll(voiceCache.getVoiceContent(), voiceMsg.getVoiceContent()));
            }

            //log.info("子包顺序=[{}],十六进制内容=[{}]", header.getSubPackageSeq(), HexStringUtils.toHexString(voiceMsg.getVoiceContent()));
            if (subPkgSeq == header.getTotalSubPackage()) {
                log.debug("录音全部十六进制内容=[{}]" + HexStringUtils.splitHexString(BitOperator.concatAll(voiceCache.getVoiceContent())));
                String uuid = StringUtil.getUUID();
                String key = RedisConstant.GATEWAY_VOICE + voiceMsg.getImei() + "." + uuid;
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

    public void processG12VoiceMsg(VoiceMsg voiceMsg) throws Exception {
        String imei = voiceMsg.getImei();
        int voiceId = voiceMsg.getVoiceId();
        String cacheKey = imei + "#" + voiceId;
        Voice voiceCache = CacheData.voiceCache.get(cacheKey);
        log.debug("子包顺序=[{}],十六进制内容=[{}]", voiceMsg.getVoiceSeqId(), HexStringUtils.toHexString(voiceMsg.getVoiceContent()));
        if (voiceMsg.getVoiceSeqId() == 1) {
            //首包处理
            if (!ObjectUtils.isEmpty(voiceCache)) {
                log.warn("录音数据首包，删除顺序异常内容=[{}]=", voiceCache);
                CacheData.voiceCache.remove(cacheKey);
            }
            Voice voice = new Voice();
            voice.setVoiceId(String.valueOf(voiceMsg.getVoiceId()));
            voice.setImei(voiceMsg.getImei());
            voice.setVoiceContent(voiceMsg.getVoiceContent());
            voice.setVoiceSeqId(voiceMsg.getVoiceSeqId());
            voice.setPackageCount(voiceMsg.getTotal());
            CacheData.voiceCache.put(cacheKey, voice);
        } else {
            //非首包处理
            if (voiceMsg.getVoiceSeqId() < voiceCache.getVoiceSeqId()) {
                log.warn("录音ID=[{}],数据包顺序异常[{}]大于[{}]", voiceMsg.getImei(), voiceMsg.getVoiceSeqId(), voiceCache.getVoiceSeqId());
            } else {
                voiceCache.setVoiceSeqId(voiceMsg.getVoiceSeqId());
                voiceCache.setVoiceContent(BitOperator.concatAll(voiceCache.getVoiceContent(), voiceMsg.getVoiceContent()));
            }
        }
        if (voiceMsg.getTotal() == voiceMsg.getVoiceSeqId()) {
            //发送MQ
            log.debug("录音全部十六进制内容=[{}]" + HexStringUtils.splitHexString(BitOperator.concatAll(voiceCache.getVoiceContent())));
            String uuid = StringUtil.getUUID();
            String redisKey = RedisConstant.GATEWAY_VOICE + voiceMsg.getImei() + "." + uuid;
            redisService.addVoice(redisKey, JSONObject.toJSONString(voiceCache.getVoiceContent()), RedisConstant.GATEWAY_VOICE_TIMEOUT);
            Voice voice = new Voice();
            voice.setVoiceId(uuid);
            voice.setImei(voiceCache.getImei());
            voice.setRecTime(DateTimeUtil.getUTCNowTime());
            voice.setState(0);
            voice.setVoiceIdentification(1);
            voice.setVoiceQuality(0);
            mQProducerService.sendVoiceMsg(voice);
            CacheData.voiceCache.remove(cacheKey);
        }
        //回复终端
        byte[] bs = msgEncoder.encodeG12ServerVoiceRespMsg(voiceMsg.getPkgData(), voiceMsg.getVoiceSeqId(), voiceMsg.getVoiceId());
        sendClient(voiceMsg.getPkgData().getSession(), bs);
    }

    @Override
    protected void doProcessCmdDown(TerControl terControl, MqMsg mqMsg) throws Exception {

        if (!handleG480Status(terControl.getImei()) && !TerControlCmd.REMOTE_ON.equals(terControl.getControlName()) && !TerControlCmd.REMOTE_ON_S16L.equals(terControl.getControlName())) {
            log.info(">>>>>>>>[下发指令]设备处于远程关机状态，下发的指令不是“远程开机”，丢弃该指令，imei={},controlName={}", terControl.getImei(), terControl.getControlName());
            return;
        }

        /**获取设备的型号*/
        String imei = terControl.getImei();
        log.debug(">>>>>>>>[下发指令]，imei={}", terControl.getImei());
        int machineTypeId = terminalService.getTypeByImei(imei).getMachineTypeId();
        Long downFlowId = redisService.increOne(RedisConstant.SerNo + imei);

        if (MachineTypeEnum.S28L.equalByMachineId(machineTypeId)){
            redisService.add(RedisConstant.OrderControl+imei+"."+downFlowId, terControl.getControlName(), RedisConstant.DownFlowIdSec);
            byte[] msg  = msgEncoder.encodeS28LControlMsg(terControl, downFlowId.intValue());
            sendCmdDown(terControl, mqMsg, downFlowId, msg);
            log.debug("<<<<<<<<[下发指令],imei={},data={}", imei, HexStringUtils.splitHexString(msg));

            redisService.add(RedisConstant.ORDER_DELAY_SER_NO + imei, mqMsg.getSerNo(), RedisConstant.DownFlowIdSec);
            log.debug("<<<<<<<<[指令下发],imei={},terControl={},mqMsg={},缓存记录值={}", imei, JSONObject.toJSONString(terControl), JSONObject.toJSONString(mqMsg), redisService.get(RedisConstant.ORDER_DELAY_SER_NO + imei));
            return;
        }

        if (MachineTypeEnum.R12LC.equalByMachineId(machineTypeId)
                || MachineTypeEnum.R12LS.equalByMachineId(machineTypeId)
                || MachineTypeEnum.C8.equalByMachineId(machineTypeId)){
            redisService.add(RedisConstant.OrderControl+imei+"."+downFlowId, terControl.getControlName(), RedisConstant.DownFlowIdSec);
            byte[] msg  = msgEncoder.encodeR12LCControlMsg(terControl, downFlowId.intValue());
            //byte[] msg = msgEncoder.encodeTerControlMsg(terControl, downFlowId.intValue());
            sendCmdDown(terControl, mqMsg, downFlowId, msg);
            log.debug("<<<<<<<<[下发指令],imei={},data={}", imei, HexStringUtils.splitHexString(msg));

            redisService.add(RedisConstant.ORDER_DELAY_SER_NO + imei, mqMsg.getSerNo(), RedisConstant.DownFlowIdSec);
            log.debug("<<<<<<<<[指令下发],imei={},terControl={},mqMsg={},缓存记录值={}", imei, JSONObject.toJSONString(terControl), JSONObject.toJSONString(mqMsg), redisService.get(RedisConstant.ORDER_DELAY_SER_NO + imei));
            return;
        }

        if (
                MachineTypeEnum.S08L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.W18LU.equalByMachineId(machineTypeId)
        ){
            byte[] msg = msgEncoder.encodeTerControlMsg(terControl, downFlowId.intValue());
            sendCmdDown(terControl, mqMsg, downFlowId, msg);
            log.debug("<<<<<<<<[下发指令],imei={},data={}", imei, HexStringUtils.splitHexString(msg));

            redisService.add(RedisConstant.ORDER_DELAY_SER_NO + imei, mqMsg.getSerNo(), RedisConstant.DownFlowIdSec);
            log.debug("<<<<<<<<[指令下发],imei={},terControl={},mqMsg={},缓存记录值={}", imei, JSONObject.toJSONString(terControl), JSONObject.toJSONString(mqMsg), redisService.get(RedisConstant.ORDER_DELAY_SER_NO + imei));
            return;
        }

        if (MachineTypeEnum.S19.equalByMachineId(machineTypeId)) { //S19设备下发指令做兼容处理
            byte[] msg = msgEncoder.encodeTerControlSpecilMsg(terControl, downFlowId.intValue());
            sendCmdDown(terControl, mqMsg, downFlowId, msg);
            log.debug("<<<<<<<<[下发指令],imei={},data={}", imei, HexStringUtils.splitHexString(msg));

            if (terControl.getControlName().startsWith(TerControlCmd.TIMER_CLOCK_WAKE) || terControl.getControlName().startsWith(TerControlCmd.TIMER_INTERVAL_UPLOAD)) {
                log.debug(">>>>>>>>[下发副指令]，imei={}", terControl.getImei());
                //闹钟模式或者定时定位模式需要同时下发此指令
                MqMsg mqMsg_ex = new MqMsg();
                mqMsg_ex.setSerNo(StringUtil.getUUID());
                Long downFlowId_ex = redisService.increOne(RedisConstant.SerNo + imei);
                sendCmdDown(terControl, mqMsg_ex, downFlowId_ex, PacketConstant.COMMON_DATA, false);
                log.debug("<<<<<<<<[下发副指令],imei={},data={}", imei, HexStringUtils.splitHexString(msg));
            }
            return;
        }

        if (MachineTypeEnum.S15L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.W15L.equalByMachineId(machineTypeId)) {
            byte[] msg;
            if (terControl.getControlName().contains(TerControlCmd.CMD_VOICE)) {
                if ( MachineTypeEnum.W15L.equalByMachineId(machineTypeId)){
                    msg = msgEncoder.encodeServerW15LVoiceRespMsg(terControl, downFlowId.intValue());
                }else {
                    msg = msgEncoder.encodeServerVoiceRespMsg(terControl, downFlowId.intValue());
                }
            } else {
                msg = msgEncoder.encodeTerControlMsg(terControl, downFlowId.intValue());
            }

            sendCmdDown(terControl, mqMsg, downFlowId, msg);
            log.debug("<<<<<<<<[下发指令],imei={},data={}", imei, HexStringUtils.splitHexString(msg));

            if (TerControlCmd.CHECK_VERSION.equals(terControl.getControlName())) {
                redisService.add(RedisConstant.ORDER_DELAY_SER_NO + imei, mqMsg.getSerNo(), RedisConstant.DownFlowIdSec);
                log.debug("<<<<<<<<[指令下发],imei={},terControl={},mqMsg={},缓存记录值={}", imei, JSONObject.toJSONString(terControl), JSONObject.toJSONString(mqMsg), redisService.get(RedisConstant.ORDER_DELAY_SER_NO + imei));
            }
            return;
        }

        if (machineTypeId >= MachineTypeEnum.G12.getMachineTypeId() && machineTypeId <= MachineTypeEnum.G480P.getMachineTypeId()) {
            byte[] msg;
            if (terControl.getControlName().contains(TerControlCmd.CMD_VOICE_G12)) {
                msg = msgEncoder.encodeG12ServerVoiceReqMsg(terControl, downFlowId.intValue());
            } else {
                msg = msgEncoder.encodeTerControlMsg(terControl, downFlowId.intValue());
            }

            sendCmdDown(terControl, mqMsg, downFlowId, msg);
            log.debug("<<<<<<<<[下发指令],imei={},data={}", imei, HexStringUtils.splitHexString(msg));

            if (TerControlCmd.CHECK_VERSION.equals(terControl.getControlName())) {
                redisService.add(RedisConstant.ORDER_DELAY_SER_NO + imei, mqMsg.getSerNo(), RedisConstant.DownFlowIdSec);
                log.debug("<<<<<<<<[指令下发],imei={},terControl={},mqMsg={},缓存记录值={}", imei, JSONObject.toJSONString(terControl), JSONObject.toJSONString(mqMsg), redisService.get(RedisConstant.ORDER_DELAY_SER_NO + imei));
            }else if (TerControlCmd.LJDW_CONTROL.equals(terControl.getControlName())){
                redisService.add(RedisConstant.ORDER_DELAY_SER_NO + imei, mqMsg.getSerNo(), RedisConstant.DownFlowIdSec);
                log.debug("<<<<<<<<[指令下发],imei={},terControl={},mqMsg={},缓存记录值={}", imei, JSONObject.toJSONString(terControl), JSONObject.toJSONString(mqMsg), redisService.get(RedisConstant.ORDER_DELAY_SER_NO + imei));
            }
            return;
        }


        if((MachineTypeEnum.IX106.equalByMachineId(machineTypeId) ||
                 MachineTypeEnum.IX608.equalByMachineId(machineTypeId)
                || MachineTypeEnum.IX609.equalByMachineId(machineTypeId))
                && terControl.getControlName().startsWith(TerControlCmd.PHONE_BOOK)){
            terControl = getPhoneBookControl(terControl);
            if(terControl == null){
                log.error("<<<<<<<<[指令下发]下发设置电话簿指令 为空");
                return;
            }
            log.info("<<<<<<<<[指令下发]下发设置电话簿指令 ，转义:{}", JSONObject.toJSONString(terControl));
        }

        // 将控制指令编码成二进制字节数组
        byte[] msg = msgEncoder.encodeTerControlMsg(terControl, downFlowId.intValue());
        // 下发指令
        sendCmdDown(terControl, mqMsg, downFlowId, msg);
        log.debug("<<<<<<<<[下发指令],imei={},data={}", imei, HexStringUtils.splitHexString(msg));

        if ((MachineTypeEnum.S105L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.R12L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.BD02A.equalByMachineId(machineTypeId)
                || MachineTypeEnum.BD02B.equalByMachineId(machineTypeId)
                || MachineTypeEnum.BD02.equalByMachineId(machineTypeId)
                || MachineTypeEnum.R12LS.equalByMachineId(machineTypeId)
                || MachineTypeEnum.C8.equalByMachineId(machineTypeId))
        ||MachineTypeEnum.XMV8.equalByMachineId(machineTypeId)) {
            redisService.add(RedisConstant.ORDER_DELAY_SER_NO + imei, mqMsg.getSerNo(), RedisConstant.DownFlowIdSec);
            log.debug("<<<<<<<<[指令下发],imei={},terControl={},mqMsg={},缓存记录值={}", imei, JSONObject.toJSONString(terControl), JSONObject.toJSONString(mqMsg), redisService.get(RedisConstant.ORDER_DELAY_SER_NO + imei));
        }

        if (MachineTypeEnum.S706L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.V8S.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S718L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S708L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S21L.equalByMachineId(machineTypeId)   //新增S21L
                || MachineTypeEnum.M3D.equalByMachineId(machineTypeId)   //新增M3D
                || MachineTypeEnum.R16L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S716L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S24L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S25L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S26L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.R12LC.equalByMachineId(machineTypeId)
                || MachineTypeEnum.P1.equalByMachineId(machineTypeId)
                || MachineTypeEnum.P3.equalByMachineId(machineTypeId)
                || MachineTypeEnum.I1.equalByMachineId(machineTypeId)
                || MachineTypeEnum.i1.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CX11.equalByMachineId(machineTypeId)
                || MachineTypeEnum.P2.equalByMachineId(machineTypeId)
                || MachineTypeEnum.P5.equalByMachineId(machineTypeId)
                || MachineTypeEnum.IX106.equalByMachineId(machineTypeId)
                || MachineTypeEnum.IX608.equalByMachineId(machineTypeId)
                || MachineTypeEnum.IX609.equalByMachineId(machineTypeId)
                || MachineTypeEnum.iX103.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CX601.equalByMachineId(machineTypeId)
                || MachineTypeEnum.MH40.equalByMachineId(machineTypeId)
                || MachineTypeEnum.MH100.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CX306.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CX301.equalByMachineId(machineTypeId)
        ) {
            redisService.add(RedisConstant.ORDER_DELAY_SER_NO + imei, mqMsg.getSerNo(), RedisConstant.DownFlowIdSec);
            log.debug("<<<<<<<<[指令下发],imei={},terControl={},mqMsg={},缓存记录值={}", imei, JSONObject.toJSONString(terControl), JSONObject.toJSONString(mqMsg), redisService.get(RedisConstant.ORDER_DELAY_SER_NO + imei));
        }

        if (MachineTypeEnum.V6.equalByMachineId(machineTypeId)
                || MachineTypeEnum.V6S.equalByMachineId(machineTypeId)
                || MachineTypeEnum.V7.equalByMachineId(machineTypeId)
                || MachineTypeEnum.V7PRO.equalByMachineId(machineTypeId)
                || MachineTypeEnum.V8.equalByMachineId(machineTypeId)
                || MachineTypeEnum.V8PRO.equalByMachineId(machineTypeId)){
            redisService.add(RedisConstant.ORDER_DELAY_SER_NO + imei, mqMsg.getSerNo(), RedisConstant.DownFlowIdSec);
            log.debug("<<<<<<<<[指令下发],imei={},terControl={},mqMsg={},缓存记录值={}", imei, JSONObject.toJSONString(terControl), JSONObject.toJSONString(mqMsg), redisService.get(RedisConstant.ORDER_DELAY_SER_NO + imei));
        }

        if (MachineTypeEnum.XYR_JT808_2013_LIST.contains(machineTypeId)) {
            // 30s超时
            redisService.add(RedisConstant.ORDER_DELAY_SER_NO + imei, mqMsg.getSerNo(), RedisConstant.DownFlowIdSec30);
            log.debug("<<<<<<<<[指令下发],imei={},terControl={},mqMsg={},缓存记录值={}", imei, JSONObject.toJSONString(terControl), JSONObject.toJSONString(mqMsg), redisService.get(RedisConstant.ORDER_DELAY_SER_NO + imei));
        }

        if (MachineTypeEnum.XYR_JT808_2013_LIST.contains(machineTypeId)) {
            // 30s超时
            redisService.add(RedisConstant.ORDER_DELAY_SER_NO + imei, mqMsg.getSerNo(), RedisConstant.DownFlowIdSec30);
            log.debug("<<<<<<<<[指令下发],imei={},terControl={},mqMsg={},缓存记录值={}", imei, JSONObject.toJSONString(terControl), JSONObject.toJSONString(mqMsg), redisService.get(RedisConstant.ORDER_DELAY_SER_NO + imei));
        }

    }

    /**
     * sosNum,2,13188880001,13188880008,李2大爷,张Z老舅#
     * 实际发送给设备时，把名称(utf8)转成hex
     * @param terControl
     * @return
     */
    private TerControl getPhoneBookControl(TerControl terControl) {
        log.info("<<<<<<<<[指令下发]下发设置电话簿指令 ，原始:{}", JSONObject.toJSONString(terControl));
        String controlName = terControl.getControlName();
        // 只处理 sosNum,N 且 N>0 的情况，sosNum,0 或非 sosNum, 不处理
        if (controlName == null || !controlName.startsWith("sosNum,")) {
            return terControl;
        }
        String trimControl = controlName.endsWith("#") ? controlName.substring(0, controlName.length() - 1) : controlName;
        String[] parts = trimControl.split(",");
        if (parts.length < 2) {
            log.error("电话簿指令格式不正确: {}", controlName);
            return null;
        }
        int num;
        try {
            num = Integer.parseInt(parts[1]);
        } catch (Exception e) {
            log.error("电话簿指令格式不正确: {}", controlName);
            return null;
        }
        if (num == 0) {
            // sosNum,0 关闭，不转义
            return terControl;
        }
        if (parts.length != 2 + num + num) {
            log.error("电话簿指令格式不正确: {}", controlName);
            return null;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 2 + num; i++) {
            if (i > 0){
                sb.append(",");
            }
            sb.append(parts[i]);
        }
        for (int i = 2 + num; i < 2 + num + num; i++) {
            sb.append(",");
            String name = parts[i];
            try {
                byte[] bytes = name.getBytes("UTF-8");
                for (byte b : bytes){
                    sb.append(String.format("%02X", b));
                }
            } catch (Exception e) {
                sb.append(name);
            }
        }
        sb.append("#");
        terControl.setControlName(sb.toString());
        return terControl;
    }

    @Override
    public void processCmdReplyMsg(TerminalReplyMsg msg) throws Exception {
        String imei = PacketConstant.phoneToImei(msg.getPkgData().getMsgHeader().getTerminalPhone());
        Terminal ter = terminalService.getTypeByImei(imei);
        Integer machineTypeId = ter.getMachineTypeId();
        String serNo;
        if (MachineTypeEnum.V8S.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S718L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S708L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S21L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S24L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S25L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S26L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.S08L.equalByMachineId(machineTypeId)
                || MachineTypeEnum.W18LU.equalByMachineId(machineTypeId)
                || MachineTypeEnum.P1.equalByMachineId(machineTypeId)
                || MachineTypeEnum.P3.equalByMachineId(machineTypeId)
                || MachineTypeEnum.I1.equalByMachineId(machineTypeId)
                || MachineTypeEnum.i1.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CX11.equalByMachineId(machineTypeId)
                || MachineTypeEnum.XMV8.equalByMachineId(machineTypeId)
                || MachineTypeEnum.P2.equalByMachineId(machineTypeId)
                || MachineTypeEnum.P5.equalByMachineId(machineTypeId)
                || MachineTypeEnum.IX106.equalByMachineId(machineTypeId)
                || MachineTypeEnum.IX608.equalByMachineId(machineTypeId)
                || MachineTypeEnum.IX609.equalByMachineId(machineTypeId)
                || MachineTypeEnum.iX103.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CX601.equalByMachineId(machineTypeId)
                || MachineTypeEnum.MH40.equalByMachineId(machineTypeId)
                || MachineTypeEnum.MH100.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CX306.equalByMachineId(machineTypeId)
                || MachineTypeEnum.CX301.equalByMachineId(machineTypeId)
        ) {

            serNo = redisService.get(RedisConstant.ORDER_DELAY_SER_NO + imei);
        } else {
            serNo = redisService.get(RedisConstant.Order + imei + "." + msg.getDownFlowId());
        }
        if (StringUtil.isBlank(serNo)) {
            log.warn("终端回复已超时:{}", JSON.toJSONString(msg, true));
            return;
        }

        JSONObject data = new JSONObject();
        data.put("controlRet", TerControlConstant.CONTROL_RET_RSP_FAIL);
        if (TerControlConstant.TER_RESULT_OK == msg.getResult() || TerControlConstant.CONTROL_RET_RSP_SUCC == msg.getResult()) {
            data.put("controlRet", TerControlConstant.CONTROL_RET_RSP_SUCC);
        }
        data.put("controlRspData", StringUtil.isBlank(msg.getData()) ? "" : msg.getData());
        data.put("imei", imei);

        mQProducerService.sendCmdReplyMsg(data, serNo);
    }

    @Override
    public void processCmdReplyMsg_01(TerminalReplyMsg msg) throws Exception {
        String imei = PacketConstant.phoneToImei(msg.getPkgData().getMsgHeader().getTerminalPhone());
        String serNo = redisService.get(RedisConstant.Order + imei + "." + msg.getDownFlowId());
        if (StringUtil.isBlank(serNo)) {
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
                || MachineTypeEnum.BD02A.equalByMachineId(ter.getMachineTypeId())
                || MachineTypeEnum.BD02B.equalByMachineId(ter.getMachineTypeId())
                || MachineTypeEnum.BD02.equalByMachineId(ter.getMachineTypeId())
                || MachineTypeEnum.R16L.equalByMachineId(ter.getMachineTypeId())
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
        if (TerControlConstant.TER_RESULT_OK == msg.getResult()) {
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
        //以下型号需要回复通用应答
        if (MachineTypeEnum.G430.equalByMachineId(ter.getMachineTypeId())
                || MachineTypeEnum.G440.equalByMachineId(ter.getMachineTypeId())
                || MachineTypeEnum.G710.equalByMachineId(ter.getMachineTypeId())
                || MachineTypeEnum.G611.equalByMachineId(ter.getMachineTypeId())
                || MachineTypeEnum.G511.equalByMachineId(ter.getMachineTypeId())
                || MachineTypeEnum.PD11.equalByMachineId(ter.getMachineTypeId())
                || MachineTypeEnum.CX11.equalByMachineId(ter.getMachineTypeId())
                || MachineTypeEnum.IX106.equalByMachineId(ter.getMachineTypeId())
                || MachineTypeEnum.IX608.equalByMachineId(ter.getMachineTypeId())
                || MachineTypeEnum.IX609.equalByMachineId(ter.getMachineTypeId())
                || MachineTypeEnum.iX103.equalByMachineId(ter.getMachineTypeId())
                || MachineTypeEnum.CX601.equalByMachineId(ter.getMachineTypeId())
                || MachineTypeEnum.MH40.equalByMachineId(ter.getMachineTypeId())
                || MachineTypeEnum.MH100.equalByMachineId(ter.getMachineTypeId())
                || MachineTypeEnum.CX306.equalByMachineId(ter.getMachineTypeId())
                || MachineTypeEnum.CX301.equalByMachineId(ter.getMachineTypeId())
        ) {
            ServerReplyMsg respMsgBody = new ServerReplyMsg();
            MsgHeader header = msg.getPkgData().getMsgHeader();
            int flowId = header.getFlowId();
            respMsgBody.setReplyCode(ResponseConstant.SUCCESS);
            respMsgBody.setReplyFlowId(header.getFlowId());
            respMsgBody.setReplyId(header.getMsgId());
            byte[] bs = msgEncoder.encodeServerCommonRespMsg(msg.getPkgData(), respMsgBody, flowId);
            log.info("<<<<<[0x6006主动上报消息回复],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(bs));
            sendClient(msg.getPkgData().getSession(), bs);
        }

        if (!MachineTypeEnum.S15L.equalByMachineId(ter.getMachineTypeId())
                && !MachineTypeEnum.W15L.equalByMachineId(ter.getMachineTypeId())
                && !MachineTypeEnum.S105L.equalByMachineId(ter.getMachineTypeId())
                && !MachineTypeEnum.R12L.equalByMachineId(ter.getMachineTypeId())
                && !MachineTypeEnum.BD02A.equalByMachineId(ter.getMachineTypeId())
                && !MachineTypeEnum.BD02B.equalByMachineId(ter.getMachineTypeId())
                && !MachineTypeEnum.BD02.equalByMachineId(ter.getMachineTypeId())
                && !MachineTypeEnum.R16L.equalByMachineId(ter.getMachineTypeId())
                && !MachineTypeEnum.R12LS.equalByMachineId(ter.getMachineTypeId())
                && !MachineTypeEnum.S706L.equalByMachineId(ter.getMachineTypeId())
                && !MachineTypeEnum.S716L.equalByMachineId(ter.getMachineTypeId())
                && !MachineTypeEnum.C8.equalByMachineId(ter.getMachineTypeId())
                && !MachineTypeEnum.V6.equalByMachineId(ter.getMachineTypeId())
                && !MachineTypeEnum.V6S.equalByMachineId(ter.getMachineTypeId())
                && !MachineTypeEnum.V7.equalByMachineId(ter.getMachineTypeId())
                && !MachineTypeEnum.V7PRO.equalByMachineId(ter.getMachineTypeId())
                && !MachineTypeEnum.V8.equalByMachineId(ter.getMachineTypeId())
                && !MachineTypeEnum.V8PRO.equalByMachineId(ter.getMachineTypeId())
                && !MachineTypeEnum.CX11.equalByMachineId(ter.getMachineTypeId())
                && !MachineTypeEnum.IX106.equalByMachineId(ter.getMachineTypeId())
                && !MachineTypeEnum.IX608.equalByMachineId(ter.getMachineTypeId())
                && !MachineTypeEnum.IX609.equalByMachineId(ter.getMachineTypeId())
                && !MachineTypeEnum.iX103.equalByMachineId(ter.getMachineTypeId())
                && !MachineTypeEnum.CX601.equalByMachineId(ter.getMachineTypeId())
                && !MachineTypeEnum.MH40.equalByMachineId(ter.getMachineTypeId())
                && !MachineTypeEnum.MH100.equalByMachineId(ter.getMachineTypeId())
                && !MachineTypeEnum.CX306.equalByMachineId(ter.getMachineTypeId())
                && !MachineTypeEnum.CX301.equalByMachineId(ter.getMachineTypeId())
        ) {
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

    @Override
    public void processCmdLocationReplyMsg_G480(TerminalReplyMsg msg) throws Exception {
        String imei = PacketConstant.phoneToImei(msg.getPkgData().getMsgHeader().getTerminalPhone());
        String serNo = redisService.get(RedisConstant.ORDER_DELAY_SER_NO + imei);
        if (StringUtil.isBlank(serNo)) {
            log.warn("终端回复已超时:{}", JSON.toJSONString(msg, true));
            return;
        }

        JSONObject data = new JSONObject();
        data.put("controlRet", TerControlConstant.CONTROL_RET_RSP_FAIL);
        if (TerControlConstant.TER_RESULT_OK == msg.getResult()) {
            data.put("controlRet", TerControlConstant.CONTROL_RET_RSP_SUCC);
        }

        String controlRspData = msg.getData();
        if (StringUtil.isBlank(controlRspData)){
            data.put("controlRspData", "");
        }else {
            data.put("controlRspData", controlRspData);
        }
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
