package com.swd.ljdw.protocol.protoGT02.server.codec;

import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.protoGT02.common.PackageConstant;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * @author LSY
 * @since 2022/1/19
 */
@Component
@ChannelHandler.Sharable
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class GT02DirectiveMsgEncoder extends MessageToByteEncoder<ByteBuf> {
    @Override
    protected void encode(ChannelHandlerContext ctx, ByteBuf msg, ByteBuf out) throws Exception {
        String msgStr = msg.toString(StandardCharsets.UTF_8);
        int indexOfComma = msgStr.indexOf(PacketShare.COMMA);
        ctx.channel().attr(PackageConstant.COMM_ATTR_KEY).set(msgStr.substring(0,indexOfComma));
        out.writeBytes(msgStr.substring(indexOfComma).getBytes(StandardCharsets.UTF_8));
    }
}
