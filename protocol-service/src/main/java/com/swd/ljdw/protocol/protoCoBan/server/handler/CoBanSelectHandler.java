package com.swd.ljdw.protocol.protoCoBan.server.handler;

import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommSelectHandler;
import com.swd.ljdw.protocol.protoCoBan.server.codec.*;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.*;

import static com.swd.ljdw.protocol.protoCoBan.common.PackageConstant.*;

/**
 * @author ch
 * @since 2024/8/12
 */
@Slf4j
@Component
@ChannelHandler.Sharable
public class CoBanSelectHandler extends AbstractCommSelectHandler {

    private static final Map<Object, List<Class<? extends ChannelHandler>>> COMM_HANDLER_MAP = new HashMap<>();

    static {
        COMM_HANDLER_MAP.put(REGISTER, Arrays.asList(CoBanRegistrationMsgDecoder.class, CoBanRegistrationMsgHandler.class));
        COMM_HANDLER_MAP.put(HEART_BEAT, Arrays.asList(CoBanHeartbeatDecoder.class, CoBanHeartBeatHandler.class));
        COMM_HANDLER_MAP.put(OBD, Arrays.asList(CoBanOBDMsgDecoder.class, CoBanOBDMsgHandler.class));
        COMM_HANDLER_MAP.put(POSITION, Arrays.asList(CoBanPositionDecoder.class, CoBanPositionHandler.class));
        COMM_HANDLER_MAP.put(PHOTO, Arrays.asList(CoBanPhotoDecoder.class, CoBanPhotoHandler.class));
    }

    @Override
    protected List<ChannelHandler> selectHandler(ChannelHandlerContext ctx, Object msg) {
        String sentence = (String) msg;

        // 确定消息标志
        String msgFlag = determineMessageFlag(sentence);

        List<Class<? extends ChannelHandler>> classes = COMM_HANDLER_MAP.getOrDefault(msgFlag, Collections.emptyList());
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

    /**
     * 获取消息标志
     *
     * @param sentence
     * @return
     */
    private String determineMessageFlag(String sentence) {
        if (isRegisterMessage(sentence)) {
            return REGISTER;
        } else if (isHeartBeatMessage(sentence)) {
            return HEART_BEAT;
        } else if (isOBDMessage(sentence)) {
            return OBD;
        } else if (isPhoto(sentence)) {
            return PHOTO;
        } else if (isStatusMessage(sentence)) {
            return STATUS;
        } else {
            return POSITION;
        }
    }

    // 登录
    private boolean isRegisterMessage(String sentence) {
        return sentence.contains("##,imei:") && sentence.length() <= 30;
    }

    // 心跳
    private boolean isHeartBeatMessage(String sentence) {
        return !sentence.isEmpty() && Character.isDigit(sentence.charAt(0));
    }

    // OBD
    private boolean isOBDMessage(String sentence) {
        return sentence.length() > 21 && sentence.substring(21, 24).contains("OBD");
    }

    // OBD
    private boolean isStatusMessage(String sentence) {
        return sentence.length() > 21 && sentence.substring(21, 27).contains("status");
    }

    // 照片数据包
    private boolean isPhoto(String sentence) {
        return sentence.startsWith("vr", 21);
    }
}
