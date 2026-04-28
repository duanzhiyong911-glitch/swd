package com.swd.ljdw.protocol.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.protocol.pojo.Session;

import com.swd.ljdw.protocol.service.SessionManageService;
import com.swd.ljdw.protocol.util.StringUtil;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.socket.DatagramPacket;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.net.InetSocketAddress;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service("sessionManageService")  
public class SessionManageServiceImpl implements SessionManageService {

	private static Map<String, Session> channelMap = new ConcurrentHashMap<>();
	private static Map<String, String> imeiChannelIdMap = new ConcurrentHashMap<>();

	/**
	 * 用于Arthas通过imei获取ip:port
	 * @param imei imei
	 * @return ip:port
	 */
	public static String getIpPort(String imei) {
		String channelId = imeiChannelIdMap.get(imei);
		if(StringUtil.isBlank(channelId)) {
			return null;
		}
		Session session = channelMap.get(channelId);
		if (Objects.isNull(session)) {
			return null;
		}

		InetSocketAddress inetSocketAddress;
		if (session.getUdpFlag()) {
			inetSocketAddress = Optional.of(session)
					.map(Session::getSender)
					.orElse(null);
		} else {
			inetSocketAddress = (InetSocketAddress) Optional.of(session)
					.map(Session::getCtx)
					.map(ChannelHandlerContext::channel)
					.map(Channel::remoteAddress)
					.orElse(null);
		}
		if (Objects.isNull(inetSocketAddress) || Objects.isNull(inetSocketAddress.getAddress())) {
			return null;
		}
		String clientIp = inetSocketAddress.getAddress().getHostAddress();
		int clientPort = inetSocketAddress.getPort();
		return clientIp+":"+clientPort;
	}
	
	@Override
	public Session getSessionByChannelId(String channelId) {
		return channelMap.get(channelId);
	}

	@Override
	public Session getSessionByIMEI(String imei) {
		String channelId = imeiChannelIdMap.get(imei);
		if(StringUtil.isBlank(channelId)) {
			return null;
		}
		return channelMap.get(channelId);
	}
	
	@Override
	public Session addChannel(ChannelHandlerContext ctx) {
        InetSocketAddress insocket = (InetSocketAddress) ctx.channel().remoteAddress();
        String clientIp = insocket.getAddress().getHostAddress();
        int clientPort = insocket.getPort();
        //获取连接通道唯一标识
        String channelId = ctx.channel().id().asLongText();
        Session session =  new Session();
    	session.setChannelId(channelId);
    	session.setCtx(ctx);
    	channelMap.put(channelId, session);
        log.debug("客户端IP=[{}:{}]已TCP连接netty服务器,channelId=[{}]",clientIp, clientPort, channelId);
        log.debug("已连接通道数量=[{}] ", channelMap.size());
        return session;
	}
	
	@Override
	public Session addUDPChannel(ChannelHandlerContext ctx, DatagramPacket packet) {
        InetSocketAddress insocket = packet.sender();
        String clientIp = insocket.getAddress().getHostAddress();
        int clientPort = insocket.getPort();
        //获取连接通道唯一标识
        String channelId = clientIp +":"+clientPort;
        Session session =  new Session();
    	session.setChannelId(channelId);
    	session.setCtx(ctx);
    	session.setUdpFlag(true);
    	session.setSender(packet.sender());
    	channelMap.put(channelId, session);
        log.debug("客户端IP=[{}:{}]已UDP连接netty服务器,channelId=[{}]",clientIp, clientPort, channelId);
        log.debug("已连接通道数量=[{}] ", channelMap.size());
        return session;
	}
	
	@Override
	public void addIMEI(String channelId, String imei) {
		Session session = getSessionByChannelId(channelId);
		session.setImei(imei);
		if(session.getChannelId().equals(imeiChannelIdMap.get(imei))) {
			log.debug("imei连接通道未变化，channelId=[{}],imei=[{}]", channelId, imei);
			return;
		}
		log.debug("imei绑定channel,imei=[{}],channelId=[{}]", imei, channelId);
		String oldChannelId = imeiChannelIdMap.remove(imei);
		if(StringUtil.isNotBlank(oldChannelId)) {
			Session oldSession = channelMap.remove(oldChannelId);
			oldSession.getCtx().disconnect();
			log.warn("imei=[{}]已连接，断开旧连接oldChannelId=[{}]",imei,oldChannelId);
		}
		imeiChannelIdMap.put(imei, channelId);
	}

	@Override
	public boolean addImeiIfAbsent(String channelId, String imei) {
		Session session = getSessionByChannelId(channelId);
		session.setImei(imei);
		if(channelId.equals(imeiChannelIdMap.get(imei))) {
			log.debug("imei连接通道未变化，channelId=[{}],imei=[{}]", channelId, imei);
			return false;
		}

		return Objects.isNull(imeiChannelIdMap.putIfAbsent(imei, channelId));
	}

	@Override
	public void delChannelById(String channelId) {
		Session session = getSessionByChannelId(channelId);
		String imei = "";
		if(session!=null) {
			imei = session.getImei();
		}else {
			log.warn("session已删除，异常channelId=[{}]", channelId);
			log.info("接通道数量=[{}]", channelMap.size());
			return;
		}
		channelMap.remove(channelId);
		//通道已建立，但是未上发数据
		if (StringUtil.isBlank(imei)) {
			return;
		}
		imeiChannelIdMap.remove(imei,channelId);
		log.info("客户端已退出netty服务器,channelId=[{}]", channelId);
		log.info("接通道数量=[{}] ", channelMap.size());
	}
	
	@Override
	//UDP延迟离线的设备，删除连接通道的缓存
	public void delChannelByIMEI(String imei) {
		String channelId = imeiChannelIdMap.get(imei);

		//TCP协议的设备端口连接时会调用ServerHandlerBase.channelInactive，关闭通道，删掉imeiChannelIdMap和channelMap里该imei的session连接信息
		//故meiChannelIdMap.get(imei)拿到的值为空，执行到此步骤就会返回
        if (StringUtil.isBlank(channelId)) {
        	return;
        }
		Session session = getSessionByChannelId(channelId);
		log.info("session=[{}] ", JSONObject.toJSONString(session));

		if (session != null && session.getUdpFlag() != null && session.getUdpFlag()) {
			log.info("UDP延迟离线的设备，需删除连接通道的缓存，session=[{}] ", JSONObject.toJSONString(session));
			delChannelById(channelId);
		}
	}

}
