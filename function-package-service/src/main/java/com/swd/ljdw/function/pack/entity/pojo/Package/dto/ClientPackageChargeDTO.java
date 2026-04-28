package com.swd.ljdw.function.pack.entity.pojo.Package.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ClientPackageChargeDTO {

    @ApiModelProperty("3.stripe")
    private Integer payType;

    @ApiModelProperty("实付金额")
    private String amount;

}
