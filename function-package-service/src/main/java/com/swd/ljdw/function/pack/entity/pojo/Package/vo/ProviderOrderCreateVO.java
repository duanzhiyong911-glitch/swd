package com.swd.ljdw.function.pack.entity.pojo.Package.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * 服务商订单生成VO
 */
@Data
public class ProviderOrderCreateVO {
    @ApiModelProperty("二维码地址")
    private String qrCodeUrl;
    @ApiModelProperty("二维码地址")
    private String prepayId;
    @ApiModelProperty("二维码地址")
    private String outTradeNo;
}
