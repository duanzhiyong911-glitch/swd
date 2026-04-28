/**
 * 
 */
package com.swd.ljdw.protocol.protoGT06.server;

import com.swd.ljdw.protocol.support.PlatformFlagContext;
import com.swd.ljdw.protocol.util.AttributeUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.skywalking.apm.toolkit.trace.Trace;
import org.apache.skywalking.apm.toolkit.trace.TraceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.swd.ljdw.protocol.common.ServerHandlerBase;
import com.swd.ljdw.protocol.pojo.Session;
import com.swd.ljdw.protocol.protoGT06.entity.PackageData;
import com.swd.ljdw.protocol.protoGT06.service.MsgDecoder;
import com.swd.ljdw.protocol.protoGT06.service.MsgProcessService;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;


import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.ChannelHandlerContext;

/**服务端处理类
 *  @author gsb
 *
 * @date 2020年3月16日  
 */
@Slf4j
@Component("serverHandlerGT06")
@Sharable
public class ServerHandler  extends ServerHandlerBase{
	
	@Autowired
	private MsgDecoder decoder;
	@Autowired 
	private MsgProcessService msgProcessService;
	@Autowired
	private SessionManageService sessionManageService;
	
	//客户端发消息会触发此函数
	@Override
	@Trace
	public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
		String traceId = TraceContext.traceId();
		byte[] bs = (byte[]) msg;
		//字节数据转换为消息结构的实体类，校验，解析消息头
		byte[] data = BitOperator.getByteRange(bs, 2, bs.length-4);
		Integer startCode = BitOperator.parseIntFromBytes(bs, 0, 1);
		log.debug("转义的十六进制报文{},开始位{}", HexStringUtils.toHexString(data),startCode);
		
		try {
			PackageData pkg = decoder.parsePackageData(data,startCode,ctx);
			if (pkg==null) {
				log.warn("消息头解析异常，原始报文={},traceId=[{}]", HexStringUtils.toHexString(bs), traceId);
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
