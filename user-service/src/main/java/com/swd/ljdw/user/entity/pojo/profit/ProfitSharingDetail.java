package com.swd.ljdw.user.entity.pojo.profit;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 实体对象
 *
 * @author : hugc
 * @since 2023-01-26
 * @version 1.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = false)
public class ProfitSharingDetail implements Serializable {

    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;
    /**
     * 主键，分账明细id
     */
    private Long id;

    /**
     * 订单id
     */
    private Long orderId;

    /**
     * 企业（服务商）id
     */
    private Long entId;

    /**
     * 企业（服务商）名称
     */
    private String entName;

    /**
     * 分账总额
     */
    private BigDecimal totalAmount;

    /**
     * 本次分账金额
     */
    private BigDecimal amount;

    /**
     * 本次分账比例
     */
    private BigDecimal proportion;

    /**
     * 币种
     */
    private String currency;

    /**
     * 设备号
     */
    private String imei;

    /**
     * 所属一级服务商的id（标记分账链路）
     */
    private Long belongServiceId;

    /**
     * 业务号
     */
    private String busTradeNo;
    /**
     * 设备服务商id
     */
    private Long driverProviderId;
    /**
     * 设备服务商名称
     */
    private String driverProviderName;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;




}
