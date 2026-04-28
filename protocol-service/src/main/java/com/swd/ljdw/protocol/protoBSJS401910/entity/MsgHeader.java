package com.swd.ljdw.protocol.protoBSJS401910.entity;

import com.alibaba.fastjson.annotation.JSONField;

import java.util.Arrays;

public class MsgHeader {
	// 消息ID
	private int msgId;

	/////// ========消息体属性
	// 消息体长度
	private int msgBodyLength;
	/////// ========消息体属性

	private String imei;
	
	@JSONField(serialize=false)
	protected byte[] ipBytes;
	
	public int getMsgId() {
		return msgId;
	}

	public void setMsgId(int msgId) {
		this.msgId = msgId;
	}

	public int getMsgBodyLength() {
		return msgBodyLength;
	}

	public void setMsgBodyLength(int msgBodyLength) {
		this.msgBodyLength = msgBodyLength;
	}

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	public byte[] getIpBytes() {
		return ipBytes;
	}

	public void setIpBytes(byte[] ipBytes) {
		this.ipBytes = ipBytes;
	}

	@Override
	public String toString() {
		return "MsgHeader [msgId=" + msgId + ", msgBodyLength=" + msgBodyLength + ", imei=" + imei + ", ipBytes="
				+ Arrays.toString(ipBytes) + "]";
	}

}