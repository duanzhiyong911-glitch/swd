package com.swd.ljdw.function.pack.entity.pojo.profit;


import lombok.Data;

import java.math.BigDecimal;

/**
 * 充值订单分润DTO
 * @author LiuYadai 2023年1月29日11:40:26
 */
@Data
public class RechargeOrderProfitSharingDTO {

    /** 充值订单号 */
    private Long orderId;

    /** 充值总额(不含手续费) */
    private BigDecimal amount;

    /** 车辆id */
    private Long carId;

    /** 币种 */
    private String currency;

}
