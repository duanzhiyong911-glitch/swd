package com.swd.ljdw.user.util;

import lombok.Builder;
import lombok.Getter;

import java.util.concurrent.TimeUnit;

/**
 * 国际化持续时长格式化工具（Lombok优化版）
 */
public class DurationFormatter {

    /**
     * 时间单位配置（使用Lombok的@Builder和@Getter）
     */
    @Getter
    @Builder
    public static class TimeUnitConfig {
        private final String dayUnit;
        private final String hourUnit;
        private final String minuteUnit;
        private final String secondUnit;

        // 预设配置（中文、英文、日语）
        public static final TimeUnitConfig CHINESE = TimeUnitConfig.builder()
                .dayUnit("天").hourUnit("小时").minuteUnit("分").secondUnit("秒").build();
        public static final TimeUnitConfig ENGLISH = TimeUnitConfig.builder()
                .dayUnit("d").hourUnit("h").minuteUnit("m").secondUnit("s").build();
        public static final TimeUnitConfig JAPANESE = TimeUnitConfig.builder()
                .dayUnit("日").hourUnit("時間").minuteUnit("分").secondUnit("秒").build();
    }

    /**
     * 格式化秒数（默认中文）
     */
    public static String formatSeconds(long seconds) {
        return format(seconds, TimeUnit.SECONDS, TimeUnitConfig.CHINESE, false, true);
    }

    /**
     * 格式化毫秒数（默认中文）
     */
    public static String formatMillis(long millis) {
        return format(millis, TimeUnit.MILLISECONDS, TimeUnitConfig.CHINESE, false, true);
    }

    /**
     * 核心格式化方法
     */
    public static String format(
            long duration,
            TimeUnit unit,
            TimeUnitConfig config,
            boolean hideSeconds,
            boolean compact
    ) {
        long totalSeconds = unit.toSeconds(duration);
        long days = TimeUnit.SECONDS.toDays(totalSeconds);
        long hours = TimeUnit.SECONDS.toHours(totalSeconds) % 24;
        long minutes = TimeUnit.SECONDS.toMinutes(totalSeconds) % 60;
        long seconds = totalSeconds % 60;

        StringBuilder sb = new StringBuilder();
        if (days > 0) sb.append(days).append(config.getDayUnit());
        if (!compact || hours > 0 || days > 0) {
            if (hours > 0 || (days > 0 && !compact)) {
                sb.append(hours).append(config.getHourUnit());
            }
        }
        if (!compact || minutes > 0 || hours > 0 || days > 0) {
            if (minutes > 0 || ((hours > 0 || days > 0) && !compact)) {
                sb.append(minutes).append(config.getMinuteUnit());
            }
        }
        if (!hideSeconds) {
            if (seconds > 0 || (!compact && (days > 0 || hours > 0 || minutes > 0))) {
                sb.append(seconds).append(config.getSecondUnit());
            }
        }
        if (sb.length() == 0) sb.append(0).append(config.getSecondUnit());
        return sb.toString();
    }

    // 测试
    public static void main(String[] args) {
        // 1. 使用预设配置（中文）
        System.out.println(formatSeconds(2010)); // 输出: 33分30秒

        // 2. 使用Lombok Builder自定义配置（德文）
        TimeUnitConfig germanConfig = TimeUnitConfig.builder()
                .dayUnit("Tag").hourUnit("Stunde").minuteUnit("Minute").secondUnit("Sekunde")
                .build();
        System.out.println(format(7265, TimeUnit.SECONDS, germanConfig, false, true));
    }
}