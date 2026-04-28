package com.swd.ljdw.protocol.protoConcox.service;

import com.swd.ljdw.protocol.common.MsgProcessServiceBase;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.pojo.MqMsg;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.util.HexStringUtils;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * @author LSY
 * @since 2022/1/10
 */
@Slf4j
@Service("msgProcessServiceConcox")
public class MsgProcessServiceImpl extends MsgProcessServiceBase {
    @Autowired
    private RedisService redisService;

    private static final int COMM_LENGTH_LENGTH = 1;
    private static final int DOWN_FLOW_ID_LENGTH = 4;
    private static final int LANG_LENGTH = 1;

    private static final short ENGLISH_CONTENT = 0x02;

    @Override
    protected void doProcessCmdDown(TerControl terControl, MqMsg mqMsg) throws Exception {
        String imei = terControl.getImei();
        String controlName = terControl.getControlName();
        byte[] controlNameArr = controlName.getBytes(StandardCharsets.UTF_8);
        Long downFlowId = redisService.increOne(RedisConstant.SerNo+imei);
        if (downFlowId > Short.MAX_VALUE) {
            downFlowId = 0L;
            redisService.add(RedisConstant.SerNo+imei, Objects.toString(downFlowId));
        }
        int downFlowIdInt = downFlowId.intValue();

        int commLength = DOWN_FLOW_ID_LENGTH + controlNameArr.length;
        int length = COMM_LENGTH_LENGTH + commLength + LANG_LENGTH;
        ByteBuf buffer = Unpooled.buffer(length)
                .writeByte(commLength)
                .writeInt(downFlowIdInt)
                .writeBytes(controlNameArr)
                .writeShort(ENGLISH_CONTENT);
        byte[] msg = ByteBufUtil.getBytes(buffer, 0, length);

        sendCmdDown(terControl, mqMsg, (long) downFlowIdInt, msg);
        log.info("<<<<<[下发指令],data={},com={}", HexStringUtils.toHexString(msg), controlName);
    }
}
