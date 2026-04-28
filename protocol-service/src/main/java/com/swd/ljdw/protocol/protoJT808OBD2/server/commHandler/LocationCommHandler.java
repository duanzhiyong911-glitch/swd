package com.swd.ljdw.protocol.protoJT808OBD2.server.commHandler;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.PositionEvent;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2022/9/13
 */
@Component
@ChannelHandler.Sharable
public class LocationCommHandler extends AbstractCommHandler<Position> {
    @Override
    protected Object process(ChannelHandlerContext ctx, Position msg) throws Exception {
        ctx.fireUserEventTriggered(new PositionEvent(msg));
        return PacketUtil.getPlatformReplyCommBody(ctx, PackageConstant.PLATFORM_REPLY_COMM_SUCCESS);
    }
}
