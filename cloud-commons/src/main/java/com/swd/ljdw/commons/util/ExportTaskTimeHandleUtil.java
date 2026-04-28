package com.swd.ljdw.commons.util;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.text.SimpleDateFormat;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * @author xJh
 * @date 2025/4/30
 * 只针对day配置做处理
 * 每日定时任务导出时间处理工具类
 **/
public class ExportTaskTimeHandleUtil {

    // 传递UTC0配置和用户时区，返回UTC0数据查询时间范围
    public static TimeRangeResult utcConfigToLocalTime(String utcConfig, int offsetSeconds) throws Exception {
        List<TimeConfig> timeConfigs = convertUtcConfigToLocalConfig(utcConfig, offsetSeconds);
        String timeRangeConfig = timeConfigs.get(0).timeRange;
        System.out.println(timeRangeConfig);
        //获取当前UTC时间字符串"2024-04-15T21:00:00Z"
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        // 获取当前时间并格式化
        String utcTimeStringNow = sdf.format(new Date());
        ZonedDateTime utcTime = LocalDateTime
                .parse(utcTimeStringNow, formatter)
                .atZone(ZoneOffset.UTC);
        TimeRangeResult result = generateTimeRange(utcTime, offsetSeconds, timeRangeConfig);
        return result;
    }

    //传递Date UTC0时间，转换为客户本地时间
    public static TimeRangeResult utcDateToLocalTime(Date utcStartTime, Date utcEndTime, int offsetSeconds) {
        TimeRangeResult result = new TimeRangeResult();
        result.setUtcStart(DateTimeUtil.DateTimeToString(utcStartTime, new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT)));
        result.setUtcEnd(DateTimeUtil.DateTimeToString(utcEndTime, new SimpleDateFormat(DateTimeUtil.GENERAL_FORMAT)));
        result.setClientLocalStart(
                offsetDateBySeconds(utcStartTime, offsetSeconds)
        );
        result.setClientLocalEnd(
                offsetDateBySeconds(utcEndTime, offsetSeconds)
        );

