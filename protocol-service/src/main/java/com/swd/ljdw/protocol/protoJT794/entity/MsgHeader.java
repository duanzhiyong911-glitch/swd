package com.swd.ljdw.protocol.protoJT794.entity;

public class MsgHeader {
	// 消息ID
	private int msgId;

	/////// ========消息体属性
	// byte[2-3]
	private int msgBodyPropsField;
	// 消息体长度
	private int msgBodyLength;
	// 数据加密方式
	private int encryptionType;
	// 是否分包,true==>有消息包封装项
	private boolean hasSubPackage;
	// 保留位[14-15]
	private String reservedBit;
	/////// ========消息体属性

	// 终端手机号
	private String terminalPhone;
	// 流水号
	private int flowId;

	//////// =====消息包封装项
	// byte[12-15]
	private int packageInfoField;
	// 消息包总数(word(16))
	private int totalSubPackage;
	// 包序号(word(16))这次发送的这个消息包是分包中的第几个消息包, 从 1 开始
	private int subPackageSeq;
	//////// =====消息包封装项

	//位置汇报数据项个数
	private int locationNumber;
	//位置数据类型 0：正常位置批量汇报，1：盲区补报
	private int locationType;
	//补报数据长度
	private int reportDataLength;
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

	public int getEncryptionType() {
		return encryptionType;
	}

	public void setEncryptionType(int encryptionType) {
		this.encryptionType = encryptionType;
	}

	public String getTerminalPhone() {
		return terminalPhone;
	}

	public void setTerminalPhone(String terminalPhone) {
		this.terminalPhone = terminalPhone;
	}

	public int getFlowId() {
		return flowId;
	}

	public void setFlowId(int flowId) {
		this.flowId = flowId;
	}

	public boolean isHasSubPackage() {
		return hasSubPackage;
	}

	public void setHasSubPackage(boolean hasSubPackage) {
		this.hasSubPackage = hasSubPackage;
	}

	public String getReservedBit() {
		return reservedBit;
	}

	public void setReservedBit(String reservedBit) {
		this.reservedBit = reservedBit;
	}

	public int getTotalSubPackage() {
		return totalSubPackage;
	}

	public void setTotalSubPackage(int totalPackage) {
		this.totalSubPackage = totalPackage;
	}

	public int getSubPackageSeq() {
		return subPackageSeq;
	}

	public void setSubPackageSeq(int packageSeq) {
		this.subPackageSeq = packageSeq;
	}

	public int getMsgBodyPropsField() {
		return msgBodyPropsField;
	}

	public void setMsgBodyPropsField(int msgBodyPropsField) {
		this.msgBodyPropsField = msgBodyPropsField;
	}

	public void setPackageInfoField(int packageInfoField) {
		this.packageInfoField = packageInfoField;
	}

	public int getPackageInfoField() {
		return packageInfoField;
	}

	public int getLocationNumber() {
		return locationNumber;
	}

	public void setLocationNumber(int locationNumber) {
		this.locationNumber = locationNumber;
	}

	public int getLocationType() {
		return locationType;
	}

	public void setLocationType(int locationType) {
		this.locationType = locationType;
	}

	public int getReportDataLength() {
		return reportDataLength;
	}

	public void setReportDataLength(int reportDataLength) {
		this.reportDataLength = reportDataLength;
	}

	@Override
	public String toString() {
		return "MsgHeader [msgId=" + msgId + ", msgBodyPropsField=" + msgBodyPropsField + ", msgBodyLength="
				+ msgBodyLength + ", encryptionType=" + encryptionType + ", hasSubPackage=" + hasSubPackage
				+ ", reservedBit=" + reservedBit + ", terminalPhone=" + terminalPhone + ", flowId=" + flowId
				+ ", packageInfoField=" + packageInfoField + ", totalSubPackage=" + totalSubPackage
				+ ", subPackageSeq=" + subPackageSeq + "]";
	}
}