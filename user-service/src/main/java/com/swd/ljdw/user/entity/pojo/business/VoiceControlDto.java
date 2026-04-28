package com.swd.ljdw.user.entity.pojo.business;

/**
 * 录音 远程控制
 * @author: saiuna
 * @Date: 2020/11/19  16:35
 */
public class VoiceControlDto {
	/**用户类型*/
	private Integer userType;
	/**用户id*/
	private Long userId;
	/** 车辆id */
	private Long carId;
	/** IMEI */
	private String imei;
/** 控制类型 (0查询指令；1设置指令；2控制指令；3录音, 4 :自定义)*/
	private Integer controlType;
	/** 参数名 */
	private String paramName;
	/** 参数值 */
	private String paramValue;
	//以JsonString格式保存map
	private String paramKv;
	/** 结果代码（-1：终端未回复） */
	private Integer resCode = -1;
	/** 指令流水号 */
	private String serNO;
	/** 用户登录语言 */
	private String lang;

	/** 车牌号 传递*/
	private String carNO;

	/** 设备名称 */
	private String machineName;

	/**录音类型 0 手动录音， 1: 开启自动录音，  2： 关闭自动录音 */
	private Integer voiceType;

	public Integer getVoiceType() {
		return voiceType;
	}

	public void setVoiceType(Integer voiceType) {
		this.voiceType = voiceType;
	}

	public Integer getUserType() {
		return userType;
	}

	public void setUserType(Integer userType) {
		this.userType = userType;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public Long getCarId() {
		return carId;
	}

	public void setCarId(Long carId) {
		this.carId = carId;
	}
	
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

	public String getParamName() {
		return paramName;
	}

	public void setParamName(String paramName) {
		this.paramName = paramName;
	}

	public String getParamValue() {
		return paramValue;
	}

	public void setParamValue(String paramValue) {
		this.paramValue = paramValue;
	}

	public Integer getResCode() {
		return resCode;
	}

	public void setResCode(Integer resCode) {
		this.resCode = resCode;
	}
	
	public String getSerNO() {
		return serNO;
	}

	public void setSerNO(String serNO) {
		this.serNO = serNO;
	}
	
	public String getLang() {
		return lang;
	}

	public void setLang(String lang) {
		this.lang = lang;
	}

	public String getParamKv() {
		return paramKv;
	}

	public void setParamKv(String paramKv) {
		this.paramKv = paramKv;
	}

	public String getCarNO() {
		return carNO;
	}

	public void setCarNO(String carNO) {
		this.carNO = carNO;
	}

	public String getMachineName() {
		return machineName;
	}

	public void setMachineName(String machineName) {
		this.machineName = machineName;
	}

	@Override
	public String toString() {
		return "RemoteControl [userType=" + userType + ", userId=" + userId + ", carId=" + carId + ", imei=" + imei
				+ ", controlType=" + controlType + ", paramName=" + paramName + ", paramValue=" + paramValue
				+ ", paramKv=" + paramKv + ", resCode=" + resCode + ", serNO=" + serNO + ", lang=" + lang + "]";
	}

}
