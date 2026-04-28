package com.swd.ljdw.alarm.constant;

import lombok.Getter;

/**
 * @author LSY
 * @since 2023/10/23
 */
@Getter
public enum OpenSourceAlarmCompensation {
    /** 1分钟 */
    WITHDRAW_1MIN(60),
    /** 5分钟 */
    WITHDRAW_5MIN(300),
    /** 10分钟 */
    WITHDRAW_10MIN(600),
    /** 30分钟 */
    WITHDRAW_30MIN(1800),
    /** 1小时 */
    WITHDRAW_1H(3600),
    /** 3小时 */
    WITHDRAW_3H(10800),
    /** 6小时 */
    WITHDRAW_6H(21600),
    /** 12小时 */
    WITHDRAW_12H(43200),
    ;

    private final int seconds;

    OpenSourceAlarmCompensation(int seconds) {
        this.seconds = seconds;
    }
}
