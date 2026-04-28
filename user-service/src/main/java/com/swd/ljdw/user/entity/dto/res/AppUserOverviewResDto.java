package com.swd.ljdw.user.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author LSY
 * @since 2024/6/18
 */
@Data
@ApiModel("经销商APP页面数据概览（针对APP）响应实体")
@NoArgsConstructor
@AllArgsConstructor
public class AppUserOverviewResDto {
    @ApiModelProperty("客户数量(包含下级)")
    private Integer subCount;
    @ApiModelProperty("过期数量")
    private Integer expiredCount;
    @ApiModelProperty("即将过期数量")
    private Integer expiringCount;
    @ApiModelProperty("设备数量")
    private Integer machineCount;
}
