package com.swd.ljdw.protocol.protoIridium.server;

import com.swd.ljdw.protocol.common.channelHandler.SessionHandler;
import com.swd.ljdw.protocol.common.channelHandler.exception.ExceptionHandler;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.protoIridium.server.commHandler.IridiumDeviceSatelliteBindCheckHandler;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import io.netty.handler.timeout.IdleStateHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * @author LSY
 * @since 2022/8/11
 */
@Component
public class ServerIridiumChannelInitializer extends ChannelInitializer<SocketChannel> {

    @Autowired
    private SessionHandler sessionHandler;
    @Autowired
    private ExceptionHandler exceptionHandler;
    @Autowired
    private IridiumDeviceSatelliteBindCheckHandler deviceSatelliteBindCheckHandler;
    @Autowired
    private IridiumSelectInitializer tianqiSelectInitializer;


    @Override
    protected void initChannel(SocketChannel ch) throws Exception {
        ChannelPipeline pipeline = ch.pipeline();
        pipeline.addLast(PacketShare.LOGGING_HANDLER);
        pipeline.addLast(new IdleStateHandler(PacketShare.readerIdleTime, PacketShare.writerIdleTime, PacketShare.allIdleTime, TimeUnit.MINUTES));
        pipeline.addLast(sessionHandler);
        // 解码器
        pipeline.addLast(new LengthFieldBasedFrameDecoder(4096, 1, 2, 0, 0));
        pipeline.addLast(deviceSatelliteBindCheckHandler);
        // 报文解析
        pipeline.addLast(tianqiSelectInitializer);
        // 异常处理
        pipeline.addLast(exceptionHandler);
    }
}
