package com.swd.ljdw.protocol.util;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class DateUtils {
    public static final String PURE_DATETIME_MINUTE_PATTERN = "yyMMddHHmmss";

    public static String convertToDateTime(String inputDate) {
        // 手动指定 yyMMddHHmm 格式来解析日期
        SimpleDateFormat format = new SimpleDateFormat(PURE_DATETIME_MINUTE_PATTERN);
        return DateUtil.format(DateUtil.parse(inputDate, format), DatePattern.NORM_DATETIME_PATTERN);
    }

    /**
     * 验证时间字符串是否符合指定的格式
     *
     * @param format 时间格式，如 "yyMMddHHmm"
     * @param value  要验证的时间字符串
     * @return 如果时间字符串符合格式，返回 true；否则返回 false
     */
    public static boolean isValidFormat(String format, String value) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
        try {
            // 解析时间字符串
            LocalDateTime.parse(value, formatter);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

}
