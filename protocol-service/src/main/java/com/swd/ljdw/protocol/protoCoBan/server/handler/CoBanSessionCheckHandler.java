package com.swd.ljdw.protocol.protoCoBan.server.handler;

import com.swd.ljdw.protocol.common.channelHandler.SessionHandler;
import com.swd.ljdw.protocol.pojo.Session;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.service.TerminalService;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Slf4j
@Component
@ChannelHandler.Sharable
public class CoBanSessionCheckHandler extends SimpleChannelInboundHandler<String> {
    @Autowired
    private SessionManageService sessionManageService;
    @Autowired
    private TerminalService terminalService;

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, String msg) throws Exception {
        Session session = ctx.channel().attr(SessionHandler.SESSION_ATTR_KEY).get();

        String imei;
        if (Objects.isNull(session)
                || Objects.isNull(imei = session.getImei())) {
            log.error("非登录包，imei为空");
            return;
        }

        if (!terminalService.isTerminalExist(imei)) {
            log.error("平台未添加imei={}", imei);
            sessionManageService.delChannelById(session.getChannelId());
            return;
        }
        ctx.fireChannelRead(msg);
    }
}
