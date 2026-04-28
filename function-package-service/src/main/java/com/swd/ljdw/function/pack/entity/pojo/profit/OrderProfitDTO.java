package com.swd.ljdw.function.pack.entity.pojo.profit;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 订单分账实体
 *
 * @author icxx
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderProfitDTO {

    /**
     * 订单id
     */
    private Long orderId;

    /**
     *业务订单号
     */
    private String busTradeNo;

    /**
     *imei号
     */
    private String imei;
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
     * 一级服务商代理配置信息
     */
    private ClientAgentConfigDTO levelOne;
    /**
     * 二级服务商代理配置信息
     */
    private ClientAgentConfigDTO levelTwo;
    /**
     * 三级服务商代理配置信息
     */
    private ClientAgentConfigDTO levelThree;

    /**
     * 101：软件服务类 102：设备服务类
     */
    private Integer msgId;
}
