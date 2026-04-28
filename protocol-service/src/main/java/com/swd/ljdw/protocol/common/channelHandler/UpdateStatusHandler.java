package com.swd.ljdw.protocol.common.channelHandler;

import com.swd.ljdw.protocol.pojo.Session;
import com.swd.ljdw.protocol.service.TerminalService;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.util.Attribute;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.Optional;

/**
 * @author LSY
 * @since 2021/12/2
 */
@Slf4j
@Component
@ChannelHandler.Sharable
public class UpdateStatusHandler extends ChannelInboundHandlerAdapter {

    @Autowired
    TerminalService terminalService;

    @Override
    public void channelReadComplete(ChannelHandlerContext ctx) throws Exception {
        String imei = getImei(ctx);
        if (Objects.nonNull(imei)) {
            //log.info("激活队列:设备上报:{}:时间{}:方法:UpdateStatusHandler",imei, DateTimeUtil.getNowTime());
            updateTerminalStatus(imei);
        }
        super.channelReadComplete(ctx);
    }

    String getImei(ChannelHandlerContext ctx) {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        if (Objects.nonNull(imei)) {
            return imei;
        }
        Attribute<Session> sessionAttr = ctx.channel().attr(SessionHandler.SESSION_ATTR_KEY);
        return Optional.ofNullable(sessionAttr)
                .map(Attribute::get)
                .map(Session::getImei)
                .orElse(null);
    }

    void updateTerminalStatus(String imei) {
        //绑定终端下发指令的队列
        terminalService.updateCmdSendQueue(imei);
        //更新最新通讯时间及首次激活
        terminalService.updatePacketTimeAndActiveTime(imei);
        //更新在线状态及统计
        terminalService.updateOnline(imei);
        //处理离线指令
        terminalService.sendOfflineCmd(imei);
    }
}
