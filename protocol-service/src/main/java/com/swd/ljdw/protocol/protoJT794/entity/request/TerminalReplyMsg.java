package com.swd.ljdw.protocol.protoJT794.entity.request;

import com.swd.ljdw.protocol.protoJT794.entity.PackageData;

/**  
* <p>Description: </p>   
* @author xuejun  
* @date 2020年3月16日 下午5:07:00
*/  
public class TerminalReplyMsg {
	private int downFlowId;// 对应的平台消息的流水号
	private int msgId;// 对应的其它平台消息的ID
	private int result;// 0：成功/确认；1：失败；2：消息有误；3：不支持；4：报警处理确认
	private String data;

	private PackageData pkgData;
	
	public TerminalReplyMsg() {
	}

	public int getDownFlowId() {
		return downFlowId;
	}

	public void setDownFlowId(int downFlowId) {
		this.downFlowId = downFlowId;
	}

	public int getMsgId() {
		return msgId;
	}

	public void setMsgId(int msgId) {
		this.msgId = msgId;
	}

	public int getResult() {
		return result;
	}

	public void setResult(int result) {
		this.result = result;
	}

	public String getData() {
		return data;
	}

	public void setData(String data) {
		this.data = data;
	}

	public PackageData getPkgData() {
		return pkgData;
	}

	public void setPkgData(PackageData pkgData) {
		this.pkgData = pkgData;
	}
	@Override
	public String toString() {
		return "TerminalReplyMsg [downFlowId=" + downFlowId + ", msgId=" + msgId + ", result=" + result + ", data="
				+ data + ", pkgData=" + pkgData + "]";
	}


}
