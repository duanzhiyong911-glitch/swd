package com.swd.ljdw.protocol.protoJT808OBD2.server.commHandler;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.DriverIdCollectionMsg;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;

/**
 * 驾驶员身份信息采集消息处理器 0x0702
 * 返回8001平台通用应答
 * @author xJh
 * @since 2026/2/2
 */
@Component
@ChannelHandler.Sharable
public class DriverIdCollectionCommHandler extends AbstractCommHandler<DriverIdCollectionMsg> {
    @Override
    protected Object process(ChannelHandlerContext ctx, DriverIdCollectionMsg msg) throws Exception {
        return PacketUtil.getPlatformReplyCommBody(ctx, PackageConstant.PLATFORM_REPLY_COMM_SUCCESS);
    }
}
