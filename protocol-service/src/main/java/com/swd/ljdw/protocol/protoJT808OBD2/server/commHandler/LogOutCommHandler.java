package com.swd.ljdw.protocol.protoJT808OBD2.server.commHandler;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.LogOutMsg;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2022/9/9
 */
@Component
@ChannelHandler.Sharable
public class LogOutCommHandler extends AbstractCommHandler<LogOutMsg> {
    @Override
    protected Object process(ChannelHandlerContext ctx, LogOutMsg msg) throws Exception {
        return PacketUtil.getPlatformReplyCommBody(ctx, PackageConstant.PLATFORM_REPLY_COMM_SUCCESS);
    }

    @Override
    protected ChannelFutureListener writeAndFlushListener(ChannelHandlerContext ctx, LogOutMsg msg, Object process) {
        return ChannelFutureListener.CLOSE;
    }
}
