package com.swd.ljdw.alarm.entity.dto.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/11/18
 */
@Data
public class GetCountByCarIdResDto {
    @ApiModelProperty("告警类型数量")
    private Integer alarmTypeCount;
    @ApiModelProperty("告警总数量")
    private Integer totalCount;
}
