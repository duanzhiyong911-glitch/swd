package com.swd.ljdw.protocol.protoHC11.server.handler;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.common.channelHandler.SessionHandler;
import com.swd.ljdw.protocol.pojo.Session;
import com.swd.ljdw.protocol.protoHC11.common.PacketUtil;
import com.swd.ljdw.protocol.protoHC11.entity.PackageData;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import com.swd.ljdw.protocol.util.StringUtil;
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
public class Hc11CheckHandler extends SimpleChannelInboundHandler<PackageData> {
    @Autowired
    private SessionManageService sessionManageService;
    @Autowired
    private TerminalService terminalService;
    @Override
    protected void channelRead0(ChannelHandlerContext ctx, PackageData msg) throws Exception {
        Session session = ctx.channel().attr(SessionHandler.SESSION_ATTR_KEY).get();
        String deviceId = msg.getMsgHeader().getDeviceId();
        String imei = PacketUtil.deviceIdToImei(deviceId);
        PlatformFlagContext.set(terminalService.getPlatformFlag(imei));
        if (!terminalService.isTerminalExist(imei)) {
            log.warn("平台未添加imei={}", imei);
            sessionManageService.delChannelById(session.getChannelId());
            return;
        }
        if (!Objects.isNull(session) && StringUtil.isEmpty(session.getImei())) {
            session.setImei(imei);
            ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).set(imei);
            sessionManageService.addIMEI(session.getChannelId(), imei);
        }
        ctx.fireChannelRead(msg);
    }
}
