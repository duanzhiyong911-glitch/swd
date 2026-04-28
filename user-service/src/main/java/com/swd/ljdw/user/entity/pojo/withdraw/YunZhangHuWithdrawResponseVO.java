package com.swd.ljdw.user.entity.pojo.withdraw;

import lombok.Data;

/**
 * @author ch
 * @since 2023年7月31日
 * 云账户平台提现返回VO
 */
@Data
public class YunZhangHuWithdrawResponseVO extends WithdrawResponseVO {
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
}
