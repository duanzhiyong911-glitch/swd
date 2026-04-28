package com.swd.ljdw.location.feign.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 油量
 * @author Leon 
 * 2019年1月9日 下午9:22:11
 */
@Data
public class CarOilDto {
	@ApiModelProperty(value = "车辆id")
	private Long carId;
	@ApiModelProperty(value = "满箱油量")
	private Integer fullCapacity;
	@ApiModelProperty(value = "最大电阻")
	private Integer maxResistance;
	@ApiModelProperty(value = "最小电阻")
	private Integer minResistance;
	@ApiModelProperty(value = "空箱标准")
	private Integer emptyRule;
	@ApiModelProperty(value = "油箱等级")
	private Integer oilTankGrade;
	@ApiModelProperty(value = "油量报警变化值L")
	private Integer oilAlarmCapacity;
	@ApiModelProperty(value = "油量报警指令值,欧姆")
	private Integer configOilChange;
	@ApiModelProperty(value = "油箱形状")
	private Integer oilShape;
	@ApiModelProperty(value = "主油箱探测方式：0：电容式（默认）；1：超声波式")
	private Integer detectMethod;
	@ApiModelProperty(value = "扩展字段")
	private String exData;


	@Override
	public String toString() {
		return "CarOilDto [carId=" + carId + ", fullCapacity=" + fullCapacity + ", maxResistance=" + maxResistance
				+ ", minResistance=" + minResistance + ", emptyRule=" + emptyRule + ", oilTankGrade=" + oilTankGrade
				+ ", oilAlarmCapacity=" + oilAlarmCapacity + ", configOilChange=" + configOilChange + ", oilShape="
				+ oilShape + ", exData=" + exData + "]";
	}

	
	

}
