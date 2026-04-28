package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.protoJT794.common.EscapeUtil;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;

import java.util.List;

/**
 * @author LSY
 * @since 2022/8/16
 */
public class EscapeDecoder extends ByteToMessageDecoder {
    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        byte[] bs = new byte[in.readableBytes()];
        in.readBytes(bs);
        out.add(Unpooled.copiedBuffer(EscapeUtil.doEscape4Receive(bs, PackageConstant.START_SYMBOL_LENGTH, bs.length-PackageConstant.END_SYMBOL_LENGTH)));
    }
}
