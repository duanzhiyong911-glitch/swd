package com.swd.ljdw.protocol.protoGB32960.server.codec;

import com.swd.ljdw.protocol.protoGB32960.common.PackageConstant;
import com.swd.ljdw.protocol.util.BitOperator;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * GB32960协议解码器
 *
 * @author ch
 * @since 2025/9/11
 */
@Slf4j
@Component
public class GB32960Decoder extends ByteToMessageDecoder {

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        // 检查是否有足够的数据
        if (in.readableBytes() < PackageConstant.MIN_PACKET_LENGTH) {
            log.debug("数据包长度不足");
            return;
        }
        // 读取前缀
        byte[] strStartCode = ByteBufUtil.getBytes(in, in.readerIndex(), 2);
        boolean strStartMatch = BitOperator.byteMatch(strStartCode, 0, 1, PackageConstant.START_SYMBOL_BYTE_BUF.array());

        if (!strStartMatch) {
            // 没有找到起始符，丢弃所有数据
            in.skipBytes(in.readableBytes());
            return;
        }

        // 检查是否有足够的数据读取数据单元长度
        if (in.readableBytes() < PackageConstant.DATA_UNIT_LENGTH_INDEX + PackageConstant.DATA_UNIT_LENGTH_LENGTH) {
            log.debug("数据包长度不足");
            return;
        }

        // 读取数据单元长度
        int dataUnitLength = in.getUnsignedShort(in.readerIndex() + PackageConstant.DATA_UNIT_LENGTH_INDEX);

        // 计算完整数据包长度
        int totalLength = PackageConstant.DATA_UNIT_INDEX + dataUnitLength + PackageConstant.CHECKSUM_LENGTH;

        // 检查是否有足够的数据
        if (in.readableBytes() < totalLength) {
            log.debug("数据包长度不足");
            return;
        }


        // 读取完整数据包
        byte[] data = new byte[totalLength];
        in.readBytes(data);
        out.add(Unpooled.copiedBuffer(data));
    }
}
