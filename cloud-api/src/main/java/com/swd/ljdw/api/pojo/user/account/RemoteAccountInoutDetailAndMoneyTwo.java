package com.swd.ljdw.api.pojo.user.account;

import lombok.Data;

@Data
public class RemoteAccountInoutDetailAndMoneyTwo {
    /**
     * 平台
     */
    private RemoteAccountInoutDetailAndMoney platformInoutDetailAndMoney;
    /**
     * 服务商
     */
    private RemoteAccountInoutDetailAndMoney serviceProviderInoutDetailAndMoney;
}
