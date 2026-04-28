package com.swd.ljdw.protocol.common.channelHandler.command;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.util.Attribute;
import io.netty.util.ReferenceCountUtil;
import lombok.extern.slf4j.Slf4j;

import java.util.Optional;

/**
 * @author LSY
 * @since 2021/11/1
 */
@Slf4j
@ChannelHandler.Sharable
public class PassThroughHandler<T> extends AbstractCommHandler<T> {

    @Override
    protected Object process(ChannelHandlerContext ctx, T msg) {
        String imei = Optional.ofNullable(ctx)
                .map(ChannelHandlerContext::channel)
                .map(channel -> channel.attr(SessionCheckHandler.IMEI_ATTR_KEY))
                .map(Attribute::get)
                .orElse(null);
        Object logMsg = msg;
        if (msg instanceof ByteBuf) {
            logMsg = HexStringUtils.splitHexString((ByteBuf) msg);
        }
        ReferenceCountUtil.release(msg);
        log.error("[未知消息类型] imei={} msg={}", imei, logMsg);
        return null;
    }
}
