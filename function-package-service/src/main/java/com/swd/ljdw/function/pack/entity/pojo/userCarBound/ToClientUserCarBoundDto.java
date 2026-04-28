package com.swd.ljdw.function.pack.entity.pojo.userCarBound;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @Description C端用户绑定设备
 * @Author ZCone
 * @Since 2023/1/18 9:29
 */
@Data
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ToClientUserCarBoundDto {

    @ApiModelProperty(value = "C端用户id")
    private Long userId;

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "imei号")
    private String imei;

    @ApiModelProperty(value = "亚马逊单号")
    private String amazonOrder;
}
