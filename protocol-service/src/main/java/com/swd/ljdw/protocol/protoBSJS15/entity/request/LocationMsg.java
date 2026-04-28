package com.swd.ljdw.protocol.protoBSJS15.entity.request;

import com.swd.ljdw.protocol.pojo.Location;
import com.swd.ljdw.protocol.protoBSJS15.entity.PackageData;

/**
 * 位置信息汇报消息
 *
 */
public class LocationMsg extends Location {
	
	private Integer gpsMsgLen;
	
	private Integer gpsNum;
	
	//	基站信息 MCC	MNC	LAC	CI
	private Integer mcc;
	private Integer mnc;
	private Integer lac;
	private Integer ci;

	private Integer lbsLen;
	
	private Boolean accState;
	
	private PackageData pkgData;


	public PackageData getPkgData() {
		return pkgData;
	}

	public void setPkgData(PackageData pkgData) {
		this.pkgData = pkgData;
	}

	public Integer getMcc() {
		return mcc;
	}

	public void setMcc(Integer mcc) {
		this.mcc = mcc;
	}

	public Integer getMnc() {
		return mnc;
	}

	public void setMnc(Integer mnc) {
		this.mnc = mnc;
	}

	public Integer getLac() {
		return lac;
	}

	public void setLac(Integer lac) {
		this.lac = lac;
	}

	public Integer getCi() {
		return ci;
	}

	public void setCi(Integer ci) {
		this.ci = ci;
	}

	public Integer getGpsMsgLen() {
		return gpsMsgLen;
	}

	public void setGpsMsgLen(Integer gpsMsgLen) {
		this.gpsMsgLen = gpsMsgLen;
	}

	public Integer getGpsNum() {
		return gpsNum;
	}

	public void setGpsNum(Integer gpsNum) {
		this.gpsNum = gpsNum;
	}

	public Boolean getAccState() {
		return accState;
	}

	public void setAccState(Boolean accState) {
		this.accState = accState;
	}

	public Integer getLbsLen() {
		return lbsLen;
	}

	public void setLbsLen(Integer lbsLen) {
		this.lbsLen = lbsLen;
	}

	@Override
	public String toString() {
		return "LocationMsg [gpsMsgLen=" + gpsMsgLen + ", gpsNum=" + gpsNum + ", mcc=" + mcc + ", mnc=" + mnc + ", lac="
				+ lac + ", ci=" + ci + ", lbsLen=" + lbsLen + ", accState=" + accState + ", pkgData=" + pkgData
				+ ", toString()=" + super.toString() + "]";
	}

}
