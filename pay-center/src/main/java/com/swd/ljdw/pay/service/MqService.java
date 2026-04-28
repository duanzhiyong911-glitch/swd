package com.swd.ljdw.pay.service;

import com.swd.ljdw.pay.entity.po.MqSendNotify;

/**
 * @ClassName MqService
 * @Author wuyz
 * @Date 2022/11/8 14:37
 **/
public interface MqService {

    void sendMessage(String outTradeNo);

    MqSendNotify query(String outTradeNo);

    String callback(MqSendNotify notify, String outTradeNo);

    void update(MqSendNotify update);
}
