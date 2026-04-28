package com.swd.ljdw.device.entity.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;


/**
 * @author admin
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CarCluster implements Serializable {

	private static final long serialVersionUID = 3603746270966573521L;

	private Long id;
	/**
	 * 对象id
	 */
	private Long objectId;
	/**
	 * 对象类型 1.组织 2.部门
	 */
	private Integer objectType;
	/** 经度 */
	private Double lon;
	/** 纬度 */
	private Double lat;

	/**
	 * 全部数量
	 */
	private Integer amount;

	/** 在线数量 */
	private Integer onlineCount;

	/** 离线数量 */
	private Integer offlineCount;

}
