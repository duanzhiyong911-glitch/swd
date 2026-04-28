/**
 * 
 */
package com.swd.ljdw.protocol.protoGT06.server;

import java.util.concurrent.TimeUnit;

import com.swd.ljdw.protocol.common.channelHandler.WaterMarkMonitorHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.protoGT06.common.ByteDecoder;

import io.netty.channel.ChannelInitializer;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.timeout.IdleStateHandler;

/**
 *  @author gsb
 *
 * @date 2020年3月16日  
 */
@Component
public class ServerGT06ChannelInitializer extends ChannelInitializer<SocketChannel> {

	@Autowired
	ServerHandler  serverHandler;

	@Autowired
	private WaterMarkMonitorHandler waterMarkMonitorHandler;
	
	@Override
	protected void initChannel(SocketChannel channel) throws Exception {
		//TCP协议心跳,系统默认是2小时的心跳频率
		channel.pipeline().addLast("idleStateHandler", 
				new IdleStateHandler(PacketShare.readerIdleTime, PacketShare.writerIdleTime, PacketShare.allIdleTime, TimeUnit.MINUTES));
    	channel.pipeline().addLast(new ByteDecoder());
    	channel.pipeline().addLast(serverHandler);
		// 监控写缓冲区水位
		channel.pipeline().addLast(waterMarkMonitorHandler);
	}
	
	

}
