package com.swd.ljdw.function.pack.strategy.pay;

import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.PaymentDTO;

/**
 * <p>
 * 支付策略
 * </p>
 *
 * @author ch
 * @since 2023-09-04
 */
public interface PaymentStrategy<T extends PaymentDTO> extends AbstractStrategy {

    /**
     * 生成订单
     *
     * @param t
     * @return
     */
    JsonResult payment(T t);
}
