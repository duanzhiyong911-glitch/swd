
package com.swd.ljdw.protocol.protoTK.server;

import com.swd.ljdw.protocol.support.PlatformFlagContext;
import com.swd.ljdw.protocol.util.AttributeUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.swd.ljdw.protocol.common.ServerHandlerBase;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.pojo.Session;
import com.swd.ljdw.protocol.protoTK.common.PacketConstant;
import com.swd.ljdw.protocol.protoTK.entity.PackageData;
import com.swd.ljdw.protocol.protoTK.service.MsgProcessService;
import com.swd.ljdw.protocol.service.SessionManageService;


import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.ChannelHandlerContext;
import io.netty.util.ReferenceCountUtil;


/**  
* <p>netty服务端处理类: </p>   
* @author xuejun  
* @date 2019年12月18日 下午3:55:44
*/
@Slf4j
@Component("serverHandlerTK")
@Sharable
public class ServerHandler extends ServerHandlerBase {

	@Autowired
	private MsgProcessService msgProcessService;
	@Autowired
	private SessionManageService sessionManageService;
	
    //有客户端发消息会触发此函数
    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
    	
		try {
			ByteBuf buf = (ByteBuf) msg;
			String pktMsg = buf.toString(PacketShare.STRING_UTF8);
			log.debug("ip=[{}],content=[{}]", ctx.channel().remoteAddress(), pktMsg);
			//防止socket字节流攻击 
			if (buf.readableBytes() > PacketShare.MAX_FRAME_LENGTH) {  
				return;
            }  
			if (pktMsg.length() < PacketConstant.LEN_BASEPKG) {
				return;
			}
			
			PackageData pkg = new PackageData();
			pkg.setMsgBodyStr(pktMsg);			
			
			//根据消息ID解析消息体内容
			String channelId = ctx.channel().id().asLongText();
			Session session = sessionManageService.getSessionByChannelId(channelId);
			if(session==null) {
				session = sessionManageService.addChannel(ctx);
			}
			pkg.setSession(session);
			try {
				msgProcessService.processPackageData(pkg);
			} catch (Exception e) {
				log.error("{}数据解析异常,原始报文={},异常信息", AttributeUtil.getProtocolName(ctx), pktMsg, e);
			}
		} finally {
			PlatformFlagContext.reset();
			ReferenceCountUtil.release(msg);
		}
    }

}
