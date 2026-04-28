package com.swd.ljdw.protocol.protoIridium.server.handler;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommSelectHandler;
import com.swd.ljdw.protocol.protoIridium.common.PackageConstant;
import com.swd.ljdw.protocol.protoIridium.server.codec.decoder.IridiumUploadDecoder;
import com.swd.ljdw.protocol.protoIridium.server.commHandler.IridiumContentDataCommHandler;
import com.swd.ljdw.protocol.util.BitOperator;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.*;

@Component
@ChannelHandler.Sharable
public class IridiumSelectHandler extends AbstractCommSelectHandler {
    private static final int COMM_START_INDEX = 0;

    private static final Map<Object, List<Class<? extends ChannelHandler>>> COMM_HANDLER_MAP = new HashMap<>();

    static {
        COMM_HANDLER_MAP.put(PackageConstant.MESSAGE_UPLOAD_COMMAND, Arrays.asList(IridiumUploadDecoder.class, IridiumContentDataCommHandler.class));
    }

    @Override
    protected List<ChannelHandler> selectHandler(ChannelHandlerContext ctx, Object msg) {
        byte commMsgByte = ((ByteBuf) msg).getByte(COMM_START_INDEX);
        Integer commMsg = BitOperator.oneByteToInteger(commMsgByte);
        List<Class<? extends ChannelHandler>> classes = COMM_HANDLER_MAP.getOrDefault(commMsg, Collections.emptyList());
        LinkedList<ChannelHandler> handlerList = new LinkedList<>();
        for (Class<? extends ChannelHandler> clazz : classes) {
            // 由于添加到pipeline时是遍历添加到commSelectHandler后，所以需要倒序添加到列表
            handlerList.addFirst(applicationContext.getBean(clazz));
        }

        if (CollectionUtils.isEmpty(handlerList)) {
            handlerList.add(PASS_THROUGH_HANDLER);
        }
        return handlerList;
    }
}
