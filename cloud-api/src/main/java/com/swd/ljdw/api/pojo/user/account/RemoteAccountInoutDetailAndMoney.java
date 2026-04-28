package com.swd.ljdw.api.pojo.user.account;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class RemoteAccountInoutDetailAndMoney {
    /**
     * 收支明细对象
     */
    private RemoteAccountInoutDetail remoteAccountInoutDetail;
    /**
     * 账户id
     */
    private Long accountId;
    /**
     * 金额
     */
    private BigDecimal amount;
}
