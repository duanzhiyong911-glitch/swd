package com.swd.ljdw.protocol.protoJT808OBD2.server.commHandler;


import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

/**
 * @author LJY
 * @since 2022/11/4
 */
@Component
@ChannelHandler.Sharable
public class MultimediaCommReplyHandler extends AbstractCommHandler {

    @Override
    protected Object process(ChannelHandlerContext ctx, Object msg) throws Exception {
        return PacketUtil.getPlatformReplyCommBody(ctx, PackageConstant.PLATFORM_REPLY_COMM_SUCCESS);
    }
}
