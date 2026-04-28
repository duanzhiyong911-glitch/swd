package com.swd.ljdw.protocol.protoQG.server;

import com.swd.ljdw.protocol.common.channelHandler.*;
import com.swd.ljdw.protocol.common.channelHandler.codec.AttrFieldAppendEncoder;
import com.swd.ljdw.protocol.common.channelHandler.codec.CalFieldAppendEncoder;
import com.swd.ljdw.protocol.common.channelHandler.event.*;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.protoQG.common.PackageConstant;
import com.swd.ljdw.protocol.protoQG.service.DirectiveMsgEncoder;
import com.swd.ljdw.protocol.protoQG.service.exception.QGExceptionHandler;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import io.netty.handler.logging.LoggingHandler;
import io.netty.handler.timeout.IdleStateHandler;
import io.netty.util.ReferenceCountUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * @author LSY
 * @since 2021/12/7
 */
@Component
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class ServerQGChannelInitializer extends ChannelInitializer<SocketChannel> {
    @Autowired
    private SessionHandler sessionHandler;
    @Autowired
    private UpdateStatusHandler updateStatusHandler;
    @Autowired
    private QGExceptionHandler exceptionHandler;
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
    private QGCommSelectInitializer qgCommSelectInitializer;
    @Autowired
    private DirectiveMsgEncoder directiveMsgEncoder;
    @Autowired
    private PlatformFlagHandler platformFlagHandler;

    @Override
    protected void initChannel(SocketChannel ch) throws Exception {
        ChannelPipeline pipeline = ch.pipeline();
        pipeline.addLast(platformFlagHandler);
        pipeline.addLast(new LoggingHandler());
        pipeline.addLast("idleStateHandler",
                new IdleStateHandler(PacketShare.readerIdleTime, PacketShare.writerIdleTime, PacketShare.allIdleTime, TimeUnit.MINUTES));

        pipeline.addLast(sessionHandler);

        pipeline.addLast(new LengthFieldBasedFrameDecoder(Integer.MAX_VALUE, PackageConstant.LENGTH_FIELD_START_INDEX, PackageConstant.LENGTH_FIELD_LENGTH));

        pipeline.addLast(new CRC16CheckerHandler(PackageConstant.CRC_FIELD_START_INDEX, PackageConstant.CRC_MSG_START_INDEX));

        pipeline.addLast(new ByteBufAttrHandler(PackageConstant.START_CODE_START_INDEX,PackageConstant.START_CODE_END_INDEX,PackageConstant.START_CODE_ATTR_KEY));
        pipeline.addLast(new ByteBufAttrHandler(PackageConstant.COMMAND_START_INDEX,PackageConstant.COMMAND_END_INDEX,PackageConstant.COMMAND_ATTR_KEY));
        pipeline.addLast(new ByteBufAttrHandler(PackageConstant.SN_START_INDEX,PackageConstant.SN_END_INDEX,PackageConstant.SN_ATTR_KEY));

        pipeline.addLast(updateStatusHandler);

        // 响应拼接开始标识符
        pipeline.addLast(new AttrFieldAppendEncoder<>(PackageConstant.START_CODE_ATTR_KEY, ReferenceCountUtil::retain));
        // 响应拼接命令字
        pipeline.addLast(new AttrFieldAppendEncoder<>(PackageConstant.COMMAND_ATTR_KEY, ReferenceCountUtil::retain, true, Unpooled.copiedBuffer(new byte[]{PackageConstant.DIRECTIVE_COMM})));
        // 响应拼接CRC16
        pipeline.addLast(new CalFieldAppendEncoder(CalFieldAppendEncoder.CAL_CRC_FIELD));
        // 响应拼接序列号
        pipeline.addLast(new AttrFieldAppendEncoder<>(PackageConstant.SN_ATTR_KEY, ReferenceCountUtil::retain, true));
        // 响应拼接长度字段
        pipeline.addLast(new CalFieldAppendEncoder(CalFieldAppendEncoder.CAL_LENGTH_FIELD));

        // 特殊处理指令序列号以保持指令任务id与报文序列号一致
        pipeline.addLast(directiveMsgEncoder);

        pipeline.addLast(qgCommSelectInitializer);
        pipeline.addLast(loginEventHandler);
        pipeline.addLast(positionEventHandler);
        pipeline.addLast(statusEventHandler);
        pipeline.addLast(cmdReplyEventHandler);
        pipeline.addLast(voiceEventHandler);
        pipeline.addLast(exceptionHandler);
    }
}
