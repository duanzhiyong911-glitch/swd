package com.swd.ljdw.function.pack.service.feign;

import com.swd.ljdw.function.pack.entity.pojo.pay.dto.PayCenterResult;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * @author zcone
 */
public interface PayCenterService {

    /**
     * 下单
     */
    PayCenterResult getPayCode(String describe, String totalAmount, String payType, Integer originType, String openId, Integer platformType);

    /**
     * 查询订单
     */
    PayCenterResult queryOrder(String outTradeNo);

}
