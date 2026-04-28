package com.swd.ljdw.protocol.protoHC11.server.handler;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.RemoteOnOffEvent;
import com.swd.ljdw.protocol.protoHC11.entity.Hc11StatusSyncMsg;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class Hc11StatusSyncHandler extends AbstractCommHandler<Hc11StatusSyncMsg> {
    @Override
    protected Object process(ChannelHandlerContext ctx, Hc11StatusSyncMsg msg) throws Exception {
        String imei = msg.getImei();
        RemoteOnOffEvent remoteOnOffEvent = RemoteOnOffEvent.builder().imei(imei).onOff(msg.getOnOff()).build();
        // 触发远程开关机事件
        ctx.fireUserEventTriggered(remoteOnOffEvent);
        return null;
    }
}
