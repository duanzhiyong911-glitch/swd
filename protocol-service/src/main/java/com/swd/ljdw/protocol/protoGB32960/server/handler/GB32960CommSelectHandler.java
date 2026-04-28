package com.swd.ljdw.protocol.protoGB32960.server.handler;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommSelectHandler;
import com.swd.ljdw.protocol.protoGB32960.common.PackageConstant;
import com.swd.ljdw.protocol.protoGB32960.server.codec.CustomCommandRespDecoder;
import com.swd.ljdw.protocol.protoGB32960.server.codec.HeartbeatMsgDecoder;
import com.swd.ljdw.protocol.protoGB32960.server.codec.LoginMsgDecoder;
import com.swd.ljdw.protocol.protoGB32960.server.codec.RealTimeInfoMsgDecoder;
import com.swd.ljdw.protocol.protoGB32960.server.commHandler.CustomCommandRespCommHandler;
import com.swd.ljdw.protocol.protoGB32960.server.commHandler.HeartbeatCommHandler;
import com.swd.ljdw.protocol.protoGB32960.server.commHandler.LoginCommHandler;
import com.swd.ljdw.protocol.protoGB32960.server.commHandler.RealTimeInfoCommHandler;
import com.swd.ljdw.protocol.util.BitOperator;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * GB32960协议命令选择处理器
 *
 * @author ch
 * @since 2025/9/10
 */
@Component
@ChannelHandler.Sharable
public class GB32960CommSelectHandler extends AbstractCommSelectHandler {


    private static final Map<Integer, List<Class<? extends ChannelHandler>>> COMM_HANDLER_MAP = new HashMap<>();

    static {
        // 登入
        COMM_HANDLER_MAP.put(PackageConstant.VEHICLE_LOGIN, Arrays.asList(LoginMsgDecoder.class, LoginCommHandler.class));
        // 实时信息上报
        COMM_HANDLER_MAP.put(PackageConstant.REAL_TIME_INFO, Arrays.asList(SessionCheckHandler.class, RealTimeInfoMsgDecoder.class, RealTimeInfoCommHandler.class));
        // 补发信息上报
        COMM_HANDLER_MAP.put(PackageConstant.RESEND_INFO, Arrays.asList(SessionCheckHandler.class, RealTimeInfoMsgDecoder.class, RealTimeInfoCommHandler.class));
        // 车辆登出
//        COMM_HANDLER_MAP.put(PackageConstant.VEHICLE_LOGOUT, Arrays.asList(SessionCheckHandler.class, VehicleLogoutMsgDecoder.class, VehicleLogoutCommHandler.class));
        // 心跳
        COMM_HANDLER_MAP.put(PackageConstant.HEART_BEATS, Arrays.asList(SessionCheckHandler.class, HeartbeatMsgDecoder.class, HeartbeatCommHandler.class));
        // 自定义指令消息回复
        COMM_HANDLER_MAP.put(PackageConstant.CUSTOM_COMMAND_MSG_RESP, Arrays.asList(SessionCheckHandler.class, CustomCommandRespDecoder.class, CustomCommandRespCommHandler.class));
    }

    @Override
    protected List<ChannelHandler> selectHandler(ChannelHandlerContext ctx, Object msg) {
        ByteBuf byteBuf = ((ByteBuf) msg);
        int commMsg = BitOperator.oneByteToInteger(byteBuf.getByte(PackageConstant.MSG_ID_INDEX));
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
