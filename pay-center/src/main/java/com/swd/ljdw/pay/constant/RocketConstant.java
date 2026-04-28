package com.swd.ljdw.pay.constant;

/**
 * @author yanzu
 * @description rocket常量
 * @create 2023-11-06 15:00
 **/
public class RocketConstant {
    /**
     * 回调topic
     */
    public static final String callbackTopic = "topic_paycenter_callback";
    /**
     * 回调groupId
     */
    public static final String callbackGroupId = "group_paycenter_callback";
    /**
     * 第一次延时时间
     */
    public static final Integer firstDelayTime = 5000;
    /**
     * 第二次延时时间
     */
    public static final Integer secondDelayTime = 15000;

    /**
     * 云账户支付回调topic
     */
    public static final String TOPIC_YZH_PAY_CALLBACK = "topic_yzh_pay_callback";
    /**
     * 云账户支付回调group
     */
    public static final String GROUP_YZH_PAY_CALLBACK = "group_yzh_pay_callback";
    /**
     * 第一次延时时间
     */
    public static final Integer YZH_FIRST_DELAY_TIME = 5000;
    /**
     * 第二次延时时间
     */
    public static final Integer YZH_SECOND_DELAY_TIME = 15000;

}
