package com.swd.ljdw.protocol.protoBSJS15.entity;

import java.util.Arrays;

import com.alibaba.fastjson.annotation.JSONField;
import com.swd.ljdw.protocol.pojo.Session;

public class PackageData {
	//消息头
	protected MsgHeader msgHeader;
	// 消息体字节数组
	@JSONField(serialize=false)
	protected byte[] msgBodyBytes;
	@JSONField(serialize=false)
	protected byte[] originalBytes;
	//校验码
	protected int checkSum;
	
	protected Session session;
	
	protected String orginString;
	
	public MsgHeader getMsgHeader() {
		return msgHeader;
	}

	public void setMsgHeader(MsgHeader msgHeader) {
		this.msgHeader = msgHeader;
	}

	public byte[] getMsgBodyBytes() {
		return msgBodyBytes;
	}

	public void setMsgBodyBytes(byte[] msgBodyBytes) {
		this.msgBodyBytes = msgBodyBytes;
	}

	public int getCheckSum() {
		return checkSum;
	}

	public void setCheckSum(int checkSum) {
		this.checkSum = checkSum;
	}

	public Session getSession() {
		return session;
	}

	public void setSession(Session session) {
		this.session = session;
	}

	public byte[] getOriginalBytes() {
		return originalBytes;
	}

	public void setOriginalBytes(byte[] orignalBytes) {
		this.originalBytes = orignalBytes;
	}

	public String getOrginString() {
		return orginString;
	}

	public void setOrginString(String orginString) {
		this.orginString = orginString;
	}

	@Override
	public String toString() {
		return "PackageData [msgHeader=" + msgHeader + ", msgBodyBytes=" + Arrays.toString(msgBodyBytes)
				+ ", originalBytes=" + Arrays.toString(originalBytes) + ", checkSum=" + checkSum + ", session="
				+ session + ", orginString=" + orginString + "]";
	}


}
