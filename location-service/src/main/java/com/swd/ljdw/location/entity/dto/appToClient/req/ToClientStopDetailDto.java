package com.swd.ljdw.location.entity.dto.appToClient.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description 停留统计详单入参
 * @Author ZCone
 * @Since 2022/11/19 14:36
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientStopDetailDto {

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    @ApiModelProperty(value = "结束时间")
    private String endTime;

    @ApiModelProperty(value = "是否统计acc")
    private Boolean acc;

    @ApiModelProperty(value = "页数大小")
    private Integer rowCount;

    @ApiModelProperty(value = "页数")
    private Integer pageNO;

    @ApiModelProperty(value = "停留时长")
    private Integer stopInterval;

    @ApiModelProperty(value = "地图类型")
    private Integer mapType;

    @ApiModelProperty(value = "总数")
    private Integer total;
}
