package com.swd.ljdw.protocol.protoJT808OBD2.server.commHandler;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.HeartBeatMsg;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2022/9/9
 */
@Component
@ChannelHandler.Sharable
public class HeartBeatCommHandler extends AbstractCommHandler<HeartBeatMsg> {
    @Override
    protected Object process(ChannelHandlerContext ctx, HeartBeatMsg msg) throws Exception {
        return PacketUtil.getPlatformReplyCommBody(ctx, PackageConstant.PLATFORM_REPLY_COMM_SUCCESS);
    }
}
