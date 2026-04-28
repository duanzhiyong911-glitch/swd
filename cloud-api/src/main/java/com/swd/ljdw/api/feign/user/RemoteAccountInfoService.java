package com.swd.ljdw.api.feign.user;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.user.account.RemoteAccountInoutDetailAndMoney;
import com.swd.ljdw.api.pojo.user.account.RemoteAccountInoutDetailAndMoneyTwo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.entity.pojo.profit.RemoteAccountInfoDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.USER_SERVICE, path = RemoteAccountInfoService.PATH)
public interface RemoteAccountInfoService {

    String PATH = "/toClient/accountInfo";

    /**
     * 获取可用账户
     *
     * @param entId 企业id
     * @param currency 币种
     * @return RemoteAccountInfoDTO
     */
    @GetMapping("/getAvailableAccount")
    JsonResult<RemoteAccountInfoDTO> getAvailableAccount(@RequestParam("entId") Long entId, @RequestParam("currency") String currency);

    /**
     * 获取冻结账户
     *
     * @param entId 企业id
     * @param currency 币种
     * @return RemoteAccountInfoDTO
     */
    @GetMapping("/getBlockedAccount")
    JsonResult<RemoteAccountInfoDTO> getBlockedAccount(@RequestParam("entId") Long entId, @RequestParam("currency") String currency);

    /**
     * 根据账户id扣除账户余额
     * @param accountId
     * @param amount
     * @return
     */
    @GetMapping("/subBalanceByAccountId")
    JsonResult<Integer> subBalanceByAccountId(@RequestParam("accountId") Long accountId,
                              @RequestParam("amount") BigDecimal amount);

    /**
     * 根据账户id新增账户余额
     * @param accountId
     * @param amount
     * @return
     */
    @PostMapping("/addBalanceByAccountId")
    JsonResult<Integer> addBalanceByAccountId(@RequestParam("accountId") Long accountId,
                              @RequestParam("amount") BigDecimal amount);

}
