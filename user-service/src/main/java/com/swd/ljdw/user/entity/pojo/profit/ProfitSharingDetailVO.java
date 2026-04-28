package com.swd.ljdw.user.entity.pojo.profit;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 展示对象
 *
 * @author : hugc
 * @since 2023-01-26
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="ProfitSharingDetailVO展示对象", description="")
public class ProfitSharingDetailVO implements Serializable {

    /**
    * 序列化版本 UID.
    */
    private static final long serialVersionUID=1L;

    /**
     * 收支金额
     */
    @ApiModelProperty(value = "序号")
    private Integer no;
    /**
     * 主键，分账明细id
     */
    @ApiModelProperty(value = "主键，分账明细id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;
    /**
     * 订单id
     */
    @ApiModelProperty(value = "订单id")
    @JsonSerialize(using = ToStringSerializer.class)
    private String orderId;
    /**
     * 企业（服务商）id
     */
    @ApiModelProperty(value = "企业（服务商）id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entId;
    /**
     * 企业（服务商）名称
     */
    @ApiModelProperty(value = "企业（服务商）名称")
    private String entName;
    /**
     * 充值总额
     */
    @ApiModelProperty(value = "充值总额")
    private String totalAmount;
    /**
     * 本次分账金额
     */
    @ApiModelProperty(value = "本次分账金额")
    private String amount;
    /**
     * 本次分账比例
     */
    @ApiModelProperty(value = "本次分账比例")
    private String proportion;
    /**
     * 币种
     */
    @ApiModelProperty(value = "币种")
    private String currency;

    /**
     * 设备号
     */
    @ApiModelProperty(value = "设备号")
    private String imei;

    /**
     * 所属一级服务商的id（标记分账链路）
     */
    @ApiModelProperty(value = "所属一级服务商的id（标记分账链路）")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long belongServiceId;

    /**
     * 业务号
     */
    @ApiModelProperty(value = "业务号")
    private String busTradeNo;
    /**
     * 设备服务商id
     */
    @ApiModelProperty(value = "设备服务商id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long driverProviderId;
    /**
     * 设备服务商名称
     */
    @ApiModelProperty(value = "设备服务商名称")
    private String driverProviderName;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private String createTime;
    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    private String updateTime;



}
