package com.swd.ljdw.protocol.protoBSJS401910.entity;

import com.alibaba.fastjson.annotation.JSONField;
import com.swd.ljdw.protocol.pojo.Session;

import java.util.Arrays;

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

	public void setOriginalBytes(byte[] originalBytes) {
		this.originalBytes = originalBytes;
	}

	@Override
	public String toString() {
		return "PackageData [msgHeader=" + msgHeader + ", msgBodyBytes=" + Arrays.toString(msgBodyBytes)
				+ ", originalBytes=" + Arrays.toString(originalBytes) + ", checkSum=" + checkSum + ", session="
				+ session + "]";
	}

	

}
