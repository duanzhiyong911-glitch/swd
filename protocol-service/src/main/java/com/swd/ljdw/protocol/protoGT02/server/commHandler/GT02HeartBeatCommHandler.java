package com.swd.ljdw.protocol.protoGT02.server.commHandler;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.LoginEvent;
import com.swd.ljdw.protocol.pojo.LoginMsg;
import com.swd.ljdw.protocol.util.AttributeUtil;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2021/12/16
 */
@Component
@ChannelHandler.Sharable
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class GT02HeartBeatCommHandler extends AbstractCommHandler<LoginMsg> {
    @Override
    protected Object process(ChannelHandlerContext ctx, LoginMsg msg) throws Exception {
        ctx.fireUserEventTriggered(new LoginEvent(msg.getImei(), AttributeUtil.getProtocolName(ctx)));
        return Unpooled.EMPTY_BUFFER;
    }
}
