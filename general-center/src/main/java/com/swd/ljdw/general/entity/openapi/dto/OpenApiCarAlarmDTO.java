package com.swd.ljdw.general.entity.openapi.dto;

import com.swd.ljdw.api.pojo.alarm.api.CarAlarmDTO;
import io.swagger.v3.oas.annotations.media.Schema;

/**
 * @Description OpenApiCarAlarmDTO
 * @Author wangyi
 * @Date 2025-02-15
 */
@Schema(description = "车辆警告DTO", name = "OpenApiCarAlarmDTO")
public class OpenApiCarAlarmDTO extends CarAlarmDTO {
}
