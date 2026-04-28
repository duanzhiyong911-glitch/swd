package com.swd.ljdw.user.constant;

/**
 * @author yanzu
 * @description 可靠投递
 * @create 2023-10-23 19:21
 **/
public class ReliableDeliveryMqConstant {

    /**
     * 发送成功
     */
    public static final Integer SEND_SUCCESS = 1;

    /**
     * 发送失败
     */
    public static final Integer SEND_FAIL = 2;

    /**
     * 业务类型（分账冻结）
     */
    public static final Integer BUSINESS_TYPE_PROFIT_FREE = 1;

    /** 业务类型（saas-分账冻结） */
    public static final Integer BUSINESS_TYPE_SAAS_PROFIT_FREEZE = 2;
}
