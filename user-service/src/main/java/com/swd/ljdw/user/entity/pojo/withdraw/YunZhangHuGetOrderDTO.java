package com.swd.ljdw.user.entity.pojo.withdraw;

import lombok.Data;

@Data
public class YunZhangHuGetOrderDTO {

    /**
     * 业务订单号
     */
    private String busTradeNo;
    /**
     * 平台企业订单号
     */
    private String orderId;

    /**
     * 支付路径名，银行卡（默认）、支付宝、微信
     */
    private String channel;

    /**
     * 数据类型，如果为 encryption，则对返回的 data 进行加密
     */
    private String dataType;
}
