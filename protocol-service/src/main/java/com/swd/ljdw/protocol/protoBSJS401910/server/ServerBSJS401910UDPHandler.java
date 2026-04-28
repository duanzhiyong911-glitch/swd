package com.swd.ljdw.protocol.protoBSJS401910.server;

import com.swd.ljdw.protocol.constant.PacketShare;
import com.swd.ljdw.protocol.pojo.Session;
import com.swd.ljdw.protocol.protoBSJS401910.common.PacketConstant;
import com.swd.ljdw.protocol.protoBSJS401910.entity.PackageData;
import com.swd.ljdw.protocol.protoBSJS401910.service.MsgDecoder;
import com.swd.ljdw.protocol.protoBSJS401910.service.MsgProcessService;
import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.support.PlatformFlagContext;
import com.swd.ljdw.protocol.util.AttributeUtil;
import com.swd.ljdw.protocol.util.BitOperator;
import com.swd.ljdw.protocol.util.HexStringUtils;
import com.swd.ljdw.protocol.util.IPUtil;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandler.Sharable;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.socket.DatagramPacket;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.net.InetSocketAddress;

@Slf4j
@Component
@Sharable
public class ServerBSJS401910UDPHandler extends SimpleChannelInboundHandler<DatagramPacket> {
	
	@Autowired
	private MsgDecoder decoder;
	@Autowired
	private MsgProcessService msgProcessService;
	@Autowired
	private SessionManageService sessionManageService;

    @Override
    protected void channelRead0(ChannelHandlerContext ctx, DatagramPacket packet) throws Exception {
    	InetSocketAddress insocket = packet.sender();
    	if(IPUtil.isInSLBRange(insocket.getAddress().getHostAddress())) {
			log.debug("SLB过滤 ip=[{}],hex=[{}]", packet.sender().getAddress(), HexStringUtils.splitHexString(packet.content()));
    		return;
    	}
		ByteBuf buf = packet.content();
		log.debug("ip=[{}],hex=[{}]", packet.sender().getAddress(), HexStringUtils.splitHexString(buf));
		//防止socket字节流攻击 
		if (buf.readableBytes() > PacketShare.MAX_FRAME_LENGTH) {  
			return;
        }  
		if (buf.readableBytes() < PacketConstant.LEN_BASEPKG) {
			return;
		}
		
		byte[] bs = new byte[buf.readableBytes()];
		buf.readBytes(bs);
		
		boolean startMatch = BitOperator.byteMatch(bs, 0, 1, PacketConstant.START_CODE);
		if(!startMatch) {
			return;
		}
		boolean endMatch = BitOperator.byteMatch(bs, bs.length-1, PacketConstant.END_CODE);
		if(!endMatch) {
			return;
		}
		
		try {
			//字节数据转换为消息结构的实体类；校验，解析消息头
			byte[] data = BitOperator.getByteRange(bs, 2, bs.length-3);
			log.debug("转义后十六进制报文{}",HexStringUtils.toHexString(data));
			
			PackageData pkg = decoder.parsePackageData(data);
			if(pkg==null) {
				log.warn(AttributeUtil.getProtocolName(ctx)+"消息头解析异常，原始报文={}"+HexStringUtils.toHexString(bs));
				return;
			}
			pkg.setOriginalBytes(bs);
			
			//消息响应使用
			String channelId = insocket.getAddress().getHostAddress() +":"+insocket.getPort();
			Session session = sessionManageService.getSessionByChannelId(channelId);
			if(session==null) {
				session = sessionManageService.addUDPChannel(ctx, packet);
			}
			pkg.setSession(session);
			msgProcessService.processPackageData(pkg);
		} catch (Exception e) {
			log.error(AttributeUtil.getProtocolName(ctx)+"-UDP数据解析异常,原始报文={},异常信息{}", HexStringUtils.splitHexString(bs), e);
		} finally {
			PlatformFlagContext.reset();
		}
    }
    
}