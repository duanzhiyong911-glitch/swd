/**
 * 
 */
package com.swd.ljdw.protocol.protoKKS.entity;

import java.util.Arrays;

import com.alibaba.fastjson.annotation.JSONField;
import com.swd.ljdw.protocol.pojo.Session;

/**
 *  @author gsb
 *
 * @date 2020年4月1日  
 */
public class PackageData {
	
	//消息头
	protected MsgHeader msgHeader;
	//消息体字节数组
	protected byte[] msgBodyBytes;
	//原始数据
	@JSONField(serialize=false)
	protected byte[] originalBytes;
	//会话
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
				+ ", originalBytes=" + Arrays.toString(originalBytes) + ", session=" + session + "]";
	}
	
	
}
