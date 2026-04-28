package com.swd.ljdw.user.service.withdraw;

/**
 * @author ch
 * @since 2023年7月31日
 * 平台提现公共接口
 */
public interface WithdrawalCommonService {

    void captchaCheck(String uuid,String phone,String verificationCode);
}
