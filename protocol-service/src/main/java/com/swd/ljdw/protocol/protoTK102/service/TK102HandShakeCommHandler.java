package com.swd.ljdw.protocol.protoTK102.service;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.LoginEvent;
import com.swd.ljdw.protocol.common.event.StatusEvent;
import com.swd.ljdw.protocol.pojo.TerminalStatus;
import com.swd.ljdw.protocol.protoTK102.common.PackageConstant;
import com.swd.ljdw.protocol.util.AttributeUtil;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2021/11/19
 */
@Component
@ChannelHandler.Sharable
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class TK102HandShakeCommHandler extends AbstractCommHandler<TerminalStatus> {
    @Override
    protected Object process(ChannelHandlerContext ctx, TerminalStatus terminalStatus) {
        ctx.fireUserEventTriggered(new LoginEvent(terminalStatus.getImei(), AttributeUtil.getProtocolName(ctx)));
        ctx.fireUserEventTriggered(new StatusEvent(terminalStatus));
        return PackageConstant.HANDSHAKE_RESP + PackageConstant.HAND_SHAKE_OBJECT;
    }
}
