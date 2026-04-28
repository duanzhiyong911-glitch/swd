package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.common.channelHandler.event.CmdReplyEventHandler;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.service.RedisService;
import com.swd.ljdw.protocol.service.TerminalService;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2022/9/16
 */
@Component
@ChannelHandler.Sharable
public class CmdEncoder extends MessageToByteEncoder<ByteBuf> {
    @Autowired
    private RedisService redisService;
    @Autowired
    private TerminalService terminalService;

    @Override
    protected void encode(ChannelHandlerContext ctx, ByteBuf msg, ByteBuf out) {
        boolean notFoundFlag = false;
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        try {
            if (!PlatformFlagContext.exists()) {
                notFoundFlag = true;
                PlatformFlagContext.set(terminalService.getPlatformFlag(imei));
            }

            String downFlowId = redisService.get(RedisConstant.SerNo + imei);
            Channel channel = ctx.channel();
            channel.attr(PackageConstant.MSG_FLOW_ID_ATTR_KEY).set(Unpooled.copyShort(Integer.parseInt(downFlowId)));
            channel.attr(PackageConstant.MSG_PROPERTIES_ATTR_KEY).set(Unpooled.copyShort(msg.readableBytes()));
            channel.attr(CmdReplyEventHandler.DOWN_FLOW_ID_ATTR_KEY).set(downFlowId);
            out.writeBytes(msg);
        } finally {
            if (notFoundFlag) {
                PlatformFlagContext.reset();
            }
        }
    }
}
