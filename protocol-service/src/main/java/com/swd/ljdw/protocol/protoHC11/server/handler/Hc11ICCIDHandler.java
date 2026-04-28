package com.swd.ljdw.protocol.protoHC11.server.handler;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.StatusEvent;
import com.swd.ljdw.protocol.pojo.TerminalStatus;
import com.swd.ljdw.protocol.protoHC11.common.PackageConstant;
import com.swd.ljdw.protocol.protoHC11.entity.Hc11CommonRespMsg;
import com.swd.ljdw.protocol.protoHC11.entity.Hc11IccIdMsg;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.StringJoiner;

@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class Hc11ICCIDHandler extends AbstractCommHandler<Hc11IccIdMsg> {
    @Override
    protected Object process(ChannelHandlerContext ctx, Hc11IccIdMsg msg) throws Exception {
        TerminalStatus terStatus = new TerminalStatus();
        terStatus.setImei(msg.getImei());
        terStatus.setIccid(msg.getIccId());
        ctx.fireUserEventTriggered(new StatusEvent(terStatus));

        StringJoiner respMsg = new StringJoiner(",");
        respMsg.add(PackageConstant.HC11_ICCID_MSG_ID).add("0");
        return Hc11CommonRespMsg.builder().msg(respMsg.toString()).build();
    }
}
