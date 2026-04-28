package com.swd.ljdw.pay.entity.po.wxPo;

import com.swd.ljdw.pay.util.model.BaseModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>查询企业付款到零钱/银行卡 Model</p>
 */
@Builder
@AllArgsConstructor
@Getter
@Setter
public class GetTransferInfoModel extends BaseModel {
    private String nonce_str;
    private String sign;
    private String partner_trade_no;
    private String mch_id;
    private String appid;
}
