/**
 * 
 */
package com.swd.ljdw.protocol.protoKKS.server;

import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.protoKKS.common.ByteDecoder;

import io.netty.channel.ChannelInitializer;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.timeout.IdleStateHandler;

/**
 *  @author gsb
 *
 * @date 2020年4月1日  
 */
@Component
public class ServerKKSChannelInitializer extends ChannelInitializer<SocketChannel> {

	@Autowired
	ServerHandler serverHandler;
	
	@Override
	protected void initChannel(SocketChannel channel) throws Exception {
		//tcp协议心跳 系统默认的是2小时的心跳频率
		channel.pipeline().addLast("idleStateHandler", 
				new IdleStateHandler(PacketShare.readerIdleTime, PacketShare.writerIdleTime, PacketShare.allIdleTime, TimeUnit.MINUTES));
    	channel.pipeline().addLast(new ByteDecoder());
    	channel.pipeline().addLast(serverHandler);
		
	}

	
	
}
