package com.swd.ljdw.protocol.common.channelHandler;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.util.AttributeKey;
import io.netty.util.ReferenceCountUtil;
import org.springframework.util.Assert;

import java.util.Objects;
import java.util.function.Function;

/**
 * @author LSY
 * @since 2021/12/8
 */
@ChannelHandler.Sharable
public class AttrHandler<R> extends ChannelInboundHandlerAdapter {

    /**
     * 属性值开始下标<p>
     * 正数代表顺数第几个下标开始<p>
     * 负数代表倒数数第几个下标开始
     */
    private Integer startIndex;
    /**
     * 属性值结束下标<p>
     * 正数代表顺数第几个下标结束<p>
     * 负数代表倒数数第几个下标结束<p>
     * null代表不指定末尾，获取开始下标往后所有字节
     */
    private Integer endIndex;
    /** 属性key */
    private AttributeKey<R> attributeKey;
    /** 转化方法 */
    private Function<ByteBuf,R> convertFunction;

    public AttrHandler(Integer startIndex, AttributeKey<R> attributeKey, Function<ByteBuf,R> convertFunction) {
        this(startIndex,null, attributeKey,convertFunction);
    }

    public AttrHandler(Integer startIndex, Integer endIndex, AttributeKey<R> attributeKey, Function<ByteBuf,R> convertFunction) {
        Assert.notNull(startIndex);
        Assert.notNull(attributeKey);
        Assert.notNull(convertFunction);
        this.startIndex = startIndex;
        this.endIndex = endIndex;
        this.attributeKey = attributeKey;
        this.convertFunction = convertFunction;
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (msg instanceof ByteBuf) {
            ByteBuf byteBuf = (ByteBuf) msg;
            ByteBuf buffer = null;
            try {
                buffer = getValue(byteBuf);
                R apply = convertFunction.apply(buffer);
                ctx.channel().attr(attributeKey).set(apply);
            } finally {
                ReferenceCountUtil.release(buffer);
            }
        }
        ctx.fireChannelRead(msg);
    }

    /**
     * 获取真实下标
     * @param oriIndex 原始下标
     * @param byteBuf 字节
     * @return 实际下标
     */
    private int getActualIndex(Integer oriIndex, ByteBuf byteBuf) {
        if (Objects.isNull(oriIndex)) {
            // 处理endIndex为null的情况
            return byteBuf.readableBytes();
        }
        return oriIndex < 0 ? byteBuf.readableBytes() + oriIndex : oriIndex;
    }

    /**
     * 获取指定位置的值
     * @param byteBuf 消息
     * @return 属性值
     */
    private ByteBuf getValue(ByteBuf byteBuf) {
        int actualStartIndex = getActualIndex(startIndex, byteBuf);
        int actualEndIndex = getActualIndex(endIndex, byteBuf);
        int length = actualEndIndex - actualStartIndex;
        ByteBuf buffer = Unpooled.buffer(length);
        byteBuf.getBytes(actualStartIndex, buffer,length);
        return buffer;
    }
}
