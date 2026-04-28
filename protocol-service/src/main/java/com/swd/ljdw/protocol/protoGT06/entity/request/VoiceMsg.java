/**
 * 
 */
package com.swd.ljdw.protocol.protoGT06.entity.request;

import java.util.Arrays;

import com.swd.ljdw.protocol.protoGT06.entity.PackageData;

/**录音消息
 *  @author gsb
 *
 * @date 2020年3月18日  
 */
public class VoiceMsg {
	
	private String imei;
	/**录音id*/
	private int voiceSeqId;
	/**总包数*/
	private int packageCount;
	/**包长度*/
	private int pkgLength;
	/**录音内容*/
	private byte[] voiceContent;
	
	private PackageData packageData;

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

	public PackageData getPackageData() {
		return packageData;
	}

	public void setPackageData(PackageData packageData) {
		this.packageData = packageData;
	}
	public int getPackageCount() {
		return packageCount;
	}

	public void setPackageCount(int packageCount) {
		this.packageCount = packageCount;
	}

	public int getPkgLength() {
		return pkgLength;
	}

	public void setPkgLength(int pkgLength) {
		this.pkgLength = pkgLength;
	}
	@Override
	public String toString() {
		return "VoiceMsg [imei=" + imei + ", voiceSeqId=" + voiceSeqId + ", packageCount=" + packageCount
				+ ", pkgLength=" + pkgLength + ", voiceContent=" + Arrays.toString(voiceContent) + ", packageData="
				+ packageData + "]";
	}

}
