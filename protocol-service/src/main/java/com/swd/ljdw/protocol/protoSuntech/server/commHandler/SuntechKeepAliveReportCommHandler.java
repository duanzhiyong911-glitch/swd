package com.swd.ljdw.protocol.protoSuntech.server.commHandler;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.LoginEvent;
import com.swd.ljdw.protocol.pojo.TerminalStatus;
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
public class SuntechKeepAliveReportCommHandler extends AbstractCommHandler<TerminalStatus> {
    @Override
    protected Object process(ChannelHandlerContext ctx, TerminalStatus msg) throws Exception {
        ctx.fireUserEventTriggered(new LoginEvent(msg.getImei(), AttributeUtil.getProtocolName(ctx)));
        return null;
    }
}
