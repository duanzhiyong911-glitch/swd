package com.swd.ljdw.protocol.protoFileGT06.common;

import com.swd.ljdw.protocol.protoGT06.common.PackageConstant;
import com.swd.ljdw.protocol.util.BitOperator;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

@Slf4j
public class FileByteDecoder extends ByteToMessageDecoder {

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf buffer, List<Object> out) throws Exception {
        // 可读长度必须大于基本长度
        if (buffer.readableBytes() < PackageConstant.LEN_BASEPKG) {
            return;
        }


        //粘包处理；半包处理
        while (true) {
            if (buffer.readableBytes() < PackageConstant.LEN_BASEPKG) {
                break;
            }
            buffer.markReaderIndex();
            byte[] startCode = {buffer.readByte(), buffer.readByte()};
            /** GT06起始位有两种 */
            boolean startMatch = BitOperator.byteMatch(startCode, 0, 1, PackageConstant.START_CODE);
            boolean startMatch_EX = BitOperator.byteMatch(startCode, 0, 1, PackageConstant.START_CODE_EX);
            int pktLen = 0;
            if (startMatch) {
                pktLen = buffer.readUnsignedByte() + 1;//1个字节
            }
            if (startMatch_EX) {
                pktLen = buffer.readUnsignedShort() + 2;//2个字节
            }
            if (!startMatch && !startMatch_EX) {//开头标识异常无法处理，丢弃所有缓存数据
                buffer.skipBytes(buffer.readableBytes());
                return;
            }
            //读取包内容，含头尾，包含长度字节
            byte[] pkgData = new byte[0];
            buffer.resetReaderIndex();
            if (buffer.readableBytes() < pktLen + 4) {//开始、结束标识各2个字节
                return;//半包
            }
            pkgData = new byte[pktLen + 4];
            buffer.readBytes(pkgData);
            //指令内容不进行尾部校验
            if (BitOperator.parseIntFromBytes(pkgData, 3, 1) == 0x15) {
                out.add(pkgData);
            } else {
                boolean endMatch = BitOperator.byteMatch(pkgData, pkgData.length - 2, pkgData.length - 1, PackageConstant.END_CODE);
                if (endMatch) {
                    out.add(pkgData);
                }
            }
        }

    }

}
