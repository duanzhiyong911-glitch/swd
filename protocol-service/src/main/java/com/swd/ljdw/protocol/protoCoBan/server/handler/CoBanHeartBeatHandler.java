package com.swd.ljdw.protocol.protoCoBan.server.handler;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.protoCoBan.pojo.CoBanCommonRespMsg;
import com.swd.ljdw.protocol.protoCoBan.pojo.CoBanHeartbeatMsg;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

/**
 * @author ch
 * @since 2024/8/12
 */
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class CoBanHeartBeatHandler extends AbstractCommHandler<CoBanHeartbeatMsg> {
    @Override
    protected Object process(ChannelHandlerContext ctx, CoBanHeartbeatMsg msg) throws Exception {
        return CoBanCommonRespMsg.builder().msg(msg.getMsg()).build();
    }
}
