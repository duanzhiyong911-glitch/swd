package com.swd.ljdw.location.entity.dto.comsumer;

/**
 * 网关控制
 * 
 * @author Leon 2017年9月27日 下午7:55:59
 */
public class TerControl {
	/** IMEI */
	private String imei;
	/** 控制类型 */
	private Integer controlType;
	/** 参数名称 */
	private String controlName;
	/** 控制参数 */
	private String controlParam;
	/** 控制结果 */
	private Integer controlRet;
	/** 返回结果 */
	private String controlRespData;

	private Boolean webCmd;

	public String getImei() {
		return imei;
	}

	public void setImei(String imei) {
		this.imei = imei;
	}

	public Integer getControlType() {
		return controlType;
	}

	public void setControlType(Integer controlType) {
		this.controlType = controlType;
	}

	public String getControlName() {
		return controlName;
	}

	public void setControlName(String controlName) {
		this.controlName = controlName;
	}

	public String getControlParam() {
		return controlParam;
	}

	public void setControlParam(String controlParam) {
		this.controlParam = controlParam;
	}

	public Integer getControlRet() {
		return controlRet;
	}

	public void setControlRet(Integer controlRet) {
		this.controlRet = controlRet;
	}

	public String getControlRespData() {
		return controlRespData;
	}

	public void setControlRespData(String controlRespData) {
		this.controlRespData = controlRespData;
	}

	public Boolean getWebCmd() {
		return webCmd;
	}

	public void setWebCmd(Boolean webCmd) {
		this.webCmd = webCmd;
	}

	@Override
	public String toString() {
		return "TerControl [imei=" + imei + ", controlType=" + controlType + ", controlName=" + controlName
				+ ", controlParam=" + controlParam + ", controlRet=" + controlRet + ", controlRespData="
				+ controlRespData + ", webCmd=" + webCmd + "]";
	}

}
