package com.swd.ljdw.pay.entity.po.wxPo.v3;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * <p>V3 统一下单-订单金额</p>
 */
@Data
@Accessors(chain = true)
public class Amount {
    /**
     * 总金额
     */
    private int total;
    /**
     * 货币类型
     */
    private String currency;
}
