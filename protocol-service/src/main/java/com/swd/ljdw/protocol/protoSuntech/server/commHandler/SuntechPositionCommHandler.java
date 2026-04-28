package com.swd.ljdw.protocol.protoSuntech.server.commHandler;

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
 * @since 2022/5/5
 */
@Component
@ChannelHandler.Sharable
public class SuntechPositionCommHandler extends AbstractCommHandler<Position> {
    @Override
    protected Object process(ChannelHandlerContext ctx, Position msg) throws Exception {
        ctx.fireUserEventTriggered(new LoginEvent(msg.getImei(), AttributeUtil.getProtocolName(ctx)));
        ctx.fireUserEventTriggered(new PositionEvent(msg));
        return null;
    }
}
