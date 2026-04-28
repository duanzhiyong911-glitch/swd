package com.swd.ljdw.protocol.protoConcox.server.commHandler;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommSelectHandler;
import com.swd.ljdw.protocol.protoConcox.common.PackageConstant;
import com.swd.ljdw.protocol.protoConcox.service.codec.*;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * @author LSY
 * @since 2022/1/10
 */
@Component
@ChannelHandler.Sharable
public class ConcoxCommSelectHandler extends AbstractCommSelectHandler {
    private static final Map<Short,List<Class<? extends ChannelHandler>>> COMM_HANDLER_MAP = new HashMap<>();

    static {
        COMM_HANDLER_MAP.put(PackageConstant.LOGIN_COMM, Arrays.asList(ConcoxLoginMsgDecoder.class, ConcoxLoginCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.HEART_BEAT_COMM, Arrays.asList(SessionCheckHandler.class, ConcoxHeartBeatMsgDecoder.class, ConcoxHeartBeatCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.GPS_POSITION_COMM, Arrays.asList(SessionCheckHandler.class, ConcoxGPSPositionMsgDecoder.class, ConcoxPositionCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.GPS_ALARM_COMM, Arrays.asList(SessionCheckHandler.class, ConcoxGPSAlarmMsgDecoder.class, ConcoxPositionCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.GPS_LBS_POSITION_COMM, Arrays.asList(SessionCheckHandler.class, ConcoxGPSLBSPositionMsgDecoder.class, ConcoxPositionCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.LBS_POSITION_COMM, Arrays.asList(SessionCheckHandler.class, ConcoxLBSPositionMsgDecoder.class, ConcoxPositionCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.REPLY_COMM, Arrays.asList(SessionCheckHandler.class, ConcoxReplyMsgDecoder.class, ConcoxReplyCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.OLD_REPLY_COMM, Arrays.asList(SessionCheckHandler.class, ConcoxOldReplyMsgDecoder.class, ConcoxReplyCommHandler.class));
    }

    @Override
    protected List<ChannelHandler> selectHandler(ChannelHandlerContext ctx, Object msg) {
        int commStartIndex = getCommStartIndex(ctx);
        short commMsg = ((ByteBuf) msg).getUnsignedByte(commStartIndex);
        setCommAttr(ctx, commMsg);
        setBodyStartIndexAttr(ctx, commStartIndex + PackageConstant.COMM_LENGTH);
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

    private int getCommStartIndex(ChannelHandlerContext ctx){
        boolean isStartBy7878 = ctx.channel().attr(PackageConstant.IS_START_BY_7878_ATTR_KEY).get();
        if (isStartBy7878) {
            return PackageConstant.COMM_START_INDEX_7878;
        } else {
            return PackageConstant.COMM_START_INDEX_7979;
        }
    }

    private void setCommAttr(ChannelHandlerContext ctx, short commMsg) {
        ByteBuf commByteBuf = Unpooled.buffer(PackageConstant.COMM_LENGTH);
        commByteBuf.writeByte(commMsg);
        ctx.channel().attr(PackageConstant.COMM_ATTR_KEY).set(commByteBuf);
    }

    private void setBodyStartIndexAttr(ChannelHandlerContext ctx, int bodyStartIndex) {
        ctx.channel().attr(PackageConstant.BODY_START_INDEX_ATTR_KEY).set(bodyStartIndex);
    }
}
