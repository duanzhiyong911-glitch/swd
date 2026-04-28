package com.swd.ljdw.protocol.protoQG.service;

import com.swd.ljdw.protocol.common.MsgProcessServiceBase;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.pojo.MqMsg;
import com.swd.ljdw.protocol.pojo.TerControl;
import com.swd.ljdw.protocol.protoQG.common.PackageConstant;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.util.ReferenceCountUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * @author LSY
 * @since 2021/12/7
 */
@Slf4j
@Service("msgProcessServiceQG")
public class MsgProcessServiceImpl extends MsgProcessServiceBase {
    @Autowired
    private RedisService redisService;

    private static final int DOWN_FLOW_ID_LENGTH = 2;

    private static final String ASCII_ENCODE = "0";
    private static final String UNICODE_ENCODE = "1";
    private static final String GBK_ENCODE = "2";

    @Override
    protected void doProcessCmdDown(TerControl terControl, MqMsg mqMsg) throws Exception {
        String imei = terControl.getImei();
        String controlName = terControl.getControlName();
        byte[] controlNameArr;
        if (StringUtils.startsWithIgnoreCase(controlName, PackageConstant.TXT_AUDIO_MSG)) {
            String[] split = controlName.split(PackageConstant.COMM_DELIMITER);
            if (split.length != 3) {
                log.error("<<<<<[下发指令]出错,imei={},com={}", imei, controlName);
                return;
            }
            String comm = split[0];
            String encode = split[1];
            String content = split[2];
            Charset charset;
            switch (encode) {
                case UNICODE_ENCODE:
                    charset = PacketShare.STRING_UNICODE;
                    break;
                case GBK_ENCODE:
                    charset = PacketShare.STRING_GBK;
                    break;
                case ASCII_ENCODE:
                default:
                    charset = StandardCharsets.US_ASCII;
            }
            String commPrefix = comm + PackageConstant.COMM_DELIMITER + encode + PackageConstant.COMM_DELIMITER;
            ByteBuf byteBuf =null;
            try {
                byteBuf = Unpooled.buffer()
                        .writeBytes(commPrefix.getBytes(StandardCharsets.US_ASCII))
                        .writeBytes(content.getBytes(charset));
                controlNameArr = ByteBufUtil.getBytes(byteBuf);
            } finally {
                ReferenceCountUtil.release(byteBuf);
            }
        } else {
            controlNameArr = controlName.getBytes(StandardCharsets.US_ASCII);
        }
        Long downFlowId = redisService.increOne(RedisConstant.SerNo+imei);
        if (downFlowId > Short.MAX_VALUE) {
            downFlowId = 0L;
            redisService.add(RedisConstant.SerNo+imei, Objects.toString(downFlowId));
        }
        short downFlowIdShort = downFlowId.shortValue();
        int length = controlNameArr.length + DOWN_FLOW_ID_LENGTH;
        ByteBuf buffer = Unpooled.buffer(length)
                .writeShort(downFlowIdShort)
                .writeBytes(controlNameArr);
        byte[] msg = ByteBufUtil.getBytes(buffer, 0, length);
        sendCmdDown(terControl, mqMsg, (long) downFlowIdShort, msg);
        log.info("<<<<<[下发指令],imei={},data={},com={}", imei, HexStringUtils.toHexString(msg), controlName);
    }
}
