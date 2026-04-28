package com.swd.ljdw.alarm.entity.dto.req;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModelProperty;
import lombok.*;

import javax.validation.constraints.NotNull;

/**
 * 告警详单参数
 * @author: saiuna
 * @Date: 2020/10/10  14:10
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class AlarmDetailDto extends TimeRangePageDto {

    @ApiModelProperty(value = "车辆id")
    @NotNull
    private Long carId;

    @ApiModelProperty(value = "告警类型，以逗号隔开")
    private String alarmTypes;

    @ApiModelProperty(value = "地图类型")
    private Integer mapType;

    @ApiModelProperty(value = "C端绑定的carIds，多个逗号分开")
    private String boundCarIds;

}
