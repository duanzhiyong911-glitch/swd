package com.swd.ljdw.pay.service;

/**
 * @author yanzu
 * @description rocketmq服务
 * @create 2023-11-06 14:31
 **/
public interface MQProducer {

    /**
     * 发送正常的回调
     * @param msg
     */
    void sendNormalMsg(String msg);

    /**
     * 云账户-发送正常的回调
     * @param msg
     */
    void sendYZHMsg(String msg);

    /**
     * 发送延时的回调
     * @param msg
     * @param second
     */
    void sendDelayMsg(String msg,Integer second);
}
