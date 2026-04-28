package com.swd.ljdw.protocol.protoJT808OBD2.server;

import com.swd.ljdw.protocol.common.channelHandler.*;
import com.swd.ljdw.protocol.common.channelHandler.codec.AttrFieldAppendEncoder;
import com.swd.ljdw.protocol.common.channelHandler.codec.ByteBufFieldAppendEncoder;
import com.swd.ljdw.protocol.common.channelHandler.codec.CalFieldAppendEncoder;
import com.swd.ljdw.protocol.common.channelHandler.codec.SymbolBasedFrameDecoder;
import com.swd.ljdw.protocol.common.channelHandler.event.*;
import com.swd.ljdw.protocol.common.channelHandler.exception.ExceptionHandler;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.protoJT808OBD2.common.PackageConstant;
import com.swd.ljdw.protocol.protoJT808OBD2.server.codec.CmdEncoder;
import com.swd.ljdw.protocol.protoJT808OBD2.server.codec.EscapeDecoder;
import com.swd.ljdw.protocol.protoJT808OBD2.server.codec.EscapeEncoder;
import com.swd.ljdw.protocol.protoJT808OBD2.server.event.AlarmEventHandler;
import com.swd.ljdw.protocol.protoJT808OBD2.server.event.PunchEventHandler;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.timeout.IdleStateHandler;
import io.netty.util.ReferenceCountUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * @author LSY
 * @since 2022/8/11
 */
@Component
public class ServerJT808OBD2ChannelInitializer extends ChannelInitializer<SocketChannel> {

    @Autowired
    private SessionHandler sessionHandler;
    @Autowired
    private AttachDataAdapter attachDataAdapter;
    @Autowired
    private AttachDataRereadHandler attachDataRereadHandler;
    @Autowired
    private UpdateStatusHandler updateStatusHandler;
    @Autowired
    private ExceptionHandler exceptionHandler;
    @Autowired
    private LoginEventHandler loginEventHandler;
    @Autowired
    private PositionEventHandler positionEventHandler;
    @Autowired
    private StatusEventHandler statusEventHandler;
    @Autowired
    private CmdReplyEventHandler cmdReplyEventHandler;
    @Autowired
    private VoiceEventHandler voiceEventHandler;
    @Autowired
    private VoiceChunkEventHandler voiceChunkEventHandler;
    @Autowired
    private MultimediaEventHandler multimediaEventHandler;
    @Autowired
    private AlarmEventHandler alarmEventHandler;
    @Autowired
    private JT808OBD2CommSelectInitializer commSelectInitializer;
    @Autowired
    private CmdEncoder cmdEncoder;
    @Autowired
    private VideoListEventHandler videoListEventHandler;
    @Autowired
    private PunchEventHandler punchEventHandler;
    @Autowired
    private PlatformFlagHandler platformFlagHandler;

    private static final CheckerHandler CHECKER_HANDLER = new BCCCheckerHandler(-2, 1, -2);
    private static final ByteBufAttrHandler MSG_ID_ATTR_HANDLER = new ByteBufAttrHandler(PackageConstant.MSG_ID_INDEX, PackageConstant.MSG_ID_INDEX + PackageConstant.MSG_ID_LENGTH, PackageConstant.MSG_ID_ATTR_KEY);
    private static final ByteBufAttrHandler PHONE_NUM_ATTR_HANDLER = new ByteBufAttrHandler(PackageConstant.PHONE_NUM_INDEX, PackageConstant.MSG_FLOW_ID_INDEX, PackageConstant.PHONE_NUM_ATTR_KEY);
    private static final ByteBufAttrHandler MSG_FLOW_ID_ATTR_HANDLER = new ByteBufAttrHandler(PackageConstant.MSG_FLOW_ID_INDEX, PackageConstant.MSG_FLOW_ID_INDEX + PackageConstant.MSG_FLOW_ID_LENGTH, PackageConstant.MSG_FLOW_ID_ATTR_KEY);
    private static final AttrFieldAppendEncoder<ByteBuf> MSG_ID_ATTR_APPEND_HANDLER = new AttrFieldAppendEncoder<>(PackageConstant.MSG_ID_ATTR_KEY, ReferenceCountUtil::retain, false);
    private static final AttrFieldAppendEncoder<ByteBuf> MSG_PROPERTIES_ATTR_APPEND_HANDLER = new AttrFieldAppendEncoder<>(PackageConstant.MSG_PROPERTIES_ATTR_KEY, ReferenceCountUtil::retain, true);
    private static final AttrFieldAppendEncoder<ByteBuf> PHONE_NUM_ATTR_APPEND_HANDLER = new AttrFieldAppendEncoder<>(PackageConstant.PHONE_NUM_ATTR_KEY, ReferenceCountUtil::retain);
    private static final AttrFieldAppendEncoder<ByteBuf> MSG_FLOW_ID_ATTR_APPEND_HANDLER = new AttrFieldAppendEncoder<>(PackageConstant.MSG_FLOW_ID_ATTR_KEY, ReferenceCountUtil::retain, true);
    private static final CalFieldAppendEncoder BCC_FIELD_APPEND_HANDLER = new CalFieldAppendEncoder(false, CalFieldAppendEncoder.CAL_BCC_FIELD);
    private static final ByteBufFieldAppendEncoder START_SYMBOL_APPEND_HANDLER = new ByteBufFieldAppendEncoder(PackageConstant.START_SYMBOL_BYTE_BUF);
    private static final ByteBufFieldAppendEncoder END_SYMBOL_APPEND_HANDLER = new ByteBufFieldAppendEncoder(false, PackageConstant.END_SYMBOL_BYTE_BUF);

