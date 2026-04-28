/**
 * 
 */
package com.swd.ljdw.protocol.protoS288.server;

import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.protoS288.common.ByteDecoder;

import io.netty.channel.ChannelInitializer;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.timeout.IdleStateHandler;

/**
 *  @author gsb
 *
 * @date 2020年5月20日  
 */
@Component
public class ServerS288ChannelInitializer extends ChannelInitializer<SocketChannel>{

	@Autowired
	ServerHandler serverHandler;

	@Override
	protected void initChannel(SocketChannel channel) throws Exception {
		
		//TCP协议心跳,系统默认是2小时的心跳频率
		channel.pipeline().addLast("idleStateHandler", 
				new IdleStateHandler(PacketShare.readerIdleTime, PacketShare.writerIdleTime, PacketShare.allIdleTime, TimeUnit.MINUTES));
    	channel.pipeline().addLast(new ByteDecoder());
    	channel.pipeline().addLast(serverHandler);
	}
}
