package com.swd.ljdw.function.pack.entity.pojo.serviceProvider;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 服务商获利DO
 * @author LiuYadai 2023年2月1日10:41:24
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ServiceProviderProfitDO {

    /**
     * 服务商id
     */
    private Long serviceProviderId;

    /**
     * 服务商名称
     */
    private String serviceProviderName;

    /**
     * 服务商获利金额
     */
    private BigDecimal profit;

    /**
     * 分账账户id
     */
    private Long accountId;

    /**
     * 分账账户币种
     */
    private String currency;

    /**
     * 分账比例
     */
    private BigDecimal proportion;

    /**
     * 所属一级服务商的id（标记分账链路）
     */
    private Long belongServiceId;

}
