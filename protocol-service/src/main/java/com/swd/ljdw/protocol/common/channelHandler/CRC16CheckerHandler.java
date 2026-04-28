package com.swd.ljdw.protocol.common.channelHandler;

import com.swd.ljdw.protocol.util.BitOperator;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.util.ReferenceCountUtil;
import org.springframework.util.Assert;

import java.util.Objects;

/**
 * @author LSY
 * @since 2021/12/7
 */
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class CRC16CheckerHandler extends ChannelInboundHandlerAdapter {

    /**
     * CRC字段开始位置<p>
     * 正数代表顺数第几个下标开始<p>
     * 负数代表倒数数第几个下标开始
     */
    private Integer crcFieldStartIndex;
    /**
     * CRC校验部分开始位置<p>
     * 正数代表顺数第几个下标开始<p>
     * 负数代表倒数数第几个下标开始
     */
    private Integer crcStartIndex;
    /**
     * CRC校验部分结束位置<p>
     * 正数代表顺数第几个下标结束<p>
     * 负数代表倒数数第几个下标结束<p>
     * null代表不指定末尾，获取开始下标往后所有字节
     */
    private Integer crcEndIndex;

    public static final int CRC_LENGTH = 2;

    public CRC16CheckerHandler(Integer crcFieldStartIndex, Integer crcStartIndex) {
        this(crcFieldStartIndex,crcStartIndex,null);
    }

    public CRC16CheckerHandler(Integer crcFieldStartIndex, Integer crcStartIndex, Integer crcEndIndex) {
        Assert.notNull(crcFieldStartIndex);
        Assert.notNull(crcStartIndex);
        this.crcFieldStartIndex = crcFieldStartIndex;
        this.crcStartIndex = crcStartIndex;
        this.crcEndIndex = crcEndIndex;
    }

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (msg instanceof ByteBuf) {
            ByteBuf byteBuf = (ByteBuf) msg;
            int crc = getCRC(byteBuf);
            int cal = calCRC(byteBuf);
            if (crc != cal) {
                String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
                String origin = ByteBufUtil.hexDump(byteBuf);
                ReferenceCountUtil.release(byteBuf);
                throw new SecurityException("CRC校验失败: imei [" + imei + "], crc [0x" + Integer.toHexString(crc) + "], cal [0x" + Integer.toHexString(cal) + "], origin [" + origin + "]");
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
            // 处理crcEndIndex为null的情况
            return byteBuf.readableBytes();
        }
        return oriIndex < 0 ? byteBuf.readableBytes() + oriIndex : oriIndex;
    }

    /**
     * 计算CRC
     * @param byteBuf 字节
     * @return 计算出的CRC
     */
    private int calCRC(ByteBuf byteBuf) {
        int crcStart = getActualIndex(crcStartIndex, byteBuf);
        int crcEnd = getActualIndex(crcEndIndex, byteBuf);
        int length = crcEnd - crcStart;
        byte [] data = ByteBufUtil.getBytes(byteBuf, crcStart, length);
        return BitOperator.getChecksumCRC16(data,0,length - 1);
    }

    /**
     * 获取CRC字段
     * @param byteBuf 字节
     * @return CRC字段
     */
    private int getCRC(ByteBuf byteBuf) {
        int crcFieldStart = getActualIndex(crcFieldStartIndex, byteBuf);
        byte[] checkSum = ByteBufUtil.getBytes(byteBuf, crcFieldStart, CRC_LENGTH);
        return BitOperator.byteToInteger(checkSum);
    }
}
