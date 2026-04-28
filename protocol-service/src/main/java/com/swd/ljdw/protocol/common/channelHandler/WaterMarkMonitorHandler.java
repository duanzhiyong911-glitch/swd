package com.swd.ljdw.protocol.common.channelHandler;

import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author zcone
 */
@Slf4j
@Component
@ChannelHandler.Sharable
public class WaterMarkMonitorHandler extends ChannelInboundHandlerAdapter {

    @Override
    public void channelWritabilityChanged(ChannelHandlerContext ctx) throws Exception {
        if (!ctx.channel().isWritable()) {
            log.warn("Channel is not writable! (Above highWaterMark)");
        }
        super.channelWritabilityChanged(ctx);
    }

}
