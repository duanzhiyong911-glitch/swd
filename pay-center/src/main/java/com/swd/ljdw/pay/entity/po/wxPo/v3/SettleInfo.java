package com.swd.ljdw.pay.entity.po.wxPo.v3;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * <p>V3 统一下单-结算信息</p>
 */
@Data
@Accessors(chain = true)
public class SettleInfo {
    /**
     * 是否指定分账
     */
    private boolean profit_sharing;
    /**
     * 补差金额
     */
    private int subsidy_amount;
}
