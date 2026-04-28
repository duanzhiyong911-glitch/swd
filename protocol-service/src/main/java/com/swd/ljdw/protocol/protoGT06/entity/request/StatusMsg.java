/**
 * 
 */
package com.swd.ljdw.protocol.protoGT06.entity.request;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.swd.ljdw.protocol.protoGT06.entity.PackageData;

/** 心跳数据包
 *  @author gsb
 *
 * @date 2020年3月16日  
 */
public class StatusMsg {

		private Integer power;
			    
	    private String imei;
	    	    
	    private Set<Integer> alarmSet;
	    
	    private Map<String, String> exDataMap;
	    
	    private Set<Integer> statuSet;
	    
	    private PackageData pkgData;

	    //工作模式，0x04:远程开关机模式
	    private Integer workMode;
	    
	    public StatusMsg() {
	    	this.alarmSet = new HashSet<Integer>();
	    	this.exDataMap = new HashMap<String, String>();
	    	this.statuSet = new HashSet<Integer>();
	    }

		public Integer getPower() {
			return power;
		}

		public void setPower(Integer power) {
			this.power = power;
		}

		public String getImei() {
			return imei;
		}

		public void setImei(String imei) {
			this.imei = imei;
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

		public PackageData getPkgData() {
			return pkgData;
		}

		public void setPkgData(PackageData pkgData) {
			this.pkgData = pkgData;
		}
		public Set<Integer> getStatuSet() {
			return statuSet;
		}

		public void setStatuSet(Set<Integer> statuSet) {
			this.statuSet = statuSet;
		}

	public Integer getWorkMode() {
		return workMode;
	}

	public void setWorkMode(Integer workMode) {
		this.workMode = workMode;
	}

	@Override
		public String toString() {
			return "StatusMsg [power=" + power + ", imei=" + imei + ", alarmSet=" + alarmSet + ", exDataMap="
					+ exDataMap + ", statuSet=" + statuSet + ", pkgData=" + pkgData + "]";
		}
			
}
