package com.swd.ljdw.protocol.protoGT02.server.commHandler;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommSelectHandler;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.protoGT02.common.PackageConstant;
import com.swd.ljdw.protocol.protoGT02.server.codec.*;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.*;

/**
 * @author LSY
 * @since 2021/12/15
 */
@Component
@ChannelHandler.Sharable
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class GT02CommSelectHandler extends AbstractCommSelectHandler {
    private static final Map<String,List<Class<? extends ChannelHandler>>> COMM_HANDLER_MAP = new HashMap<>();

    static {
        COMM_HANDLER_MAP.put(PackageConstant.LOGIN_COMM, Arrays.asList(GT02LoginMsgDecoder.class, GT02LoginCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.HEART_BEAT_COMM, Arrays.asList(GT02HeartBeatMsgDecoder.class, GT02HeartBeatCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.HEART_BEAT_COMM_EXT, Arrays.asList(GT02HeartBeatMsgDecoder.class, GT02HeartBeatCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.GENERAL_INFORMATION_COMM, Arrays.asList(GT02GPSMsgDecoder.class, GT02PositionCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.GPS_COMM, Arrays.asList(GT02GPSMsgDecoder.class, GT02PositionCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.LBS_COMM, Arrays.asList(GT02LBSMsgDecoder.class, GT02PositionCommHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.CONFIRM_DATA_COMM, Arrays.asList(SessionCheckHandler.class, GT02ConfirmMsgHandler.class, GT02ConfirmCommHandler.class));
    }

    @Override
    protected List<ChannelHandler> selectHandler(ChannelHandlerContext ctx, Object msg) {
        String commMsg = ((String) msg).split(PacketShare.COMMA)[PackageConstant.COMM_INDEX];
        setCommAttr(ctx, commMsg);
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

    private void setCommAttr(ChannelHandlerContext ctx, String msg) {
        ctx.channel().attr(PackageConstant.COMM_ATTR_KEY).set(msg);
    }


}
