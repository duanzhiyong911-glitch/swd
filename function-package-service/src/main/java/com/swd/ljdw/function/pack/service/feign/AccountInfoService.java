package com.swd.ljdw.function.pack.service.feign;

import com.swd.ljdw.user.entity.pojo.profit.RemoteAccountInfoDTO;

/**
 * @author zcone
 */
public interface AccountInfoService {

    /**
     * 获取可用账户余额
     * @param entId 企业id
     * @param currency 币种
     * @return RemoteAccountInfoDTO
     */
    RemoteAccountInfoDTO getAvailableAccount(Long entId, String currency);

}
