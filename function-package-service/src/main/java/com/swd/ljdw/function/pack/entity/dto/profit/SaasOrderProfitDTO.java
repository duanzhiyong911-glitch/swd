package com.swd.ljdw.function.pack.entity.dto.profit;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zcone
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SaasOrderProfitDTO {

    /**
     * 订单id
     */
    private Long orderId;

    /**
     *业务订单号
     */
    private String busTradeNo;

    /**
     * 车辆批次id
     */
    private Long carBatchId;
    /**
     * 币种
     */
    private String currency;
    /**
     * 成本价格
     */
    private BigDecimal primePrice;

    /**
     * 订单金额
     */
    private BigDecimal amount;

    /**
     * 支付的时间，UTC时间
     */
    private Date time;

    /**
     * 一级代理配置信息
     */
    private VersionAgentConfigProfitDTO levelOne;
    /**
     * 二级代理配置信息
     */
    private VersionAgentConfigProfitDTO levelTwo;
    /**
     * 三级代理配置信息
     */
    private VersionAgentConfigProfitDTO levelThree;

}
