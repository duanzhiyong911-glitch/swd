package com.swd.ljdw.user.service.appToClient;

import com.swd.ljdw.user.entity.pojo.profit.OrderProfitDTO;

/**
 * @ClassName ToClientPayService
 * @Description 支付
 * @Author wuyz
 * @Date 2022/11/17 10:23
 **/
public interface ToClientPayService {
//
//    ClientPackage checkOrder(GeneratePayOrdersDTO payOrdersDTO);
//
//    String createOrder(ClientPackage pack, GeneratePayOrdersDTO payOrdersDTO);
//
//    ClientOrder verifyOrder(String busTradeNo);
//
//    PayVO pay(ClientOrder order, Integer payType);
//
//    Callback decode(String param);
//
//    void updatePayment(Callback callback,Integer payStatus);
//
//    Boolean checkPayStatus(String busTradeNo);
//
//    void ship(String busTradeNo);
//
//    PayCenterResult queryPayStatusToPaycenter(String outTradeNo);
//
//    List<GetOrderInfoListVO> getOrderInfoList(GetOrderInfoListDTO getOrderInfoListDTO);
//
//    String queryBusTradeNoByOutTradeNo(String outTradeNo);
//
//    GetOrderInfoListVO getOrderInfo(String busTradeNo);
//
//    String generateBusTradeNo(Long packId);
//
//    String generateVirtualBusTradeNo(Long packId);
//    /**
//     * 分账
//     * @param order 订单
//     * @deprecated C端1.3以后废弃
//     */
//    @Deprecated
//    void profit(ClientOrder order);

    /**
     * 分账
     * 1.3版本使用
     * @param orderProfitDTO
     */
    void profit(OrderProfitDTO orderProfitDTO);
//
//    void orderShip(String busTradeNo);
//
//    Integer getPayStatus(String busTradeNo);
}
