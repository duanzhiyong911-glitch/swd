package com.swd.ljdw.pay.entity.po.wxPo;

import com.swd.ljdw.pay.util.model.BaseModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>获取RSA加密公钥 Model</p>
 */
@Builder
@AllArgsConstructor
@Getter
@Setter
public class GetPublicKeyModel extends BaseModel {
    private String mch_id;
    private String nonce_str;
    private String sign;
    private String sign_type;
}
