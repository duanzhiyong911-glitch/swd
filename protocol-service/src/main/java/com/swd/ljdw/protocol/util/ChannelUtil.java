package com.swd.ljdw.protocol.util;

import com.swd.ljdw.protocol.constant.BaseProtocolType;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelId;
import io.netty.channel.group.ChannelGroup;
import io.netty.channel.group.DefaultChannelGroup;
import io.netty.channel.socket.DatagramPacket;
import io.netty.util.concurrent.GlobalEventExecutor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

import java.net.InetSocketAddress;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @author LSY
 */
@Slf4j
public class ChannelUtil {
	/** imei与通道id对应关系 */
	private static final Map<String, ChannelId> IMEI_CHANNEL_ID_MAP = new ConcurrentHashMap<>();
	/** 全channel组名称 */
	private static final String NON_SERVER_CHANNEL_GROUP_NAME = "nonServerChannelGroup";
	/** 全channel组 */
	private static final ChannelGroup NON_SERVER_CHANNEL_GROUP = new DefaultChannelGroup(NON_SERVER_CHANNEL_GROUP_NAME, GlobalEventExecutor.INSTANCE);

	public static Channel getChannelByChannelId(ChannelId channelId) {
		return NON_SERVER_CHANNEL_GROUP.find(channelId);
	}

	public static Channel getChannelByImei(String imei) {
		ChannelId channelId = IMEI_CHANNEL_ID_MAP.get(imei);
		if(Objects.isNull(channelId)) {
			return null;
		}
		return NON_SERVER_CHANNEL_GROUP.find(channelId);
	}
	
	public static Channel addTcpChannel(ChannelHandlerContext ctx) {
		Channel channel = ctx.channel();
		InetSocketAddress client = (InetSocketAddress) channel.remoteAddress();
		return addChannel(ctx, client);
	}

	public static Channel addUdpChannel(ChannelHandlerContext ctx, DatagramPacket datagramPacket) {
		Channel channel = ctx.channel();
		InetSocketAddress client = datagramPacket.sender();
		channel.attr(AttributeUtil.CLIENT_ATTR_KEY).set(client);
		return addChannel(ctx, client);
	}

	private static Channel addChannel(ChannelHandlerContext ctx, InetSocketAddress client) {
		String clientIp = client.getAddress().getHostAddress();
		int clientPort = client.getPort();
		Channel channel = ctx.channel();
		String channelId = channel.id().asLongText();
		NON_SERVER_CHANNEL_GROUP.add(channel);
		log.debug("客户端IP=[{}:{}]已连接netty服务器,channelId=[{}],已连接通道数量=[{}] ",clientIp, clientPort, channelId, NON_SERVER_CHANNEL_GROUP.size());
		return channel;
	}
	
	public static void addImei(ChannelId channelId, String imei) {
		Channel channel = NON_SERVER_CHANNEL_GROUP.find(channelId);
		channel.attr(AttributeUtil.IMEI_ATTR_KEY).set(imei);
		if(Objects.equals(channelId, IMEI_CHANNEL_ID_MAP.get(imei))) {
			log.debug("imei连接通道未变化，channelId=[{}],imei=[{}]", channelId, imei);
			return;
		}
		log.debug("imei绑定channel,imei=[{}],channelId=[{}]", imei, channelId);
		ChannelId oldChannelId = IMEI_CHANNEL_ID_MAP.put(imei,channelId);
		if(Objects.isNull(oldChannelId)) {
			return;
		}
		Channel oldChannel = NON_SERVER_CHANNEL_GROUP.find(oldChannelId);
		if (Objects.isNull(oldChannel)) {
			return;
		}
		oldChannel.close();
		log.warn("imei=[{}]已连接ChannelId[{}]，断开旧连接oldChannelId=[{}]",imei,channelId,oldChannelId);
	}
	
	public static void delChannelById(ChannelId channelId) {
		Channel channel = NON_SERVER_CHANNEL_GROUP.find(channelId);
		String imei;
		if(Objects.nonNull(channel)) {
			imei = channel.attr(AttributeUtil.IMEI_ATTR_KEY).get();
		}else {
			log.warn("session已删除，异常channelId=[{}],接通道数量=[{}]", channelId, NON_SERVER_CHANNEL_GROUP.size());
			return;
		}
		NON_SERVER_CHANNEL_GROUP.remove(channel);
		//通道已建立，但是未上发数据
		if (StringUtils.isBlank(imei)) {
			return;
		}
		IMEI_CHANNEL_ID_MAP.remove(imei);
		log.info("客户端已退出netty服务器,channelId=[{}],接通道数量=[{}]", channelId, NON_SERVER_CHANNEL_GROUP.size());
	}

	/**
	 * UDP延迟离线的设备，删除连接通道的缓存
 	 * @param imei imei
	 */
	public static void delChannelByImei(String imei) {
		ChannelId channelId = IMEI_CHANNEL_ID_MAP.get(imei);

		//TCP协议的设备端口连接时会调用ServerHandlerBase.channelInactive，关闭通道，删掉imeiChannelIdMap和channelMap里该imei的session连接信息
		//故meiChannelIdMap.get(imei)拿到的值为空，执行到此步骤就会返回
        if (Objects.isNull(channelId)) {
        	return;
        }
		Channel channel = NON_SERVER_CHANNEL_GROUP.find(channelId);

		if (Objects.equals(AttributeUtil.getProtocolType(channel), BaseProtocolType.UDP)) {
			log.info("UDP延迟离线的设备，需删除连接通道的缓存，channel=[{}] ", channel);
			delChannelById(channelId);
		}
	}

}
