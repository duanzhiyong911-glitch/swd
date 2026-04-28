package com.swd.ljdw.pay.entity.dto;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import java.util.Date;

@Data
public class StripeVO {
    /**
    *主键-订单id-对应WeChatPay中的OutTradeNo
     * */
    private String id;
    /**
     *balanceTradeNo获取手续费的id
     * */
    private String stripe_trade_no;
    /**
     *净额（对应充值金额）
     * */
    private Double stripe_amount;
    /**
     *收款金额（对应实际支付金额）
     * */
    private Double stripe_real_amount;
    /**
     *stripe手续费
     * */
    private Double stripe_charge;
    /**
     *备注
     * */
    private String remark;
    /**
     *创建时间
     * */
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private String create_time;
    /**
     *更新时间
     * */
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private String update_time;

    /**
     * 平台id
     */
    private Integer platformId;
}
