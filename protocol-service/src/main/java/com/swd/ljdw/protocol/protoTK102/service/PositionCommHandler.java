package com.swd.ljdw.protocol.protoTK102.service;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.PositionEvent;
import com.swd.ljdw.protocol.pojo.Position;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2021/11/17
 */
@Component
@ChannelHandler.Sharable
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class PositionCommHandler extends AbstractCommHandler<Position> {

    @Override
    protected Object process(ChannelHandlerContext ctx, Position position) {
        ctx.fireUserEventTriggered(new PositionEvent(position));
        return null;
    }
}
