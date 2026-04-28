package com.swd.ljdw.protocol.common.channelHandler.event;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.common.channelHandler.SessionHandler;
import com.swd.ljdw.protocol.common.event.LoginEvent;
import com.swd.ljdw.protocol.pojo.Session;
import com.swd.ljdw.protocol.service.AdaptiveTimeZonesServices;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import com.swd.ljdw.protocol.util.AttributeUtil;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * @author LSY
 * @since 2021/11/19
 */
@Component
@ChannelHandler.Sharable
public class LoginEventHandler extends ChannelInboundHandlerAdapter {

    @Autowired
    TerminalService terminalService;
    @Autowired
    private SessionManageService sessionManageService;
    @Autowired
    private AdaptiveTimeZonesServices adaptiveTimeZonesServices;

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) {
        if (evt instanceof LoginEvent) {
            conn(ctx, (LoginEvent) evt);
        }
        ctx.fireUserEventTriggered(evt);
    }

    private void conn(ChannelHandlerContext ctx, LoginEvent evt) {
        Session session = ctx.channel().attr(SessionHandler.SESSION_ATTR_KEY).get();
        if (Objects.isNull(session)) {
            throw new NoSuchElementException("can not found attributeKey of " + SessionHandler.SESSION_KEY);
        }

        String imei = evt.getImei();
        PlatformFlagContext.set(terminalService.getPlatformFlag(imei));
        if (!isTerminalExist(imei)) {
            sessionManageService.delChannelById(session.getChannelId());
            throw new SecurityException("平台未添加imei=" + imei);
        }
        session.setImei(imei);
        ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).set(imei);
        sessionManageService.addIMEI(session.getChannelId(), imei);
        updateTerminalProtoName(imei, AttributeUtil.getProtocolName(session.getCtx()));
        // 删除历史时区
        adaptiveTimeZonesServices.deleteTimeZone(imei);
    }

    boolean isTerminalExist(String imei) {
        return terminalService.isTerminalExist(imei);
    }



    void updateTerminalProtoName(String imei, String protoName) {
        terminalService.updateProtocalName(imei, protoName);
    }
}
