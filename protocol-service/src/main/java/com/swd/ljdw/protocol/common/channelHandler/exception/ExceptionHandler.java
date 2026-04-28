package com.swd.ljdw.protocol.common.channelHandler.exception;

import com.swd.ljdw.protocol.util.IPUtil;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.net.InetSocketAddress;
import java.util.Objects;

/**
 * @author LSY
 * @since 2021/11/19
 */
@Slf4j
@Component
@ChannelHandler.Sharable
public class ExceptionHandler extends ChannelInboundHandlerAdapter {
    private static final String IGNORE_ERROR_MESSAGE = "B/C";

    @Override
    public void exceptionCaught(ChannelHandlerContext ctx, Throwable cause) {
        InetSocketAddress inetSocketAddress = (InetSocketAddress) ctx.channel().remoteAddress();
        String clientIp = inetSocketAddress.getAddress().getHostAddress();
        String channelId = ctx.channel().id().asLongText();
        boolean inSLBRange = IPUtil.isInSLBRange(clientIp);
        ChannelFuture close = ctx.channel().close();
        if(!inSLBRange) {
            if (Objects.nonNull(cause.getMessage()) && cause.getMessage().contains(IGNORE_ERROR_MESSAGE)) {
                log.warn("{}忽略异常: {}", channelId, cause.getMessage());
            } else {
                log.error("{}抛出异常", channelId, cause);
            }
            close.addListener(future -> {
                if (future.isSuccess()) {
                    log.info("{}关闭成功", channelId);
                } else {
                    log.error("{}关闭失败",channelId);
                }
            });
        }
    }
}
