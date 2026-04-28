package com.swd.ljdw.api.pojo.multimedia.openapi;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**  
* <p>Description: </p>   
* @author xuejun  
* @date 2020年3月19日 下午2:31:48
*/
@Data
public class RemoteVideoResourceList {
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
