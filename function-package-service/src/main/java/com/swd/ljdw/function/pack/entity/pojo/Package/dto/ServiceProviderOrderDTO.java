package com.swd.ljdw.function.pack.entity.pojo.Package.dto;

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
@ApiModel(value="ServiceProviderOrderDTO", description="")
public class ServiceProviderOrderDTO implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 主键
     */
    @ApiModelProperty(value = "主键")
    private Long id;

    /**
     * 支付id
     */
    @ApiModelProperty(value = "支付id")
    private Long payId;

    /**
     * 支付者id
     */
    @ApiModelProperty(value = "支付者id")
    private Long payUserId;

    @ApiModelProperty(value = "支付者账号")
    private String payUserAccount;

    /**
     * 支付者名称
     */
    @ApiModelProperty(value = "支付者名称")
    private String payUserName;


    /**
     * 设备列表
     */
    @ApiModelProperty(value = "设备列表")
    private String deviceIdList;

    /**
     * 订单类型(1.套餐赠送)
     */
    @ApiModelProperty(value = "订单类型(1.套餐赠送)")
    private Integer orderType;

    /**
     * 设备数量
     */
    @ApiModelProperty(value = "设备数量")
    private Integer equipmentCount;

    /**
     * 套餐id
     */
    @ApiModelProperty(value = "套餐id")
    private Long packId;

    /**
     * 套餐日志id
     */
    @ApiModelProperty(value = "套餐日志id")
    private Long packLogId;

    /**
     * 业务订单号
     */
    @ApiModelProperty(value = "业务订单号")
    private String busTradeNo;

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

    /**
     * 订单状态;1.已完成 2.待支付 3.已取消
     */
    @ApiModelProperty(value = "订单状态;1.已完成 2.待支付 3.已取消")
    private Integer status;

    /**
     * 是否发货;0.未发货 1.已发货 2.发货中
     */
    @ApiModelProperty(value = "是否发货;0.未发货 1.已发货 2.发货中")
    private Integer isShip;

    /**
     * 是否补发货 0.否 1.是
     */
    @ApiModelProperty(value = "是否补发货 0.否 1.是")
    private Integer isReship;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private Date createTime;

    /**
     * 更新时间
     */
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;




}
