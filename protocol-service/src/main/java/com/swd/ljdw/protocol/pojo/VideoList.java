package com.swd.ljdw.protocol.pojo;

import lombok.Data;

import java.util.List;

/**  
* <p>Description: </p>   
* @author xuejun  
* @date 2020年3月19日 下午2:31:48
*/
@Data
public class VideoList {
	/**
	 * 指令流水号
	 */
	private String SerialNo;
	/** 设备imei **/
	private String imei;
	/** 设备流水号 **/
	private Integer machineSerialNo;

	/** 音视频资源总数 */
	private Integer resourceTotal;
	/** 音视频资源列表 */
	private List<VideoResourceList> videoResourceLists;
	/** 数据包序号 */
	private Integer serialNum;
	/** 数据包总数 */
	private Integer totalPackage;
	/** 数据包 */
	private byte[] dataContent;

	@Override
	public String toString() {
		return "VideoList{" +
				"SerialNo='" + SerialNo + '\'' +
				", imei='" + imei + '\'' +
				", resourceTotal=" + resourceTotal +
				", videoResourceLists=" + videoResourceLists +
				'}';
	}

}
