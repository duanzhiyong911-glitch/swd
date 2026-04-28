package com.swd.ljdw.device.entity.pojo.vo;

import com.swd.ljdw.device.entity.dto.mid.CarAlarmSwitchDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * 车辆平台告警开关
 *
 */
@Data
public class CarAlarmSwitchVo {
	/** 车辆id */
	@ApiModelProperty(value = "车辆id")
	private Long carId;
	@ApiModelProperty(value = "车辆id列表")
	private List<Long> carIds;
	@ApiModelProperty(value = "开关集合")
	private List<CarAlarmSwitchDto> switches;
	@ApiModelProperty(value = "imei列表")
	private List<String> imeis;
	@Override
	public String toString() {
		final StringBuilder sb = new StringBuilder("CarAlarmSwitchVo{");
		sb.append("carId=").append(carId);
		sb.append(", switches=").append(switches);
		sb.append('}');
		return sb.toString();
	}


}
