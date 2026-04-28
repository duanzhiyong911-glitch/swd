package com.swd.ljdw.protocol.protoHC11.server.codec.encoder;

import com.swd.ljdw.protocol.protoHC11.common.PackageConstant;
import com.swd.ljdw.protocol.protoHC11.entity.Hc11VoiceRespMsg;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageEncoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2021/11/19
 */
@Slf4j
@Component
@ChannelHandler.Sharable
public class Hc11VoiceRespEncoder extends MessageToMessageEncoder<Hc11VoiceRespMsg> {
    @Override
    protected void encode(ChannelHandlerContext ctx, Hc11VoiceRespMsg msg, List<Object> out) {
        if (Objects.isNull(msg)) {
            return;
        }
        ByteBuf buffer = Unpooled.buffer(12);
        buffer.writeBytes(PackageConstant.START_CODE);
        buffer.writeShort(0);
        buffer.writeByte(0x8e);
        buffer.writeByte(0x00);

        buffer.writeShort(msg.getPacketSequence());
        buffer.writeByte(0x00);
        buffer.writeByte(0x00);
        buffer.writeBytes(PackageConstant.END_CODE);

        log.info("<<<<<[录音应答]:{}", HexStringUtils.splitHexString(buffer));
        out.add(buffer);
    }




}
