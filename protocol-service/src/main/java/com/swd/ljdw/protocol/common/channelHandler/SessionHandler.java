package com.swd.ljdw.protocol.common.channelHandler;

import com.swd.ljdw.protocol.pojo.Session;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.util.IPUtil;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.handler.timeout.IdleState;
import io.netty.handler.timeout.IdleStateEvent;
import io.netty.util.AttributeKey;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.net.InetSocketAddress;

/**
 * @author LSY
 * @since 2021/11/16
 */
@Slf4j
@Component
@ChannelHandler.Sharable
public class SessionHandler extends ChannelInboundHandlerAdapter {

    public static final String SESSION_KEY = "session";
    public static final AttributeKey<Session> SESSION_ATTR_KEY = AttributeKey.valueOf(SESSION_KEY);

    @Autowired
    private SessionManageService sessionManageService;

    @Override
    public void channelActive(ChannelHandlerContext ctx) {
        InetSocketAddress inetSocketAddress = (InetSocketAddress) ctx.channel().remoteAddress();
        String clientIp = inetSocketAddress.getAddress().getHostAddress();
        if(IPUtil.isInSLBRange(clientIp)) {
            return;
        }
        Channel channel = ctx.channel();
        channel.attr(SESSION_ATTR_KEY)
                .set(sessionManageService.addChannel(ctx));
        log.debug("TCP创建连接触发，channelId=[{}]", ctx.channel().id().asLongText());
        ctx.fireChannelActive();
    }

    @Override
    public void channelInactive(ChannelHandlerContext ctx) {
        InetSocketAddress inetSocketAddress = (InetSocketAddress) ctx.channel().remoteAddress();
        String clientIp = inetSocketAddress.getAddress().getHostAddress();
        if(IPUtil.isInSLBRange(clientIp)) {
            return;
        }
        log.debug("TCP断开连接触发，channelId=[{}]", ctx.channel().id().asLongText());
        sessionManageService.delChannelById(ctx.channel().id().asLongText());
    }

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) {
        String socketString = ctx.channel().remoteAddress().toString();
        if (evt instanceof IdleStateEvent) {
            IdleStateEvent event = (IdleStateEvent) evt;
            if (event.state() == IdleState.READER_IDLE) {
                log.warn("Client: " + socketString + " READER_IDLE 读超时");
                ctx.disconnect();
            } else if (event.state() == IdleState.WRITER_IDLE) {
                log.warn("Client: " + socketString + " WRITER_IDLE 写超时");
                ctx.disconnect();
            } else if (event.state() == IdleState.ALL_IDLE) {
                log.warn("Client: " + socketString + " ALL_IDLE 总超时");
                ctx.disconnect();
            }
        }
    }
}
