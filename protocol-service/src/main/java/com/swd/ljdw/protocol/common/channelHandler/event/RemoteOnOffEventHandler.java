package com.swd.ljdw.protocol.common.channelHandler.event;

import com.swd.ljdw.protocol.common.event.RemoteOnOffEvent;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.service.TerminalService;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ChannelHandler.Sharable
public class RemoteOnOffEventHandler extends ChannelInboundHandlerAdapter {

    @Autowired
    TerminalService terminalService;
    /**
     * 远程开机状态
     */
    public static final String REMOTE_ON_STATUS = "1";
    /**
     * 远程关机状态
     */
    public static final String REMOTE_OFF_STATUS = "0";

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof RemoteOnOffEvent) {
            remoteSwitch(ctx, (RemoteOnOffEvent) evt);
        }
        ctx.fireUserEventTriggered(evt);
    }

    /**
     * 远程开关机事件处理
     *
     * @param ctx
     * @param msg
     * @throws Exception
     */
    protected void remoteSwitch(ChannelHandlerContext ctx, RemoteOnOffEvent msg) throws Exception {
        String imei = msg.getImei();
//        String terRemoteOfflineStatus = terminalService.getTerRemoteOfflineStatus(imei);
//        if (!StringUtil.isEmpty(terRemoteOfflineStatus) && terRemoteOfflineStatus.equals(REMOTE_OFF_STATUS)) {
//            return;
//        }
        if (REMOTE_ON_STATUS.equals(msg.getOnOff())) {
            log.info("设备在线-远程开机-imei={}", imei);
            terminalService.updateTerRemoteOfflineStatus(imei, RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_NO);
            //更新最新通讯时间及首次激活
            terminalService.updatePacketTimeAndActiveTime(imei);
            //更新在线状态及统计
            terminalService.updateOnline(imei);
        }
        if (REMOTE_OFF_STATUS.equals(msg.getOnOff())) {
            log.info("设备在线-远程关机-imei={}", imei);
            terminalService.updateTerRemoteOfflineStatus(imei, RedisConstant.REDIS_TER_REMOTE_OFFLINE_STATUS_YES);
            //更新为远程关机，让设备离线
            terminalService.delOnlineCacheByImei(imei);
        }
    }
}
