package com.swd.ljdw.protocol.protoST906.common;

import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * 自定义包解析
 */
@Slf4j
public class ByteDecoder extends ByteToMessageDecoder {

    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf buffer, List<Object> out) throws Exception {
        log.debug("ip=[{}],hex=[{}]", ctx.channel().remoteAddress(), HexStringUtils.splitHexString(buffer));
        // 可读长度必须大于基本长度
        if (buffer.readableBytes() < PacketConstant.LEN_BASEPKG) {
            return;
        }
        // 防止socket字节攻击或者缓存过大
        if (buffer.readableBytes() > PacketShare.MAX_FRAME_LENGTH) {
            buffer.skipBytes(buffer.readableBytes());
            return;
        }


        while (true) {
            if (buffer.readableBytes() < PacketConstant.LEN_BASEPKG) {
                break;
            }
            /** LK起始位有两种 */
            byte[] bs = new byte[buffer.readableBytes()];
            buffer.readBytes(bs);

            boolean startMatch = BitOperator.byteMatch(bs, 0, 0, PacketConstant.START_CODE);
            boolean startMatch_$ = BitOperator.byteMatch(bs, 0, 0, PacketConstant.START_CODE_$);

            if (!startMatch && !startMatch_$) {//开头标识异常无法处理，丢弃所有缓存数据
                buffer.skipBytes(buffer.readableBytes());
                return;
            }

            //开头为定位包标识符，但长度不等于47
            if (startMatch_$ && bs.length != PacketConstant.CMD_POS_LEN) {
                buffer.skipBytes(buffer.readableBytes());
                return;
            }

            if (startMatch) {
                boolean endMatch = BitOperator.byteMatch(bs, bs.length - 1, bs.length - 1, PacketConstant.END_CODE);
                if (endMatch) {
                    out.add(bs);
                }
            } else {
                out.add(bs);
            }
        }
    }
}

