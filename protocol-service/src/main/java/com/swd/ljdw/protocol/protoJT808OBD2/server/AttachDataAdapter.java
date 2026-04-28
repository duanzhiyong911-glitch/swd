package com.swd.ljdw.protocol.protoJT808OBD2.server;

import com.swd.ljdw.protocol.protoJT808OBD2.server.codec.AttachDataMsgDecoder;
import com.swd.ljdw.protocol.protoJT808OBD2.server.commHandler.AttachDataCommHandler;
import io.netty.buffer.ByteBuf;
import io.netty.channel.*;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import io.netty.util.Attribute;
import io.netty.util.AttributeKey;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2022/11/10
 */
@Component
@ChannelHandler.Sharable
public class AttachDataAdapter extends ChannelInboundHandlerAdapter {
    private static final int START_INDEX = 0;

    /** 文件数据上传码流数据报文固定帧头 */
    private static final long ATTACH_DATA_FRAME_HEADER = 0x30316364;

    public static final String HANDLER_NAME = "attachDataAdapter";

    public static final AttributeKey<Boolean> FINISHED_ATTR_KEY = AttributeKey.valueOf("finished");
    public static final AttributeKey<List<String>> DISPOSABLE_HANDLER_LIST_ATTR_KEY = AttributeKey.valueOf("disposableHandlerList");

    @Autowired
    private AttachDataCommHandler attachDataCommHandler;

    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
        ByteBuf byteBuf = (ByteBuf) msg;
        long frameHeader = byteBuf.getUnsignedInt(START_INDEX);
        ChannelPipeline pipeline = ctx.pipeline();
        Channel channel = ctx.channel();
        List<String> disposableHandlerList = channel.attr(DISPOSABLE_HANDLER_LIST_ATTR_KEY).get();
        try {
            if (frameHeader == ATTACH_DATA_FRAME_HEADER) {
                disposableHandlerList = new ArrayList<>();
                channel.attr(DISPOSABLE_HANDLER_LIST_ATTR_KEY).set(disposableHandlerList);
                disposableHandlerList.add(AttachDataCommHandler.HANDLER_NAME);
                pipeline.addAfter(HANDLER_NAME, AttachDataCommHandler.HANDLER_NAME, attachDataCommHandler);
                disposableHandlerList.add(AttachDataMsgDecoder.HANDLER_NAME);
                pipeline.addAfter(HANDLER_NAME, AttachDataMsgDecoder.HANDLER_NAME, new AttachDataMsgDecoder());
                disposableHandlerList.add(LengthFieldBasedFrameDecoder.class.getSimpleName());
                pipeline.addAfter(HANDLER_NAME, LengthFieldBasedFrameDecoder.class.getSimpleName(), new LengthFieldBasedFrameDecoder(Integer.MAX_VALUE, 58, 4, 0, 0));
            }
            super.channelRead(ctx, byteBuf);
        } catch (Exception e) {
            if (!CollectionUtils.isEmpty(disposableHandlerList)) {
                for (String disposable : disposableHandlerList) {
                    pipeline.remove(disposable);
                }
            }
            throw e;
        } finally {
            Attribute<Boolean> attr = channel.attr(FINISHED_ATTR_KEY);
            Boolean finished = attr.get();
            if (Objects.nonNull(finished) && finished) {
                attr.set(Boolean.FALSE);
                for (String disposable : disposableHandlerList) {
                    pipeline.remove(disposable);
                }
            }
        }
    }
}
