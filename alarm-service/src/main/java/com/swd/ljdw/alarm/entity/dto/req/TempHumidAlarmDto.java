package com.swd.ljdw.alarm.entity.dto.req;

import com.swd.ljdw.api.pojo.general.BaseDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Description TempHumidAlarmDto
 * @Author wangyi
 * @Date 2024-08-08
 */
@Data
public class TempHumidAlarmDto extends BaseDto {
    // 目标用户id
    @ApiModelProperty(value = "目标组织id", required = false)
    private Long entId;
    // 组id
    @ApiModelProperty(value = "组id", required = false)
    private Long groupId;
    // 开始时间UTC0
    @ApiModelProperty(value = "开始时间UTC0", required = true)
    private String startTime;
    // 结束时间UTC0
    @ApiModelProperty(value = "结束时间UTC0", required = true)
    private String endTime;
    private Long carId;
}
