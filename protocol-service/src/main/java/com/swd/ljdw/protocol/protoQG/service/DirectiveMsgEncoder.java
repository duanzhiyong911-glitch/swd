package com.swd.ljdw.protocol.protoQG.service;

import com.swd.ljdw.protocol.protoQG.common.PackageConstant;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @author LSY
 * @since 2021/12/27
 */
@Component
@ChannelHandler.Sharable
public class DirectiveMsgEncoder extends MessageToByteEncoder<ByteBuf> {
    @Override
    protected void encode(ChannelHandlerContext ctx, ByteBuf msg, ByteBuf out) {
        if (Objects.isNull(ctx.channel().attr(PackageConstant.SN_ATTR_KEY).get())) {
            ByteBuf snBuf = Unpooled.copyShort(msg.getShort(0));
            ctx.channel().attr(PackageConstant.SN_ATTR_KEY).set(snBuf);
        }
        out.writeBytes(msg);
    }
}
