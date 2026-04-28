package com.swd.ljdw.protocol.protoConcox.server.commHandler;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.StatusEvent;
import com.swd.ljdw.protocol.pojo.TerminalStatus;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2022/1/12
 */
@Component
@ChannelHandler.Sharable
public class ConcoxHeartBeatCommHandler extends AbstractCommHandler<TerminalStatus> {
    @Override
    protected Object process(ChannelHandlerContext ctx, TerminalStatus msg) throws Exception {
        ctx.fireUserEventTriggered(new StatusEvent(msg));
        return Unpooled.EMPTY_BUFFER;
    }
}
