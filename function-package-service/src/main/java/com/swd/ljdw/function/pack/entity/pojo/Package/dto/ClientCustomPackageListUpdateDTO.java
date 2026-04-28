package com.swd.ljdw.function.pack.entity.pojo.Package.dto;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ClientCustomPackageListUpdateDTO {
    @ApiModelProperty("代理id")
    private Long agentConfigId;

    @ApiModelProperty("销售价")
    private BigDecimal salePrice;

    @ApiModelProperty("折扣")
    private Integer discount;

    @ApiModelProperty("销售状态;1.上架 0.下架")
    private Integer onSale;

    @ApiModelProperty("排序")
    private Integer sort;
}
