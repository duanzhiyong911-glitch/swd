package com.swd.ljdw.multimedia.entity.po;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Arrays;

/**
 * 语音
 * @author Leon 
 * 2018年5月23日 上午9:13:46
 */
@Data
@ApiModel("录音响应实体")
public class VoicePo {
	/** 语音id */
	@ApiModelProperty("录音id")
	private String voiceId;
	/** imei */
	@ApiModelProperty("imei")
	private String imei;
	/** 接收时间 */
	@ApiModelProperty("接收时间")
	private String recTime;
	/** 状态 0：未读 1：已读*/
	@ApiModelProperty("状态 0：未读 1：已读")
	private Integer state;

	@ApiModelProperty("url")
	private String url;
	/* 对象存储中，录音的url*/
	@ApiModelProperty("对象存储中，录音的url")
	private String ossUrl;
	/** 语音内容 */
	@ApiModelProperty("语音内容")
	private byte[] voiceContent;
	/** 录音时长 */
	@ApiModelProperty("录音时长")
	private Integer duration;

	/**
	 * 录音标识：0是默认值，1是声音包，2是空包
	 */
	@ApiModelProperty("录音标识：0是默认值，1是声音包，2是空包")
	private Integer voiceIdentification;

	/**
	 * 录音品质：0普通录音，1高清录音
	 */
	@ApiModelProperty("录音品质：0普通录音，1高清录音")
	private Integer voiceQuality;

	/**
	 * 逻辑删除：1.是 0.否
	 */
	@ApiModelProperty("逻辑删除：1.是 0.否")
	private Integer deleted;

	/** 会话id**/
	private String sessionId;
	/**
	 * 录音开始时间
	 */
	private String voiceStartTime;
	/**
	 * 平台唯一id
	 */
	private String requestId;

	@Override
	public String toString() {
		return "Voice [voiceId=" + voiceId +
				", imei=" + imei +
				", recTime=" + recTime +
				", state=" + state +
				", url=" + url +
				", voiceContent=" + Arrays.toString(voiceContent) +
				", duration=" + duration +
				", voiceIdentification=" + voiceIdentification +
				", voiceQuality=" + voiceQuality +
				", deleted=" + deleted +
				"]";
	}

}
