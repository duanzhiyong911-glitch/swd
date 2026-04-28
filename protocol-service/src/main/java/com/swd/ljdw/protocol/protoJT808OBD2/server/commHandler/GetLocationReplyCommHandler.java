package com.swd.ljdw.protocol.protoJT808OBD2.server.commHandler;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.CmdReplyEvent;
import com.swd.ljdw.protocol.common.event.PositionEvent;
import com.swd.ljdw.protocol.constant.TerControlConstant;
import com.swd.ljdw.protocol.pojo.CmdReplyMsg;
import com.swd.ljdw.protocol.pojo.Position;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * @author LSY
 * @since 2023/4/18
 */
@Component
@ChannelHandler.Sharable
public class GetLocationReplyCommHandler extends AbstractCommHandler<CmdReplyMsg> {

    private static final String OK = "OK";

    @Override
    protected Object process(ChannelHandlerContext ctx, CmdReplyMsg msg) throws Exception {
        if (msg.getControlRet() == TerControlConstant.CONTROL_RET_RSP_SUCC) {
            Optional.of(msg)
                    .map(CmdReplyMsg::getControlRspData)
                    .map(controlRspData -> JSON.parseObject(controlRspData, Position.class))
                    .map(PositionEvent::new)
                    .ifPresent(ctx::fireUserEventTriggered);
            msg.setControlRspData(OK);
        }
        ctx.fireUserEventTriggered(new CmdReplyEvent(msg));
        return null;
    }
}
