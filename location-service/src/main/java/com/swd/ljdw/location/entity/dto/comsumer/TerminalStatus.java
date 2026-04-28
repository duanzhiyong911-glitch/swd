package com.swd.ljdw.location.entity.dto.comsumer;

import java.util.Map;
import java.util.Set;

/**  
* <p>Description: </p>   
* @author xuejun  
* @date 2020年3月12日 下午5:18:58
*/  
public class TerminalStatus {
	/** imei */
	private String imei;
	
	private String iccid;
	
	private String status;
	
	private Set<Integer> alarmSet;
	
	private Map<String,String> exDataMap;

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	public String getIccid() {
		return iccid;
	}

	public void setIccid(String iccid) {
		this.iccid = iccid;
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

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	@Override
	public String toString() {
		return "TerminalStatus [imei=" + imei + ", iccid=" + iccid + ", status=" + status + ", alarmSet=" + alarmSet
				+ ", exDataMap=" + exDataMap + "]";
	}

}
