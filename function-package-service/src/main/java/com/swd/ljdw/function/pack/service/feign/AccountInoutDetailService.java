package com.swd.ljdw.function.pack.service.feign;

import com.swd.ljdw.api.pojo.user.account.RemoteAccountInoutDetailAndMoney;
import com.swd.ljdw.api.pojo.user.account.RemoteAccountInoutDetailAndMoneyTwo;

/**
 * @author zcone
 */
public interface AccountInoutDetailService {


    /**
     * 生成收支明细并对账户金额进行对应的处理
     * @param detailsAndMoneyOpt
     * @return
     */
    int generateIncomeDetailsAndMoneyOpt(RemoteAccountInoutDetailAndMoney detailsAndMoneyOpt);

    /**
     * 分别对平台账号，服务商账号生成收支明细并对账户金额进行对应的处理
     * @param inoutDetailAndMoneyOpt
     * @return
     */
    int generateIncomeDetailsAndMoneyOptTwo(RemoteAccountInoutDetailAndMoneyTwo inoutDetailAndMoneyOpt);

}
