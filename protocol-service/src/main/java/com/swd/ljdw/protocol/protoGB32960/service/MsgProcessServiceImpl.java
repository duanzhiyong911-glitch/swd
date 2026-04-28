package com.swd.ljdw.protocol.protoGB32960.service;

import com.swd.ljdw.protocol.common.MsgProcessServiceBase;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.pojo.MqMsg;
import com.swd.ljdw.protocol.pojo.Session;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.protoGB32960.common.PacketUtil;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.util.AttributeKey;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

@Slf4j
@Service("msgProcessServiceGB32960")
public class MsgProcessServiceImpl extends MsgProcessServiceBase {
    public static final AttributeKey<String> DOWN_FLOW_ID_ATTR_KEY = AttributeKey.valueOf("DOWN_FLOW_ID");
    @Autowired
    private SessionManageService sessionManageService;
    @Autowired
    private RedisService redisService;

    @Override
    protected void doProcessCmdDown(TerControl terControl, MqMsg mqMsg) throws Exception {
        String imei = terControl.getImei();
        Session session = sessionManageService.getSessionByIMEI(imei);
        if (session == null) {
            log.info("设备断线指令无法下发,imei=[{}]", imei);
            return;
        }

        String controlName = terControl.getControlName();
        Long downFlowId = redisService.increOne(RedisConstant.SerNo + imei);
        if (downFlowId > Short.MAX_VALUE) {
            downFlowId = 0L;
            redisService.add(RedisConstant.SerNo + imei, Objects.toString(downFlowId));
        }
        // 指令数据单元组装
        byte[] msg = encodeCustomCommand(controlName, downFlowId);

        redisService.add(RedisConstant.Order + imei + "." + downFlowId, mqMsg.getSerNo(), RedisConstant.DownFlowIdSec);
        redisService.add(RedisConstant.OrderControl + imei + "." + downFlowId, terControl.getControlName(),
                RedisConstant.DownFlowIdSec);
        sendCmdDown(terControl, mqMsg, downFlowId, msg);
        log.info("<<<<<[下发GB32960指令],imei={},data={},com={}", imei, HexStringUtils.splitHexString(msg), controlName);
    }

    private static byte[] encodeCustomCommand(String controlName, Long downFlowId) {
        byte[] controlNameBytes = controlName.getBytes(StandardCharsets.US_ASCII);
        // 时间编码 (6字节)
        byte[] timeBytes = PacketUtil.encodeTime();
        // 构建完整的数据单元
        ByteBuf dataUnitBuffer = Unpooled.buffer();
        dataUnitBuffer.writeBytes(timeBytes);
        dataUnitBuffer.writeShort(downFlowId.shortValue());
        dataUnitBuffer.writeBytes(controlNameBytes);
        // 转换为字节数组
        byte[] msg = new byte[dataUnitBuffer.readableBytes()];
        dataUnitBuffer.getBytes(0, msg);
        dataUnitBuffer.release();
        return msg;
    }


}
