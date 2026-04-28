package com.swd.ljdw.device.entity.pojo.gateway;

import io.swagger.annotations.ApiModelProperty;

import java.util.Date;

/**
 * 网关控制
 * @author Leon
 * 2017年9月27日 下午7:55:59
 */
public class TerControl {
	/**IMEI*/
	private String imei;
	/**控制类型*/
	private Integer controlType;
	/**参数名称*/
	private String controlName;
	/**控制参数*/
	private String controlParam;
	/**控制结果*/
	private Integer controlRet;
	/**返回结果*/
	private String controlRespData;
	/** 开始时间 **/
	private Date startTime;
	/** 结束时间 **/
	private Date endTime;

	/** 存储器类型 0：主存储器或灾备存储器 1：主存储器 2：灾备存储器 **/
	private Short memorizerType;
	/** 回放方式 0:正常回放 1:快进回放 2:关键帧快退回放 3:关键帧播放 4:单帧上传**/
	private Short playBackWay;
	/** 快进或快退倍数 **/
	private Short fastForwardOrRewindMultiplier;

	/**
	 * 对接RTVS视频服务的msgId
	 */
	private String msgIdForRTVS;


	/**
	 * 对接RTVS视频服务的消息体数据
	 */
	private String msgContentForRTVS;

	@ApiModelProperty(value = "是否需要补发指令")
	private Boolean reissueInstructions;

	private Integer textType;


	public Integer getTextType() {
		return textType;
	}

	public void setTextType(Integer textType) {
		this.textType = textType;
	}

	public Boolean getReissueInstructions() {
		return reissueInstructions;
	}

	public void setReissueInstructions(Boolean reissueInstructions) {
		this.reissueInstructions = reissueInstructions;
	}



	public String getMsgIdForRTVS() {
		return msgIdForRTVS;
	}

	public void setMsgIdForRTVS(String msgIdForRTVS) {
		this.msgIdForRTVS = msgIdForRTVS;
	}

	public String getMsgContentForRTVS() {
		return msgContentForRTVS;
	}

	public void setMsgContentForRTVS(String msgContentForRTVS) {
		this.msgContentForRTVS = msgContentForRTVS;
	}

	public Date getStartTime() {
		return startTime;
	}

	public void setStartTime(Date startTime) {
		this.startTime = startTime;
	}

	public Date getEndTime() {
		return endTime;
	}

	public void setEndTime(Date endTime) {
		this.endTime = endTime;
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

	public Short getMemorizerType() {
		return memorizerType;
	}

	public void setMemorizerType(Short memorizerType) {
		this.memorizerType = memorizerType;
	}

	public Short getPlayBackWay() {
		return playBackWay;
	}

	public void setPlayBackWay(Short playBackWay) {
		this.playBackWay = playBackWay;
	}

	public Short getFastForwardOrRewindMultiplier() {
		return fastForwardOrRewindMultiplier;
	}

	public void setFastForwardOrRewindMultiplier(Short fastForwardOrRewindMultiplier) {
		this.fastForwardOrRewindMultiplier = fastForwardOrRewindMultiplier;
	}

	@Override
	public String toString() {
		return "TerControl{" +
				"imei='" + imei + '\'' +
				", controlType=" + controlType +
				", controlName='" + controlName + '\'' +
				", controlParam='" + controlParam + '\'' +
				", controlRet=" + controlRet +
				", controlRespData='" + controlRespData + '\'' +
				", startTime=" + startTime +
				", endTime=" + endTime +
				", memorizerType=" + memorizerType +
				", playBackWay=" + playBackWay +
				", fastForwardOrRewindMultiplier=" + fastForwardOrRewindMultiplier +
				'}';
	}
}
