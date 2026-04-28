package com.swd.ljdw.protocol.protoQG.service;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.LoginEvent;
import com.swd.ljdw.protocol.pojo.LoginMsg;
import com.swd.ljdw.protocol.protoQG.common.PackageConstant;
import com.swd.ljdw.protocol.util.AttributeUtil;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * @author LSY
 * @since 2021/12/8
 */
@Component
@ChannelHandler.Sharable
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class QGLoginCommHandler extends AbstractCommHandler<LoginMsg> {
    private static final int BODY_LENGTH = 11;
    private static final int SERVER_IP = 0;
    private static final int SERVER_PORT = 0;

    @Override
    protected Object process(ChannelHandlerContext ctx, LoginMsg msg) {
        ctx.fireUserEventTriggered(new LoginEvent(msg.getImei(), AttributeUtil.getProtocolName(ctx)));
        ByteBuf body = Unpooled.buffer(BODY_LENGTH);
        return body.writeByte(PackageConstant.SUCCESS)
                .writeInt(Math.toIntExact(LocalDateTime.now().minusHours(8L).toEpochSecond(ZoneOffset.UTC)))
                .writeInt(SERVER_IP)
                .writeShort(SERVER_PORT);
    }
}
