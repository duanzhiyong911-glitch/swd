package com.swd.ljdw.user.entity.pojo.withdraw;

import lombok.Data;

/**
 * @author ch
 * @since 2023年7月31日
 * 云账户平台提现DTO
 */
@Data
public class YunZhangHuOrderPayDTO extends WithdrawOrderDTO {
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
