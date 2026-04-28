package com.swd.ljdw.api.pojo.multimedia.openapi;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**  
* <p>Description: </p>   
* @author xuejun  
* @date 2020年3月19日 下午2:31:48
*/
@Data
public class RemoteVideoList {
	/**
	 * 指令流水号
	 */
	@ApiModelProperty("指令流水号")
	private String serialNo;
	/** 设备imei **/
	@ApiModelProperty("设备imei")
	private String imei;
	/** 设备流水号 **/
	@ApiModelProperty("设备流水号")
	private Integer machineSerialNo;

	/** 音视频资源总数 */
	@ApiModelProperty("音视频资源总数")
	private Integer resourceTotal;
	/** 音视频资源列表 */
	@ApiModelProperty("音视频资源列表")
	private List<RemoteVideoResourceList> videoResourceLists;
	/** 数据包序号 */
	@ApiModelProperty("数据包序号")
	private Integer serialNum;
	/** 数据包总数 */
	@ApiModelProperty("数据包总数")
	private Integer totalPackage;
	/** 数据包 */
	@ApiModelProperty("数据包")
	private byte[] dataContent;

	@Override
	public String toString() {
		return "VideoList{" +
				"SerialNo='" + serialNo + '\'' +
				", imei='" + imei + '\'' +
				", resourceTotal=" + resourceTotal +
				", videoResourceLists=" + videoResourceLists +
				'}';
	}

}
