package com.swd.ljdw.function.pack.service.feign.impl;

import com.swd.ljdw.api.feign.user.RemoteAccountInoutDetailService;
import com.swd.ljdw.api.pojo.user.account.RemoteAccountInoutDetailAndMoney;
import com.swd.ljdw.api.pojo.user.account.RemoteAccountInoutDetailAndMoneyTwo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.function.pack.service.feign.AccountInoutDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class AccountInoutDetailServiceImpl implements AccountInoutDetailService {

    @Autowired
    private RemoteAccountInoutDetailService remoteAccountInoutDetailService;

    @Override
    public int generateIncomeDetailsAndMoneyOpt(RemoteAccountInoutDetailAndMoney detailsAndMoneyOpt) {
        JsonResult<Integer> jsonResult = remoteAccountInoutDetailService.generateIncomeDetailsAndMoneyOpt(detailsAndMoneyOpt);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(0);
    }

    @Override
    public int generateIncomeDetailsAndMoneyOptTwo(RemoteAccountInoutDetailAndMoneyTwo inoutDetailAndMoneyOpt) {
        JsonResult<Integer> jsonResult = remoteAccountInoutDetailService.generateIncomeDetailsAndMoneyOptTwo(inoutDetailAndMoneyOpt);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(0);
    }

}
