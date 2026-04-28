/**
 * <p>企业微信-发放企业红包</p>
 */
package com.swd.ljdw.pay.entity.po.wxPo;

import com.swd.ljdw.pay.util.model.BaseModel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Builder
@AllArgsConstructor
@Getter
@Setter
public class SendWorkWxRedPackModel extends BaseModel {
    private String nonce_str;
    private String sign;
    private String mch_billno;
    private String mch_id;
    private String wxappid;
    private String sender_name;
    private String agentid;
    private String sender_header_media_id;
    private String re_openid;
    private String total_amount;
    private String wishing;
    private String act_name;
    private String remark;
    private String scene_id;
    private String workwx_sign;
}
