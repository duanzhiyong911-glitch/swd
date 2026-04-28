package com.swd.ljdw.protocol.protoJT808OBD2.server.commHandler;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommHandler;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PacketUtil;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.AttachFileInfoMsg;

import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2022/11/9
 */
@Slf4j
@Component
@ChannelHandler.Sharable
public class AttachFileInfoCommHandler extends AbstractCommHandler<AttachFileInfoMsg> {
    @Override
    protected Object process(ChannelHandlerContext ctx, AttachFileInfoMsg msg) throws Exception {
        log.info("文件信息={}", JSON.toJSONString(msg));
        return PacketUtil.getPlatformReplyCommBody(ctx, PackageConstant.PLATFORM_REPLY_COMM_SUCCESS);
    }
}
