package com.swd.ljdw.protocol.protoTK102.service;

import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.util.AttributeKey;
import org.springframework.stereotype.Component;

/**
 * @author LSY
 * @since 2021/11/19
 */
@Component
@ChannelHandler.Sharable
public class TrackerIdHandler extends ChannelInboundHandlerAdapter {
    public static final String TRACKER_ID_KEY = "trackerId";
    public static final AttributeKey<String> TRACKER_ID_ATTR_KEY = AttributeKey.valueOf(TRACKER_ID_KEY);

    private static final int TRACKER_ID_START_INDEX = 1;
    private static final int TRACKER_ID_LENGTH = 12;
    private static final int TRACKER_ID_END_INDEX = TRACKER_ID_START_INDEX + TRACKER_ID_LENGTH;

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        if (msg instanceof String) {
            String trackerId = ((String) msg).substring(TRACKER_ID_START_INDEX, TRACKER_ID_END_INDEX);
            ctx.channel().attr(TRACKER_ID_ATTR_KEY).set(trackerId);
        }
        super.channelRead(ctx, msg);
    }
}
