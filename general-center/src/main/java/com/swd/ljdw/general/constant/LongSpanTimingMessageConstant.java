package com.swd.ljdw.general.constant;

/**
 * @author LSY
 * @since 2024/7/31
 */
public interface LongSpanTimingMessageConstant {
    /**
     * 扫描间隔
     * 和定时任务cron保持一致
     *
     * @see LongSpanTimingMessageConstant#JOB_CRON
     */
    Integer SCAN_INTERVAL_MIN = 2;
    /**
     * 定时任务cron
     * 和扫描间隔保持一致
     *
     * @see LongSpanTimingMessageConstant#SCAN_INTERVAL_MIN
     */
    String JOB_CRON = "0 0/2 * * * ?";
}
