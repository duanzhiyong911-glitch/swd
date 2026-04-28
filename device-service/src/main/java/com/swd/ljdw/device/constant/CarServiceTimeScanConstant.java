package com.swd.ljdw.device.constant;

/**
 * @author LSY
 * @since 2024/8/1
 */
public interface CarServiceTimeScanConstant {
    /**
     * 扫描间隔
     * 和定时任务cron保持一致
     *
     * @see CarServiceTimeScanConstant#JOB_CRON
     */
    Integer SCAN_INTERVAL_MIN = 2;
    /**
     * 定时任务cron
     * 和扫描间隔保持一致
     *
     * @see CarServiceTimeScanConstant#SCAN_INTERVAL_MIN
     */
    String JOB_CRON = "0 0/2 * * * ?";
}
