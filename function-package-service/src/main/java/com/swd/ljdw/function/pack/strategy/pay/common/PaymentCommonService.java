package com.swd.ljdw.function.pack.strategy.pay.common;

import cn.hutool.core.util.IdUtil;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.OrderDTO;

import java.math.BigDecimal;

public interface PaymentCommonService<T extends OrderDTO> {

    /**
     * 保存订单
     * @param t
     */
    Long saveOrder(T t);

    /**
     * 前置校验
     * @param t
     */
    void preCheck(T t);

    /**
     * 保存支付记录
     * @param orderId
     * @param payType
     * @param amount
     */
    Long savePaymentRecord(Long orderId, Integer payType, BigDecimal amount);


    /**
     * 雪花算法
     *
     * @return the string
     */
    default Long snowflakeId() {
        return IdUtil.getSnowflake(0L, 0L).nextId();
    }

}
