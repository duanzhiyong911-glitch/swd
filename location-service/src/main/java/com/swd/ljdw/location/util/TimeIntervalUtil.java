package com.swd.ljdw.location.util;

import java.util.concurrent.TimeUnit;

public class TimeIntervalUtil {
    /**
     * 将毫秒时间间隔转换为HH:mm:ss格式
     * @param timeInterval 时间间隔（毫秒）
     * @return HH:mm:ss格式字符串
     */
    public static String formatToHHMMSS(long timeInterval) {
        if (timeInterval < 0) {
            throw new IllegalArgumentException("时间间隔不能为负数");
        }

        long hours = TimeUnit.MILLISECONDS.toHours(timeInterval);
        long minutes = TimeUnit.MILLISECONDS.toMinutes(timeInterval) - TimeUnit.HOURS.toMinutes(hours);
        long seconds = TimeUnit.MILLISECONDS.toSeconds(timeInterval) - TimeUnit.HOURS.toSeconds(hours)
                - TimeUnit.MINUTES.toSeconds(minutes);

        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }
}
