package com.swd.ljdw.protocol.protoJT808OBD2.server.event;

import com.swd.ljdw.protocol.common.event.PunchEvent;
import com.swd.ljdw.protocol.pojo.PunchMsg;
import com.swd.ljdw.protocol.service.MQProducer;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * @author Jaffer
 */
@Component
@ChannelHandler.Sharable
public class PunchEventHandler extends ChannelInboundHandlerAdapter {

    @Autowired
    private MQProducer mqProducer;

    @Override
    public void userEventTriggered(ChannelHandlerContext ctx, Object evt) throws Exception {
        if (evt instanceof PunchEvent) {
            processPunch((PunchEvent) evt);
        }
        super.userEventTriggered(ctx, evt);
    }

    private void processPunch(PunchEvent evt) {
        PunchMsg punchMsg = Optional.ofNullable(evt)
                .map(PunchEvent::getPunchMsg)
                .orElseThrow(IllegalArgumentException::new);
        mqProducer.sendPunchMsg(punchMsg);
    }


}
