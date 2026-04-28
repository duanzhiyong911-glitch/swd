package com.swd.ljdw.protocol.protoQG.service.exception;

import com.swd.ljdw.protocol.util.IPUtil;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.net.InetSocketAddress;
import java.util.Objects;

/**
 * @author LSY
 * @since 2021/12/14
 */
@Slf4j
@Component
@ChannelHandler.Sharable
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class QGExceptionHandler extends ChannelInboundHandlerAdapter {
    private static final String IGNORE_ERROR_MESSAGE = "B/C";

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        String channelId = ctx.channel().id().asLongText();
        InetSocketAddress inetSocketAddress = (InetSocketAddress) ctx.channel().remoteAddress();
        String clientIp = inetSocketAddress.getAddress().getHostAddress();
        boolean inSLBRange = IPUtil.isInSLBRange(clientIp);
        if(!inSLBRange) {
            if (Objects.nonNull(cause.getMessage()) && cause.getMessage().contains(IGNORE_ERROR_MESSAGE)) {
                log.warn("{}忽略异常: {}", channelId, cause.getMessage());
            } else {
                log.error("{}抛出异常: {}", channelId, cause.getMessage());
            }
        }
        ctx.writeAndFlush(Unpooled.EMPTY_BUFFER)
                .addListener(ChannelFutureListener.CLOSE_ON_FAILURE);
    }
}
