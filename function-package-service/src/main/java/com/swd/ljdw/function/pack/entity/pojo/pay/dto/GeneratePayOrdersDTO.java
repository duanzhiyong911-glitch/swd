package com.swd.ljdw.function.pack.entity.pojo.pay.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @ClassName GeneratePayOrdersDTO
 * @Author wuyz
 * @Date 2022/11/17 11:09
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GeneratePayOrdersDTO {

    @ApiModelProperty(value = "套餐id")
    private Long packId;

    @ApiModelProperty(value = "代理配置id")
    private Long agentConfigId;

    @ApiModelProperty(value = "支付类型 1.微信 2.支付宝 3.Stripe支付")
    private Integer payType;

    @ApiModelProperty(value = "支付金额")
    private BigDecimal amount;

    @ApiModelProperty(value = "imei")
    private String imei;
    //手续费
    private BigDecimal charge;
}
