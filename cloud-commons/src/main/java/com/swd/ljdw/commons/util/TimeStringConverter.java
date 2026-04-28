package com.swd.ljdw.commons.util;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TimeStringConverter {

    /**
     * 将各种格式的时间字符串转换为HH:mm:ss格式
     * @param timeString 时间字符串，支持格式：秒数、mm:ss、HH:mm:ss等
     * @return 标准化的HH:mm:ss格式
     * @throws IllegalArgumentException 如果输入格式无法识别
     */
    public static String convertToHHMMSS(String timeString) {
        if (timeString == null || timeString.trim().isEmpty()) {
            return "00:00:00";
        }

        timeString = timeString.trim();
        
        // 1. 检查是否是纯数字（秒数）
        if (timeString.matches("^\\d+$")) {
            long seconds = Long.parseLong(timeString);
            return convertSecondsToHHMMSS(seconds);
        }
        
        // 2. 检查是否是HH:mm:ss格式
        if (timeString.matches("^\\d{1,2}:\\d{1,2}:\\d{1,2}$")) {
            return padTimeString(timeString);
        }
        
        // 3. 检查是否是mm:ss格式
        if (timeString.matches("^\\d{1,2}:\\d{1,2}$")) {
            return "00:" + padTimeString(timeString);
        }
        
        // 4. 其他格式尝试解析
        Pattern pattern = Pattern.compile("^(?:(\\d+)h)?(?:(\\d+)m)?(?:(\\d+)s)?$", Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(timeString);
        if (matcher.find()) {
            long hours = parseGroup(matcher.group(1));
            long minutes = parseGroup(matcher.group(2));
            long seconds = parseGroup(matcher.group(3));
            return convertSecondsToHHMMSS(hours * 3600 + minutes * 60 + seconds);
        }
        
        throw new IllegalArgumentException("无法识别的时间格式: " + timeString);
    }
    
    private static long parseGroup(String group) {
        return group == null ? 0 : Long.parseLong(group);
    }
    
    private static String convertSecondsToHHMMSS(long totalSeconds) {
        long hours = totalSeconds / 3600;
        long remainingSeconds = totalSeconds % 3600;
        long minutes = remainingSeconds / 60;
        long seconds = remainingSeconds % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }
    
    private static String padTimeString(String time) {
        String[] parts = time.split(":");
        StringBuilder result = new StringBuilder();
        for (String part : parts) {
            if (result.length() > 0) {
                result.append(":");
            }
            result.append(String.format("%02d", Integer.parseInt(part)));
        }
        return result.toString();
    }

    // 测试用例
    public static void main(String[] args) {
        System.out.println(convertToHHMMSS("3661"));      // 01:01:01
        System.out.println(convertToHHMMSS("61:01"));     // 01:01:01
        System.out.println(convertToHHMMSS("1:1:1"));     // 01:01:01
        System.out.println(convertToHHMMSS("1h1m1s"));    // 01:01:01
        System.out.println(convertToHHMMSS("1H1M1S"));    // 01:01:01
        System.out.println(convertToHHMMSS("61"));        // 00:01:01
        System.out.println(convertToHHMMSS("3600"));      // 01:00:00
        System.out.println(convertToHHMMSS(""));          // 00:00:00
    }
}