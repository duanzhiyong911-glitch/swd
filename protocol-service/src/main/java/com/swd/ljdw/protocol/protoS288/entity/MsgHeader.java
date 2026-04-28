/**
 * 
 */
package com.swd.ljdw.protocol.protoS288.entity;

import java.util.Arrays;

/**
 *  @author gsb
 *
 * @date 2020年4月15日  
 */
public class MsgHeader {


	//消息ID(协议号)
	private int msgId;
	/// //====消息体属性
	private int msgBodyLength;
	////////===消息体属性	
	//伪IP
	private byte[] ipBytes;
	//imei
	private String imei;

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
    
	public byte[] getIpBytes() {
		return ipBytes;
	}

	public void setIpBytes(byte[] ipBytes) {
		this.ipBytes = ipBytes;
	}
	
	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}
	@Override
	public String toString() {
		return "MsgHeader [msgId=" + msgId + ", msgBodyLength=" + msgBodyLength + ", ipBytes="
				+ Arrays.toString(ipBytes) + ", imei=" + imei + "]";
	}
    
}
