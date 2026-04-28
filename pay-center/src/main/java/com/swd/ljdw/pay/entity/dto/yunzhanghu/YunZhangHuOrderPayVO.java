package com.swd.ljdw.pay.entity.dto.yunzhanghu;

import lombok.Data;

@Data
public class YunZhangHuOrderPayVO {
    /**
     * 平台企业订单号
     */
    private String orderId;

    /**
     * 综合服务平台流水号
     */
    private String ref;

    /**
     * 订单金额
     */
    private String pay;

    /**
     * 平台企业ID
     */
    private String requestId;
}
