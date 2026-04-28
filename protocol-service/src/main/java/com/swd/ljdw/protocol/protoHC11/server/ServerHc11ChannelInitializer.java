package com.swd.ljdw.protocol.protoHC11.server;

import com.swd.ljdw.protocol.common.channelHandler.PlatformFlagHandler;
import com.swd.ljdw.protocol.common.channelHandler.SessionHandler;
import com.swd.ljdw.protocol.common.channelHandler.UpdateStatusHandler;
import com.swd.ljdw.protocol.common.channelHandler.event.*;
import com.swd.ljdw.protocol.common.channelHandler.exception.ExceptionHandler;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.protoHC11.server.codec.decoder.Hc11ByteDecoder;
import com.swd.ljdw.protocol.protoHC11.server.codec.decoder.Hc11PacketDecoder;
import com.swd.ljdw.protocol.protoHC11.server.codec.encoder.Hc11CommonRespEncoder;
import com.swd.ljdw.protocol.protoHC11.server.codec.encoder.Hc11VoiceRespEncoder;
import com.swd.ljdw.protocol.protoHC11.server.handler.Hc11CheckHandler;
import com.swd.ljdw.protocol.protoJT808OBD2.server.event.AlarmEventHandler;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.timeout.IdleStateHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * @author LSY
 * @since 2022/8/11
 */
@Component
public class ServerHc11ChannelInitializer extends ChannelInitializer<SocketChannel> {

    @Autowired
    private SessionHandler sessionHandler;
    @Autowired
    private LoginEventHandler loginEventHandler;
    @Autowired
    private UpdateStatusHandler updateStatusHandler;
    @Autowired
    private ExceptionHandler exceptionHandler;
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
    private AlarmEventHandler alarmEventHandler;
    @Autowired
    private Hc11SelectInitializer hc11SelectInitializer;
    @Autowired
    private Hc11CommonRespEncoder hc11CommonRespEncoder;

    @Autowired
    private Hc11VoiceRespEncoder hen11VoiceRespEncoder;
    @Autowired
    private RemoteOnOffEventHandler remoteOnOffEventHandler;
    @Autowired
    private Hc11CheckHandler hc11CheckHandler;
    @Autowired
    private PlatformFlagHandler platformFlagHandler;


    @Override
    protected void initChannel(SocketChannel ch) throws Exception {
        ChannelPipeline pipeline = ch.pipeline();
        pipeline.addLast(platformFlagHandler);
        pipeline.addLast(PacketShare.LOGGING_HANDLER);
        pipeline.addLast(new IdleStateHandler(PacketShare.readerIdleTime, PacketShare.writerIdleTime, PacketShare.allIdleTime, TimeUnit.MINUTES));
        pipeline.addLast(sessionHandler);
        // 解码器
        pipeline.addLast(new Hc11ByteDecoder());
        pipeline.addLast(new Hc11PacketDecoder());

        pipeline.addLast(updateStatusHandler);
        pipeline.addLast(hc11CheckHandler);
        pipeline.addLast(hc11CommonRespEncoder);
        pipeline.addLast(hen11VoiceRespEncoder);

        // 报文解析
        pipeline.addLast(hc11SelectInitializer);
        // 业务事件处理
        pipeline.addLast(loginEventHandler);
        pipeline.addLast(remoteOnOffEventHandler);
        pipeline.addLast(positionEventHandler);
        pipeline.addLast(statusEventHandler);
        pipeline.addLast(cmdReplyEventHandler);
        pipeline.addLast(voiceEventHandler);
        pipeline.addLast(voiceChunkEventHandler);
        pipeline.addLast(alarmEventHandler);

        // 异常处理
        pipeline.addLast(exceptionHandler);
    }
}
