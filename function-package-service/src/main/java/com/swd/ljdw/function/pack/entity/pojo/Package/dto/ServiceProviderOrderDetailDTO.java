package com.swd.ljdw.function.pack.entity.pojo.Package.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;


/**
 * 数据对象
 *
 * @author : icxx
 * @since 2023-08-30
 * @version 1.0
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="ServiceProviderOrderDetailDTO", description="服务商订单详情DTO")
public class ServiceProviderOrderDetailDTO implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;

    @ApiModelProperty(value = "服务商订单主键id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty(value = "支付id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long payId;

    @ApiModelProperty(value = "充值单号（业务订单号）")
    private String busTradeNo;

    @ApiModelProperty(value = "订单状态;1.已完成 2.待支付 3.已取消")
    private Integer status;

    @ApiModelProperty(value = "支付者id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long payUserId;

    @ApiModelProperty(value = "支付者账号")
    private String payUserAccount;

    @ApiModelProperty(value = "支付者名称")
    private String payUserName;

    @ApiModelProperty(value = "充值者（用户名(账号)）")
    private String payer;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;

    @ApiModelProperty(value = "付款时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date payTime;

    @ApiModelProperty(value = "支付方式：1.微信 2.支付宝 3.stripe国际支付 4.平台账户余额支付")
    private Integer type;

    @ApiModelProperty("支付单号=流水号（平台支付流水号）")
    private String tradeNo;

    @ApiModelProperty(value = "订单金额")
    private BigDecimal orderAmount;

    @ApiModelProperty(value = "支付金额")
    private BigDecimal payAmount;

    @ApiModelProperty(value = "套餐id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long packId;

    @ApiModelProperty(value = "套餐名称")
    private String packName;

    @ApiModelProperty(value = "套餐类型")
    private Integer packType;

    @ApiModelProperty(value = "套餐价格（成本价）")
    private BigDecimal primePrice;

    @ApiModelProperty(value = "购买数量")
    private Integer equipmentCount;

    @ApiModelProperty(value = "套餐内容")
    private BigDecimal packContent;

}
