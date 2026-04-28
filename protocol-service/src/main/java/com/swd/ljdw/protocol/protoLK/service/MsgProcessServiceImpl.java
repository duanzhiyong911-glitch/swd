package com.swd.ljdw.protocol.protoLK.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.common.MsgProcessServiceBase;
import com.swd.ljdw.protocol.constant.LocationEumDef;
import com.swd.ljdw.protocol.constant.PositionStatus;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.constant.TerControlConstant;
import com.swd.ljdw.protocol.pojo.*;
import com.swd.ljdw.protocol.protoLK.common.PacketCmdEnum;
import com.swd.ljdw.protocol.protoLK.common.PacketConstant;
import com.swd.ljdw.protocol.protoLK.entity.PackageData;
import com.swd.ljdw.protocol.protoLK.entity.request.LocationMsg;
import com.swd.ljdw.protocol.protoLK.entity.request.StatusMsg;
import com.swd.ljdw.protocol.protoLK.entity.request.TerminalReplyMsg;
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
@Service("msgProcessServiceLK")
public class MsgProcessServiceImpl extends MsgProcessServiceBase implements MsgProcessService {
    @Autowired
    private SessionManageService sessionManageService;
    @Autowired
    private MsgDecoder msgDecoder;
    @Autowired
    private MQProducer mQProducer;
    @Autowired
    private MsgEncoder msgEncoder;
    @Autowired
    private RedisService redisService;
    @Autowired
    private TerminalService terminalService;

