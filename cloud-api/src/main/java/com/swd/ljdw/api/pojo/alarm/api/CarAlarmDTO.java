package com.swd.ljdw.api.pojo.alarm.api;

import com.swd.ljdw.commons.pojo.TokenUser;
import io.swagger.annotations.ApiModelProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema (name = "CarAlarmDTO", description = "车辆警告DTO")
public class CarAlarmDTO {

	@Schema (description = "车辆Id", example = "1", type = "Long", required = true)
	private Long carId;

	@Schema (description = "开始时间(UTC时间)", example = "2024-01-01 00:00:00", type = "String", required = true)
	private String startTime;

	@Schema (description = "结束时间(UTC时间)", example = "2024-01-01 00:00:00", type = "String", required = true)
	private String endTime;

	@Schema (description = "告警类型", example = "1", type = "String", required = false)
	private String alarmTypes;

	@Schema (description = "请求页数（默认第一页）", example = "1", type = "Integer", required = false)
	private Integer rowCount;

	@Schema (description = "每页显示数量（默认20）", example = "20", type = "Integer", required = false)
	private Integer pageNO;

	@Schema (description = "地图类型 0-原始地图，1-百度地图，2-谷歌地图", example = "0", type = "Integer", required = true)
	private Integer mapType;

	@Schema (description = "用户信息", type = "TokenUser", required = true, hidden = true)
	private TokenUser user;
}
