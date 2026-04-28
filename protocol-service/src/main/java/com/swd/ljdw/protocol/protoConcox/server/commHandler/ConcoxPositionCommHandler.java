package com.swd.ljdw.protocol.protoConcox.server.commHandler;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.PositionEvent;
import com.swd.ljdw.protocol.pojo.Position;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2022/1/12
 */
@Component
@ChannelHandler.Sharable
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class ConcoxPositionCommHandler extends AbstractCommHandler<Position> {
    @Override
    protected Object process(ChannelHandlerContext ctx, Position msg) throws Exception {
        ctx.fireUserEventTriggered(new PositionEvent(msg));
        return null;
    }
}
