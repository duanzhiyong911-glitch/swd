package com.swd.ljdw.pay.entity.dto.yunzhanghu;

import lombok.Data;

@Data
public class YunZhangHuOrderPayDTO {
    /**
     * 业务订单号
     */
    private String busTradeNo;
    /**
     * 姓名
     */
    private String realName;
    /**
     * 支付宝号、银行卡号
     */
    private String cardNo;
    /**
     * 身份证号码
     */
    private String idCard;
    /**
     * 手机号
     */
    private String phoneNo;
    /**
     * 订单金额
     */
    private String pay;
    /**
     * 订单备注
     */
    private String payRemark;
}
