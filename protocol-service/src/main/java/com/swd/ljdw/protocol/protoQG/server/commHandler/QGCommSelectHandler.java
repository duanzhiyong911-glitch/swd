package com.swd.ljdw.protocol.protoQG.server.commHandler;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommSelectHandler;
import com.swd.ljdw.protocol.protoQG.common.PackageConstant;
import com.swd.ljdw.protocol.protoQG.service.*;
import com.swd.ljdw.protocol.protoQG.service.codec.*;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * @author LSY
 * @since 2021/12/7
 */
@Component
@ChannelHandler.Sharable
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class QGCommSelectHandler extends AbstractCommSelectHandler {
    private static final int COMM_START_INDEX = 1;
    private static final Map<Byte,List<Class<? extends ChannelHandler>>> COMM_HANDLER_MAP = new HashMap<>();

    static {
        COMM_HANDLER_MAP.put(PackageConstant.LOGIN_COMM, Arrays.asList(QGLoginMsgDecoder.class, QGLoginCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.HEART_BEAT_COMM, Arrays.asList(SessionCheckHandler.class, QGHeartBeatMsgDecoder.class, QGHeartBeatCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.SINGLE_LOCATION_COMM, Arrays.asList(SessionCheckHandler.class, QGSingleLocationMsgDecoder.class, QGPositionCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.MULTI_LOCATION_COMM, Arrays.asList(SessionCheckHandler.class, QGMultiLocationMsgDecoder.class, QGMultiPositionCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.COMPOSITE_LOCATION_COMM, Arrays.asList(SessionCheckHandler.class, QGCompositeLocationMsgDecoder.class, QGPositionCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.VOICE_UPLOAD_COMM, Arrays.asList(SessionCheckHandler.class, QGVoiceMsgDecoder.class, QGVoiceCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.ALARM_COMM, Arrays.asList(SessionCheckHandler.class, QGAlarmMsgDecoder.class, QGAlarmCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.DIRECTIVE_COMM, Arrays.asList(SessionCheckHandler.class, QGDirectiveMsgDecoder.class, QGDirectiveCommHandler.class));
    }

    @Override
    protected List<ChannelHandler> selectHandler(ChannelHandlerContext ctx, Object msg) {
        Byte commMsg = ((ByteBuf) msg).getByte(COMM_START_INDEX);
        List<Class<? extends ChannelHandler>> classes = COMM_HANDLER_MAP.get(commMsg);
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
