package com.swd.ljdw.protocol.protoJT808OBD2.server.commHandler;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.CmdReplyEvent;
import com.swd.ljdw.protocol.pojo.CmdReplyMsg;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2022/9/16
 */
@Component
@ChannelHandler.Sharable
public class DeviceReplyCommHandler extends AbstractCommHandler<CmdReplyMsg> {
    @Override
    protected Object process(ChannelHandlerContext ctx, CmdReplyMsg msg) throws Exception {
        ctx.fireUserEventTriggered(new CmdReplyEvent(msg));
        return null;
    }
}
