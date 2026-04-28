
package com.swd.ljdw.protocol.protoJT794To8687.server;

import com.swd.ljdw.protocol.protoJT794.entity.PackageData;
import com.swd.ljdw.protocol.protoJT794To8687.common.PacketConstant;
import com.swd.ljdw.protocol.protoJT794To8687.service.MsgDecoder;
import com.swd.ljdw.protocol.protoJT794To8687.service.MsgProcessServiceImpl;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import com.swd.ljdw.protocol.util.AttributeUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.swd.ljdw.protocol.common.ServerHandlerBase;
import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.pojo.Session;
import com.swd.ljdw.protocol.protoJT794.common.EscapeUtil;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;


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
@Component("serverHandlerJT794To8687")
@Sharable
public class ServerHandler extends ServerHandlerBase {

	@Autowired
	private MsgDecoder msgDecoder;

	@Autowired
	private MsgProcessServiceImpl msgProcessService;
	
    //有客户端发消息会触发此函数
    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
		try {
			ByteBuf buf = (ByteBuf) msg;
			log.debug("ip=[{}],hex=[{}]", ctx.channel().remoteAddress(), HexStringUtils.splitHexString(buf));
			//防止socket字节流攻击 
			if (buf.readableBytes() > PacketShare.MAX_FRAME_LENGTH) {
				return;
            } 
			if (buf.readableBytes() < PacketConstant.PKG_MIN_LEN) {
				return;
			}
			byte[] bs = new byte[buf.readableBytes()];
			buf.readBytes(bs);
			
	        byte[] data = EscapeUtil.doEscape4Receive(BitOperator.getByteRange(bs, 0, bs.length));
	        log.debug("转义后十六进制报文{}",HexStringUtils.toHexString(data));
			
	        try {
				//字节数据转换为消息结构的实体类；校验，解析消息头
				PackageData pkg = msgDecoder.parsePackageData(data);
				if(pkg==null) {
					log.warn("{}消息头解析异常，原始报文={}", AttributeUtil.getProtocolName(ctx), HexStringUtils.toHexString(bs));
					return;
				}
				pkg.setOriginalBytes(bs);
				
				//消息响应使用
				String channelId = ctx.channel().id().asLongText();
				Session session = sessionManageService.getSessionByChannelId(channelId);
				if(session==null) {
					session = sessionManageService.addChannel(ctx);
				}
				pkg.setSession(session);
			
				msgProcessService.processPackageData(ctx, pkg);
			} catch (Exception e) {
				log.error("{}数据解析异常,原始报文={},异常信息", AttributeUtil.getProtocolName(ctx), HexStringUtils.splitHexString(bs), e);
			}
		} finally {
			PlatformFlagContext.reset();
			ReferenceCountUtil.release(msg);
		}
    }

}
