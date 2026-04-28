package com.swd.ljdw.api.pojo.device;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @description: 设备考勤记录
 * @author: yanliang
 * @create: 2025-06-18 10:19
 **/
@Data
@Accessors (chain = true)
@Schema (name = "RemoteDeviceAttendanceDto", description = "设备考勤记录")
public class RemoteDeviceAttendanceDto {

	@Schema (description = "设备名称", example = "设备名称", type = "String")
	private String machineName;

	@Schema (description = "设备IMEI", example = "863094711307493", type = "String")
	private String imei;

	@Schema (description = "客户名称", example = "张三", type = "String")
	private String name;

	@Schema (description = "日期", format = "yyyy-MM-dd", example = "2025-01-01", type = "String")
	private String punchDate;

	@Schema (description = "类型, 1: 上班; 2: 下班", example = "1", type = "Integer")
	private Integer type;

	@Schema (description = "打卡时间", format = "yyyy-MM-dd HH:mm:ss", example = "2025-01-01 00:00:00", type = "String")
	private String punchTime;

	@Schema (description = "经度", type = "Double")
	private Double lon;

	@Schema (description = "纬度", type = "Double")
	private Double lat;

	@Schema (description = "状态, 0: 正常; 1: 早退; 2: 迟到; 默认 0", example = "0", type = "Integer")
	private Integer state;

}
