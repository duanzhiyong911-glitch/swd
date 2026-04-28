package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/17 14:22
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteExpireCarCountOverviewResDto {

    @ApiModelProperty("过期数量")
    private Integer expiredCount;

    @ApiModelProperty("即将过期数量")
    private Integer expiringCount;

}
