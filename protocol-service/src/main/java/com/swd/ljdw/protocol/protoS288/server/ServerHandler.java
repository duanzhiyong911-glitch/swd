/**
 * 
 */
package com.swd.ljdw.protocol.protoS288.server;

import com.swd.ljdw.protocol.common.ServerHandlerBase;
import com.swd.ljdw.protocol.pojo.Session;
import com.swd.ljdw.protocol.protoS288.entity.PackageData;
import com.swd.ljdw.protocol.protoS288.service.MsgDecoder;
import com.swd.ljdw.protocol.protoS288.service.MsgProcessService;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import com.swd.ljdw.protocol.util.AttributeUtil;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.ChannelHandlerContext;
import io.netty.util.ReferenceCountUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 *  @author gsb
 *
 * @date 2020年5月20日  
 */
@Slf4j
@Component("serverHandlerS288")
@Sharable
public class ServerHandler extends ServerHandlerBase{
	
	@Autowired
	private MsgDecoder msgDecoder;
	@Autowired
	private MsgProcessService msgProcessService;
	@Autowired
	private SessionManageService sessionManageService;
	
	
	@Override
	public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
		
		try {
			byte[] bs = (byte[])msg;
			//字节数据转换为消息结构的实体类，校验，解析消息头
			byte[] data = BitOperator.getByteRange(bs, 2, bs.length-3);
			Integer startCode = BitOperator.parseIntFromBytes(bs, 0, 1);
			log.debug("转义的十六进制报文{},开始位{}", HexStringUtils.toHexString(data),startCode);
			
			try {
				PackageData pkg = msgDecoder.parsePackageData(data);
				if (pkg==null) {
					log.warn("{}消息头解析异常，原始报文={}", AttributeUtil.getProtocolName(ctx), HexStringUtils.toHexString(bs));
					return;
				}
				pkg.setOriginalBytes(bs);
				
				//根据消息ID解析消息体的内容 
				String channelId = ctx.channel().id().asLongText();
				Session session = sessionManageService.getSessionByChannelId(channelId);
				if (session==null) {
					session = sessionManageService.addChannel(ctx);
				}
				pkg.setSession(session);
				
				msgProcessService.processPackageData(pkg);
			} catch (Exception e) {
				log.error("{}数据解析异常,原始报文={},异常信息", AttributeUtil.getProtocolName(ctx), HexStringUtils.splitHexString(bs), e);
			}
		} finally {
			PlatformFlagContext.reset();
			ReferenceCountUtil.release(msg);
		}
	}
	
}
