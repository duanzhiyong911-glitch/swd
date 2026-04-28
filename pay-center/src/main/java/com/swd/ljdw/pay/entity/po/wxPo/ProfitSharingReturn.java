package com.swd.ljdw.pay.entity.po.wxPo;

import com.swd.ljdw.pay.util.model.BaseModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>分账回退 Model</p>
 */
@Builder
@AllArgsConstructor
@Getter
@Setter
public class ProfitSharingReturn extends BaseModel {
    private String appid;
    private String sub_appid;
    private String mch_id;
    private String sub_mch_id;
    private String nonce_str;
    private String sign;
    private String sign_type;
    private String order_id;
    private String out_order_no;
    private String out_return_no;
    private String return_account_type;
    private String return_account;
    private String return_amount;
    private String description;
}
