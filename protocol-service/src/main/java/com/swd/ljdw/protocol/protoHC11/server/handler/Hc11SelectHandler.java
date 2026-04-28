package com.swd.ljdw.protocol.protoHC11.server.handler;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommSelectHandler;
import com.swd.ljdw.protocol.protoHC11.common.PackageConstant;
import com.swd.ljdw.protocol.protoHC11.entity.PackageData;
import com.swd.ljdw.protocol.protoHC11.server.codec.decoder.*;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.*;

@Component
@ChannelHandler.Sharable
public class Hc11SelectHandler extends AbstractCommSelectHandler {

    private static final Map<Object, List<Class<? extends ChannelHandler>>> COMM_HANDLER_MAP = new HashMap<>();

    static {
        COMM_HANDLER_MAP.put(PackageConstant.HC11_TIMING_MSG_ID, Arrays.asList(Hc11TimingDecoder.class, Hc11TimingHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.HC11_ICCID_MSG_ID, Arrays.asList(Hc11IccidDecoder.class, Hc11ICCIDHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.HC11_HEART_BEAT_MSG_ID, Arrays.asList(Hc11HeartbeatDecoder.class, Hc11HeartBeatHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.HC11_HEART_BEAT_MSG_ID_EXT, Arrays.asList(Hc11HeartbeatLK2Decoder.class, Hc11HeartBeatLK2Handler.class));
        COMM_HANDLER_MAP.put(PackageConstant.HC11_REPAIR_SEND_MSG_ID, Arrays.asList(Hc11BlindSpotDecoder.class, Hc11BlindSpotHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.HC11_POSITION_MSG_ID, Arrays.asList(Hc11PositionDecoder.class, Hc11PositionHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.HC11_ALARM_MSG_ID, Arrays.asList(Hc11AlarmDecoder.class, Hc11AlarmHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.HC11_STATE_SYNC_MSG_ID, Arrays.asList(Hc11StatusSyncDecoder.class, Hc11StatusSyncHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.HC11_COMMAND_RESP_MSG_ID, Arrays.asList(Hc11CommandRespDecoder.class, Hc11CommandRespHandler.class));
        COMM_HANDLER_MAP.put(PackageConstant.HC11_VOICE_MSG_ID, Arrays.asList(Hc11VoiceDecoder.class, Hc11VoiceHandler.class));
    }

    @Override
    protected List<ChannelHandler> selectHandler(ChannelHandlerContext ctx, Object msg) {
        PackageData packageData = (PackageData) msg;

        String msgId = (String) packageData.getMsgHeader().getMsgId();
        msgId = msgId.toUpperCase();
        if (PackageConstant.HC11_COMMAND_REPLY_LIST.contains(msgId)) {
            msgId = PackageConstant.HC11_COMMAND_RESP_MSG_ID;
        }
        List<Class<? extends ChannelHandler>> classes = COMM_HANDLER_MAP.getOrDefault(msgId, Collections.emptyList());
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
