package com.swd.ljdw.protocol.pojo;

import lombok.Data;

import java.util.Arrays;

/**  
* <p>Description: </p>   
* @author xuejun  
* @date 2020年3月19日 下午2:31:48
*/
@Data
public class VideoResourceList {
	/**
	 * 逻辑通道号
	 */
	private Integer logicChannelId;
	/** 开始时间 **/
	private String beginTime;
	/** 结束时间 */
	private String endTime;
	/** 报警标志 (暂不做处理，存byte)*/
	private byte[] alarmSigns;
	/** 音视频资源类型 0：音视频，1：音频，2：视频*/
	private Integer resourceType;
	/** 码流类型 1：主码流，2：子码流*/
	private Integer streamType;
	/** 存储器类型*/
	private Integer memorizerType;
	/** 文件大小 */
	private Integer fileSize;

	@Override
	public String toString() {
		return "VideoResourceList{" +
				"logicChannelId='" + logicChannelId + '\'' +
				", beginTime='" + beginTime + '\'' +
				", endTime='" + endTime + '\'' +
				", alarmSigns=" + Arrays.toString(alarmSigns) +
				", resourceType=" + resourceType +
				", streamType=" + streamType +
				", memorizerType=" + memorizerType +
				", fileSize=" + fileSize +
				'}';
	}
}
