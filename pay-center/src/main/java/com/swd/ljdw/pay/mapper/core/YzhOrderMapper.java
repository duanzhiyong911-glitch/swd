package com.swd.ljdw.pay.mapper.core;

import com.swd.ljdw.pay.entity.po.YunZhangHuOrder;


/**
 *
 */
public interface YzhOrderMapper {
    /**
     * 新增订单
     * @param order
     * @return
     */
    int insert(YunZhangHuOrder order);

    /**
     * 更新订单
     * @param order
     * @return
     */
    int updateOrder(YunZhangHuOrder order);

    /**
     * 通过id查询云账户订单
     * @param orderId
     * @return
     */
    YunZhangHuOrder queryById(String orderId);


    /**
     * 通过业务订单号查询云账户订单
     * @param busTradeNo
     * @return
     */
    YunZhangHuOrder queryByBusTradeNo(String busTradeNo);
}
