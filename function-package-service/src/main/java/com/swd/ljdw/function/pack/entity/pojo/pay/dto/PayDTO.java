package com.swd.ljdw.function.pack.entity.pojo.pay.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName PayDTO
 * @Author wuyz
 * @Date 2022/11/19 15:53
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PayDTO {

    @ApiModelProperty("订单号")
    private String busTradeNo;

    @ApiModelProperty("支付类型 1.微信 2.支付宝 3.stripe国际支付 4.平台账户余额支付")
    private Integer payType;
}
