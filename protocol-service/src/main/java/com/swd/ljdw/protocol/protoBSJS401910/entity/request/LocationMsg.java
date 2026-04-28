package com.swd.ljdw.protocol.protoBSJS401910.entity.request;

import com.alibaba.fastjson.annotation.JSONField;
import com.swd.ljdw.protocol.pojo.Location;
import com.swd.ljdw.protocol.pojo.WifiInfo;
import com.swd.ljdw.protocol.protoBSJS401910.entity.PackageData;

import java.util.Arrays;
import java.util.List;

/**
 * 位置信息汇报消息
 *
 */
public class LocationMsg extends Location{
	
	private Integer gpsStatus;
	
	@JSONField(serialize=false)
	private byte[] carStatus;

	/** mcc */
	private Integer mcc;
	/** mnc */
	private Integer mnc;
	/** lac */
	private Integer lac;
	/** cellID */
	private Integer cellid;

	private List<WifiInfo> wifiInfoList;

	private String iccid;
	
	private PackageData pkgData;
	
	public PackageData getPkgData() {
		return pkgData;
	}

	public void setPkgData(PackageData pkgData) {
		this.pkgData = pkgData;
	}

	public Integer getGpsStatus() {
		return gpsStatus;
	}

	public void setGpsStatus(Integer gpsStatus) {
		this.gpsStatus = gpsStatus;
	}

	public byte[] getCarStatus() {
		return carStatus;
	}

	public void setCarStatus(byte[] carStatus) {
		this.carStatus = carStatus;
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

	public Integer getCellid() {
		return cellid;
	}

	public void setCellid(Integer cellid) {
		this.cellid = cellid;
	}

	public List<WifiInfo> getWifiInfoList() {
		return wifiInfoList;
	}

	public void setWifiInfoList(List<WifiInfo> wifiInfoList) {
		this.wifiInfoList = wifiInfoList;
	}

	public String getIccid() {
		return iccid;
	}

	public void setIccid(String iccid) {
		this.iccid = iccid;
	}

	@Override
	public String toString() {
		return "LocationMsg [gpsStatus=" + gpsStatus +
				", carStatus=" + Arrays.toString(carStatus) +
				", pkgData=" + pkgData +
				", mcc=" + mcc +
				", mnc=" + mnc +
				", lac=" + lac +
				", cellid=" + cellid +
				", toString()=" + super.toString() + "]";
	}

}
