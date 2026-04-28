package com.swd.ljdw.protocol.common.channelHandler;

import com.swd.ljdw.protocol.util.BitOperator;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.util.ReferenceCountUtil;
import org.springframework.util.Assert;

import java.util.Objects;

/**
 * @author LSY
 * @since 2022/8/16
 */
@ChannelHandler.Sharable
public class CheckerHandler extends ChannelInboundHandlerAdapter {

    /**
     * 校验码字段开始位置<p>
     * 正数代表顺数第几个下标开始<p>
     * 负数代表倒数数第几个下标开始
     */
    private final Integer fieldStartIndex;
    /** 校验码字段长度 **/
    private final Integer fieldLength;
    /**
     * 校验部分开始位置<p>
     * 正数代表顺数第几个下标开始<p>
     * 负数代表倒数数第几个下标开始
     */
    private final Integer startIndex;
    /**
     * 校验部分结束位置<p>
     * 正数代表顺数第几个下标结束<p>
     * 负数代表倒数数第几个下标结束<p>
     * null代表不指定末尾，获取开始下标往后所有字节
     */
    private final Integer endIndex;

    private final CheckFunction checkFunction;

    public CheckerHandler(Integer fieldStartIndex, Integer fieldLength, Integer startIndex, CheckFunction checkFunction) {
        this(fieldStartIndex, fieldLength, startIndex,null, checkFunction);
    }

    public CheckerHandler(Integer fieldStartIndex, Integer fieldLength, Integer startIndex, Integer endIndex, CheckFunction checkFunction) {
        Assert.notNull(fieldStartIndex);
        Assert.notNull(fieldLength);
        Assert.notNull(startIndex);
        Assert.notNull(checkFunction);
        this.fieldStartIndex = fieldStartIndex;
        this.fieldLength = fieldLength;
        this.startIndex = startIndex;
        this.endIndex = endIndex;
        this.checkFunction = checkFunction;
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (msg instanceof ByteBuf) {
            ByteBuf byteBuf = (ByteBuf) msg;
            int getCheckSum = getCheckSum(byteBuf);
            int calCheckSum = calCheckSum(byteBuf);
            if (getCheckSum != calCheckSum) {
                String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
                String origin = ByteBufUtil.hexDump(byteBuf);
                ReferenceCountUtil.release(byteBuf);
                throw new SecurityException("校验失败: imei [" + imei + "], getCheckSum [0x" + Integer.toHexString(getCheckSum) + "], calCheckSum [0x" + Integer.toHexString(calCheckSum) + "], origin [" + origin + "]");
            }
        }
        ctx.fireChannelRead(msg);
    }

    private int calCheckSum(ByteBuf byteBuf) {
        int start = getActualIndex(startIndex, byteBuf);
        int end = getActualIndex(endIndex, byteBuf);
        int length = end - start;
        byte [] data = ByteBufUtil.getBytes(byteBuf, start, length);
        return checkFunction.cal(data,0,length - 1);
    }

    private int getCheckSum(ByteBuf byteBuf) {
        int fieldStart = getActualIndex(fieldStartIndex, byteBuf);
        byte[] checkSum = ByteBufUtil.getBytes(byteBuf, fieldStart, fieldLength);
        return BitOperator.byteToInteger(checkSum);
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

    @FunctionalInterface
    public interface CheckFunction {
        /**
         * 校验码生成方法
         * @param data 数据
         * @param start 开始下标
         * @param end 结束下标
         * @return 校验码
         */
        int cal(byte[] data, int start, int end);
    }
}
