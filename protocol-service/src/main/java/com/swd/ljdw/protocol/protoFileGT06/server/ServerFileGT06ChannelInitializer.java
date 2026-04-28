/**
 *
 */
package com.swd.ljdw.protocol.protoFileGT06.server;

import com.swd.ljdw.protocol.common.channelHandler.WaterMarkMonitorHandler;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.protoFileGT06.common.FileByteDecoder;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.timeout.IdleStateHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;


@Component
public class ServerFileGT06ChannelInitializer extends ChannelInitializer<SocketChannel> {

    @Autowired
    FileServerHandler fileServerHandler;

    @Autowired
    private WaterMarkMonitorHandler waterMarkMonitorHandler;

    @Override
    protected void initChannel(SocketChannel channel) throws Exception {
        //TCP协议心跳,系统默认是2小时的心跳频率
        channel.pipeline().addLast("idleStateHandler",
                new IdleStateHandler(PacketShare.readerIdleTime, PacketShare.writerIdleTime, PacketShare.allIdleTime, TimeUnit.MINUTES));
        //channel.pipeline().addLast(new LengthFieldBasedFrameDecoder(1024 * 1024 * 1024, 2, 2, 0, 0));
        channel.pipeline().addLast(new FileByteDecoder());
        channel.pipeline().addLast(fileServerHandler);
        // 监控写缓冲区水位
        channel.pipeline().addLast(waterMarkMonitorHandler);
    }


}
