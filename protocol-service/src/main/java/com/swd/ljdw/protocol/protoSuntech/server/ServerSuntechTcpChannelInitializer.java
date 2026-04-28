package com.swd.ljdw.protocol.protoSuntech.server;

import com.swd.ljdw.protocol.common.channelHandler.PlatformFlagHandler;
import com.swd.ljdw.protocol.common.channelHandler.SessionCheckHandler;
import com.swd.ljdw.protocol.common.channelHandler.SessionHandler;
import com.swd.ljdw.protocol.common.channelHandler.UpdateStatusHandler;
import com.swd.ljdw.protocol.common.channelHandler.codec.AttrFieldAppendEncoder;
import com.swd.ljdw.protocol.common.channelHandler.codec.ByteBufFieldAppendEncoder;
import com.swd.ljdw.protocol.common.channelHandler.codec.SymbolBasedFrameDecoder;
import com.swd.ljdw.protocol.common.channelHandler.event.*;
import com.swd.ljdw.protocol.common.channelHandler.exception.ExceptionHandler;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.protoSuntech.common.PackageConstant;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.logging.LoggingHandler;
import io.netty.handler.timeout.IdleStateHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;

/**
 * @author LSY
 * @since 2022/4/28
 */
@Component
public class ServerSuntechTcpChannelInitializer extends ChannelInitializer<SocketChannel> {
    @Autowired
    private SessionHandler sessionHandler;
    @Autowired
    private UpdateStatusHandler updateStatusHandler;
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
    private ExceptionHandler exceptionHandler;
    @Autowired
    private SuntechCommSelectInitializer suntechCommSelectInitializer;
    @Autowired
    private PlatformFlagHandler platformFlagHandler;

    public static final LoggingHandler LOGGING_HANDLER = new LoggingHandler();
    public static final ByteBufFieldAppendEncoder START_SYMBOL_ENCODER = new ByteBufFieldAppendEncoder(PackageConstant.START_SYMBOL_BYTE_BUF);
    public static final ByteBufFieldAppendEncoder CMD_ENCODER = new ByteBufFieldAppendEncoder(Unpooled.copiedBuffer(PackageConstant.CMD, StandardCharsets.UTF_8));
    public static final ByteBufFieldAppendEncoder SEMICOLON_ENCODER = new ByteBufFieldAppendEncoder(Unpooled.copiedBuffer(PacketShare.SEMICOLON, StandardCharsets.UTF_8));
    public static final AttrFieldAppendEncoder<String> DEVICE_ID_ENCODER = new AttrFieldAppendEncoder<>(SessionCheckHandler.IMEI_ATTR_KEY, (imei) -> Unpooled.copiedBuffer(PackageConstant.imeiToDeviceId(imei), StandardCharsets.UTF_8));
    public static final ByteBufFieldAppendEncoder CMD_VER_ENCODER = new ByteBufFieldAppendEncoder(Unpooled.copiedBuffer(PackageConstant.CMD_VER, StandardCharsets.UTF_8));

    @Override
    protected void initChannel(SocketChannel ch) throws Exception {
        ChannelPipeline pipeline = ch.pipeline();
        pipeline.addLast(platformFlagHandler);
        pipeline.addLast(LOGGING_HANDLER);
        pipeline.addLast("idleStateHandler", new IdleStateHandler(PacketShare.readerIdleTime, PacketShare.writerIdleTime, PacketShare.allIdleTime, TimeUnit.MINUTES));

        pipeline.addLast(sessionHandler);

        pipeline.addLast(new SymbolBasedFrameDecoder.Builder()
                .setStartSymbols(new ByteBuf[]{PackageConstant.START_SYMBOL_BYTE_BUF, PackageConstant.START_SYMBOL_ZIP_BYTE_BUF})
                .setEndSymbols(new ByteBuf[]{PackageConstant.END_SYMBOL_BYTE_BUF, PackageConstant.END_SYMBOL_ZIP_BYTE_BUF})
                .setMatchByIndex(true)
                .build());

        pipeline.addLast(updateStatusHandler);

        pipeline.addLast(START_SYMBOL_ENCODER,
                CMD_ENCODER,
                SEMICOLON_ENCODER,
                DEVICE_ID_ENCODER,
                SEMICOLON_ENCODER,
                CMD_VER_ENCODER,
                SEMICOLON_ENCODER
                );

        pipeline.addLast(suntechCommSelectInitializer);

        pipeline.addLast(loginEventHandler);
        pipeline.addLast(positionEventHandler);
        pipeline.addLast(statusEventHandler);
        pipeline.addLast(cmdReplyEventHandler);
        pipeline.addLast(voiceEventHandler);
        pipeline.addLast(exceptionHandler);
    }
}
