package com.swd.ljdw.protocol.protoJT808OBD2.server.commHandler;


import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.CmdReplyEvent;
import com.swd.ljdw.protocol.pojo.CmdReplyMsg;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

/**
 * 短信应答透传协议处理器
 * 消息ID：0x1300
 *
 */
@Component
@ChannelHandler.Sharable
public class SmsReplyCommHandler extends AbstractCommHandler<CmdReplyMsg> {
    @Override
    protected Object process(ChannelHandlerContext ctx, CmdReplyMsg msg) throws Exception {
        ctx.fireUserEventTriggered(new CmdReplyEvent(msg));
        return null;
    }
}
