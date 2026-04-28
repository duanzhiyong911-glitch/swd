package com.swd.ljdw.pay.entity.po.wxPo.v3;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * <p>V3 统一下单-支付者</p>
 */
@Data
@Accessors(chain = true)
public class Payer {
    /**
     * 用户标识
     */
    private String openid;
    /**
     * 用户服务标识
     */
    private String sp_openid;
    /**
     * 用户子标识
     */
    private String sub_openid;
}
