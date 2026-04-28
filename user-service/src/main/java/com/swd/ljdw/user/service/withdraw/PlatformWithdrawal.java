package com.swd.ljdw.user.service.withdraw;

import com.swd.ljdw.user.entity.pojo.withdraw.WithdrawOrderDTO;
import com.swd.ljdw.user.entity.pojo.withdraw.WithdrawResponseVO;

/**
 * @author ch
 * @since 2023年7月31日
 * 平台提现接口
 */
public interface PlatformWithdrawal<T extends WithdrawOrderDTO,R extends WithdrawResponseVO> {
    /**
     * 银行卡提现
     */
    R bankCardWithdrawal(T t);

    /**
     * 支付宝提现
     */
    R alipayCashWithdrawal(T t);

    /**
     * 微信提现
     */
    R wechatWithdrawal(T t);
}
