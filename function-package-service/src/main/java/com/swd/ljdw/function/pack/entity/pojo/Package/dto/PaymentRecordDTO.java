package com.swd.ljdw.function.pack.entity.pojo.Package.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;

@Data
public class PaymentRecordDTO implements Serializable {
    @ApiModelProperty("订单id")
    private Long orderId;

    @ApiModelProperty("支付方式(1.微信 2.支付宝 3.stripe国际支付 4.平台账户余额支付)")
    private Integer payType;
}
