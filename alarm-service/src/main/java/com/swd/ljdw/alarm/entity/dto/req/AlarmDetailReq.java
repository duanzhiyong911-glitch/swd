package com.swd.ljdw.alarm.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * 告警详单参数
 * @author: saiuna
 * @Date: 2020/10/10  14:10
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class AlarmDetailReq extends BaseReq {

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "告警类型，以逗号隔开")
    private String alarmTypes;

    @ApiModelProperty(value = "地图类型")
    private Integer mapType;

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    @ApiModelProperty(value = "结束时间")
    private String endTime;

    @ApiModelProperty(value = "C端绑定的carIds，多个逗号分开")
    private String boundCarIds;

}
