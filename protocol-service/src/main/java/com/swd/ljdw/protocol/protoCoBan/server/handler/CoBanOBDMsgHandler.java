package com.swd.ljdw.protocol.protoCoBan.server.handler;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.protoCoBan.pojo.CoBanCommonRespMsg;
import com.swd.ljdw.protocol.protoCoBan.pojo.CoBanOBDMsg;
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
public class CoBanOBDMsgHandler extends AbstractCommHandler<CoBanOBDMsg> {
    @Override
    protected Object process(ChannelHandlerContext ctx, CoBanOBDMsg msg) throws Exception {
        return CoBanCommonRespMsg.builder().build();
    }
}
