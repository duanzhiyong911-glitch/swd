/**
 * 
 */
package com.swd.ljdw.protocol.protoS100.entity.request;

import com.swd.ljdw.protocol.protoS100.entity.PackageData;

/**
 *  @author gsb
 *
 * @date 2020年5月15日  
 */
public class ParamMsg {
	
	private int pkgSerNo;
	
	private String order;
	
	private PackageData pkg;
	
	private String imei;

	public int getPkgSerNo() {
		return pkgSerNo;
	}

	public void setPkgSerNo(int pkgSerNo) {
		this.pkgSerNo = pkgSerNo;
	}

	public String getOrder() {
		return order;
	}

	public void setOrder(String order) {
		this.order = order;
	}

	public PackageData getPkg() {
		return pkg;
	}

	public void setPkg(PackageData pkg) {
		this.pkg = pkg;
	}

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	@Override
	public String toString() {
		return "ParamMsg [pkgSerNo=" + pkgSerNo + ", order=" + order + ", pkg=" + pkg + ", imei=" + imei + "]";
	}
	
	

}
