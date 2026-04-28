package com.swd.ljdw.pay.entity.po.wxPo;

import com.swd.ljdw.pay.util.model.BaseModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>查询订单 Model</p>
 * <p>支持: 普通订单查询、刷脸支付订单、查询分账结果、回退结果查询</p>
 */
@Builder
@AllArgsConstructor
@Getter
@Setter
public class OrderQueryModel extends BaseModel {
    private String appid;
    private String sub_appid;
    private String mch_id;
    private String sub_mch_id;
    private String transaction_id;
    private String out_trade_no;
    private String order_id;
    private String out_order_no;
    private String out_return_no;
    private String nonce_str;
    private String sign;
    private String sign_type;
}
