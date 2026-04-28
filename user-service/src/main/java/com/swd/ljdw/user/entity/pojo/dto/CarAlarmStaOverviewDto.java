package com.swd.ljdw.user.entity.pojo.dto;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 报警总览Dto
 * */
@Data
@NoArgsConstructor
public class CarAlarmStaOverviewDto extends TimeRangePageDto {
    @ApiModelProperty(value = "用户id")
    private Long userId;
    @ApiModelProperty(value = "告警类型列表")
    private List<Integer> alarmTypes;
    @ApiModelProperty(value = "是否展示0条告警的设备")
    private Boolean showZero;

}
