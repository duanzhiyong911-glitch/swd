package com.swd.ljdw.protocol.protoGM03.entity.request;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.swd.ljdw.protocol.protoGM03.entity.PackageData;

public class StatusMsg {
	/** imei */
	private String imei;
	
	private Set<Integer> alarmSet;
	
	private Map<String,String> exDataMap;
	
	private Set<Integer> statusSet;
	
	private PackageData pkgData;
	
	public StatusMsg() {
		this.alarmSet = new HashSet<Integer>();
		this.exDataMap = new HashMap<String, String>();
		this.statusSet = new HashSet<Integer>();
	}

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	public PackageData getPkgData() {
		return pkgData;
	}

	public void setPkgData(PackageData pkgData) {
		this.pkgData = pkgData;
	}

	public Set<Integer> getAlarmSet() {
		return alarmSet;
	}

	public void setAlarmSet(Set<Integer> alarmSet) {
		this.alarmSet = alarmSet;
	}

	public Map<String, String> getExDataMap() {
		return exDataMap;
	}

	public void setExDataMap(Map<String, String> exDataMap) {
		this.exDataMap = exDataMap;
	}

	public Set<Integer> getStatusSet() {
		return statusSet;
	}

	public void setStatusSet(Set<Integer> statusSet) {
		this.statusSet = statusSet;
	}

	@Override
	public String toString() {
		return "StatusMsg [imei=" + imei + ", alarmSet=" + alarmSet + ", exDataMap=" + exDataMap + ", statusSet="
				+ statusSet + ", pkgData=" + pkgData + "]";
	}
	
}
