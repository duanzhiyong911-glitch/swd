package com.swd.ljdw.pay.entity.po.wxPo;

import com.swd.ljdw.pay.util.model.BaseModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>企业微信-查询向员工付款记录</p>
 */
@Builder
@AllArgsConstructor
@Getter
@Setter
public class QueryTrans2PocketModel extends BaseModel {
    private String nonce_str;
    private String sign;
    private String partner_trade_no;
    private String mch_id;
    private String appid;
}
