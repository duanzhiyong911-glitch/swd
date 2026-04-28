package com.swd.ljdw.protocol.protoGT02.server.commHandler;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.LoginEvent;
import com.swd.ljdw.protocol.common.event.PositionEvent;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.util.AttributeUtil;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2021/12/17
 */
@Component
@ChannelHandler.Sharable
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class GT02PositionCommHandler extends AbstractCommHandler<Position> {
    @Override
    protected Object process(ChannelHandlerContext ctx, Position position) throws Exception {
        ctx.fireUserEventTriggered(new LoginEvent(position.getImei(), AttributeUtil.getProtocolName(ctx)));
        ctx.fireUserEventTriggered(new PositionEvent(position));
        return null;
    }
}
