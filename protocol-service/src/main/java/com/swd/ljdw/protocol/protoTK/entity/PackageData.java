package com.swd.ljdw.protocol.protoTK.entity;

import java.util.Arrays;

import com.alibaba.fastjson.annotation.JSONField;
import com.swd.ljdw.protocol.pojo.Session;

public class PackageData {
	
	protected String msgBodyStr;
	
	protected Session session;
	
	//原始报文
	@JSONField(serialize=false)
	protected byte[] originalBytes;

	public String getMsgBodyStr() {
		return msgBodyStr;
	}

	public void setMsgBodyStr(String msgBodyStr) {
		this.msgBodyStr = msgBodyStr;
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
		return "PackageData [msgBodyStr=" + msgBodyStr + ", session=" + session + ", originalBytes="
				+ Arrays.toString(originalBytes) + "]";
	}

	
	
}
