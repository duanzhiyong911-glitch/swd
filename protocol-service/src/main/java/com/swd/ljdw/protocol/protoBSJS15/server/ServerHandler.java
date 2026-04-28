
package com.swd.ljdw.protocol.protoBSJS15.server;

import com.swd.ljdw.protocol.support.PlatformFlagContext;
import com.swd.ljdw.protocol.util.AttributeUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.swd.ljdw.protocol.common.ServerHandlerBase;
import com.swd.ljdw.protocol.pojo.Session;
import com.swd.ljdw.protocol.protoBSJS15.common.PacketConstant;
import com.swd.ljdw.protocol.protoBSJS15.entity.PackageData;
import com.swd.ljdw.protocol.protoBSJS15.service.MsgDecoder;
import com.swd.ljdw.protocol.protoBSJS15.service.MsgProcessService;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;


import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.ChannelHandlerContext;


/**  
* <p>netty服务端处理类: </p>   
* @author xuejun  
* @date 2019年12月18日 下午3:55:44
*/
@Slf4j
@Component("serverHandlerBSJ")
@Sharable
public class ServerHandler extends ServerHandlerBase {

	@Autowired
	private MsgDecoder decoder;
	@Autowired
	private MsgProcessService msgProcessService;
	@Autowired
	private SessionManageService sessionManageService;
	
    //有客户端发消息会触发此函数
    @Override
    public void channelRead(ChannelHandlerContext ctx, Object msg) throws Exception {
		byte[] bs = (byte[]) msg;
		//包头校验
		boolean startMatch = BitOperator.byteMatch(bs, 0, 1, PacketConstant.START_CODE);
		//字节数据转换为消息结构的实体类；校验，解析消息头
		byte[] data = BitOperator.getByteRange(bs, 2, bs.length-4);
		log.debug("转义后十六进制报文{}",HexStringUtils.splitHexString(data));
		
		try {
			PackageData pkg = decoder.parsePackageData(data, startMatch);
			if(pkg==null) {
				log.warn("{}消息头解析异常，原始报文={}", AttributeUtil.getProtocolName(ctx), HexStringUtils.toHexString(bs));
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
			msgProcessService.processPackageData(pkg);
		} catch (Exception e) {
			log.error("{}数据解析异常,原始报文={},异常信息", AttributeUtil.getProtocolName(ctx), HexStringUtils.splitHexString(bs), e);
		} finally {
			PlatformFlagContext.reset();
		}
    }

}
