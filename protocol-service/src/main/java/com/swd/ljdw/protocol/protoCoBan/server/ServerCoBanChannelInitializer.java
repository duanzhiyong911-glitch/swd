package com.swd.ljdw.protocol.protoCoBan.server;

import com.swd.ljdw.protocol.common.channelHandler.PlatformFlagHandler;
import com.swd.ljdw.protocol.common.channelHandler.SessionHandler;
import com.swd.ljdw.protocol.common.channelHandler.UpdateStatusHandler;
import com.swd.ljdw.protocol.common.channelHandler.event.*;
import com.swd.ljdw.protocol.common.channelHandler.exception.ExceptionHandler;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.protoCoBan.common.PackageConstant;
import com.swd.ljdw.protocol.protoCoBan.server.codec.CharacterDelimiterFrameDecoder;
import com.swd.ljdw.protocol.protoCoBan.server.codec.CoBanCommonRespEncoder;
import com.swd.ljdw.protocol.protoJT808OBD2.server.event.AlarmEventHandler;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.string.StringDecoder;
import io.netty.handler.codec.string.StringEncoder;
import io.netty.handler.timeout.IdleStateHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * @author ch
 * @since 2024/8/12
 */
@Component
@RequiredArgsConstructor
public class ServerCoBanChannelInitializer extends ChannelInitializer<SocketChannel> {

    private final SessionHandler sessionHandler;
    private final LoginEventHandler loginEventHandler;
    private final UpdateStatusHandler updateStatusHandler;
    private final ExceptionHandler exceptionHandler;
    private final PositionEventHandler positionEventHandler;
    private final StatusEventHandler statusEventHandler;
    private final CmdReplyEventHandler cmdReplyEventHandler;
    private final AlarmEventHandler alarmEventHandler;
    private final CoBanSelectInitalizer coBanSelectInitalizer;
    private final RemoteOnOffEventHandler remoteOnOffEventHandler;
    private final CoBanCommonRespEncoder coBanCommonRespEncoder;
    private final PlatformFlagHandler platformFlagHandler;

    @Override
    protected void initChannel(SocketChannel ch) throws Exception {
        ChannelPipeline pipeline = ch.pipeline();
        pipeline.addLast(platformFlagHandler);
        pipeline.addLast(PacketShare.LOGGING_HANDLER);
        pipeline.addLast(new IdleStateHandler(PacketShare.readerIdleTime, PacketShare.writerIdleTime, PacketShare.allIdleTime, TimeUnit.MINUTES));
        pipeline.addLast(sessionHandler);
        // 解码器
        pipeline.addLast(new CharacterDelimiterFrameDecoder(2048, true, PackageConstant.CHARACTER_DELIMITERS));
        pipeline.addLast(new StringEncoder());
        pipeline.addLast(new StringDecoder());
        pipeline.addLast(coBanCommonRespEncoder);

        pipeline.addLast(updateStatusHandler);
        // 报文解析
        pipeline.addLast(coBanSelectInitalizer);


        // 业务事件处理
        pipeline.addLast(loginEventHandler);
        pipeline.addLast(remoteOnOffEventHandler);
        pipeline.addLast(positionEventHandler);
        pipeline.addLast(statusEventHandler);
        pipeline.addLast(cmdReplyEventHandler);
        pipeline.addLast(alarmEventHandler);

        // 异常处理
        pipeline.addLast(exceptionHandler);
    }
}
