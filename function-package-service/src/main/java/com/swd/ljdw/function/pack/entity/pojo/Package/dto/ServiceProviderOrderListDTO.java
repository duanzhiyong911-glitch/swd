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
@ApiModel(value="ServiceProviderOrderListDTO", description="服务商订单列表DTO")
public class ServiceProviderOrderListDTO implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 主键
     */
    @ApiModelProperty(value = "服务商订单主键id(关联订单号id)")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /**
     * 支付id
     */
    @ApiModelProperty(value = "支付id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long payId;

    /**
     * 支付者id
     */
    @ApiModelProperty(value = "支付者id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long payUserId;

    /**
     * 支付者名称
     */
    @ApiModelProperty(value = "支付者名称")
    private String payUserName;

    @ApiModelProperty(value = "支付者账号")
    private String payUserAccount;

    /**
     * 充值者（用户名或账号）
     */
    @ApiModelProperty(value = "充值者（用户名(账号)）")
    private String payer;

    @ApiModelProperty(value = "充值单号（业务订单号）")
    private String busTradeNo;

    @ApiModelProperty("支付单号=流水号（平台支付流水号）")
    private String tradeNo;

    /**
     * 设备数量
     */
    @ApiModelProperty(value = "设备数量")
    private Integer equipmentCount;

    /**
     * 套餐id
     */
    @ApiModelProperty(value = "套餐id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long packId;

    /**
     * 套餐类型
     */
    @ApiModelProperty(value = "套餐类型")
    private Integer packType;

    /**
     * 套餐名称
     */
    @ApiModelProperty(value = "套餐名称")
    private String packName;

    /**
     * 订单金额
     */
    @ApiModelProperty(value = "订单金额")
    private BigDecimal amount;

    @ApiModelProperty(value = "支付方式：1.微信 2.支付宝 3.stripe国际支付 4.平台账户余额支付")
    private Integer type;

    @ApiModelProperty(value = "付款时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date payTime;

    /**
     * 订单状态;1.已完成 2.待支付 3.已取消
     */
    @ApiModelProperty(value = "订单状态;1.已完成 2.待支付 3.已取消")
    private Integer status;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
}
