package com.swd.ljdw.alarm.entity.dto.req;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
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
public class CarPowerStatisticsDto extends PageDto {

    @ApiModelProperty("车辆id")
    private Long carId;

    @ApiModelProperty("部门id")
    private Long entId;

    @ApiModelProperty("地图类型")
    private Integer mapType;

    @ApiModelProperty("是否包含下级：1.是 0.否")
    private Integer subFlag;

//    @ApiModelProperty("imei集合")
//    private List<String> imeis;

}
