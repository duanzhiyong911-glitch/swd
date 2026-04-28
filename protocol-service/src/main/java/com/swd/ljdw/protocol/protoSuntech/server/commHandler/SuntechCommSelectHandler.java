package com.swd.ljdw.protocol.protoSuntech.server.commHandler;

import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.common.channelHandler.command.AbstractCommSelectHandler;
import com.swd.ljdw.protocol.protoSuntech.common.PackageConstant;
import com.swd.ljdw.protocol.protoSuntech.service.coder.*;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.string.StringDecoder;
import io.netty.util.ReferenceCountUtil;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.nio.charset.StandardCharsets;
import java.util.*;

/**
 * @author LSY
 * @since 2022/5/5
 */
@Component
@ChannelHandler.Sharable
public class SuntechCommSelectHandler extends AbstractCommSelectHandler {

    private static final ChannelHandler STRING_DECODER = new StringDecoder();

    private static final Map<String,List<Class<? extends ChannelHandler>>> COMM_HANDLER_MAP_FOR_STR = new HashMap<>();
    private static final Map<Byte,List<Class<? extends ChannelHandler>>> COMM_HANDLER_MAP_FOR_ZIP = new HashMap<>();

    static {
        COMM_HANDLER_MAP_FOR_STR.put(PackageConstant.STATUS_REPORT, Arrays.asList(SuntechStatusReportDecoder.class, SuntechPositionCommHandler.class));
        COMM_HANDLER_MAP_FOR_STR.put(PackageConstant.EMERGENCY_REPORT, Arrays.asList(SuntechEmergencyReportDecoder.class, SuntechPositionCommHandler.class));
        COMM_HANDLER_MAP_FOR_STR.put(PackageConstant.EVENT_REPORT, Arrays.asList(SuntechEventReportDecoder.class, SuntechPositionCommHandler.class));
        COMM_HANDLER_MAP_FOR_STR.put(PackageConstant.ALERT_REPORT, Arrays.asList(SuntechAlertReportDecoder.class, SuntechPositionCommHandler.class));
        COMM_HANDLER_MAP_FOR_STR.put(PackageConstant.KEEP_ALIVE_REPORT, Arrays.asList(SuntechKeepAliveReportDecoder.class, SuntechKeepAliveReportCommHandler.class));
        COMM_HANDLER_MAP_FOR_STR.put(PackageConstant.CMD, Arrays.asList(SessionCheckHandler.class, SuntechCmdDecoder.class, SuntechCmdCommHandler.class));

        COMM_HANDLER_MAP_FOR_ZIP.put(PackageConstant.STATUS_REPORT_ZIP, Arrays.asList(SuntechStatusReportZipDecoder.class, SuntechPositionCommHandler.class));
        COMM_HANDLER_MAP_FOR_ZIP.put(PackageConstant.KEEP_ALIVE_REPORT_ZIP, Arrays.asList(SuntechKeepAliveReportZipDecoder.class, SuntechKeepAliveReportCommHandler.class));
    }

    @Override
    protected List<ChannelHandler> selectHandler(ChannelHandlerContext ctx, Object msg) {
        return isZip(msg) ? selectHandlerForZip(msg) : selectHandlerForString(msg);
    }

    /**
     * 是否是zip格式
     *
     * @param msg 消息
     * @return 是否是zip格式
     */
    private boolean isZip(Object msg) {
        byte startByte = ((ByteBuf) msg).getByte(PackageConstant.STX_INDEX_ZIP);
        return startByte == PackageConstant.START_SYMBOL_ZIP;
    }

    private List<ChannelHandler> selectHandlerForString(Object msg) {
        ByteBuf commBuffer = null;
        try {
            commBuffer = Unpooled.buffer(PackageConstant.COMM_START_LENGTH);
            ((ByteBuf) msg).getBytes(PackageConstant.COMM_START_INDEX, commBuffer);
            List<Class<? extends ChannelHandler>> classes = COMM_HANDLER_MAP_FOR_STR.getOrDefault(commBuffer.toString(StandardCharsets.UTF_8), Collections.emptyList());
            LinkedList<ChannelHandler> handlerList = new LinkedList<>();
            handlerList.addFirst(STRING_DECODER);
            for (Class<? extends ChannelHandler> clazz : classes) {
                handlerList.addFirst(applicationContext.getBean(clazz));
            }

            if (CollectionUtils.isEmpty(handlerList)) {
                handlerList.add(PASS_THROUGH_HANDLER);
            }
            return handlerList;
        } finally {
            ReferenceCountUtil.release(commBuffer);
        }
    }

    private List<ChannelHandler> selectHandlerForZip(Object msg) {
        Byte commMsg = ((ByteBuf) msg).getByte(PackageConstant.HDR_INDEX_ZIP);
        List<Class<? extends ChannelHandler>> classes = COMM_HANDLER_MAP_FOR_ZIP.getOrDefault(commMsg, Collections.emptyList());
        LinkedList<ChannelHandler> handlerList = new LinkedList<>();
        for (Class<? extends ChannelHandler> clazz : classes) {
            handlerList.addFirst(applicationContext.getBean(clazz));
        }

        if (CollectionUtils.isEmpty(handlerList)) {
            handlerList.add(PASS_THROUGH_HANDLER);
        }
        return handlerList;
    }
}
