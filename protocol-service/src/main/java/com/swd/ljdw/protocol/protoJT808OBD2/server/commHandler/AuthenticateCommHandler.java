package com.swd.ljdw.protocol.protoJT808OBD2.server.commHandler;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.common.event.LoginEvent;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.AuthenticateMsg;
import com.swd.ljdw.protocol.util.AttributeUtil;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @author LSY
 * @since 2022/9/9
 */
@Slf4j
@Component
@ChannelHandler.Sharable
public class AuthenticateCommHandler extends AbstractCommHandler<AuthenticateMsg> {
    @Override
    protected Object process(ChannelHandlerContext ctx, AuthenticateMsg msg) throws Exception {
        ByteBuf body;
        if (Objects.equals(msg.getAuthCode(), msg.getImei())) {
            ctx.fireUserEventTriggered(new LoginEvent(msg.getImei(), AttributeUtil.getProtocolName(ctx)));
            body = PacketUtil.getPlatformReplyCommBody(ctx, PackageConstant.PLATFORM_REPLY_COMM_SUCCESS);
        } else {
            log.error("终端鉴权失败，imei={}, authCode={}", msg.getImei(), msg.getAuthCode());
            body = PacketUtil.getPlatformReplyCommBody(ctx, PackageConstant.PLATFORM_REPLY_COMM_FAIL);
        }
        return body;
    }
}
