package com.swd.ljdw.function.pack.entity.pojo.Package.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ClientPackageChargeVo {

    @ApiModelProperty("实际支付价格")
    private String actualPayPrice;

    @ApiModelProperty("手续费")
    private String commission;

}
