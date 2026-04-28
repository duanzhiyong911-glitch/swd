package com.swd.ljdw.protocol.protoTeltonika.service;

import com.swd.ljdw.protocol.common.MsgProcessServiceBase;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.pojo.MqMsg;
import com.swd.ljdw.protocol.pojo.Session;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.protoTeltonika.common.BitUtil;
import com.swd.ljdw.protocol.protoTeltonika.entity.PackageData;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import com.swd.ljdw.protocol.util.AttributeUtil;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.util.AttributeKey;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

@Slf4j
@Service("msgProcessServiceTeltonika")
public class MsgProcessServiceImpl extends MsgProcessServiceBase implements MsgProcessService {
    @Autowired
    private SessionManageService sessionManageService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private TerminalService terminalService;

    public static final byte MSG_ID = 0x0C;

    public static final AttributeKey<String> DOWN_FLOW_ID_ATTR_KEY = AttributeKey.valueOf("DOWN_FLOW_ID");


    @Override
    public void processPackageData(PackageData pkg) {
        Session session = pkg.getSession();
        String imei = session.getImei();
        PlatformFlagContext.set(terminalService.getPlatformFlag(imei));
        if (!isTerminalExist(imei)) {
            log.warn("平台未添加imei=[{}]", imei);
            sessionManageService.delChannelById(session.getChannelId());
            return;
        }
        //log.info("激活队列:设备上报:{}:时间{}",imei, DateTimeUtil.getNowTime());
        updateTerminalStatus(imei);
        updateTerminalProtoName(imei, AttributeUtil.getProtocolName(session.getCtx()));
    }

    @Override
    protected void doProcessCmdDown(TerControl terControl, MqMsg mqMsg) throws Exception {

        String imei = terControl.getImei();
        Session session = sessionManageService.getSessionByIMEI(imei);
        if (session == null) {
            log.info("设备断线指令无法下发,imei=[{}]", imei);
            return;
        }
        Long downFlowId = redisService.increOne(RedisConstant.SerNo + imei);
        if (downFlowId > Short.MAX_VALUE) {
            downFlowId = 0L;
        }
        redisService.add(RedisConstant.SerNo + imei, Objects.toString(downFlowId));
        String controlName = terControl.getControlName();
        if (StringUtils.isEmpty(controlName)) {
            log.info("设备指令控制参数为空，无法下发,imei=[{}]", imei);
            return;
        }
        byte[] controlNameArr = (controlName + "\r\n").getBytes(StandardCharsets.US_ASCII);
        // 指令
        byte msgId = MSG_ID;
        log.info("<<<<<[下发文本指令],msgId{},指令:{}", msgId, controlName);

        ByteBuf buf = Unpooled.buffer(20 + controlNameArr.length);
        buf.writeInt(0);
        buf.writeInt(controlNameArr.length + 8);
        buf.writeByte(msgId);
        // quantity
        buf.writeByte(1);
        // type
        buf.writeByte(5);
        buf.writeInt(controlNameArr.length);
        buf.writeBytes(controlNameArr);
        // quantity
        buf.writeByte(1);
        byte[] bytes = ByteBufUtil.getBytes(buf, 8, buf.writerIndex() - 8);
        buf.writeInt(BitUtil.CRC16_IBM(bytes, 0, bytes.length));
        log.info("下发文本指令:{}", HexStringUtils.splitHexString(buf));
        session.getCtx().channel().attr(DOWN_FLOW_ID_ATTR_KEY).set(String.valueOf(downFlowId));
        redisService.add(RedisConstant.OrderControl + imei + "." + downFlowId, terControl.getControlName(), RedisConstant.DownFlowIdSec);

        byte[] msg = buf.array();
        sendCmdDown(terControl, mqMsg, downFlowId, msg);
        log.info("<<<<<[下发文本指令],imei={},data={},com={}", imei, HexStringUtils.splitHexString(buf), controlName);
    }
}
