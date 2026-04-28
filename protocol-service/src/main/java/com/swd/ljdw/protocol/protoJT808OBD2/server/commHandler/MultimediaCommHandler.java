package com.swd.ljdw.protocol.protoJT808OBD2.server.commHandler;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.MultimediaEvent;
import com.swd.ljdw.protocol.pojo.Multimedia;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

/**
 * @author LJY
 * @since 2022/11/4
 */
@Component
@ChannelHandler.Sharable
public class MultimediaCommHandler extends AbstractCommHandler<Multimedia> {
    @Override
    protected Object process(ChannelHandlerContext ctx, Multimedia msg) throws Exception {
        ctx.fireUserEventTriggered(new MultimediaEvent(msg));
        return null;
    }
}
