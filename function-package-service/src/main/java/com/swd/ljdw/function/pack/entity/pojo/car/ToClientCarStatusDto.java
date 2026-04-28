package com.swd.ljdw.function.pack.entity.pojo.car;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端APP-车辆状态入参实体
 * @Author ZCone
 * @Since 2022/11/12 15:15
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientCarStatusDto {

    @ApiModelProperty(value = "车辆id", required = true)
    private Long carId;

    @ApiModelProperty(value = "地图类型")
    private Integer mapType;

}
