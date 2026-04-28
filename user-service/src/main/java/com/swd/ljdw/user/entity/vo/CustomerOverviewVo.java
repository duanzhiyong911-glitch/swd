package com.swd.ljdw.user.entity.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author Jaffer
 */
@Data
@ApiModel("客户概览响应实体")
public class CustomerOverviewVo {
    @ApiModelProperty(value = "客户总数")
    private Integer subCount = 0;
    @ApiModelProperty(value = "直属客户总数")
    private Integer directSubCount = 0;
    @ApiModelProperty(value = "月增长量")
    private Integer increaseCountThisMonth = 0;
}
