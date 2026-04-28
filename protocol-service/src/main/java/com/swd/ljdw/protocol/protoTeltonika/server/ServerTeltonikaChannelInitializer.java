package com.swd.ljdw.protocol.protoTeltonika.server;

import com.swd.ljdw.protocol.common.channelHandler.PlatformFlagHandler;
import com.swd.ljdw.protocol.common.channelHandler.UpdateStatusHandler;
import com.swd.ljdw.protocol.common.channelHandler.event.CmdReplyEventHandler;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.protoTeltonika.common.TeltonikaFrameDecoder;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.timeout.IdleStateHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;


@Component
public class ServerTeltonikaChannelInitializer extends ChannelInitializer<SocketChannel> {

	@Autowired
	LoginServerHandler loginServerHandler;
	@Autowired
	PositionServerHandler positionServerHandler;
	@Autowired
	PositionEventHandler positionEventHandler;
	@Autowired
	SliceServerHandler sliceServerHandler;
	@Autowired
	ReplyServerHandler replyServerHandler;
	@Autowired
	private CmdReplyEventHandler cmdReplyEventHandler;
	@Autowired
	private UpdateStatusHandler updateStatusHandler;
	@Autowired
	private PlatformFlagHandler platformFlagHandler;

    @Override
    protected void initChannel(SocketChannel channel) throws Exception {
		//TCP协议心跳,系统默认是2小时的心跳频率
		channel.pipeline().addLast(platformFlagHandler);
		channel.pipeline().addLast("idleStateHandler", 
				new IdleStateHandler(PacketShare.readerIdleTime, PacketShare.writerIdleTime, PacketShare.allIdleTime, TimeUnit.MINUTES));
		channel.pipeline().addLast(new TeltonikaFrameDecoder());
		channel.pipeline().addLast(sliceServerHandler);
    	channel.pipeline().addLast(loginServerHandler);
    	channel.pipeline().addLast(positionServerHandler);
		channel.pipeline().addLast(replyServerHandler);
		channel.pipeline().addLast(updateStatusHandler);
    	channel.pipeline().addLast(positionEventHandler);
		channel.pipeline().addLast(cmdReplyEventHandler);

    }
    
}
