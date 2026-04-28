package com.swd.ljdw.user.service.withdraw;

import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.entity.pojo.profit.WithdrawalsDetailDTO;


/**
 * @author ch
 * @since 2023年7月31日
 * 提现策略接口
 */
public interface WithdrawalStrategy {

    /**
     * 提现方法
     *
     * @param withdrawalsDetailDTO
     * @return
     */
    JsonResult withdraw(WithdrawalsDetailDTO withdrawalsDetailDTO);

}
