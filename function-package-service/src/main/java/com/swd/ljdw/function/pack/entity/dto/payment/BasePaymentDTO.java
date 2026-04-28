package com.swd.ljdw.function.pack.entity.dto.payment;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "saas-支付入参")
public class BasePaymentDTO {

    @ApiModelProperty("订单号")
    private String busTradeNo;

    @ApiModelProperty("支付类型：0.免支付 1.微信 2.支付宝 3.stripe支付 4.平台账户余额支付 5,paypal支付 6，点卡支付")
    private Integer payType;

    @ApiModelProperty("币种")
    private String currency;

    @ApiModelProperty("是否同步用户到期时间")
    private Integer isSyncCustomerExpire;

}