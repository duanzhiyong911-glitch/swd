package com.swd.ljdw.protocol.protoJT808OBD2.server.commHandler;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.PositionEvent;
import com.swd.ljdw.protocol.pojo.Position;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author LSY
 * @since 2022/9/13
 */
@Component
@ChannelHandler.Sharable
public class MultiLocationCommHandler extends AbstractCommHandler<List<Position>> {
    @Override
    protected Object process(ChannelHandlerContext ctx, List<Position> msg) throws Exception {
        for (Position position : msg) {
            ctx.fireUserEventTriggered(new PositionEvent(position));
        }
        return PacketUtil.getPlatformReplyCommBody(ctx, PackageConstant.PLATFORM_REPLY_COMM_SUCCESS);
    }
}
