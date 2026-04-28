package com.swd.ljdw.protocol.protoTK102.server;

import com.swd.ljdw.protocol.common.channelHandler.*;
import com.swd.ljdw.protocol.common.channelHandler.codec.SymbolBasedFrameDecoder;
import com.swd.ljdw.protocol.common.channelHandler.event.LoginEventHandler;
import com.swd.ljdw.protocol.common.channelHandler.event.PositionEventHandler;
import com.swd.ljdw.protocol.common.channelHandler.event.StatusEventHandler;
import com.swd.ljdw.protocol.common.channelHandler.exception.ExceptionHandler;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.protoTK102.common.PackageConstant;
import com.swd.ljdw.protocol.protoTK102.service.TrackerIdHandler;
import com.swd.ljdw.protocol.protoTK102.service.codec.TK102RespEncoder;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.string.StringDecoder;
import io.netty.handler.codec.string.StringEncoder;
import io.netty.handler.logging.LoggingHandler;
import io.netty.handler.timeout.IdleStateHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

/**
 * TK102协议处理器初始化
 * @author LSY
 * @since 2021/11/12
 */
@Component
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class ServerTK102ChannelInitializer extends ChannelInitializer<SocketChannel> {
    @Autowired
    private TK102CommSelectInitializer tk102CommSelectInitializer;
    @Autowired
    private SessionHandler sessionHandler;
    @Autowired
    private TK102RespEncoder TK102RespEncoder;
    @Autowired
    private TrackerIdHandler trackerIdHandler;
    @Autowired
    private UpdateStatusHandler updateStatusHandler;
    @Autowired
    private LoginEventHandler loginEventHandler;
    @Autowired
    private PositionEventHandler positionEventHandler;
    @Autowired
    private StatusEventHandler statusEventHandler;
    @Autowired
    private ExceptionHandler exceptionHandler;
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

        pipeline.addLast(new SymbolBasedFrameDecoder.Builder()
                .setStartSymbol(Unpooled.copiedBuffer(PackageConstant.START_SYMBOL.getBytes(StandardCharsets.UTF_8)))
                .setEndSymbol(Unpooled.copiedBuffer(PackageConstant.END_SYMBOL.getBytes(StandardCharsets.UTF_8)))
                .build());
        pipeline.addLast(new StringDecoder());

        pipeline.addLast(trackerIdHandler);
        pipeline.addLast(updateStatusHandler);

        pipeline.addLast(new StringEncoder());
        pipeline.addLast(TK102RespEncoder);

        pipeline.addLast(tk102CommSelectInitializer);
        pipeline.addLast(loginEventHandler);
        pipeline.addLast(positionEventHandler);
        pipeline.addLast(statusEventHandler);
        pipeline.addLast(exceptionHandler);
    }
}
