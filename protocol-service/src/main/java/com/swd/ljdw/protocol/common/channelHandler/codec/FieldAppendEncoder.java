package com.swd.ljdw.protocol.common.channelHandler.codec;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.CompositeByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import io.netty.util.ReferenceCountUtil;

/**
 * @author LSY
 * @since 2021/12/9
 */
public abstract class FieldAppendEncoder extends MessageToByteEncoder<ByteBuf> {

    private boolean appendBefore;

    public FieldAppendEncoder(boolean appendBefore) {
        this.appendBefore = appendBefore;
    }

    @Override
    protected void encode(ChannelHandlerContext ctx, ByteBuf msg, ByteBuf out) {
        ByteBuf field = getField(ctx, msg);
        CompositeByteBuf compositeByteBuf = null;
        try {
            compositeByteBuf = Unpooled.compositeBuffer(2);
            if (appendBefore) {
                compositeByteBuf.addComponents(true, field.retain(), msg.retain());
            } else {
                compositeByteBuf.addComponents(true, msg.retain(), field.retain());
            }
            out.writeBytes(compositeByteBuf);
        } finally {
            ReferenceCountUtil.release(compositeByteBuf);
        }
    }

    /**
     * 获取字段
     * @param ctx 上下文
     * @param msg 消息
     * @return 字段
     */
    protected abstract ByteBuf getField(ChannelHandlerContext ctx, ByteBuf msg);

}
