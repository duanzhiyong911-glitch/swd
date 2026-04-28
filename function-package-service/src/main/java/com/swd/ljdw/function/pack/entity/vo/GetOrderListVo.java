package com.swd.ljdw.function.pack.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @ClassName GetOrderListVo
 * @Author wuyz
 * @Date 2022/11/17 15:03
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetOrderListVo {

    @ApiModelProperty(value = "订单号")
    private String outTradeNo;

    @ApiModelProperty(value = "订单创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String orderCreateTime;

    /**
     * 订单更新时间（设备详情查询需求 2023年10月13日）
     */
    @ApiModelProperty(value = "订单更新时间（设备详情查询需求 2023年10月13日）")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String orderUpdateTime;

    @ApiModelProperty(value = "充值者")
    private String payUser;

    @ApiModelProperty(value = "设备号")
    private String equipmentNumber;

    @ApiModelProperty(value = "设备服务商")
    private String equipmentServer;

    @ApiModelProperty(value = "套餐类型  (1.基础服务类，2.免费赠送类，3.平台服务类，4.设备激活类，5.防盗录音服务,6.高清录音服务，7.轨迹服务，8.其他类)")
    private Integer packageType;

    @ApiModelProperty(value = "套餐名称")
    private String packageName;

    @ApiModelProperty(value = "折扣")
    private Integer discount;

    @ApiModelProperty(value = "销售价")
    private BigDecimal salePrice;

    @ApiModelProperty(value = "订单金额")
    private BigDecimal amount;

    @ApiModelProperty(value = "支付方式：1.微信 2.支付宝 3.stripe国际支付")
    private Integer payType;

    @ApiModelProperty(value = "付款时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String payTime;

    @ApiModelProperty(value = "订单状态：1.已完成 2.待支付 3.已取消")
    private Integer orderStatus;

    @ApiModelProperty(value = "支付单号")
    private String tradeNo;

    @ApiModelProperty("内容")
    private String content;

    @ApiModelProperty("iccid")
    private String iccid;

    @ApiModelProperty("手续费")
    private BigDecimal chargeAmount;

    @ApiModelProperty("实收金额")
    private BigDecimal realAmount;

    @ApiModelProperty("服务商账号")
    private String serviceProviderAccount;

    @ApiModelProperty("服务商名称")
    private String name;

    @ApiModelProperty("支付者所属服务商id")
    private Long payParentId;
}
