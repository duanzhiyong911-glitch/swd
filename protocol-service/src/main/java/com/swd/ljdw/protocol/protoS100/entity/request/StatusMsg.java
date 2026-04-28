/**
 * 
 */
package com.swd.ljdw.protocol.protoS100.entity.request;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.swd.ljdw.protocol.protoS100.entity.PackageData;

/**
 *  @author gsb
 *
 * @date 2020年5月9日  
 */
public class StatusMsg {
	
	private String imei;
	
	private PackageData pkg;
	
    private int status;	
	
	private Set<String> statusSet;
	
	private Map<String, String>exDataMap;
	
	private Set<Integer> alarmSet;
	
	public StatusMsg() {
		this.statusSet = new HashSet<String>();
		this.alarmSet = new HashSet<Integer>();
		this.exDataMap = new HashMap<String, String>();
	}

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	public PackageData getPkg() {
		return pkg;
	}

	public void setPkg(PackageData pkg) {
		this.pkg = pkg;
	}

	public int getStatus() {
		return status;
	}

	public void setStatus(int status) {
		this.status = status;
	}

	public Set<String> getStatusSet() {
		return statusSet;
	}

	public void setStatusSet(Set<String> statusSet) {
		this.statusSet = statusSet;
	}

	
	public Map<String, String> getExDataMap() {
		return exDataMap;
	}

	public void setExDataMap(Map<String, String> exDataMap) {
		this.exDataMap = exDataMap;
	}

	public Set<Integer> getAlarmSet() {
		return alarmSet;
	}

	public void setAlarmSet(Set<Integer> alarmSet) {
		this.alarmSet = alarmSet;
	}

	@Override
	public String toString() {
		return "StatusMsg [imei=" + imei + ", pkg=" + pkg + ", status=" + status + ", statusSet=" + statusSet
				+ ", exDataMap=" + exDataMap + ", alarmSet=" + alarmSet + "]";
	}

}
