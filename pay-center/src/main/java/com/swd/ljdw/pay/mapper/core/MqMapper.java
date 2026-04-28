package com.swd.ljdw.pay.mapper.core;


import com.swd.ljdw.pay.entity.po.MqSendNotify;

/**
 * @ClassName MqMapper
 * @Author wuyz
 * @Date 2022/11/8 17:20
 **/
public interface MqMapper {

    void saveMessage(MqSendNotify sendNotify);

    void update(MqSendNotify notify );

    MqSendNotify query(String outTradeNo);
}
