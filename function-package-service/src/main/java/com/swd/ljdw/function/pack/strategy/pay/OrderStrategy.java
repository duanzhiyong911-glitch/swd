package com.swd.ljdw.function.pack.strategy.pay;

import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.function.pack.entity.pojo.Package.dto.OrderDTO;

import java.util.Map;

/**
 * <p>
 * 订单策略接口
 * </p>
 *
 * @author ch
 * @since 2023-09-04
 */
public interface OrderStrategy <T extends OrderDTO> extends AbstractStrategy{
    /**
     * 生成订单
     *
     * @param t
     * @return
     */
    JsonResult<Map<String, String>> createOrder(T t);


}
