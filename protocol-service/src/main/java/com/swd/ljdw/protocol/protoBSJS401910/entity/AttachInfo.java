package com.swd.ljdw.protocol.protoBSJS401910.entity;

public class AttachInfo {
	private int infoId;
	private int infoLen;
	private byte[] infoData;

	public AttachInfo(int infoId, int infoLen, byte[] infoData) {
		this.infoData = infoData;
		this.infoLen = infoLen;
		this.infoId = infoId;
	}

	public int getInfoId() {
		return infoId;
	}

	public void setInfoId(int infoId) {
		this.infoId = infoId;
	}

	public int getInfoLen() {
		return infoLen;
	}

	public void setInfoLen(int infoLen) {
		this.infoLen = infoLen;
	}

	public byte[] getInfoData() {
		return infoData;
	}

	public void setInfoData(byte[] infoData) {
		this.infoData = infoData;
	}
	
}