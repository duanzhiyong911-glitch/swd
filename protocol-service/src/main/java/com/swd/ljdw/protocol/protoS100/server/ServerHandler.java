/**
 * 
 */
package com.swd.ljdw.protocol.protoS100.server;

import com.swd.ljdw.protocol.common.ServerHandlerBase;
import com.swd.ljdw.protocol.pojo.Session;
import com.swd.ljdw.protocol.protoS100.entity.PackageData;
import com.swd.ljdw.protocol.protoS100.service.MsgDecoder;
import com.swd.ljdw.protocol.protoS100.service.MsgprocessService;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import com.swd.ljdw.protocol.util.AttributeUtil;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.ChannelHandlerContext;
import io.netty.util.ReferenceCountUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**服务端处理类
 *  @author gsb
 *
 * @date 2020年5月13日  
 */
@Slf4j
@Component("serverHandlerS100")
@Sharable
public class ServerHandler extends ServerHandlerBase{

	@Autowired
	 private MsgDecoder decoder;
	@Autowired
	private MsgprocessService msgProcessService;
	@Autowired
	private SessionManageService sessionManageService;
	
	//客户端发消息会触发函数
	@Override
	public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
		try {
			byte[] bs = (byte[]) msg;
			log.debug("转义后十六进制报文{}",HexStringUtils.splitHexString(bs));
			try {
				PackageData pkg = decoder.parsePackageData(bs);
				if (pkg==null) {
					log.warn("{}消息头解析异常，原始报文={}", AttributeUtil.getProtocolName(ctx), HexStringUtils.splitHexString(bs));
					return;
				}
				pkg.setOriginalBytes(bs);
				//根据消息ID解析消息体内容
				String channelId = ctx.channel().id().asLongText();
				Session session = sessionManageService.getSessionByChannelId(channelId);
				if(session==null) {
					session = sessionManageService.addChannel(ctx);
				}
				pkg.setSession(session);
				msgProcessService.processPacketData(pkg);
			} catch (Exception e) {
				log.error("{}数据解析异常,原始报文={},异常信息", AttributeUtil.getProtocolName(ctx), HexStringUtils.splitHexString(bs), e);
			}
		} finally {
			PlatformFlagContext.reset();
			ReferenceCountUtil.release(msg);
		}
	}
	
}
