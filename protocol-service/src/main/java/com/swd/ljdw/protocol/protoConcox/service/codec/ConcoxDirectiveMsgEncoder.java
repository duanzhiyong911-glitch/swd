package com.swd.ljdw.protocol.protoConcox.service.codec;

import com.swd.ljdw.protocol.protoConcox.common.PackageConstant;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2022/1/18
 */
@Component
@ChannelHandler.Sharable
public class ConcoxDirectiveMsgEncoder extends MessageToByteEncoder<ByteBuf> {
    @Override
    protected void encode(ChannelHandlerContext ctx, ByteBuf msg, ByteBuf out) {
        ctx.channel().attr(PackageConstant.START_CODE_ATTR_KEY).set(PackageConstant.DIRECTIVE_MAG_START_SYMBOL_BYTE_BUF);
        ctx.channel().attr(PackageConstant.IS_START_BY_7878_ATTR_KEY).set(Boolean.TRUE);
        ctx.channel().attr(PackageConstant.COMM_ATTR_KEY).set(PackageConstant.DIRECTIVE_COMM_BYTE_BUF);
        out.writeBytes(msg);
    }
}
