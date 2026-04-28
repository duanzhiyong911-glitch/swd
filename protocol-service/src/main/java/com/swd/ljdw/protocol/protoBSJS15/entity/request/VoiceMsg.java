package com.swd.ljdw.protocol.protoBSJS15.entity.request;

import com.swd.ljdw.protocol.protoBSJS15.entity.PackageData;


public class VoiceMsg {
	
	private String imei;
	
	private int voiceSeqId;
	
	private int totalSeqCount;
	
	private byte[] voiceContent;
	
	private PackageData pkgData;
	
	public VoiceMsg() {
	}

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	public int getVoiceSeqId() {
		return voiceSeqId;
	}

	public void setVoiceSeqId(int voiceSeqId) {
		this.voiceSeqId = voiceSeqId;
	}

	public byte[] getVoiceContent() {
		return voiceContent;
	}

	public void setVoiceContent(byte[] voiceContent) {
		this.voiceContent = voiceContent;
	}

	public PackageData getPkgData() {
		return pkgData;
	}

	public void setPkgData(PackageData pkgData) {
		this.pkgData = pkgData;
	}

	public int getTotalSeqCount() {
		return totalSeqCount;
	}

	public void setTotalSeqCount(int totalSeqCount) {
		this.totalSeqCount = totalSeqCount;
	}

	@Override
	public String toString() {
		return "VoiceMsg [imei=" + imei + ", voiceSeqId=" + voiceSeqId + ", totalSeqCount=" + totalSeqCount + "]";
	}

}
