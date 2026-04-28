package com.swd.ljdw.protocol.protoQG.service;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.PositionEvent;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoQG.common.PackageConstant;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author LSY
 * @since 2021/12/13
 */
@Component
@ChannelHandler.Sharable
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class QGMultiPositionCommHandler extends AbstractCommHandler<List<Position>> {
    private static final int BODY_LENGTH = 1;

    @Override
    protected Object process(ChannelHandlerContext ctx, List<Position> msg) throws Exception {
        for (Position position : msg) {
            ctx.fireUserEventTriggered(new PositionEvent(position));
        }
        return Unpooled.buffer(BODY_LENGTH).writeByte(PackageConstant.SUCCESS);
    }
}
