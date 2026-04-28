package com.swd.ljdw.user.service.withdraw;

import com.swd.ljdw.user.entity.pojo.YzhCallBack;
import com.swd.ljdw.user.entity.pojo.withdraw.GetOrderResponse;

public interface YunZhangHuAbstractWithdrawalCallBackStrategy extends PlatformWithdrawalCallBackStrategy<YzhCallBack> {

    GetOrderResponse getOrderInfoByOrderId(String busTradeNo);

    void updateOrderInfo(String busTradeNo);
}
