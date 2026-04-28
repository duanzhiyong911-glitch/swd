package com.swd.ljdw.function.pack.entity.pojo.pay;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName Callback
 * @Author wuyz
 * @Date 2022/11/21 11:29
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class Callback {
    private String outTradeNo;
    private String tradeNo;
    /**
     *1支付成功 2支付失败
     */
    private String sendNotify;

    private String inCome;
    /** stripe支付流水号 */
    private String stripeTradeNo;
    /** 净额（对应充值金额） */
    private String stripeAmount;
    /** 收款金额（对应实际支付金额） */
    private String stripeRealAmount;
    /** stripe手续费 */
    private String stripeCharge;
}
