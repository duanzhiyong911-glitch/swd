package com.swd.ljdw.function.pack.entity.pojo.Package.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ClientPackagePaymentDetailVo {
    @ApiModelProperty("设备imei号")
    private String imei;
    @ApiModelProperty("套餐名称")
    private String packName;
    @ApiModelProperty("服务到期时间")
    private String expTime;
    @ApiModelProperty("销售价格")
    private String salePrice;
    @ApiModelProperty("实际价格")
    private String actualPrice;
    @ApiModelProperty("手续费")
    private String commission;
}