        return result;
    }

    public static String offsetDateBySeconds(Date date, int offsetSeconds) {
        // 将 Date 转换为 Instant
        Instant instant = date.toInstant();
        Duration duration = Duration.ofSeconds(offsetSeconds);
        // 将偏移量应用到 Instant 上
        Instant offsetInstant = instant.plus(duration);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        ZonedDateTime zonedDateTime = offsetInstant.atZone(ZoneId.systemDefault()); // 使用系统默认时区，或者指定其他时区
        String formattedDate = zonedDateTime.format(formatter);
        return formattedDate;
    }


    public static TimeRangeResult generateTimeRange(ZonedDateTime utcExecutionTime, int timezoneOffsetSeconds, String timeRangeConfig) {
        // --- 步骤1: 转换为客户本地时间 ---
        ZoneOffset clientOffset = ZoneOffset.ofTotalSeconds(timezoneOffsetSeconds);
        ZonedDateTime clientExecutionTime = utcExecutionTime.withZoneSameInstant(clientOffset);

        // --- 步骤2: 计算数据日期（本地执行日期的前一天）---
        LocalDate dataDate = clientExecutionTime.toLocalDate().minusDays(1);

        // --- 步骤3: 解析配置时间段并生成本地时间范围 ---
        LocalTime[] configTimes = parseTimeConfig(timeRangeConfig);
        ZonedDateTime clientStart = ZonedDateTime.of(dataDate, configTimes[0], clientOffset);
        ZonedDateTime clientEnd = ZonedDateTime.of(dataDate, configTimes[1], clientOffset)
                .withNano(999_999_999);

        // --- 步骤4: 转换为UTC时间范围 ---
        ZonedDateTime utcStart = clientStart.withZoneSameInstant(ZoneOffset.UTC);
        ZonedDateTime utcEnd = clientEnd.withZoneSameInstant(ZoneOffset.UTC);

        // 结果格式化
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return new TimeRangeResult(
                clientExecutionTime.format(timeFormatter),
                dataDate.format(dateFormatter),
                clientStart.format(timeFormatter) + " 至 " + clientEnd.format(timeFormatter),
                utcStart.format(timeFormatter) + " 至 " + utcEnd.format(timeFormatter), utcStart.format(timeFormatter),
                utcEnd.format(timeFormatter),
                clientStart.format(timeFormatter),
                clientEnd.format(timeFormatter)
        );
    }

    // 解析时间段配置（自动校验时间顺序）
    private static LocalTime[] parseTimeConfig(String config) {
        String[] parts = config.split(";");
        if (parts.length != 2) {
            throw new IllegalArgumentException("时间配置格式错误");
        }

        LocalTime start = LocalTime.parse(parts[0]);
        LocalTime end = LocalTime.parse(parts[1]);
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("结束时间必须大于开始时间");
        }
        return new LocalTime[]{start, end};
    }

    // 结果封装类
    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class TimeRangeResult {
        //客户本地执行时间
        private String clientExecutionTime;
        //本地客户执行日期的前一天
        private String dataDate;
        //本地客户查询时间范围
        private String clientLocalRange;
        //utc查询时间范围
        private String utcRange;
        //utc查询开始时间
        private String utcStart;
        //utc查询结束时间
        private String utcEnd;
        //客户本地查询开始时间
        private String clientLocalStart;
        //客户本地查询结束时间
        private String clientLocalEnd;

    }

    private static List<TimeConfig> convertUtcConfigToLocalConfig(String utcConfig, int offsetSeconds) throws Exception {
        //System.out.println("转换前："+utcConfig +" ==== 时区差值"+offsetSeconds);
        ObjectMapper mapper = new ObjectMapper();
        List<Map<String, String>> rawConfigs = mapper.readValue(utcConfig,
                mapper.getTypeFactory().constructCollectionType(List.class, Map.class));

        // 2. 过滤出只包含 "day" 的配置项
        List<TimeConfig> configs = new ArrayList<>();
        for (Map<String, String> rawConfig : rawConfigs) {
            if (rawConfig.containsKey("day")) {
                TimeConfig config = new TimeConfig();
                config.timeRange = rawConfig.get("day");
                configs.add(config);
            }
        }
        // 3. 处理每个配置项的时间转换
        for (TimeConfig config : configs) {
            String[] times = config.timeRange.split(";");
            config.timeRange = convertTime(times[0], offsetSeconds) + ";" +
                    convertTime(times[1], offsetSeconds);
        }
        // 输出转换结果
        //System.out.println("转换结果："+mapper.writeValueAsString(configs));
        return configs;
    }

    //将UTC时间范围转换为客户本地时间范围
    private static String convertTime(String time, int offset) {
        String[] parts = time.split(":");
        int totalSec = Integer.parseInt(parts[0]) * 3600 +
                Integer.parseInt(parts[1]) * 60;
        // 处理负数和溢出
        totalSec = (totalSec + offset + 86400) % 86400;
        return String.format("%02d:%02d", totalSec / 3600, (totalSec % 3600) / 60);
    }

    // 定义配置实体类
    static class TimeConfig {
        @JsonProperty("day")
        public String timeRange;
    }

    // 传递UTC0配置和用户时区和定时任务执行时间，用于测试
    public static TimeRangeResult utcConfigToLocalTimeTest(String utcConfig, int offsetSeconds, String utcTimeString) throws Exception {
        List<TimeConfig> timeConfigs = convertUtcConfigToLocalConfig(utcConfig, offsetSeconds);
        String timeRangeConfig = timeConfigs.get(0).timeRange;
        System.out.println(timeRangeConfig);
        //获取当前UTC时间字符串"2024-04-15 21:00:00"
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        // 获取当前时间并格式化
//        String utcTimeStringNow = sdf.format(new Date());
        ZonedDateTime utcTime = LocalDateTime
                .parse(utcTimeString, formatter)
                .atZone(ZoneOffset.UTC);
        TimeRangeResult result = generateTimeRange(utcTime, offsetSeconds, timeRangeConfig);
        return result;
    }

}