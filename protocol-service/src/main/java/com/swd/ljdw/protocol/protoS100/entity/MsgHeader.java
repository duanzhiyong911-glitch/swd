/**
 * 
 */
package com.swd.ljdw.protocol.protoS100.entity;

import com.swd.ljdw.protocol.protoS100.common.PackageConstant;

/**
 *  @author gsb
 *
 * @date 2020年5月9日  
 */
public class MsgHeader {
	

	//消息ID(协议号)
	private int msgId;
	/// //====消息体属性
	private int msgBodyLength;
	//流水号 定死0
	private int flowId = PackageConstant.SerNo;
	private String imei;
    //保留字
	private int resered;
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
	

	public int getResered() {
		return resered;
	}

	public void setResered(int resered) {
		this.resered = resered;
	}

	
	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	@Override
	public String toString() {
		return "MsgHeader [msgId=" + msgId + ", msgBodyLength=" + msgBodyLength + ", flowId=" + flowId + ", imei="
				+ imei + ", resered=" + resered + "]";
	}


}
