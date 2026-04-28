package com.swd.ljdw.pay.entity.po.wxPo;

import com.swd.ljdw.pay.util.model.BaseModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>企业付款到银行卡 Model</p>
 */
@Builder
@AllArgsConstructor
@Getter
@Setter
public class PayBankModel extends BaseModel {
    private String mch_id;
    private String partner_trade_no;
    private String nonce_str;
    private String sign;
    private String enc_bank_no;
    private String enc_true_name;
    private String bank_code;
    private String amount;
    private String desc;
}
