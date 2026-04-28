package com.swd.ljdw.protocol.protoJT808OBD2.server;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2022/11/17
 */
@Component
@ChannelHandler.Sharable
public class AttachDataRereadHandler extends ChannelInboundHandlerAdapter {

    private static final int START_INDEX = 0;

    /** 文件数据上传码流数据报文固定帧头 */
    private static final long ATTACH_DATA_FRAME_HEADER = 0x30316364;

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        ByteBuf byteBuf = (ByteBuf) msg;
        long frameHeader = byteBuf.getUnsignedInt(byteBuf.readerIndex());
        if (frameHeader == ATTACH_DATA_FRAME_HEADER) {
            // 处理码流数据
            ctx.pipeline().fireChannelRead(byteBuf);
        } else {
            super.channelRead(ctx, byteBuf);
        }
    }
}
