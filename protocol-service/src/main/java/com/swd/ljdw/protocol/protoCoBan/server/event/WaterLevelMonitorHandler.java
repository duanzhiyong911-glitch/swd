package com.swd.ljdw.protocol.protoCoBan.server.event;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class WaterLevelMonitorHandler extends ChannelInboundHandlerAdapter {
    @Override
    public void channelWritabilityChanged(ChannelHandlerContext ctx) throws Exception {
        // Channel 不可写
        if (!ctx.channel().isWritable()) {
            log.error("Channel is not writable, pausing write operations.");
        }

        super.channelWritabilityChanged(ctx);
    }
}
