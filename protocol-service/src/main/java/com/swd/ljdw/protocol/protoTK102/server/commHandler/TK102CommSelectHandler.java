package com.swd.ljdw.protocol.protoTK102.server.commHandler;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommSelectHandler;
import com.swd.ljdw.protocol.protoTK102.common.PackageConstant;
import com.swd.ljdw.protocol.protoTK102.service.*;
import com.swd.ljdw.protocol.protoTK102.service.codec.*;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * 命令选择器
 *
 * @author LSY
 * @since 2021/11/1
 */
@Component
@ChannelHandler.Sharable
public class TK102CommSelectHandler extends AbstractCommSelectHandler {

    private static final int COMM_START_INDEX = 13;
    private static final int COMM_LENGTH = 4;
    private static final int COMM_END_INDEX = COMM_START_INDEX + COMM_LENGTH;
    private static final Map<String,List<Class<? extends ChannelHandler>>> COMM_HANDLER_MAP = new HashMap<>();

    static {
        COMM_HANDLER_MAP.put(PackageConstant.LOGIN_COMM, Arrays.asList(TK102LoginMsgDecoder.class, TK102LoginCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.HANDSHAKE_COMM, Arrays.asList(TK102HandShakeMsgDecoder.class, TK102HandShakeCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.LBS_COMM, Arrays.asList(SessionCheckHandler.class, LBSMsgDecoder.class, PositionCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.SUPLBS_COMM, Arrays.asList(SessionCheckHandler.class, LBSMsgDecoder.class, PositionCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.GPS_COMM, Arrays.asList(SessionCheckHandler.class, GpsMsgDecoder.class, PositionCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.COMPENSATION_COMM, Arrays.asList(SessionCheckHandler.class, GpsMsgDecoder.class, PositionCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.ALARM_COMM, Arrays.asList(SessionCheckHandler.class, AlarmMsgDecoder.class, AlarmCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.ALARM_EX_COMM, Arrays.asList(SessionCheckHandler.class, AlarmExtMsgDecoder.class, AlarmExtCommHandler.class));
    }

    @Override
    protected List<ChannelHandler> selectHandler(ChannelHandlerContext ctx, Object msg) {
        String commMsg = ((String) msg).substring(COMM_START_INDEX, COMM_END_INDEX);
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
