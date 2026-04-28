package com.swd.ljdw.protocol.protoC26.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.common.MsgProcessServiceBase;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.PositionStatus;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.constant.TerControlConstant;
import com.swd.ljdw.protocol.pojo.*;
import com.swd.ljdw.protocol.protoC26.common.PacketConstant;
import com.swd.ljdw.protocol.protoC26.entity.MsgHeader;
import com.swd.ljdw.protocol.protoC26.entity.PackageData;
import com.swd.ljdw.protocol.protoC26.entity.request.LocationMsg;
import com.swd.ljdw.protocol.protoC26.entity.request.LoginMsg;
import com.swd.ljdw.protocol.protoC26.entity.request.StatusMsg;
import com.swd.ljdw.protocol.protoC26.entity.request.TerminalReplyMsg;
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
@Service("msgProcessServiceC26")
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
    private RedisService redisServie;
    @Autowired
    private TerminalService terminalService;

    @Override
    public void processPackageData(PackageData pkg) {
        MsgHeader header = pkg.getMsgHeader();
        int msgId = header.getMsgId();
        int flowId = header.getFlowId();
        Session session = pkg.getSession();
        String imei = session.getImei();
        //首次连接，登录包的session中无imei
        if (PacketConstant.CMD_LOGIN != msgId) {
            if (StringUtil.isBlank(imei)) {
                log.warn("非登录包，imei为空");
                return;
            }
            PlatformFlagContext.set(terminalService.getPlatformFlag(imei));
            if (!isTerminalExist(imei)) {
                log.warn("平台未添加imei={}", imei);
                sessionManageService.delChannelById(session.getChannelId());
                return;
            }
            //log.info("激活队列:设备上报:{}:时间{}",imei,DateTimeUtil.getNowTime());
            updateTerminalStatus(imei);
        }
        if (PacketConstant.CMD_LOGIN == msgId) {
            //0x01 登录数据
            log.info(">>>>>>>>>[终端登录],imei={},orgin={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));

            try {
                LoginMsg msg = msgDecoder.toLoginMsg(pkg);
                //登录包中获取imei处理session。单独进行状态更新
                imei = msg.getImei();
                PlatformFlagContext.set(terminalService.getPlatformFlag(imei));
                if (!isTerminalExist(imei)) {
                    log.warn("平台未添加imei={}", imei);
                    sessionManageService.delChannelById(session.getChannelId());
                    return;
                }
                session.setImei(imei);
                sessionManageService.addIMEI(session.getChannelId(), imei);
                //log.info("激活队列:设备上报:{}:时间{}",imei,DateTimeUtil.getNowTime());
                updateTerminalStatus(imei);
                updateTerminalProtoName(imei, AttributeUtil.getProtocolName(session.getCtx()));
                //登录包需要回复设备>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>
                processLoginMsg(msg);
                log.debug("<<<<<<[终端登录]，imei={},flowId={},loginMsg={},orgin={}", imei, flowId, JSONObject.toJSONString(msg), HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            } catch (Exception e) {
                log.error("<<<<<<[终端登录]处理错误,imei={},msgId={},package={}", imei, Integer.toHexString(msgId), HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PacketConstant.CMD_POS == msgId) {
            //0x02 定位数据包
            log.info(">>>>>>>[位置信息],imei={},flowId={},orgin={}", imei, flowId, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                LocationMsg locationMsg = msgDecoder.statusToLocationMsg(pkg);
                locationMsg.setImei(imei);
                locationMsg.setPackageData(pkg);
                processLocationMsg(locationMsg);
                log.debug("<<<<<<<[位置信息],data={},orgin={}", JSON.toJSONString(locationMsg), HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            } catch (Exception e) {
                log.error("<<<<<<<<<[位置信息]处理错误,imei={},msgId={},package={}", imei, Integer.toHexString(msgId), HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }

        } else if (PacketConstant.CMD_HEART_BEAT_EX == msgId) {
            //0x07  心跳包数据 状态信息
            log.info(">>>>>>>>[终端心跳],imei={},flowId={},orgin={}", imei, flowId, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                StatusMsg statusMsg = msgDecoder.heartBeatToStatusMsg(pkg);
                processHeartBeatMsg(statusMsg);
                log.debug("<<<<<<<<<[终端心跳],imei={},flowId={}", imei, flowId);
            } catch (Exception e) {
                log.error("<<<<<<<[终端心跳]处理错误,imei={}, flowId={}, package={}", imei, flowId, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PacketConstant.CMD_ORDER == msgId) {
            //0x80指令回复 回复终端
            log.info(">>>>>>>>>>[终端回复]-0x80,imei={},flowId={},orgin={}", imei, flowId, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                TerminalReplyMsg msg = msgDecoder.toTerminalReplyMsg(pkg);
                msg.setImei(imei);
                processCmdReplyMsg(msg);
                log.debug("<<<<<<<<[终端回复],data={}", JSON.toJSONString(msg));
            } catch (Exception e) {
                log.error("<<<<<<[终端回复]处理错误,imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else {
            log.debug("未知指令imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
        }

    }

    @Override
    public void processLoginMsg(LoginMsg msg) throws Exception {
        byte[] bs = msgEncoder.encodeServerCommonRespMsg(msg.getPackageData());
        sendClient(msg.getPackageData().getSession(), bs);
    }

    @Override
    public void processLocationMsg(LocationMsg msg) throws Exception {
        sendPositionMsg(msg);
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
        position.setDir(locationMsg.getDirection());
        position.setIsPointed(locationMsg.getPointed());
        //待开发基站定位
        position.setPointType(locationMsg.getPointed() ? LocationEumDef.POINT_TYPE_GPS : LocationEumDef.POINT_TYPE_UNKNOWN);
        position.setAlarmSet(locationMsg.getAlarmTypes());
        position.setExDataMap(locationMsg.getExData());
        log.debug("位置信息:{}", JSON.toJSONString(position, true));
        //定位数据发送网关数据解析模块
        mqProductService.sendPositionMsg(position);

    }

    @Override
    public void processHeartBeatMsg(StatusMsg msg) throws Exception {
        TerminalStatus terStatus = new TerminalStatus();
        terStatus.setImei(msg.getImei());
        terStatus.setExDataMap(msg.getExDataMap());
        String acc = msg.getExDataMap().get(LocationEumDef.Ext_Acc_Status);
        if (StringUtil.isNotBlank(acc) && acc.equals("1")) {
            msg.getStatuSet().add(PositionStatus.STATUS_ACCON);
        }
        terStatus.setStatus(PositionUtil.statusSet2String(msg.getStatuSet()));
        //状态数据发送网关数据解析模块
        mqProductService.sendStatusMsg(terStatus);
        byte[] bs = msgEncoder.encodeServerCommonRespMsg(msg.getPkgData());
        sendClient(msg.getPkgData().getSession(), bs);
    }

    @Override
    protected void doProcessCmdDown(TerControl terControl, MqMsg mqMsg) throws Exception {
        log.debug(">>>>>>>>[下发指令]，imei={}", terControl.getImei());
        byte[] msg = new byte[0];
        try {
            String imei = terControl.getImei();
            Long downFlowId = redisServie.increOne(RedisConstant.SerNo + imei);
            msg = msgEncoder.encodeTerControlMsg(terControl, downFlowId.intValue());

            if (null != terControl.getWebCmd() && !terControl.getWebCmd()) {
                sendCmdDown(terControl, mqMsg, downFlowId, msg, false);
            } else {
                sendCmdDown(terControl, mqMsg, downFlowId, msg);
            }
            log.debug("<<<<<<<<[下发指令],imei={},data={}", imei, HexStringUtils.splitHexString(msg));
        } catch (Exception e) {
            log.error("<<<<<<<[下发指令]处理错误，imei={},package={}", terControl.getImei(), HexStringUtils.splitHexString(msg));
            throw new RuntimeException(e);
        }
    }

    @Override
    public void processCmdReplyMsg(TerminalReplyMsg msg) throws Exception {
        String imei = msg.getImei();
        String serNO = redisServie.get(RedisConstant.Order + imei + "." + msg.getDownFlowId());
        if (StringUtil.isBlank(serNO)) {
            log.warn("终端回复已超时:{}", JSONObject.toJSONString(msg, true));
            return;
        }
        JSONObject dataObject = new JSONObject();
        dataObject.put("imei", imei);
        dataObject.put("controlRet", TerControlConstant.CONTROL_RET_RSP_SUCC);
        dataObject.put("controlRspData", msg.getResult());
        mqProductService.sendCmdReplyMsg(dataObject, serNO);
    }
}
