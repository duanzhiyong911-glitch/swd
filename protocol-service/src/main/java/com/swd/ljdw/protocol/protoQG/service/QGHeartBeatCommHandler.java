package com.swd.ljdw.protocol.protoQG.service;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.StatusEvent;
import com.swd.ljdw.protocol.pojo.TerminalStatus;
import com.swd.ljdw.protocol.protoQG.common.PackageConstant;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2021/12/10
 */
@Component
@ChannelHandler.Sharable
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class QGHeartBeatCommHandler  extends AbstractCommHandler<TerminalStatus> {
    private static final int BODY_LENGTH = 1;

    @Override
    protected Object process(ChannelHandlerContext ctx, TerminalStatus terminalStatus) {
        ctx.fireUserEventTriggered(new StatusEvent(terminalStatus));
        return Unpooled.buffer(BODY_LENGTH).writeByte(PackageConstant.SUCCESS);
    }
}
