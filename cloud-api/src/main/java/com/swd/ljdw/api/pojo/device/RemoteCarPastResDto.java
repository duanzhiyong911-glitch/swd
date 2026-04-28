package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/18 14:07
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteCarPastResDto {

    @ApiModelProperty("用户id")
    private Long userId;

    @ApiModelProperty("平台服务时间相隔天数")
    private Integer platformCount;

    @ApiModelProperty("用户服务时间相隔天数")
    private Integer serviceCount;

}