    @Override
    protected void initChannel(SocketChannel ch) throws Exception {
        ChannelPipeline pipeline = ch.pipeline();
        pipeline.addLast(platformFlagHandler);
        pipeline.addLast(PacketShare.LOGGING_HANDLER);
        pipeline.addLast(new IdleStateHandler(PacketShare.readerIdleTime, PacketShare.writerIdleTime, PacketShare.allIdleTime, TimeUnit.MINUTES));
        pipeline.addLast(sessionHandler);

        // 文件数据上传码流数据报文适配器
        pipeline.addLast(AttachDataAdapter.HANDLER_NAME, attachDataAdapter);

        pipeline.addLast(attachDataRereadHandler);

        // 处理拆包粘包
        pipeline.addLast(
            new SymbolBasedFrameDecoder
                .Builder()
                .setStartSymbol(PackageConstant.START_SYMBOL_BYTE_BUF)
                .setEndSymbol(PackageConstant.END_SYMBOL_BYTE_BUF)
                .build()
        );

        // 转义
        pipeline.addLast(new EscapeDecoder());
        pipeline.addLast(new EscapeEncoder());

        // 校验
        pipeline.addLast(CHECKER_HANDLER);

        pipeline.addLast(MSG_ID_ATTR_HANDLER);
        pipeline.addLast(PHONE_NUM_ATTR_HANDLER);
        pipeline.addLast(MSG_FLOW_ID_ATTR_HANDLER);

        pipeline.addLast(updateStatusHandler);

        pipeline.addLast(START_SYMBOL_APPEND_HANDLER);
        pipeline.addLast(END_SYMBOL_APPEND_HANDLER);
        pipeline.addLast(BCC_FIELD_APPEND_HANDLER);
        pipeline.addLast(MSG_ID_ATTR_APPEND_HANDLER);
        pipeline.addLast(MSG_PROPERTIES_ATTR_APPEND_HANDLER);
        pipeline.addLast(PHONE_NUM_ATTR_APPEND_HANDLER);
        pipeline.addLast(MSG_FLOW_ID_ATTR_APPEND_HANDLER);

        // 报文解析
        pipeline.addLast(commSelectInitializer);

        pipeline.addLast(cmdEncoder);

        // 业务事件处理
        pipeline.addLast(loginEventHandler);
        pipeline.addLast(positionEventHandler);
        pipeline.addLast(statusEventHandler);
        pipeline.addLast(cmdReplyEventHandler);
        pipeline.addLast(voiceEventHandler);
        pipeline.addLast(voiceChunkEventHandler);
        pipeline.addLast(multimediaEventHandler);
        pipeline.addLast(alarmEventHandler);
        pipeline.addLast(videoListEventHandler);
        pipeline.addLast(punchEventHandler);

        // 异常处理
        pipeline.addLast(exceptionHandler);
    }
}
