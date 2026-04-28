package com.swd.ljdw.protocol.common.channelHandler;

import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2024/12/18
 */
@Slf4j
@Component
@ChannelHandler.Sharable
public class PlatformFlagHandler extends ChannelInboundHandlerAdapter {
    @Autowired
    private TerminalService terminalService;

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        if (StringUtils.isNotBlank(imei)) {
            PlatformFlagContext.set(terminalService.getPlatformFlag(imei));
        }
        super.channelRead(ctx, msg);
    }

    @Override
    public void channelReadComplete(ChannelHandlerContext ctx) throws Exception {
        super.channelReadComplete(ctx);
        PlatformFlagContext.reset();
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) throws Exception {
        super.exceptionCaught(ctx, cause);
        PlatformFlagContext.reset();
    }
}
