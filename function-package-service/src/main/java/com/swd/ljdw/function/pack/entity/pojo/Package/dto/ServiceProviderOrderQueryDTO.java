package com.swd.ljdw.function.pack.entity.pojo.Package.dto;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;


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
@ApiModel(value="ServiceProviderOrderQueryDTO", description="服务商订单列表查询DTO")
public class ServiceProviderOrderQueryDTO extends CommonBaseReq implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;

    /**
     * 支付者id
     */
    @ApiModelProperty(value = "支付者id", hidden = true)
    private Long payUserId;

    /**
     * 支付者名称
     */
    @ApiModelProperty(value = "支付者名称", hidden = true)
    private String payUserName;

    /**
     * 充值者（用户名或账号）
     */
    @ApiModelProperty(value = "充值者（用户名或账号）")
    private String payer;

    @ApiModelProperty(value = "设备号")
    private String imei;

    @ApiModelProperty(value = "设备id（tcar表）", hidden = true)
    private String deviceId;

    /**
     * 订单状态;1.已完成 2.待支付 3.已取消
     */
    @ApiModelProperty(value = "订单状态;1.已完成 2.待支付 3.已取消")
    private Integer status;

    @ApiModelProperty(value = "支付方式：1.微信 2.支付宝 3.stripe国际支付 4.平台账户余额支付")
    private Integer type;

    @ApiModelProperty(value = "充值单号（业务订单号）")
    private String busTradeNo;

    @ApiModelProperty(value = "付款时间(开始)")
    private String payStartTime;

    @ApiModelProperty(value = "付款时间(结束)")
    private String payEndTime;

    @ApiModelProperty("支付单号=流水号（平台支付流水号）")
    private String tradeNo;

    @ApiModelProperty(value = "币种（默认人民币）")
    private String currency;
}
