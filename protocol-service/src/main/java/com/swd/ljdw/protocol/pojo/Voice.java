package com.swd.ljdw.protocol.pojo;

import lombok.Data;

import java.util.List;

/**
 * 语音
 * @author Leon 
 * 2018年5月23日 上午9:13:46
 */
@Data
public class Voice {
	/** 语音id */
	private String voiceId;
	/** imei */
	private String imei;
	/** 接收时间 */
	private String recTime;
	/** 状态 */
	private Integer state;
	/** 语音内容 */
	private byte[] voiceContent;
	
	private List<byte[]> voiceListContent;
	
	private Integer voiceSeqId;
	/**总包数*/
	private Integer packageCount;

	/**
	 * 声音标识，0是空包，1是声音包
	 */
	private Integer voiceIdentification;

	/**
	 * 文件类型
	 */
	private Integer voiceQuality;
	/**
	 * 录音开始时间
	 */
	private String voiceStartTime;

	/**
	 * 录音扩展信息
	 */
	private String voiceExtObj;

}