    @Override
    public void processPackageData(PackageData pkg) {
        String imei = pkg.getMsgHeader().getImei();
        PlatformFlagContext.set(terminalService.getPlatformFlag(imei));
        String msgId = pkg.getMsgHeader().getMsgId();
        Session session = pkg.getSession();
        if (!isTerminalExist(imei)) {
            log.warn("平台未添加imei={}", imei);
            sessionManageService.delChannelById(session.getChannelId());
            return;
        }

        sessionManageService.addIMEI(session.getChannelId(), imei);
        //log.info("激活队列:设备上报:{}:时间{}",imei,DateTimeUtil.getNowTime());
        updateTerminalStatus(imei);
        updateTerminalProtoName(imei, AttributeUtil.getProtocolName(session.getCtx()));

        if (PacketConstant.CMD_POS_LEN == pkg.getOriginalBytes().length && pkg.getOriginalBytes()[0] == PacketConstant.START_CODE_$[0]) { //定位包
            log.info(">>>>>>[位置信息],imei=[{}],package=[{}]", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                LocationMsg msg = msgDecoder.toLocationMsg(pkg);
                processLocationMsg(msg);
                log.debug("<<<<<<<[位置信息]data={}", JSON.toJSONString(msg));
            } catch (Exception e) {
                log.error("<<<<<<<[位置信息]处理错误,imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PacketConstant.CMD_HEARTBEAT.equals(msgId)) { //V1心跳包
            log.info(">>>>>>>>[终端心跳],imei={},orgin={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                StatusMsg msg = msgDecoder.heartBeatToStatusMsg(pkg);
                processHeartBeatMsg(msg);
                log.debug("<<<<<<<[终端心跳]data={}", JSON.toJSONString(msg));
            } catch (Exception e) {
                log.error("<<<<<<<[终端心跳]处理错误,imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else if (PacketConstant.CMD_STRING.equals(msgId)) { //V4指令回复
            log.info(">>>>>>>>>>[终端回复],imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
            try {
                TerminalReplyMsg msg = msgDecoder.toTerminalReplyMsg(pkg);
                processCmdReplyMsg(msg);
                log.debug("<<<<<<<<[终端回复],data={}", JSON.toJSONString(msg));
            } catch (Exception e) {
                log.error("<<<<<<[终端回复]处理错误,imei={},package={}", imei, HexStringUtils.splitHexString(pkg.getOriginalBytes()));
                throw new RuntimeException(e);
            }
        } else {
            log.error(">>>>>>[未知消息类型],imei=[{}],package=[{}]", imei, pkg);
        }
    }

    @Override
    public void processLocationMsg(LocationMsg msg) throws Exception {
       /* if (msg == null || !msg.isValidDataFlag()) {
            return;
        }*/
        sendPositionMsg(msg);

        //当设备状态位向平台发送报警信息时，平台要下发R7命令进行确认，否则终端设备会持续发送报警信息到平台
        if (msg.getAlarmTypes() != null && msg.getAlarmTypes().size() > 0) {
            //*XX,YYYYYYYYYY,R7,HHMMSS#
            byte[] bs = msgEncoder.encodeServerCommonRespMsg("*HQ," + PacketConstant.removeImeiPrefix(msg.getImei()) + ",R7," + DateTimeUtil.getUTCNowTimeHHMMSS() + PacketConstant.END_CODE_STR);
            sendClient(msg.getPackageData().getSession(), bs);
        }
    }

    @Override
    protected void doProcessCmdDown(TerControl terControl, MqMsg mqMsg) throws Exception {
        log.info(">>>>>[下发指令],imei={}", terControl.getImei());
        String controlName = terControl.getControlName();
        if (StringUtil.isBlank(controlName)) {
            return;
        }
        PacketCmdEnum packetCmd = PacketCmdEnum.getByControlName(terControl.getControlName());
        if (packetCmd == null) {
            return;
        }

        if (PacketCmdEnum.controlWithParams.contains(packetCmd)) {
            String param = controlName.replace(packetCmd.getControlName(), "").replace("#", "");
            String controlParam = packetCmd.getControlParam();
            packetCmd.setControlParam(controlParam + param);
        }

        //补充发送时间
        String time = DateTimeUtil.getUTCNowTimeHHMMSS();
        int first = packetCmd.getControlParam().indexOf(",");
        int second = packetCmd.getControlParam().indexOf(",", first + 1);
        String controlParam;
        if (second > 0) {
            controlParam = packetCmd.getControlParam().substring(0, first + 1).concat(time).concat(packetCmd.getControlParam().substring(second));
        } else {
            controlParam = packetCmd.getControlParam().substring(0, first + 1).concat(time);
        }

        terControl.setControlName(controlParam);

        byte[] msg = new byte[0];
        try {
            msg = msgEncoder.encodeTerControlMsg(terControl);
            sendCmdDown(terControl, mqMsg, Long.parseLong(time), msg);
            log.debug("<<<<<[下发指令],data={}", HexStringUtils.toHexString(msg));

            //重启指令不回复执行结果
            if (PacketCmdEnum.REBOOT.equals(packetCmd)) {
                TerminalReplyMsg terminalReplyMsg = new TerminalReplyMsg();
                terminalReplyMsg.setImei(terControl.getImei());
                terminalReplyMsg.setDownFlowId(Long.parseLong(time));
                terminalReplyMsg.setResult(TerControlConstant.CONTROL_RET_RSP_SUCC_CONTENT);
                processCmdReplyMsg(terminalReplyMsg);
            }
        } catch (Exception e) {
            log.error("<<<<<[下发指令]处理错误,imei={},msgId={},package={}", terControl.getImei(), HexStringUtils.toHexString(msg));
            throw new RuntimeException(e);
        }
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
        mQProducer.sendStatusMsg(terStatus);

        String[] data = msg.getPkgData().getMsgBodyStr().split(",", -1);
        // *HQ,4105000037,V4,V1,20190516080537#
        byte[] bs = msgEncoder.encodeServerCommonRespMsg(data[0] + "," + data[1] + ",V4," + data[2] + "," + DateTimeUtil.getUTCNowTimeWithoutMark() + PacketConstant.END_CODE_STR);
        sendClient(msg.getPkgData().getSession(), bs);
    }

    public void sendPositionMsg(LocationMsg msg) {
        //时间翻转问题处理
        msg.setLongTime(DateTimeUtil.fixGpsTimeReset(msg.getLongTime()));
        Position position = new Position();
        position.setImei(msg.getImei());
        position.setLongTime(msg.getLongTime());
        position.setPointDt(DateTimeUtil.getUTCTime(msg.getLongTime()));
        position.setLon(msg.getLon());
        position.setLat(msg.getLat());
        position.setDir(msg.getDirection());
        position.setPointType(msg.getPointed() ? LocationEumDef.POINT_TYPE_GPS : LocationEumDef.POINT_TYPE_UNKNOWN);
        position.setSpeed(msg.getSpeed());
        position.setAlarmSet(msg.getAlarmTypes());
        position.setExDataMap(msg.getExDataMap());
        position.setStatus(PositionUtil.statusSet2String(msg.getStatusSet()));
        log.debug("位置信息:{}", JSON.toJSONString(position, true));
        //定位数据发送网关数据解析模块
        mQProducer.sendPositionMsg(position);
    }


    @Override
    public void processCmdReplyMsg(TerminalReplyMsg msg) throws Exception {
        String imei = msg.getImei();
        String serNO = redisService.get(RedisConstant.Order + imei + "." + msg.getDownFlowId());
        if (StringUtil.isBlank(serNO)) {
            log.warn("终端回复已超时:{}", JSONObject.toJSONString(msg, true));
            return;
        }
        JSONObject dataObject = new JSONObject();
        dataObject.put("imei", imei);
        dataObject.put("controlRet", TerControlConstant.CONTROL_RET_RSP_SUCC);
        dataObject.put("controlRspData", msg.getResult());
        mQProducer.sendCmdReplyMsg(dataObject, serNO);
    }
}
