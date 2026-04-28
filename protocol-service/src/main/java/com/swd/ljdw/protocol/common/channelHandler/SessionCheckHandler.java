package com.swd.ljdw.protocol.common.channelHandler;

import com.swd.ljdw.protocol.pojo.Session;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.util.AttributeKey;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @author LSY
 * @since 2021/11/17
 */
@Slf4j
@Component
@ChannelHandler.Sharable
public class SessionCheckHandler extends ChannelInboundHandlerAdapter {

    public static final String IMEI_KEY = "IMEI";
    public static final AttributeKey<String> IMEI_ATTR_KEY = AttributeKey.valueOf(IMEI_KEY);


    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        Channel channel = ctx.channel();
        Session session = channel.attr(SessionHandler.SESSION_ATTR_KEY).get();
        String imei;
        if (Objects.isNull(session)
                || Objects.isNull(imei = session.getImei())) {
            log(msg);
            return;
        }
        channel.attr(IMEI_ATTR_KEY).set(imei);
        ctx.fireChannelRead(msg);
    }

    private void log(Object msg) {
        if (msg instanceof ByteBuf) {
            log.error("imei为空, origin={}", HexStringUtils.splitHexString((ByteBuf) msg));
        } else {
            log.error("imei为空, origin={}", msg);
        }
    }
}
