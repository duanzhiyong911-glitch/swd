package com.swd.ljdw.protocol.common.channelHandler.codec;

import com.swd.ljdw.protocol.util.BitOperator;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.util.Assert;

import java.util.Objects;
import java.util.function.Function;

/**
 * @author LSY
 * @since 2021/12/10
 */
@ChannelHandler.Sharable
public class CalFieldAppendEncoder extends FieldAppendEncoder{
    /**
     * 用于获取字段的消息开始位置<p>
     * 正数代表顺数第几个下标开始<p>
     * 负数代表倒数数第几个下标开始
     */
    private Integer startIndex;
    /**
     * 用于获取字段的消息结束位置<p>
     * 正数代表顺数第几个下标结束<p>
     * 负数代表倒数数第几个下标结束<p>
     * null代表不指定末尾，获取开始下标往后所有字节
     */
    private Integer endIndex;

    private Function<ByteBuf,ByteBuf> calFieldFunction;

    /** 长度获取 */
    public static final Function<ByteBuf,ByteBuf> CAL_LENGTH_FIELD = (buf) -> Unpooled.copyShort(buf.readableBytes());
    /** CRC16获取 */
    public static final Function<ByteBuf,ByteBuf> CAL_CRC_FIELD = (buf) -> Unpooled.copyShort(BitOperator.getChecksumCRC16(buf));

    public static final Function<ByteBuf,ByteBuf> CAL_BCC_FIELD = (buf) -> Unpooled.buffer(1).writeByte(BitOperator.getChecksumXOR(buf));

    public CalFieldAppendEncoder(Function<ByteBuf, ByteBuf> calFieldFunction) {
        this(0, calFieldFunction);
    }

    public CalFieldAppendEncoder(boolean appendBefore,Function<ByteBuf, ByteBuf> calFieldFunction) {
        this(appendBefore, 0, null, calFieldFunction);
    }

    public CalFieldAppendEncoder(Integer startIndex, Function<ByteBuf, ByteBuf> calFieldFunction) {
        this(startIndex,null,calFieldFunction);
    }

    public CalFieldAppendEncoder(Integer startIndex, Integer endIndex, Function<ByteBuf, ByteBuf> calFieldFunction) {
        this(true,startIndex,endIndex,calFieldFunction);
    }

    public CalFieldAppendEncoder(boolean appendBefore, Integer startIndex, Integer endIndex, Function<ByteBuf, ByteBuf> calFieldFunction) {
        super(appendBefore);
        Assert.notNull(startIndex);
        Assert.notNull(calFieldFunction);
        this.startIndex = startIndex;
        this.endIndex = endIndex;
        this.calFieldFunction = calFieldFunction;
    }

    @Override
    protected ByteBuf getField(ChannelHandlerContext ctx, ByteBuf msg) {
        ByteBuf calMsg = getCalMsg(msg);
        return calFieldFunction.apply(calMsg);
    }

    /**
     * 获取真实下标
     * @param oriIndex 原始下标
     * @param byteBuf 字节
     * @return 实际下标
     */
    private int getActualIndex(Integer oriIndex, ByteBuf byteBuf) {
        if (Objects.isNull(oriIndex)) {
            // 处理crcEndIndex为null的情况
            return byteBuf.readableBytes();
        }
        return oriIndex < 0 ? byteBuf.readableBytes() + oriIndex : oriIndex;
    }

    /**
     * 获取参与计算的消息部分
     * @param msg 消息
     * @return 参与计算的消息部分
     */
    private ByteBuf getCalMsg(ByteBuf msg) {
        int actualStartIndex = getActualIndex(startIndex, msg);
        int actualEndIndex = getActualIndex(endIndex, msg);
        return msg.slice(actualStartIndex,actualEndIndex);
    }
}
