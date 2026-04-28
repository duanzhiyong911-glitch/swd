package com.swd.ljdw.protocol.protoGB32960.server.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.common.channelHandler.event.CmdReplyEventHandler;
import com.swd.ljdw.protocol.constant.RedisConstant;
import com.swd.ljdw.protocol.protoGB32960.common.PackageConstant;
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

import static com.swd.ljdw.protocol.protoGB32960.common.PackageConstant.*;


/**
 * GB32960命令编码器
 *
 * @author ch
 * @since 2025/9/11
 */
@Component
@ChannelHandler.Sharable
public class GB32960CmdEncoder extends MessageToByteEncoder<ByteBuf> {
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

            // 设置命令标识
            ctx.channel().attr(MSG_ID_ATTR_KEY).set(Unpooled.buffer(PackageConstant.MSG_ID_LENGTH).writeByte(PackageConstant.CUSTOM_COMMAND));
            // 设置应答标识
            ctx.channel().attr(RESP_FLAG_ATTR_KEY).set(Unpooled.buffer(PackageConstant.RESPONSE_FLAG_LENGTH).writeByte(PackageConstant.COMMAND));
            // 设置加密方式
            ctx.channel().attr(ENCRYPTION_METHOD_ATTR_KEY).set(Unpooled.buffer(PackageConstant.ENCRYPTION_METHOD_LENGTH).writeByte(PackageConstant.ENCRYPTION_NONE));
            // 设置数据单元长度
            ctx.channel().attr(DATA_UNIT_LENGTH_ATTR_KEY).set(Unpooled.buffer(PackageConstant.DATA_UNIT_LENGTH_LENGTH).writeShort(msg.readableBytes()));

            // 设置流水号
            channel.attr(CmdReplyEventHandler.DOWN_FLOW_ID_ATTR_KEY).set(downFlowId);
            out.writeBytes(msg);
        } finally {
            if (notFoundFlag) {
                PlatformFlagContext.reset();
            }
        }
    }
}
