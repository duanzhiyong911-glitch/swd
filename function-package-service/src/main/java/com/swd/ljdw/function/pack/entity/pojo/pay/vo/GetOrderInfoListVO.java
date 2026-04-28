package com.swd.ljdw.function.pack.entity.pojo.pay.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @ClassName getOrderInfoListVO
 * @Author wuyz
 * @Date 2022/11/23 12:13
 **/
@Data
public class GetOrderInfoListVO {
    @ApiModelProperty(value = "订单号")
    private String outTradeNo;

    @ApiModelProperty(value = "订单创建时间" ,example = "yyyy-MM-dd HH:mm:ss UTC")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date orderCreateTime;

    @ApiModelProperty(value = "账号")
    private String payUser;

    @ApiModelProperty(value = "设备号")
    private String equipmentNumber;

    @ApiModelProperty(value = "套餐类型 1.基础服务类，2.免费赠送类，3.平台服务类，4.设备激活类，5.防盗录音服务,6.高清录音服务，7.轨迹服务,8.其他类")
    private Integer packageType;

    @ApiModelProperty(value = "套餐类型(字符串)")
    private String packageTypeStr;

    @ApiModelProperty(value = "套餐名称")
    private String packageName;

    @ApiModelProperty(value = "金额")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal amount;

    @ApiModelProperty(value = "支付方式：1.微信 2.支付宝 3.stripe国际支付 4.平台账户余额支付")
    private Integer payType;

    @ApiModelProperty(value = "付款时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date payTime;

    @ApiModelProperty(value = "订单状态：1.已完成 2.待支付 3.已取消")
    private Integer orderStatus;

    @ApiModelProperty(value = "支付单号")
    private String tradeNo;

    @ApiModelProperty(value = "套餐内容")
    private String content;

    @ApiModelProperty(value = "订单时效")
    private Integer prescription = 900;

    @ApiModelProperty(value = "销售价")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal salePrice;

    @ApiModelProperty(value = "折扣")
    private Integer discount;

    @ApiModelProperty(value = "实际支付价格")
    private String actualPayPrice;

    @ApiModelProperty(value = "手续费")
    private String charge;

}
