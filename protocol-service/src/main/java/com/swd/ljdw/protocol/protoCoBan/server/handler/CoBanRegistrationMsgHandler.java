package com.swd.ljdw.protocol.protoCoBan.server.handler;

import com.swd.ljdw.protocol.common.channelHandler.SessionHandler;
import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.LoginEvent;
import com.swd.ljdw.protocol.pojo.LoginMsg;
import com.swd.ljdw.protocol.pojo.Session;
import com.swd.ljdw.protocol.protoCoBan.pojo.CoBanCommonRespMsg;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.util.AttributeUtil;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * @author ch
 * @since 2024/8/12
 */
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class CoBanRegistrationMsgHandler extends AbstractCommHandler<LoginMsg> {
    @Autowired
    TerminalService terminalService;

    @Autowired
    private SessionManageService sessionManageService;

    @Override
    protected Object process(ChannelHandlerContext ctx, LoginMsg msg) throws Exception {
        String imei = msg.getImei();
        if (!terminalService.isTerminalExist(imei)) {
            Session session = ctx.channel().attr(SessionHandler.SESSION_ATTR_KEY).get();
            sessionManageService.delChannelById(session.getChannelId());
            throw new SecurityException("平台未添加imei=" + imei);
        }
        ctx.fireUserEventTriggered(new LoginEvent(imei, AttributeUtil.getProtocolName(ctx)));
        return CoBanCommonRespMsg.builder().msg("LOAD").build();
    }
}
