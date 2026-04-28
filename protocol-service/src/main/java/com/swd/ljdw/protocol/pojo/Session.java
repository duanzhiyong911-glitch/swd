package com.swd.ljdw.protocol.pojo;

import java.net.InetSocketAddress;

import io.netty.channel.ChannelHandlerContext;

public class Session {

	private String channelId;
	private String imei;
	private ChannelHandlerContext ctx;
	private Boolean udpFlag;
	private InetSocketAddress sender;
	
	public Boolean getUdpFlag() {
		return udpFlag;
	}

	public void setUdpFlag(Boolean udpFlag) {
		this.udpFlag = udpFlag;
	}

	public InetSocketAddress getSender() {
		return sender;
	}

	public void setSender(InetSocketAddress sender) {
		this.sender = sender;
	}

	public String getChannelId() {
		return channelId;
	}

	public void setChannelId(String channelId) {
		this.channelId = channelId;
	}

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	public ChannelHandlerContext getCtx() {
		return ctx;
	}

	public void setCtx(ChannelHandlerContext ctx) {
		this.ctx = ctx;
	}

	@Override
	public String toString() {
		return "Session [channelId=" + channelId + ", imei=" + imei + ", ctx=" + ctx + ", udpFlag=" + udpFlag
				+ ", sender=" + sender + "]";
	}

}