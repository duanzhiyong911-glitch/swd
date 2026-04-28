package com.swd.ljdw.function.pack.entity.pojo.Package.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ClientPackagePaymentDetailDTO {
    @ApiModelProperty("车辆id")
    private Long carId;
    @ApiModelProperty("套餐id")
    private Long packId;
    @ApiModelProperty("服务商id")
    private Long serviceProviderId;
}
