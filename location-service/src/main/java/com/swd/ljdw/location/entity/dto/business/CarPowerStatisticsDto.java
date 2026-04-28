package com.swd.ljdw.location.entity.dto.business;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description 充电统计dto
 * @Author ZCone
 * @Since 2023/5/25 15:01
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CarPowerStatisticsDto {

    @ApiModelProperty("车辆id")
    private Long carId;

    @ApiModelProperty("组织id")
    private Long entId;

    @ApiModelProperty("地图类型")
    private Integer mapType;

    @ApiModelProperty("是否包含下级：1.是 0.否")
    private Integer subFlag;

//    @ApiModelProperty("imei集合")
//    private List<String> imeis;
    @ApiModelProperty(value = "数量", example = "20")
    private Integer pageSize = 20;

    @ApiModelProperty(value = "页码", example = "1")
    private Integer pageIndex = 1;

    @ApiModelProperty(value = "开始时间")
    private String startTime;

    @ApiModelProperty(value = "结束时间")
    private String endTime;
//    @ApiModelProperty(value = "偏移量", example = "0")
//    private Integer offset;
}
