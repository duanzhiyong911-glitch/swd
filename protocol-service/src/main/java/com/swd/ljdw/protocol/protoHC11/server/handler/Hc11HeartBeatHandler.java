package com.swd.ljdw.protocol.protoHC11.server.handler;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.protoHC11.common.PackageConstant;
import com.swd.ljdw.protocol.protoHC11.entity.Hc11CommonRespMsg;
import com.swd.ljdw.protocol.protoHC11.entity.Hc11HeartbeatMsg;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class Hc11HeartBeatHandler extends AbstractCommHandler<Hc11HeartbeatMsg> {
    @Override
    protected Object process(ChannelHandlerContext ctx, Hc11HeartbeatMsg msg) throws Exception {
        return Hc11CommonRespMsg.builder().msg(PackageConstant.HC11_HEART_BEAT_MSG_ID).build();
    }
}
