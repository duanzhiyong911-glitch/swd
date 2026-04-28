package com.swd.ljdw.user.constant;

public class WithdrawalOrderStatus {
    //    状态(0提现中，1提现成功，2提现失败，3退汇）
    // 提现中
    public static final Integer WITHDRAWING = 0;
    // 提现成功
    public static final Integer SUCCESSFUL_WITHDRAWAL = 1;
    // 提现失败
    public static final Integer WITHDRAWAL_FAILURE = 2;
    // 3退汇
    public static final Integer REEXCHANGE = 3;
}
