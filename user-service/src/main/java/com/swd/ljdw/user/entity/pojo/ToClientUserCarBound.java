package com.swd.ljdw.user.entity.pojo;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;

/**
 * @Description C端用户设备绑定
 * @Author ZCone
 * @Since 2023/1/16 10:01
 */
@Data
@ToString
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ToClientUserCarBound {

    @ApiModelProperty(value = "C端用户id")
    private Long userId;

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "是否绑定：1.是 0.否")
    private Integer isBound;

    @ApiModelProperty(value = "创建时间，UTC")
    private String createTime;

    @ApiModelProperty(value = "更新时间，UTC")
    private String updateTime;

}
