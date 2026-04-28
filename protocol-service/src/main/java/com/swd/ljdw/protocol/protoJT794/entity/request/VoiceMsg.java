package com.swd.ljdw.protocol.protoJT794.entity.request;

import java.util.Arrays;

import com.swd.ljdw.protocol.protoJT794.entity.PackageData;

public class VoiceMsg {
	
	private String imei;
	
	private int voiceSeqId;
	
	private byte[] voiceContent;
	
	private PackageData pkgData;
	/**
	 * 录音文件总包数
	 */
	private int total;
	/**
	 * 录音文件Id
	 */
	private int voiceId;
	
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

	public int getVoiceId() {
		return voiceId;
	}

	public void setVoiceId(int voiceId) {
		this.voiceId = voiceId;
	}

	public int getTotal() {
		return total;
	}

	public void setTotal(int total) {
		this.total = total;
	}

	@Override
	public String toString() {
		return "VoiceMsg{" +
				"imei='" + imei + '\'' +
				", voiceSeqId=" + voiceSeqId +
				", voiceContent=" + Arrays.toString(voiceContent) +
				", pkgData=" + pkgData +
				", total=" + total +
				", voiceId=" + voiceId +
				'}';
	}
}
