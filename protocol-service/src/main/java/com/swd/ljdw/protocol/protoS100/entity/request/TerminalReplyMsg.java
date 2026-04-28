/**
 * 
 */
package com.swd.ljdw.protocol.protoS100.entity.request;

import com.swd.ljdw.protocol.protoS100.entity.PackageData;

/**
 *  @author gsb
 *
 * @date 2020年5月9日  
 */
public class TerminalReplyMsg {

	private String imei;
	private int downFlowId; //对应的平台消息的流水号
	private int msgId;
	private String result;
	private int controlType;
	private int resultCode;
	
	private PackageData pkgData;
	
	public TerminalReplyMsg() {
		
	}

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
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

	public String getResult() {
		return result;
	}

	public void setResult(String result) {
		this.result = result;
	}

	public PackageData getPkgData() {
		return pkgData;
	}

	public void setPkgData(PackageData pkgData) {
		this.pkgData = pkgData;
	}

	public int getControlType() {
		return controlType;
	}

	public void setControlType(int controlType) {
		this.controlType = controlType;
	}

	public int getResultCode() {
		return resultCode;
	}

	public void setResultCode(int resultCode) {
		this.resultCode = resultCode;
	}

	@Override
	public String toString() {
		return "TerminalReplyMsg [imei=" + imei + ", downFlowId=" + downFlowId + ", msgId=" + msgId + ", result="
				+ result + ", controlType=" + controlType + ", resultCode=" + resultCode + ", pkgData=" + pkgData + "]";
	}

	
    
}
