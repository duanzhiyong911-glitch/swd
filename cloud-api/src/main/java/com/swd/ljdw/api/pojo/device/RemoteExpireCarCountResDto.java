package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/16 16:24
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteExpireCarCountResDto {

    @ApiModelProperty(value = "过期车辆数量")
    private Integer expireCarCount;

}
