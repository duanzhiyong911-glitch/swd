/**
 * 
 */
package com.swd.ljdw.protocol.protoKKS.entity.request;

import com.swd.ljdw.protocol.protoKKS.entity.PackageData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**状态包
 *  @author gsb
 *
 * @date 2020年4月2日  
 */
public class StatusMsg {
	
	private String imei;
	//电压等级
	private Integer voltageClass; 
	//GSM信号
	private Integer gsmLevel;
	//pointed-是否定位
	private boolean pointed;
	//状态
	private Set<Integer> statusCode;
	//扩展字段
	private Map<String, String> exData;
	
	private PackageData  packageData;
	
	public StatusMsg() {
		this.exData = new HashMap<String, String>();
		this.statusCode = new HashSet<Integer>();
	}
	public String getImei() {
		return imei;
	}
	public void setImei(String imei) {
		this.imei = imei;
	}
	public Integer getVoltageClass() {
		return voltageClass;
	}
	public void setVoltageClass(Integer voltageClass) {
		this.voltageClass = voltageClass;
	}
	public Integer getGsmLevel() {
		return gsmLevel;
	}
	public void setGsmLevel(Integer gsmLevel) {
		this.gsmLevel = gsmLevel;
	}
	public Map<String, String> getExData() {
		return exData;
	}
	public void setExData(Map<String, String> exData) {
		this.exData = exData;
	}
	public Set<Integer> getStatusCode() {
		return statusCode;
	}
	public void setStatusCode(Set<Integer> statusCode) {
		this.statusCode = statusCode;
	}
	
	public PackageData getPackageData() {
		return packageData;
	}
	public void setPackageData(PackageData packageData) {
		this.packageData = packageData;
	}
	public boolean isPointed() {
		return pointed;
	}
	public void setPointed(boolean pointed) {
		this.pointed = pointed;
	}
	@Override
	public String toString() {
		return "StatusMsg [imei=" + imei + ", voltageClass=" + voltageClass + ", gsmLevel=" + gsmLevel + ", pointed="
				+ pointed + ", statusCode=" + statusCode + ", exData=" + exData + ", packageData=" + packageData + "]";
	}
	
}
