package com.swd.ljdw.location.util;

import com.swd.ljdw.location.entity.dto.business.TimeZoneInfo;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 时间时区转换工具类
 */
@Component
public class TimeZoneConverter {

    /**
     * 将指定时区的时间转换为 UTC 时间
     *
     * @param time   指定时区的时间字符串（例如 "2024-11-27 12:00:00"）
     * @param zoneId 时区ID，获取指定时区的 ZoneId
     * @return 转换后的 UTC 时间字符串
     */
    public String convertTimeZoneToUtc(String time, ZoneId zoneId) {
        // 定义输入时间的格式（假设是 "yyyy-MM-dd HH:mm:ss" 格式）
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        // 解析指定时区的时间
        LocalDateTime localDateTime = LocalDateTime.parse(time, formatter);
        // 将指定时区的时间转换为 ZonedDateTime
        ZonedDateTime zonedDateTime = localDateTime.atZone(zoneId);
        // 转换为 UTC 时间 (Instant)
        Instant utcInstant = zonedDateTime.toInstant();
        // 格式化 UTC 时间为字符串
        DateTimeFormatter utcFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return utcFormatter.format(utcInstant.atZone(ZoneId.of("UTC")));
    }


    /**
     * 将指定时区的时间转换为 UTC 时间
     *
     * @param time     指定时区的时间字符串（例如 "2024-11-27 12:00:00"）
     * @param timeZone 时区ID，例如 "America/Argentina/Salta"
     * @return 转换后的 UTC 时间字符串
     */
    public String convertTimeZoneToUtc(String time, String timeZone) {
        // 获取指定时区的 ZoneId
        ZoneId zoneId = ZoneId.of(timeZone);
        return convertTimeZoneToUtc(time, zoneId);
    }

    /**
     * 将指定时区的时间转换为 UTC 时间
     *
     * @param time   指定时区的时间字符串（例如 "2024-11-27 12:00:00"）
     * @param zoneId 时区ID，获取指定时区的 ZoneId
     * @return 转换后的 UTC 时间字符串
     */
    public String convertTimeZoneToUtcZoneId(String time, ZoneId zoneId) {
        return convertTimeZoneToUtc(time, zoneId);
    }


    public TimeZoneInfo convertTimeZoneToTimeZoneInfo(String time, String timeZone) {
        // 获取指定时区的 ZoneId
        ZoneId zoneId = ZoneId.of(timeZone);
        // 定义输入时间的格式（假设是 "yyyy-MM-dd HH:mm:ss" 格式）
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        // 解析指定时区的时间
        LocalDateTime localDateTime = LocalDateTime.parse(time, formatter);
        // 将指定时区的时间转换为 ZonedDateTime
        ZonedDateTime zonedDateTime = localDateTime.atZone(zoneId);
        // 转换为 UTC 时间 (Instant)
        Instant utcInstant = zonedDateTime.toInstant();
        // 格式化 UTC 时间为字符串
        DateTimeFormatter utcFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        String utcTimeStr = utcFormatter.format(utcInstant.atZone(ZoneId.of("UTC")));
        // 获取 UTC 时间的 long 时间戳（毫秒）
        Long utcTimeLong = utcInstant.toEpochMilli();
        // 返回 TimeZoneInfo 对象
        return TimeZoneInfo.builder()
                .utcTimeStr(utcTimeStr) // 格式化后的 UTC 时间字符串
                .utcTimeLong(utcTimeLong) // UTC 时间戳
                .zoneId(zoneId) // 原始时区
                .build();
    }
}

