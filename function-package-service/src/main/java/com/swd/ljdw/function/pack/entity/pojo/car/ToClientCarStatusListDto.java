package com.swd.ljdw.function.pack.entity.pojo.car;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description 设备列表入参
 * @Author ZCone
 * @Since 2023/1/17 14:35
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientCarStatusListDto {

    @ApiModelProperty(value = "用户id")
    private Long userId;

    @ApiModelProperty(value = "用户类型")
    private Integer userType;

    @ApiModelProperty(value = "地图类型")
    private Integer mapType;

    @ApiModelProperty(value = "排序类型：1.按设备名排序，默认按速度排")
    private Integer orderType;

}
