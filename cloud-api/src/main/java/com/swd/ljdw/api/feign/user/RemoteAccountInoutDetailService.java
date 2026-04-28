package com.swd.ljdw.api.feign.user;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.user.account.RemoteAccountInoutDetailAndMoney;
import com.swd.ljdw.api.pojo.user.account.RemoteAccountInoutDetailAndMoneyTwo;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.USER_SERVICE, path = RemoteAccountInoutDetailService.PATH)
public interface RemoteAccountInoutDetailService {

    String PATH = "/toClient/accountInoutDetail";

    @PostMapping("/generateIncomeDetailsAndMoneyOpt")
    JsonResult<Integer> generateIncomeDetailsAndMoneyOpt(@RequestBody RemoteAccountInoutDetailAndMoney detailsAndMoneyOpt);

    @PostMapping("/generateIncomeDetailsAndMoneyOptTwo")
    JsonResult<Integer> generateIncomeDetailsAndMoneyOptTwo(@RequestBody RemoteAccountInoutDetailAndMoneyTwo inoutDetailAndMoneyOpt);

}
