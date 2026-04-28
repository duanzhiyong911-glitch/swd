package com.swd.ljdw.pay.entity.po.wxPo;

import com.swd.ljdw.pay.util.model.BaseModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>查询红包记录</p>
 */
@Builder
@AllArgsConstructor
@Getter
@Setter
public class GetHbInfoModel extends BaseModel {
    private String nonce_str;
    private String sign;
    private String mch_billno;
    private String mch_id;
    private String appid;
    private String bill_type;
}
