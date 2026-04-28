package com.swd.ljdw.protocol.protoJT794To8617.server;

import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.protoJT794To8617.common.PacketConstant;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.codec.DelimiterBasedFrameDecoder;
import io.netty.handler.timeout.IdleStateHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**  
* <p>服务端初始化，客户端与服务器端连接一旦创建，这个类中方法就会被回调，设置出站编码器和入站解码器: </p>   
* @author xuejun  
* @date 2019年12月18日 下午4:01:33
*/  
@Component
public class ServerJT794To8617ChannelInitializer extends ChannelInitializer<SocketChannel> {
	@Autowired
    ServerHandler serverHandler;
	
    @Override
    protected void initChannel(SocketChannel channel) throws Exception {
		//TCP协议心跳,系统默认是2小时的心跳频率
		channel.pipeline().addLast("idleStateHandler", 
				new IdleStateHandler(PacketShare.readerIdleTime, PacketShare.writerIdleTime, PacketShare.allIdleTime, TimeUnit.MINUTES));
    	channel.pipeline().addLast(new DelimiterBasedFrameDecoder(PacketShare.MAX_FRAME_LENGTH, Unpooled.copiedBuffer(new byte[]{PacketConstant.PKG_DELIMITER})));
    	channel.pipeline().addLast(serverHandler);
    }
    
}
