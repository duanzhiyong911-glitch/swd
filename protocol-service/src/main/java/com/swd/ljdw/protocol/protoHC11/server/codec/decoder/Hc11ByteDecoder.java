package com.swd.ljdw.protocol.protoHC11.server.codec.decoder;


import com.swd.ljdw.protocol.protoHC11.common.PackageConstant;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;

import java.nio.charset.Charset;
import java.util.List;

@Slf4j
public class Hc11ByteDecoder extends ByteToMessageDecoder {
    private static final int STR_BASIC_LENGTH = 19;
    private static final int HEX_BASIC_LENGTH = 18;

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        log.debug("ip=[{}]]", ctx.channel().remoteAddress());
        // 读取前缀
        byte[] strStartCode = ByteBufUtil.getBytes(in, in.readerIndex(), 1);

        boolean strStartMatch = BitOperator.byteMatch(strStartCode, 0, 0, PackageConstant.STR_START_CODE_EX.getBytes());
        if (strStartMatch) {
            // 没有足够的字节用于读取前缀
            if (in.readableBytes() < STR_BASIC_LENGTH) {
                return;
            }
            // 读取长度字段的字节序列
            ByteBuf lenBuf = in.slice(in.readerIndex() + 15, 4);
            String lenStr = lenBuf.toString(Charset.forName("US-ASCII"));
            // 消息体长度
            int len = Integer.parseInt(lenStr, 16);
            if (in.readableBytes() - 20 < len + 1) {
                log.debug("半包，长度不够等待...");
                return;
            }
            byte[] original = new byte[19 + len + 2];
            in.readBytes(original);
            boolean endMatch = BitOperator.byteMatch(original, original.length - 1, original.length - 1, PackageConstant.STR_END_CODE.getBytes());
            if (endMatch) {
                out.add(Unpooled.copiedBuffer(original));
            }
        }

        byte[] startCode = ByteBufUtil.getBytes(in, in.readerIndex(), 2);
        boolean startMatch = BitOperator.byteMatch(startCode, 0, 1, PackageConstant.START_CODE);
        if (startMatch) {
            if (in.readableBytes() < HEX_BASIC_LENGTH) {
                return;
            }
            log.debug("总包数：{}", HexStringUtils.splitHexString(ByteBufUtil.getBytes(in, in.readerIndex() + 14, 2)));
            byte[] lenBytes = ByteBufUtil.getBytes(in, in.readerIndex() + 16, 2);
            int len = BitOperator.byteToInteger(lenBytes);
            log.debug("包长度：{}", len);
            if (in.readableBytes() < 18 + len + 4) {
                log.debug("半包，长度不够等待...");
                return;
            }
            byte[] original = new byte[18 + len + 4];
            in.readBytes(original);
            boolean endMatch = BitOperator.byteMatch(original, original.length - 2, original.length - 1, PackageConstant.END_CODE);
            if (endMatch) {
                out.add(Unpooled.copiedBuffer(original));
            } else {
                log.warn("结束位不匹配：{}", HexStringUtils.splitHexString(original));
            }
        }

        if (!strStartMatch && !startMatch) {
            log.error("包头字节不匹配");
            //开头标识异常无法处理，丢弃所有缓存数据
            in.skipBytes(in.readableBytes());
        }
    }
}
