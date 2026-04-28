package com.swd.ljdw.protocol.common.channelHandler.event;

import com.swd.ljdw.protocol.common.event.StatusEvent;
import com.swd.ljdw.protocol.service.MQProducer;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2021/11/26
 */
@Component
@ChannelHandler.Sharable
public class StatusEventHandler extends ChannelInboundHandlerAdapter {

    @Autowired
    private MQProducer mqProductService;

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof StatusEvent) {
            mqProductService.sendStatusMsg(((StatusEvent) evt).getTerminalStatus());
        }
        super.userEventTriggered(ctx, evt);
    }
}
