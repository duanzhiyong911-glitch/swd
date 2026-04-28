package com.swd.ljdw.protocol.protoTK102.service;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.LoginEvent;
import com.swd.ljdw.protocol.common.event.PositionEvent;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoTK102.common.PackageConstant;
import com.swd.ljdw.protocol.util.AttributeUtil;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2021/11/16
 */
@Component
@ChannelHandler.Sharable
public class TK102LoginCommHandler extends AbstractCommHandler<Position> {

    @Override
    protected Object process(ChannelHandlerContext ctx, Position position) {
        ctx.fireUserEventTriggered(new LoginEvent(position.getImei(), AttributeUtil.getProtocolName(ctx)));
        ctx.fireUserEventTriggered(new PositionEvent(position));
        return PackageConstant.LOGIN_RESP;
    }
}
