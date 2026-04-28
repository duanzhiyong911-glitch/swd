package com.swd.ljdw.protocol.protoSuntech.server.commHandler;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.CmdReplyEvent;
import com.swd.ljdw.protocol.pojo.CmdReplyMsg;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2022/5/11
 */
@Component
@ChannelHandler.Sharable
public class SuntechCmdCommHandler extends AbstractCommHandler<CmdReplyMsg> {
    @Override
    protected Object process(ChannelHandlerContext ctx, CmdReplyMsg msg) throws Exception {
        ctx.fireUserEventTriggered(new CmdReplyEvent(msg));
        return null;
    }
}
