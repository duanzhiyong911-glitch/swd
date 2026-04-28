package com.swd.ljdw.function.pack.entity.pojo.Package.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PlatformPaymentDTO extends PaymentDTO{
    @ApiModelProperty("订单id")
    private Long orderId;

    @ApiModelProperty("验证码")
    private String verificationCode;

    @ApiModelProperty("企业id（服务商id）")
    private Long entId;

    @ApiModelProperty("uuid")
    private String uuid;

    @ApiModelProperty("货币类型")
    private String currency;

    @ApiModelProperty("手机号")
    private String phone;

    //============以下字段为代码逻辑填充数据===========
    @ApiModelProperty(value = "支付金额", hidden = true)
    private BigDecimal amount;
    @ApiModelProperty(value = "支付记录id", hidden = true)
    private Long payId;
    @ApiModelProperty(value = "需扣除赠送次数", hidden = true)
    private Long deduction;
    @ApiModelProperty(value = "业务订单号", hidden = true)
    private String busTradeNo;
}
