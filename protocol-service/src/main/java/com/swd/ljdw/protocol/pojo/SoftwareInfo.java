package com.swd.ljdw.protocol.pojo;

import lombok.Data;

/**  
* <p>Description: </p>   
* @author xuejun  
* @date 2020年3月19日 下午2:31:48
*/
@Data
public class SoftwareInfo {
	/**
	 * 指令流水号
	 */
	private String SerialNo;
	/** 设备imei **/
	private String imei;
	/**
	 * 软件版本相关信息
	 */
	private String controlRspData;
	/**
	 * 结果代码
	 */
	private Integer controlRet;


}
