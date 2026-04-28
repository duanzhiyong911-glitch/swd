package com.swd.ljdw.protocol.common.channelHandler.codec;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;

/**
 * @author LSY
 * @since 2022/1/12
 */
@ChannelHandler.Sharable
public class ByteBufFieldAppendEncoder extends FieldAppendEncoder{

    private final ByteBuf byteBuf;

    public ByteBufFieldAppendEncoder(ByteBuf byteBuf) {
        this(true, byteBuf);
    }

    public ByteBufFieldAppendEncoder(boolean appendBefore, ByteBuf byteBuf) {
        super(appendBefore);
        this.byteBuf = byteBuf;
    }

    @Override
    protected ByteBuf getField(ChannelHandlerContext ctx, ByteBuf msg) {
        return byteBuf;
    }
}
