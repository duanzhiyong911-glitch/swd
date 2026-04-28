/**
 * 
 */
package com.swd.ljdw.protocol.protoKKS.entity;

/** 包头
 *  @author gsb
 *
 * @date 2020年4月1日  
 */
public class MsgHeader {
	
	//消息号（协议号）
	private int msgId;
	//流水号
	private int flowId;
	//包长度
	private int msgBodyLength;
	//imei
	private String imei;
	//电压等级
	private int vol;
	//GSM信号
	private int gsm;

	public int getMsgId() {
		return msgId;
	}
	public void setMsgId(int msgId) {
		this.msgId = msgId;
	}
	public int getFlowId() {
		return flowId;
	}
	public void setFlowId(int flowId) {
		this.flowId = flowId;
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
	public int getVol() {
		return vol;
	}
	public void setVol(int vol) {
		this.vol = vol;
	}
	public int getGsm() {
		return gsm;
	}
	public void setGsm(int gsm) {
		this.gsm = gsm;
	}
	@Override
	public String toString() {
		return "MsgHeader [msgId=" + msgId + ", flowId=" + flowId + ", msgBodyLength=" + msgBodyLength + ", imei="
				+ imei + ", vol=" + vol + ", gsm=" + gsm + "]";
	}
	
}
