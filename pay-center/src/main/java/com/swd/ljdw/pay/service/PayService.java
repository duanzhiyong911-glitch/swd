package com.swd.ljdw.pay.service;

import com.alibaba.fastjson.JSONObject;
import com.stripe.model.BalanceTransaction;
import com.swd.ljdw.pay.entity.dto.OrderVO;
import com.swd.ljdw.pay.entity.dto.StripeVO;
import com.swd.ljdw.pay.entity.po.Order;

public interface PayService {

    public enum OrderStatus {
        Ordering("1"), OrderSuccess("2"), OrderFail("3"), Paying("4"), PaySuccess("5"), PayFail("6");
        private String code;

        OrderStatus(String c) {
            code = c;
        }

        public String getCode() {
            return code;
        }
    }

    /**
     * 查询订单
     *
     * @param outTradeNo
     * @return
     */
    OrderVO queryOrder(String outTradeNo);

    /**
     * 查询状态
     *
     * @param outTradeNo
     * @return
     */
    Integer queryStatus(String outTradeNo);

    /**
     * 下单
     */
    void placeOrder(Order order);

    /**
     * 更新订单
     */
    void updateOrder(String outTradeNo, String qrUrl, OrderStatus status);

    /**
     * 更新状态
     */
    void updateStatus(String outTradeNo, OrderStatus status);

    /**
     * 更新支付
     */
    void finishPay(String outTradeNo, String income, String tradeNo, String payTime,String returnCode);

    /**
     * stripe更新支付
     */
    void finishStripePay(String outTradeNo, String income, String tradeNo, String payTime,String balanceTransaction);

    BalanceTransaction queryBalance(String balanceTradeNo);

    /**
     * 获取stripe支付的手续费信息
     * @param outTradeNo
     * @return
     */
    StripeVO queryStripeOrderDetail(String outTradeNo);



    /**
     * 检查订单是否支付成功
     *
     * @param outTradeNo
     * @param orderVO
     * @return
     */
    boolean checkWeChatOrderStatus(String outTradeNo, OrderVO orderVO);

    /**
     * 查询微信订单是否支付成功
     *
     * @param outTradeNo
     * @param orderVO
     * @return
     */
    JSONObject queryWeChatOrderStatusInfo(String outTradeNo, OrderVO orderVO);
}
