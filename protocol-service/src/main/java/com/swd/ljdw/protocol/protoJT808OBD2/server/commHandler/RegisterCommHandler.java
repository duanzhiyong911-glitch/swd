package com.swd.ljdw.protocol.protoJT808OBD2.server.commHandler;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.LoginEvent;
import com.swd.ljdw.protocol.pojo.LoginMsg;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.util.AttributeUtil;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

/**
 * @author LSY
 * @since 2022/9/8
 */
@Component
@ChannelHandler.Sharable
public class RegisterCommHandler extends AbstractCommHandler<LoginMsg> {
    private static final int BODY_LENGTH = 18;
    private static final byte SUCCESS = 0;

    /**
     * 消息体长度固定
     */
    private static final int NEW_BODY_LENGTH = 3;

    @Override
    protected Object process(ChannelHandlerContext ctx, LoginMsg msg) throws Exception {
        ctx.fireUserEventTriggered(new LoginEvent(msg.getImei(), AttributeUtil.getProtocolName(ctx)));
        Channel channel = ctx.channel();
//        channel.attr(PackageConstant.MSG_PROPERTIES_ATTR_KEY).set(Unpooled.copyShort(NEW_BODY_LENGTH + msg.getImei().length()));
        channel.attr(PackageConstant.MSG_ID_ATTR_KEY).set(Unpooled.copyShort(PackageConstant.REGISTER_COMM_REPLY));
        ByteBuf body = Unpooled.buffer(BODY_LENGTH);
        body.writeBytes(Unpooled.copiedBuffer(channel.attr(PackageConstant.MSG_FLOW_ID_ATTR_KEY).get()))
                .writeByte(SUCCESS)
                .writeCharSequence(msg.getImei(), StandardCharsets.UTF_8);
        channel.attr(PackageConstant.MSG_PROPERTIES_ATTR_KEY).set(Unpooled.copyShort(body.readableBytes()));
        return body;
    }
}
