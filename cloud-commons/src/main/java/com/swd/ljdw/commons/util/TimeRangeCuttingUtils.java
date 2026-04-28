package com.swd.ljdw.commons.util;

import lombok.extern.slf4j.Slf4j;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 超速详情归档任务创建者
 */
@Slf4j
public class TimeRangeCuttingUtils {


    // 默认日期时间格式
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


    /**
     * 按自定义天数分割时间段
     *
     * @param startTime 开始时间（字符串格式，例如 "2025-02-25 23:59:59"）
     * @param endTime   结束时间（字符串格式，例如 "2025-03-25 23:59:59"）
     * @param days      分割的天数
     * @return 按自定义天数分割的时间段列表（每个时间段的起始和结束时间均为字符串）
     */
    public static List<TimeRange> splitTimeByDays(String startTime, String endTime, int days) {
        // 将字符串解析为 LocalDateTime
        LocalDateTime start = parseStringToLocalDateTime(startTime);
        LocalDateTime end = parseStringToLocalDateTime(endTime);

        if (days <= 0) {
            throw new IllegalArgumentException("分割天数必须大于 0");
        }
        if (start.isAfter(end)) {
            throw new IllegalArgumentException("开始时间不能晚于结束时间");
        }
        List<TimeRange> timeRanges = new ArrayList<>();
        LocalDateTime currentStart = start;
        while (currentStart.isBefore(end)) {
            LocalDateTime currentEnd = currentStart.plusDays(days - 1).withHour(23).withMinute(59).withSecond(59);

            // 如果当前时间段的结束时间超过了总的结束时间，则调整为总的结束时间
            if (currentEnd.isAfter(end)) {
                currentEnd = end;
            }

            // 将时间段的起始和结束时间转换为字符串
            String startStr = formatLocalDateTimeToString(currentStart);
            String endStr = formatLocalDateTimeToString(currentEnd);
            timeRanges.add(new TimeRange(startStr, endStr));

            // 移动到下一个时间段的开始时间（从下一天的 00:00:00 开始）
            currentStart = currentStart.plusDays(days).withHour(0).withMinute(0).withSecond(0);
        }

        return timeRanges;
    }

    /**
     * 将字符串解析为 LocalDateTime
     *
     * @param dateTimeStr 日期时间字符串（例如 "2023-01-01 00:00:00"）
     * @return LocalDateTime 对象
     */
    private static LocalDateTime parseStringToLocalDateTime(String dateTimeStr) {
        return LocalDateTime.parse(dateTimeStr, FORMATTER);
    }

    /**
     * 将 LocalDateTime 格式化为字符串
     *
     * @param dateTime LocalDateTime 对象
     * @return 格式化后的字符串
     */
    private static String formatLocalDateTimeToString(LocalDateTime dateTime) {
        return dateTime.format(FORMATTER);
    }

    /**
     * 时间段对象
     */
    public static class TimeRange {
        private final String start;
        private final String end;

        public TimeRange(String start, String end) {
            this.start = start;
            this.end = end;
        }

        public String getStart() {
            return start;
        }

        public String getEnd() {
            return end;
        }

        @Override
        public String toString() {
            return "Start: " + start + ", End: " + end;
        }
    }

    /**
     * 基于给定时间往前推一个月，并返回字符串
     *
     * @param dateTimeStr 给定的时间字符串（格式为 "yyyy-MM-dd HH:mm:ss"）
     * @return 格式为 "yyyy-MM-dd HH:mm:ss" 的字符串
     */
    public static String subtractOneMonth(String dateTimeStr) {
        // 定义日期时间格式
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        // 将字符串解析为 LocalDateTime
        LocalDateTime dateTime = LocalDateTime.parse(dateTimeStr, formatter);
        // 往前推一个月
        LocalDateTime oneMonthBefore = dateTime.minusMonths(1);
        // 格式化为字符串
        return oneMonthBefore.format(formatter);
    }

    /**
     * 获取当天的 23:59:59 时间，并返回字符串
     *
     * @return 格式为 "yyyy-MM-dd HH:mm:ss" 的字符串
     */
    public static String getEndOfDay() {
        LocalDateTime endOfDay = LocalDate.now().atTime(23, 59, 59);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return endOfDay.format(formatter);
    }

    public static void main(String[] args) {
        String endTime = "2025-03-27 10:00:00";
        String startTime = "2025-02-25 10:00:00";

        // 按每 10 天分割时间段
        int days = 5;
        List<TimeRange> timeRanges = splitTimeByDays(startTime, endTime, days);
        System.out.println("开始时间：" + startTime+ "  结束时间："+endTime);
        // 输出结果
        System.out.println("时间段分割结果（每 " + days + " 天分割一次）：");
        for (int i = 0; i < timeRanges.size(); i++) {
            System.out.println("Segment " + (i + 1) + ": " + timeRanges.get(i));
        }

    }
}
