package com.swd.ljdw.protocol.protoJT808OBD2.server.codec;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.protoJT808OBD2.pojo.LogOutMsg;
import com.swd.ljdw.protocol.util.HexStringUtils;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author LSY
 * @since 2022/9/9
 */
@Slf4j
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class LogOutMsgDecoder extends ByteToMessageDecoder {
    @Override
    protected void decode(ChannelHandlerContext ctx, ByteBuf in, List<Object> out) throws Exception {
        String imei = ctx.channel().attr(SessionCheckHandler.IMEI_ATTR_KEY).get();
        log.info(">>>>>>>>>[终端注销],imei={},origin={}", imei, HexStringUtils.splitHexString(in));
        out.add(LogOutMsg.DEFAULT);
        in.skipBytes(in.readableBytes());
    }
}
