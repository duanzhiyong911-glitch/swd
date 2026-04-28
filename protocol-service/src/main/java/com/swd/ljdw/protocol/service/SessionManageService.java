package com.swd.ljdw.protocol.service;

import com.swd.ljdw.protocol.pojo.Session;

import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.socket.DatagramPacket;

public interface SessionManageService {
	
	Session addChannel(ChannelHandlerContext ctx);

	Session addUDPChannel(ChannelHandlerContext ctx, DatagramPacket packet);
	
	void delChannelById(String channelId);

	void addIMEI(String channelId, String imei);

	/**
	 * 不存在对应channel则维护imei与channel关系（作为指令channel）
	 * @param channelId channelId
	 * @param imei imei
	 * @return 采用了指定通道作为指令通道则返回true,否则返回false
	 */
	boolean addImeiIfAbsent(String channelId, String imei);

	Session getSessionByChannelId(String channelId);

	Session getSessionByIMEI(String imei);

	void delChannelByIMEI(String imei);

}
