package com.swd.ljdw.protocol.protoBSJS15.entity;

public class MsgHeader {
	// 消息ID
	private int msgId;

	/////// ========消息体属性
	// 消息体长度
	private int msgBodyLength;
	/////// ========消息体属性

	// 流水号
	private int flowId;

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

	public int getFlowId() {
		return flowId;
	}

	public void setFlowId(int flowId) {
		this.flowId = flowId;
	}

	@Override
	public String toString() {
		return "MsgHeader [msgId=" + msgId + ", msgBodyLength=" + msgBodyLength + ", flowId=" + flowId + "]";
	}
	
}