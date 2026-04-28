package com.swd.ljdw.protocol.protoGT02.server;

import com.swd.ljdw.protocol.common.channelHandler.AttrHandler;
import com.swd.ljdw.protocol.common.channelHandler.PlatformFlagHandler;
import com.swd.ljdw.protocol.common.channelHandler.SessionHandler;
import com.swd.ljdw.protocol.common.channelHandler.UpdateStatusHandler;
import com.swd.ljdw.protocol.common.channelHandler.codec.AttrFieldAppendEncoder;
import com.swd.ljdw.protocol.common.channelHandler.codec.ByteBufFieldAppendEncoder;
import com.swd.ljdw.protocol.common.channelHandler.codec.SymbolBasedFrameDecoder;
import com.swd.ljdw.protocol.common.channelHandler.event.CmdReplyEventHandler;
import com.swd.ljdw.protocol.common.channelHandler.event.LoginEventHandler;
import com.swd.ljdw.protocol.common.channelHandler.event.PositionEventHandler;
import com.swd.ljdw.protocol.common.channelHandler.event.StatusEventHandler;
import com.swd.ljdw.protocol.common.channelHandler.exception.ExceptionHandler;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.protoGT02.common.PackageConstant;
import com.swd.ljdw.protocol.protoGT02.server.codec.GT02DirectiveMsgEncoder;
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
 * @author LSY
 * @since 2021/12/15
 */
@Component
@SuppressWarnings("AlibabaClassNamingShouldBeCamel")
public class ServerGT02ChannelInitializer extends ChannelInitializer<SocketChannel> {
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
    private ExceptionHandler exceptionHandler;
    @Autowired
    private GT02CommSelectInitializer gt02CommSelectInitializer;
    @Autowired
    private GT02DirectiveMsgEncoder gt02DirectiveMsgEncoder;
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
                .setStripDelimiter(true)
                .build());

        pipeline.addLast(new AttrHandler<>(PackageConstant.IMEI_START_INDEX,PackageConstant.IMEI_END_INDEX,PackageConstant.IMEI_ATTR_KEY, byteBuf -> byteBuf.toString(StandardCharsets.UTF_8)));

        pipeline.addLast(new StringDecoder());
        pipeline.addLast(updateStatusHandler);
        pipeline.addLast(new StringEncoder());

        pipeline.addLast(new ByteBufFieldAppendEncoder(PackageConstant.START_SYMBOL_BYTE_BUF));
        pipeline.addLast(new ByteBufFieldAppendEncoder(PackageConstant.SUPPLIER_NAME_BYTE_BUF));
        pipeline.addLast(new ByteBufFieldAppendEncoder(PackageConstant.COMMA_BYTE_BUF));
        pipeline.addLast(new AttrFieldAppendEncoder<>(PackageConstant.IMEI_ATTR_KEY, value -> Unpooled.copiedBuffer(value.getBytes(StandardCharsets.UTF_8))));
        pipeline.addLast(new ByteBufFieldAppendEncoder(PackageConstant.COMMA_BYTE_BUF));
        pipeline.addLast(new AttrFieldAppendEncoder<>(PackageConstant.COMM_ATTR_KEY, value -> Unpooled.copiedBuffer(value.getBytes(StandardCharsets.UTF_8))));
        pipeline.addLast(new ByteBufFieldAppendEncoder(false, PackageConstant.END_SYMBOL_BYTE_BUF));

        pipeline.addLast(gt02CommSelectInitializer);

        pipeline.addLast(gt02DirectiveMsgEncoder);

        pipeline.addLast(loginEventHandler);
        pipeline.addLast(positionEventHandler);
        pipeline.addLast(statusEventHandler);
        pipeline.addLast(cmdReplyEventHandler);
        pipeline.addLast(exceptionHandler);
    }
}
