package com.swd.ljdw.pay.mapper.core;



import com.swd.ljdw.pay.entity.dto.OrderVO;
import com.swd.ljdw.pay.entity.dto.StripeVO;
import com.swd.ljdw.pay.entity.po.Order;

import java.util.Map;

public interface PayMapper {
    OrderVO queryOrder(String outTradeNo);

    Integer queryStatus(String outTradeNo);

    void insert(Order order);

    void updateOrder(Map<String, Object> params);

    void finishPay(Map<String, Object> params);

    void updateStatus(Map<String, Object> params);

    void insertStripe(StripeVO stripeVO);

    StripeVO queryStripeOrderDetail(String outTradeNo);
}
