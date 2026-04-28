package com.swd.ljdw.multimedia.entity.dto.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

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
	@ApiModelProperty("逻辑通道号")
	private Integer logicChannelId;
	/** 开始时间 **/
	@ApiModelProperty("开始时间 格式：yyyy-MM-dd HH:mm:ss")
	private String beginTime;
	/** 结束时间 */
	@ApiModelProperty("结束时间 格式：yyyy-MM-dd HH:mm:ss")
	private String endTime;
	/** 报警标志 (暂不做处理，存byte)*/
	@ApiModelProperty("报警标志 (暂不做处理，存byte)")
	private byte[] alarmSigns;
	/** 音视频资源类型 0：音视频，1：音频，2：视频*/
	@ApiModelProperty("音视频资源类型 0：音视频，1：音频，2：视频")
	private Integer resourceType;
	/** 码流类型 1：主码流，2：子码流*/
	@ApiModelProperty("码流类型 1：主码流，2：子码流")
	private Integer streamType;
	/** 存储器类型*/
	@ApiModelProperty("存储器类型")
	private Integer memorizerType;
	/** 文件大小 */
	@ApiModelProperty("文件大小")
	private Integer fileSize;

	@Override
	public String toString() {
		return "VideoResourceList{" +
				"logicChannelId='" + logicChannelId + '\'' +
				", beginTime='" + beginTime + '\'' +
				", endTime='" + endTime + '\'' +
				", fileSize=" + fileSize +
				'}';
	}
}
