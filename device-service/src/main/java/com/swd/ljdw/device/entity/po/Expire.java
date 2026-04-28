package com.swd.ljdw.device.entity.po;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

/**
 * 车辆到期统计
 * @author saiuna
 * @date 2020-11-13 11:57:35
 */
@Data
@ApiModel("过期请求实体")
public class Expire implements Serializable {
	private static final long serialVersionUID = 1L;

	/**
	 * 主键
	 */
	@ApiModelProperty(value = "主键", required = true)
	private Long expireId;

	/**
	 * 用户编号
	 */
	@ApiModelProperty(value = "归属id")
	private Long fkId;

	/**
	 * 用户类型
	 */
	@ApiModelProperty(value = "归属id类型")
	private Integer fkIdType;

	/**
	 * 创建时间
	 */
	@ApiModelProperty(value = "创建时间")
	private String createTime;

	/**
	 * 更新时间
	 */
	@ApiModelProperty(value = "更新时间")
	private String updateTime;

	/**
	 * 已到期数量
	 */
	@ApiModelProperty(value = "已到期数量")
	private Integer expiredCount;

	/**
	 * 即将到期数量
	 */
	@ApiModelProperty(value = "即将到期数量")
	private Integer expiringCount;

	/**
	 * 距离到期30天的最近的天数
	 */
	@ApiModelProperty(value = "距离到期30天的最近的天数")
	private Integer recentDay;

	/**
	 * 1: 已读， 0 未读
	 */
	@ApiModelProperty(value = "已读状态，1表示已读，0表示未读")
	private Integer read;

	/***
	 * 最近将要到期的设备编号
	 */
	@ApiModelProperty(value = "最近将要到期的设备编号")
	private Long recentCarId;


	public Expire() {
	}

	public Expire(Integer expiredCount, Integer expiringCount) {
		this.expiredCount = expiredCount;
		this.expiringCount = expiringCount;
	}
}
