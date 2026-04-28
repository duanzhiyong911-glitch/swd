package com.swd.ljdw.alarm.entity.dto.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 车辆分组
 * @author Leon 
 * 2017年9月8日 下午8:19:27
 */
@Data
public class CarGroupVo {
	/** 车辆分组id */
	@ApiModelProperty(value = "车辆分组id")
	private Long carGroupId;

	/** 用户id */
	@ApiModelProperty(value = "用户id")
	private Long userId;

	/** 分组名称 */
	@ApiModelProperty(value = "分组名称")
	private String name;

	/**排序*/
	@ApiModelProperty(value = "排序")
	private Integer sort;

	/** 直属车辆 */
	@ApiModelProperty(value = "直属车辆")
	private List<TreeCarVo> cars;

	/** 总数 */
	@ApiModelProperty(value = "总数")
	private Integer allCount = 0;

	/** 在线数量 */
	@ApiModelProperty(value = "在线数量")
	private Integer onlineCount = 0;

	/** 离线数量 */
	@ApiModelProperty(value = "离线数量")
	private Integer offlineCount = 0;

	/** 未用数量 */
	@ApiModelProperty(value = "未用数量")
	private Integer notActiveCount = 0;

	@ApiModelProperty(value = "所有车辆信息")
	private List<CarAllMessageVo> allCars;
	
}
