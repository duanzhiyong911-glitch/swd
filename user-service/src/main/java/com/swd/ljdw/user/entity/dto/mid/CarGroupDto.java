package com.swd.ljdw.user.entity.dto.mid;

import com.swd.ljdw.user.entity.dto.mid.TreeCarDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 车辆分组
 * @author Leon 
 * 2017年9月8日 下午8:19:27
 */
@Data
public class CarGroupDto {
	/** 车辆分组id */
	@ApiModelProperty(value = "车辆分组id")
	private Integer carGroupId;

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
	private List<TreeCarDto> cars;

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
	private List<CarAllMessageDto> allCars;


	public CarGroupDto() {
		super();
	}

	public CarGroupDto(Integer allCount, Integer onlineCount, Integer offlineCount, Integer notActiveCount) {
		super();
		this.allCount = allCount;
		this.onlineCount = onlineCount;
		this.offlineCount = offlineCount;
		this.notActiveCount = notActiveCount;
	}

	public CarGroupDto(Integer carGroupId, Long userId, String name, List<TreeCarDto> cars, Integer allCount) {
		super();
		this.carGroupId = carGroupId;
		this.userId = userId;
		this.name = name;
		this.cars = cars;
		this.allCount = allCount;
	}

	public CarGroupDto(Integer carGroupId, Long userId, String name, List<TreeCarDto> cars, Integer allCount, Integer onlineCount, Integer offlineCount, Integer notActiveCount) {
		super();
		this.carGroupId = carGroupId;
		this.userId = userId;
		this.name = name;
		this.cars = cars;
		this.allCount = allCount;
		this.onlineCount = onlineCount;
		this.offlineCount = offlineCount;
		this.notActiveCount = notActiveCount;
	}

	public CarGroupDto(Integer carGroupId, Long userId, String name, Integer allCount, List<CarAllMessageDto> allCars) {
		super();
		this.carGroupId = carGroupId;
		this.userId = userId;
		this.name = name;
		this.allCount = allCount;
		this.allCars = allCars;
	}

	public CarGroupDto(List<CarAllMessageDto>allCars, Integer carGroupId, Long userId, String name, Integer allCount, Integer onlineCount, Integer offlineCount, Integer notActiveCount) {
		super();
		this.carGroupId=carGroupId;
		this.userId = userId;
		this.name = name;
		this.allCars = allCars;
		this.allCount = allCount;
		this.onlineCount = onlineCount;
		this.offlineCount = offlineCount;
		this.notActiveCount = notActiveCount;
	}

	@Override
	public String toString() {
		return "CarGroup [carGroupId=" + carGroupId + ", userId=" + userId + ", name=" + name + ", cars=" + cars
				+ ", allCount=" + allCount + ", onlineCount=" + onlineCount + ", offlineCount=" + offlineCount
				+ ", notActiveCount=" + notActiveCount + ", allCars=" + allCars + "]";
	}

	
}
