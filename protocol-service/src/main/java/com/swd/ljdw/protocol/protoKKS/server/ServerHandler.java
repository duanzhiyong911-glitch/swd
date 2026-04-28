/**
 * 
 */
package com.swd.ljdw.protocol.protoKKS.server;

import com.swd.ljdw.protocol.support.PlatformFlagContext;
import com.swd.ljdw.protocol.util.AttributeUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.swd.ljdw.protocol.common.ServerHandlerBase;
import com.swd.ljdw.protocol.pojo.Session;
import com.swd.ljdw.protocol.protoKKS.entity.PackageData;
import com.swd.ljdw.protocol.protoKKS.service.MsgDecoder;
import com.swd.ljdw.protocol.protoKKS.service.MsgProcessService;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;


import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.ChannelHandlerContext;

/**服务端处理
 *  @author gsb
 *
 * @date 2020年4月1日  
 */
@Slf4j
@Component("serverHandlerKKS")
@Sharable
public class ServerHandler extends ServerHandlerBase{

	@Autowired
	private MsgDecoder msgDecoder;
	@Autowired
	private MsgProcessService msgProcessService;
	@Autowired
	private SessionManageService sessionManageService;
	
	//终端发消息触发方法
	@Override
	public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
		byte[] bs = (byte[])msg;
		byte[] data = BitOperator.getByteRange(bs, 2, bs.length-4);
		byte[] startCode = {bs[0],bs[1]};

		try {
			PackageData pkg = msgDecoder.parsePackageData(data, startCode);
			if (pkg==null) {
				log.warn("消息头解析异常，原始报文={}"+HexStringUtils.toHexString(bs));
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
		} finally {
			PlatformFlagContext.reset();
		}
	}
	
}
