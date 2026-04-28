//package com.swd.ljdw.multimedia.util;
//
//
//import com.swd.ljdw.base.core.exception.BaseException;
//import com.swd.ljdw.base.core.util.ValidatorUtils;
//import com.swd.ljdw.commons.enums.DetailedErrorType;
//import lombok.extern.slf4j.Slf4j;
//
//import java.text.DateFormat;
//import java.text.ParseException;
//import java.text.SimpleDateFormat;
//import java.time.LocalDate;
//import java.util.*;
//
///**
// * 时间工具类
// *
// * @author Leon
// * 2018年12月20日 下午3:17:51
// */
//@Slf4j
//public class DateTimeUtil {
//
//    public static final String YMD_FORMAT = "yyyy-MM-dd";
//    /**
//     * yyyy-MM-dd 的长度
//     */
//    public static final Integer YMD_FORMAT_LENGTH = 10;
//
//    /**
//     * 通用日期格式
//     */
//    public static final String GENERAL_FORMAT = "yyyy-MM-dd HH:mm:ss";
//    /**
//     * yyyy-MM-dd HH:mm:ss 的长度
//     */
//    public static final Integer GENERAL_FORMAT_LENGTH = 19;
//
//    public static final String FORMAT_SLASH = "yyyy/MM/dd HH:mm:ss";
//
//    /**
//     * 获取当前时间
//     */
//    public static String getNowTime() {
//        SimpleDateFormat s = new SimpleDateFormat(GENERAL_FORMAT);
//        return s.format(new Date());
//    }
//
//    /**
//     * 获取当前时间
//     */
//    public static String getNowTimeyyyyMMdd() {
//        SimpleDateFormat sDay1 = new SimpleDateFormat("yyyyMMdd");
//        return sDay1.format(new Date());
//    }
//
//    /**
//     * 获取当前时间(yyyy-MM-dd)
//     */
//    public static String getNowTimeYMD() {
//        SimpleDateFormat sDay = new SimpleDateFormat("yyyy-MM-dd");
//        return sDay.format(new Date());
//    }
//
//    /**
//     * 获取当月首日凌晨时间时间(yyyy-MM-dd HH:mm:ss)
//     */
//    public static String getNowMonthFD() {
//        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-01 00:00:00");
//        return format.format(new Date());
//    }
//
//    /**
//     * 获取指定时间年月
//     */
//    public static String getYYMM(String dateTime) {
//        SimpleDateFormat sDay2 = new SimpleDateFormat("yyyyMM");
//        SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        if (dateTime == null) {
//            return sDay2.format(new Date());
//        } else {
//            try {
//                return sDay2.format(s.parse(dateTime));
//            } catch (ParseException e) {
//                e.printStackTrace();
//            }
//
//            return sDay2.format(new Date());
//        }
//    }
//
//    /**
//     * 获取毫秒数
//     */
//    public static long getMillisTime(SimpleDateFormat sdf, String time1) {
//        try {
//            return sdf.parse(time1).getTime();
//        } catch (ParseException e) {
//            log.error("时间转换出错", e);
//        }
//        return 0;
//    }
//
//    /**
//     * 获取两个时间差：秒
//     */
//    public static int getTime(String time1, String time2) {
//        return getTime(new SimpleDateFormat(GENERAL_FORMAT), time1, time2);
//    }
//
//    /**
//     * 获取两个时间差：秒, time2 - time1
//     */
//    public static int getTime(SimpleDateFormat sdf, String time1, String time2) {
//        int time = 0;
//        try {
//            time = (int) ((sdf.parse(time2).getTime() - sdf.parse(time1).getTime()) / 1000);
//        } catch (ParseException e) {
//            log.error("时间转换出错", e);
//        }
//        return time;
//    }
//
//    /**
//     * 日期转字符串
//     */
//    public static Date StringToDateTime(String dateTime) {
//        SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        try {
//            return s.parse(dateTime);
//        } catch (ParseException e) {
//            throw new RuntimeException(e);
////			log.error("时间转换出错", e);
//        }
//    }
//
//    /**
//     * 日期转字符串
//     */
//    public static Date StringToDateTimeYYYYMM(String dateTime) {
//        SimpleDateFormat s = new SimpleDateFormat("yyyy-MM");
//        try {
//            return s.parse(dateTime);
//        } catch (ParseException e) {
//            throw new RuntimeException(e);
////			log.error("时间转换出错", e);
//        }
//    }
//
//    public static Date UTCStringToDateTime(String dateTime) {
//        SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        s.setTimeZone(TimeZone.getTimeZone("GMT"));
//        Date date = new Date();
//        try {
//            date = s.parse(dateTime);
//        } catch (ParseException e) {
//            log.error("时间转换出错", e);
//        }
//        return date;
//    }
//
//    /**
//     * 字符串转日期类型
//     */
//    public static String DateTimeToString(Date d) {
//        SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        return s.format(d);
//    }
//
//    /**
//     * 日期类型转字符串 - 指定格式
//     */
//    public static String DateTimeToString(Date date, String formatPattern) {
//        SimpleDateFormat format = new SimpleDateFormat(formatPattern);
//        return format.format(date);
//    }
//
//    /**
//     * 日期获取当天
//     */
//    public static int getDayOfMonth(Date date) {
//        Calendar c = new GregorianCalendar();
//        c.setTime(date);
//        return c.get(Calendar.DAY_OF_MONTH);
//    }
//
//    /**
//     * 获取月份的天数
//     */
//    public static int getDayNumOfMonth(Date date) {
//        Calendar c = new GregorianCalendar();
//        c.setTime(date);
//        //判断是不是当月
//        Calendar c1 = new GregorianCalendar();
//        c1.setTime(new Date());
//        if (c.get(Calendar.YEAR) == c1.get(Calendar.YEAR) && c.get(Calendar.MONTH) == c1.get(Calendar.MONTH)) {
//            return c1.get(Calendar.DAY_OF_MONTH);
//        }
//        return c.getActualMaximum(Calendar.DAY_OF_MONTH);
//    }
//
//    /**
//     * 根据时间区间求天数
//     */
//    public static int getDayCountByRange(String startDay, String endDay) {
//        SimpleDateFormat sDay = new SimpleDateFormat("yyyy-MM-dd");
//        /* 如果是同一天 */
//        if (startDay.equals(endDay)) {
//            return 1;
//        } else {
//            int days = 0;
//            try {
//                days = (int) ((sDay.parse(endDay).getTime() - sDay.parse(startDay).getTime()) / (24 * 3600 * 1000) + 1);
//            } catch (ParseException e) {
//                e.printStackTrace();
//            }
//            return days;
//        }
//    }
//
//    /**
//     * 根据时间区间求天数组
//     */
//    public static String[] getDays(String startDay, String endDay) {
//        SimpleDateFormat sDay = new SimpleDateFormat("yyyy-MM-dd");
//        String days[] = new String[getDayCountByRange(startDay, endDay)];
//
//        /* 是否只有一天 */
//        int length = days.length;
//        if (length == 1) {
//            days[0] = startDay;
//        } else {
//            days[0] = startDay;
//            for (int i = 1; i < length - 1; i++) {
//                try {
//                    days[i] = sDay.format(new Date(sDay.parse(startDay).getTime() + i * 24 * 3600 * 1000L));
//                } catch (ParseException e) {
//                    e.printStackTrace();
//                }
//            }
//            days[length - 1] = endDay;
//        }
//
//        return days;
//    }
//
//    /**
//     * 计算两个日期相差天数 用第一个日期减去第二个。如果after日期小于before日期，则返回负数
//     *
//     * @param beforeStr 作为减数
//     * @param afterStr  作为被减数
//     * @return 两个日期相差天数
//     */
//    public static long diffDays(String afterStr, String beforeStr) {
//        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
//        try {
//            Date after = sdf.parse(afterStr);
//            Date before = sdf.parse(beforeStr);
//            return (after.getTime() - before.getTime()) / (24 * 60 * 60 * 1000);
//        } catch (ParseException e) {
//            throw new RuntimeException(e + "日期  " + afterStr);
//        }
//    }
//
//    /**
//     * 判断是否在指定时间一个小时前到达
//     */
//    @SuppressWarnings("deprecation")
//    public static boolean inCheckPointTime(String dateTime, long time) {
//        SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        long oneHour = 1 * 3600 * 1000;
//        try {
//            Date d = s.parse(dateTime);
//            long checkTime = d.getHours() * 3600 * 1000 + d.getMinutes() * 60 * 1000 + d.getSeconds() * 1000;
//            long timeRange = time - checkTime;
//            if (timeRange >= 0 && timeRange <= oneHour) {
//                return true;
//            }
//        } catch (ParseException e) {
//            e.printStackTrace();
//        }
//        return false;
//    }
//
//    /**
//     * 指定日期加月份
//     */
//    public static Date addMonth(Date dateTime, int months) {
//        Calendar calender = Calendar.getInstance();
//        calender.setTime(dateTime);
//        calender.add(Calendar.MONTH, months);
//
//        return calender.getTime();
//    }
//
//
//    /**
//     * 为指定日期增加相应的天数或月数
//     *
//     * @param dateStr 基准日期
//     * @param amount  增加的数
//     * @param field   增加的单位，年，月，日，分钟，小,Calendar类的常量
//     * @return 增加以后的日
//     */
//    public static String add(String dateStr, int amount, int field) {
//        Date date = StringToDateTime(dateStr);
//        Calendar calendar = Calendar.getInstance();
//
//        calendar.setTime(date);
//        calendar.add(field, amount);
//
//        return DateTimeToString(calendar.getTime());
//    }
//
//    /**
//     * 取得当前日期以后若干天的日期。如果要得到以前的日期，参数用负数，例如要得到上星期同一天的日期，参数则-7
//     *
//     * @param days 增加的日期数
//     * @return 增加以后的日
//     */
//    public static String addDays(int days) {
//        return add(getNowTime(), days, Calendar.DATE);
//    }
//
//
//    /**
//     * 取得指定日期以后若干天的日期。如果要得到以前的日期，参数用负数
//     *
//     * @param dateStr 基准日期
//     * @param days    增加的日期数
//     * @return 增加以后的日
//     */
//    public static String addDays(String dateStr, int days) {
//        return add(dateStr, days, Calendar.DATE);
//    }
//
//
//    /**
//     * 加一年
//     *
//     * @author: saiuna
//     * @Date: 2021/1/19  15:04
//     */
//    public static String addYear(String dateStr, int years) {
//        return add(dateStr, years, Calendar.YEAR);
//    }
//
//    /**
//     * 获取指定日期的若干小时后的日期
//     */
//    public static String addHours(String dateStr, int hours) {
//        return add(dateStr, hours, Calendar.HOUR);
//    }
//
//    /**
//     * 获取下一年的日期
//     */
//    public static String getNextYear() {
//        SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        Calendar calender = Calendar.getInstance();
//        calender.add(Calendar.YEAR, 1);
//
//        return s.format(calender.getTime());
//    }
//
//    /**
//     * 获取下一年的日期，参考当前时间
//     */
//    public static String getNextYear(String baseTime) {
//        SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        SimpleDateFormat syymmdd = new SimpleDateFormat("yyyy-MM-dd");
//        /**判断平台时间是大于当前时间还是小于当前时间*/
//        Date dateNow = new Date();
//        try {
//            Date dateBase = syymmdd.parse(baseTime);
//            if (dateNow.before(dateBase)) {
//                Calendar calender = Calendar.getInstance();
//                calender.setTime(dateBase);
//                calender.add(Calendar.YEAR, 1);
//
//                return s.format(calender.getTime());
//            } else {
//                Calendar calender = Calendar.getInstance();
//                calender.setTime(dateNow);
//                calender.add(Calendar.YEAR, 1);
//
//                return s.format(calender.getTime());
//            }
//
//        } catch (ParseException e) {
//            e.printStackTrace();
//        }
//
//        return null;
//    }
//
//    /**
//     * 获取两个时间的月份差
//     */
//    public static int getMonths(String startDay, String endDay) {
//        Date startDate = StringToDateTime(startDay);
//        Calendar startCalender = Calendar.getInstance();
//        startCalender.setTime(startDate);
//        int startMonths = startCalender.get(Calendar.YEAR) * 12 + startCalender.get(Calendar.MONTH) + 1;
//
//        Date endDate = StringToDateTime(endDay);
//        Calendar endCalender = Calendar.getInstance();
//        endCalender.setTime(endDate);
//        int endMonths = endCalender.get(Calendar.YEAR) * 12 + endCalender.get(Calendar.MONTH) + 1;
//
//        return endMonths - startMonths;
//    }
//
//    /**
//     * 获取某时间的几天前的日期
//     */
//    public static String getDaysAgo(int past, String date) {
//        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
//        try {
//            Date dayTime = sdf.parse(date);
//            Calendar calendar = Calendar.getInstance();
//            calendar.setTime(dayTime);
//            calendar.set(Calendar.DATE, calendar.get(Calendar.DATE) - past);
//            Date today = calendar.getTime();
//            String result = sdf.format(today);
//            return result;
//        } catch (ParseException e) {
//            throw new RuntimeException(e);
//
//        }
//    }
//
//    /**
//     * 获取一周前的日期
//     */
//    public static String getAWeedAgo() {
//        SimpleDateFormat sDay = new SimpleDateFormat("yyyy-MM-dd");
//        return sDay.format(new Date(System.currentTimeMillis() - 7 * 24 * 3600 * 1000));
//    }
//
//    /**
//     * 获取一个月前的日期
//     */
//    @SuppressWarnings("static-access")
//    public static String getAMonthAgo() {
//        SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        Date dNow = new Date(); //当前时间
//        Date dBefore = new Date();
//        Calendar calendar = Calendar.getInstance(); //得到日历
//        calendar.setTime(dNow);//把当前时间赋给日历
//        calendar.add(calendar.MONTH, -1); //设置为前1月
//        dBefore = calendar.getTime(); //得到前1月的时间
//
//        return s.format(dBefore);
//    }
//
//
//    /**
//     * 获取二个月前的日期
//     */
//    @SuppressWarnings("static-access")
//    public static String get2MonthAgo() {
//        SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        Date dNow = new Date(); //当前时间
//        Date dBefore = new Date();
//        Calendar calendar = Calendar.getInstance(); //得到日历
//        calendar.setTime(dNow);//把当前时间赋给日历
//        calendar.add(calendar.MONTH, -2); //设置为前3月
//        dBefore = calendar.getTime(); //得到前3月的时间
//
//        return s.format(dBefore);
//    }
//
//    /**
//     * 获取N个月前的日期
//     */
//    @SuppressWarnings("static-access")
//    public static String getMonthsAgo(int interval) {
//        SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        Date dNow = new Date(); //当前时间
////		Date dBefore = new Date();
//        Calendar calendar = Calendar.getInstance(); //得到日历
//        calendar.setTime(dNow);//把当前时间赋给日历
//        calendar.add(calendar.MONTH, -interval); //设置为前3月
//        Date dBefore = calendar.getTime(); //得到前3月的时间
//
//        return s.format(dBefore);
//    }
//
//    /**
//     * 获取和当前的小时差
//     */
//    public static Integer getHour(String startTime) {
//        SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        try {
//            Date date1 = s.parse(startTime);
//            Date date2 = new Date();
//
//            Long time1 = date1.getTime();
//            Long time2 = date2.getTime();
//
//            Long time = time2 - time1;
//
//            Integer baseHour = (int) (time / (60 * 60 * 1000));
//
//            if (time % (60 * 60 * 1000) > 0) {
//                baseHour++;
//            }
//
//            return baseHour;
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        return 0;
//    }
//
//    /**
//     * 获取和当前的小时差
//     */
//    public static String getSecondBefore(String dateTime, Integer seconds) {
//        return getSecondBefore(new SimpleDateFormat(GENERAL_FORMAT), dateTime, seconds);
//    }
//
//    /***
//     * 获取和当前的小时差
//     * @param dateTime 日期
//     * @param seconds 秒
//     * @return
//     */
//    public static String getSecondBefore(SimpleDateFormat s, String dateTime, Integer seconds) {
//        try {
//            Date date = s.parse(dateTime);
//            return s.format(new Date(date.getTime() - seconds * 1000));
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        return null;
//    }
//
//
//    /**
//     * 获取两个时间小时差
//     */
//    public static Integer getHours(String startTime, String endTime) {
//        SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        try {
//            Date date1 = s.parse(startTime);
//            Date date2 = s.parse(endTime);
//
//            Long time1 = date1.getTime();
//            Long time2 = date2.getTime();
//
//            Long time = time2 - time1;
//
//            Integer baseHour = (int) (time / (60 * 60 * 1000));
//
//            if (time % (60 * 60 * 1000) > 0) {
//                baseHour++;
//            }
//
//            return baseHour;
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        return 0;
//    }
//
//    /**
//     * 两个日期相差多少秒
//     *
//     * @param startTime
//     * @param endTime
//     * @return
//     */
//    public static int getSeconds(String startTime, String endTime) {
//        Date staDate = parseDate(startTime, "yyyy-MM-dd HH:mm:ss");
//        Date endDate = parseDate(endTime, "yyyy-MM-dd HH:mm:ss");
//        return getTimeDelta(staDate, endDate);
//    }
//
//    /**
//     * 两个日期相差多少秒
//     *
//     * @param staDate
//     * @param enDate
//     * @return
//     */
//    public static int getTimeDelta(Date staDate, Date enDate) {
//        long timeDelta = (staDate.getTime() - enDate.getTime()) / 1000;//单位是秒
////		int secondsDelta=timeDelta>0?(int)timeDelta:(int)Math.abs(timeDelta);
//        return (int) Math.abs(timeDelta);
//    }
//
//    public static Date parseDate(String date, String dateformatter) {
//        SimpleDateFormat sdf = new SimpleDateFormat(dateformatter);
//        try {
//            return sdf.parse(date);
//        } catch (ParseException e) {
//            e.printStackTrace();
//        }
//        return null;
//    }
//
//    /**
//     * 获取当前GMT时间
//     */
//    public static String getUTCNowTime(Long time) {
//        TimeZone gmtTime = TimeZone.getTimeZone("GMT");
//        Date date = new Date(time);
//        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        format.setTimeZone(gmtTime);
//        return format.format(date);
//    }
//
//    /**
//     * 获取当前GMT时间
//     */
//    public static String getUTCNowTime(SimpleDateFormat format, Long time) {
//        Date date = new Date(time);
//        return format.format(date);
//    }
//
//    /**
//     * 获取当前GMT时间
//     */
//    public static String getUTCNowTime(String pattern) {
//        if (StringUtil.isBlank(pattern)) {
//            pattern = GENERAL_FORMAT;
//        }
//        TimeZone gmtTime = TimeZone.getTimeZone("GMT");
//        Date date = new Date();
//        SimpleDateFormat format = new SimpleDateFormat(pattern);
//        format.setTimeZone(gmtTime);
//        return format.format(date);
//    }
//
//    /**
//     * 获取当前GMT时间
//     */
//    public static String getUTCNowTime() {
//        TimeZone gmtTime = TimeZone.getTimeZone("GMT");
//        Date date = new Date();
//        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        format.setTimeZone(gmtTime);
//        return format.format(date);
//    }
//
//    /**
//     * 获取当前客户段的时间
//     */
//    public static String getLocalNowTime(Integer timeZoneSecond) {
//        String utcNowTime = getUTCNowTime();
//        return converUtC0ToLoaclTime(utcNowTime, timeZoneSecond);
//    }
//
//    /**
//     * 获取当天0点的GMT时间
//     */
//    public static String getLocalZeroTime(Integer timeZoneSecond) {
//        String utcNowTime = getUTCNowTime();
//        //得到客户本地时间
//        String localNowTime = converUtC0ToLoaclTime(utcNowTime, timeZoneSecond);
//        return convertLocalTimeToUTC0(localNowTime.substring(0, 10) + " 00:00:00", timeZoneSecond);
//    }
//
//    /**
//     * 客户本地时间转UTC0时间
//     */
//    public static String convertLocalTimeToUTC0(String dateTime, Integer timeZoneSecond) {
//        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        try {
//            Long time = format.parse(dateTime).getTime() - timeZoneSecond * 1000;
//            return format.format(new Date(time));
//        } catch (ParseException e) {
//            e.printStackTrace();
//        }
//        return dateTime;
//    }
//
//    /**
//     * UTC0时间转换为客户本地时间
//     */
//    public static String converUtC0ToLoaclTime(String dateTime, Integer timeZoneSecond) {
//        return converUtC0ToLoaclTime(null, dateTime, timeZoneSecond);
//    }
//
//    /**
//     * UTC0时间转换为客户本地时间
//     */
//    public static String converUtC0ToLoaclTime(SimpleDateFormat format, String dateTime, Integer timeZoneSecond) {
//        if (format == null) {
//            format = new SimpleDateFormat(GENERAL_FORMAT);
//        }
//        try {
//            Long time = format.parse(dateTime).getTime() + timeZoneSecond * 1000;
//            return format.format(new Date(time));
//        } catch (ParseException e) {
//            e.printStackTrace();
//        }
//
//        return dateTime;
//    }
//
//    /**
//     * 获取两个日期之间的日期
//     *
//     * @param start 开始日期
//     * @param end   结束日期
//     * @return 日期集合
//     */
//    public static List<String> getBetweenDates(String start, String end) {
//        List<String> result = new ArrayList<>();
//        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
//        Calendar tempStart = Calendar.getInstance();
//        Calendar tempEnd = Calendar.getInstance();
//        try {
//            tempStart.setTime(sdf.parse(start));
//            tempEnd.setTime(sdf.parse(end));
//            while (tempStart.compareTo(tempEnd) <= 0) {
//                result.add(sdf.format(tempStart.getTime()));
//                tempStart.add(Calendar.DATE, 1);
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return result;
//    }
//
//    /**
//     * 获取两个日期之间的所有月份 (年月)
//     *
//     * @param startTime
//     * @param endTime
//     * @return：YYYY-MM
//     */
//    public static List<String> getMonthBetweenDate(String startTime, String endTime) {
//        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
//        // 声明保存日期集合
//        List<String> list = new ArrayList<String>();
//        try {
//            // 转化成日期类型
//            Date startDate = sdf.parse(startTime);
//            Date endDate = sdf.parse(endTime);
//
//            //用Calendar 进行日期比较判断
//            Calendar calendar = Calendar.getInstance();
//            while (startDate.getTime() <= endDate.getTime()) {
//                // 把日期添加到集合
//                list.add(sdf.format(startDate));
//                // 设置日期
//                calendar.setTime(startDate);
//                //把日期增加一天
//                calendar.add(Calendar.MONTH, 1);
//                // 获取增加后的日期
//                startDate = calendar.getTime();
//            }
//        } catch (ParseException e) {
//            e.printStackTrace();
//        }
//        return list;
//    }
//
//    /**
//     * 获取两个日期之间的所有整点小时段 (yyyy-MM-dd hh:00:00)
//     */
//    public static List<String> getTimeBetweenDateTime(String start, String end) {
//        SimpleDateFormat sdf = new SimpleDateFormat(GENERAL_FORMAT);
//        List<String> list = new ArrayList<>();
//        try {
//            // 转化成日期类型
//            Date startDate = sdf.parse(start);
//            Date endDate = sdf.parse(end);
//            // 获取小时
//            int timeFromStart = Integer.parseInt(start.substring(11, 13));
//            int timeFromEnd = Integer.parseInt(end.substring(11, 13));
//
//            Calendar tempStart = Calendar.getInstance();
//            Calendar tempEnd = Calendar.getInstance();
//
//            tempStart.setTime(startDate);
//            tempStart.set(Calendar.HOUR_OF_DAY, timeFromStart);
//            tempEnd.setTime(endDate);
//            tempEnd.set(Calendar.HOUR_OF_DAY, timeFromEnd);
//            // 比较开始时间和结束时间
//            while (tempStart.getTime().compareTo(tempEnd.getTime()) <= 0) {
//                // 把日期添加到集合
//                tempStart.set(Calendar.MINUTE, 0);
//                tempStart.set(Calendar.SECOND, 0);
//                tempStart.set(Calendar.MILLISECOND, 0);
//                list.add(sdf.format(tempStart.getTime()));
//                // 增加一小时
//                tempStart.add(Calendar.HOUR_OF_DAY, 1);
//            }
//        } catch (ParseException e) {
//            e.printStackTrace();
//        }
//        return list;
//    }
//
//    /**
//     * 获取两个日期之间的天
//     *
//     * @param start 开始日期
//     * @param end   结束日期
//     * @return 日期集合
//     */
//    public static List<String> getBetweenDays(String start, String end) {
//        SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        List<String> result = new ArrayList<String>();
//
//        try {
//            /**开始日期*/
//            Calendar tempStart = Calendar.getInstance();
//            tempStart.setTime(s.parse(start));
//            /**结束日期*/
//            Calendar tempEnd = Calendar.getInstance();
//            tempEnd.setTime(s.parse(end));
//
//            while (tempStart.before(tempEnd)) {
//                result.add(String.valueOf(tempStart.get(GregorianCalendar.DAY_OF_MONTH)));
//                tempStart.add(Calendar.DAY_OF_YEAR, 1);
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return result;
//    }
//
//
//    /**
//     * 日期转字符串
//     */
//    public static Boolean isExpired(String dateTime) {
//        SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        Date now = new Date();
//        Date date = new Date();
//        try {
//            date = s.parse(dateTime);
//        } catch (ParseException e) {
//            log.error("时间转换出错", e);
//        }
//        return date.before(now);
//    }
//
//    public static Boolean isValidDate(String dateTime) {
//        boolean convertSuccess = true;
//        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        try {
//            // 设置lenient为false. 否则SimpleDateFormat会比较宽松地验证日期，比如2007/02/29会被接受，并转换成2007/03/01
//            format.setLenient(false);
//            format.parse(dateTime);
//        } catch (ParseException e) {
//            convertSuccess = false;
//        }
//        return convertSuccess;
//    }
//
//    public static Boolean isValidDate(String dateTime, String formatStr) {
//        boolean convertSuccess = true;
//        SimpleDateFormat format = new SimpleDateFormat(formatStr);
//        try {
//            // 设置lenient为false. 否则SimpleDateFormat会比较宽松地验证日期，比如2007/02/29会被接受，并转换成2007/03/01
//            format.setLenient(false);
//            format.parse(dateTime);
//        } catch (ParseException e) {
//            convertSuccess = false;
//        }
//        return convertSuccess;
//    }
//
//    /**
//     * 比较两个时间字符串大小
//     *
//     * @param DATE1
//     * @param DATE2
//     * @return Boolean return true if DATE2 > DATE1 , but false
//     */
//    public static Boolean compare_date(String DATE1, String DATE2) {
//        return compare_date(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"), DATE1, DATE2);
//    }
//
//    /**
//     * 比较两个时间字符串大小等于
//     *
//     * @param DATE1
//     * @param DATE2
//     * @return Boolean return true if DATE2 >= DATE1 , but false
//     */
//    public static Boolean compare_date2(String DATE1, String DATE2) {
//        return compare_date2(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"), DATE1, DATE2);
//    }
//
//    /**
//     * 比较两个时间字符串大小
//     *
//     * @param DATE1
//     * @param DATE2
//     * @return return true if DATE2 > DATE1 , but false
//     */
//    public static Boolean compare_date(SimpleDateFormat sdf, String DATE1, String DATE2) {
//        if (sdf == null) {
//            sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        }
//        try {
//            Date dt1 = sdf.parse(DATE1);
//            Date dt2 = sdf.parse(DATE2);
//            return dt1.getTime() < dt2.getTime();
//        } catch (Exception exception) {
//            exception.printStackTrace();
//        }
//        return true;
//    }
//
//    /**
//     * 比较两个时间字符串大小等于
//     *
//     * @param DATE1
//     * @param DATE2
//     * @return return true if DATE2 >= DATE1 , but false
//     */
//    public static Boolean compare_date2(SimpleDateFormat sdf, String DATE1, String DATE2) {
//        if (sdf == null) {
//            sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        }
//        try {
//            Date dt1 = sdf.parse(DATE1);
//            Date dt2 = sdf.parse(DATE2);
//            return dt1.getTime() <= dt2.getTime();
//        } catch (Exception exception) {
//            exception.printStackTrace();
//        }
//        return true;
//    }
//
//
//    public static String getDistanceTimes(String str1, String str2, String lang) {
//        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        Date startDate;
//        Date enDate;
//        long day = 0;
//        long hour = 0;
//        long min = 0;
//        long sec = 0;
//        try {
//            startDate = df.parse(str1);
//            enDate = df.parse(str2);
//            long time1 = startDate.getTime();
//            long time2 = enDate.getTime();
//            long diff;
//            if (time1 < time2) {
//                diff = time2 - time1;
//            } else {
//                diff = time1 - time2;
//            }
//            day = diff / (24 * 60 * 60 * 1000);
//            hour = (diff / (60 * 60 * 1000) - day * 24);
//            min = ((diff / (60 * 1000)) - day * 24 * 60 - hour * 60);
//            sec = (diff / 1000 - day * 24 * 60 * 60 - hour * 60 * 60 - min * 60);
//        } catch (ParseException e) {
//            e.printStackTrace();
//        }
//        if (lang.contains("CN")) {
//            return day + "" + "天" + hour + "" + "时" + min + "" + "分" + sec + "" + "秒";
//        } else if (lang.contains("HK") || lang.contains("TW")) {
//            return day + "" + "天" + hour + "" + "時" + min + "" + "分" + sec + "" + "秒";
//        } else {
//            return day + "" + "days" + hour + "" + "hours" + min + "" + "minutes" + sec + "" + "seconds";
//        }
//    }
//
//    /**
//     * 获取时间戳
//     *
//     * @author: saiuna
//     * @Date: 2020/9/18  14:37
//     */
//    public static Long StringToNumber(String dataTime) {
//        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        sdf.setTimeZone(TimeZone.getTimeZone("GMT"));
//        try {
//            return sdf.parse(dataTime).getTime();
//        } catch (ParseException e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//    /**
//     * 时间戳转日期
//     *
//     * @author: saiuna
//     * @Date: 2020/9/18  14:37
//     */
//    public static String NumberToString(long dataTime) {
//        try {
//            //当前时间毫秒的时间戳转换为日期
//            Date millisecondDate = new Date(dataTime);
//            //格式化时间
//            SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//            String millisecondStrings = formatter.format(millisecondDate);
//            return millisecondStrings;
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//
//    /**
//     * 获取时间戳
//     *
//     * @author: saiuna
//     * @Date: 2020/9/18  14:37
//     */
//    public static String StringToNumber(SimpleDateFormat sdf, String dataTime) {
//        try {
//            return sdf.parse(dataTime).getTime() + "";
//        } catch (ParseException e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//    /**
//     * 时分秒转秒数
//     */
//    public static int hmsStrToSeconds(String hms) {
//        String[] my = hms.split(":");
//        int hour = Integer.parseInt(my[0]);
//        int min = Integer.parseInt(my[1]);
//        int sec = Integer.parseInt(my[2]);
//        return hour * 3600 + min * 60 + sec;
//    }
//
//
//    /**
//     * 获取GMT 的SimpleDateFormat 实例
//     *
//     * @author: saiuna
//     * @Date: 2020/9/18  15:00
//     */
//    public static SimpleDateFormat getUTC0SimpleDateFormat() {
//        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        sdf.setTimeZone(TimeZone.getTimeZone("GMT"));
//        return sdf;
//    }
//
//    /**
//     * 获取日期与当前日期的天数差
//     *
//     * @author: saiuna
//     * @Date: 2020/11/17  14:27
//     */
//    public static long diffDaysByMinDay(SimpleDateFormat sdf, Date nowTime, String serviceTime) {
//        try {
//            Date after = sdf.parse(serviceTime);
//            return (after.getTime() - nowTime.getTime()) / (24 * 60 * 60 * 1000) + 1;
//        } catch (ParseException e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//
//    /**
//     * 获取最小日期与当前日期的天数差
//     *
//     * @author: saiuna
//     * @Date: 2020/11/17  14:27
//     */
//    public static long diffDaysByMinDay(String serviceTime) {
//        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
//        Date nowTime = new Date();
//        try {
//            Date after = sdf.parse(serviceTime);
//            return (after.getTime() - nowTime.getTime()) / (24 * 60 * 60 * 1000) + 1;
//        } catch (ParseException e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//    public static String getFormatTime(String pattern) {
//        if (pattern == null) {
//            pattern = GENERAL_FORMAT;
//        }
//        SimpleDateFormat s = new SimpleDateFormat(pattern);
//        return s.format(new Date());
//    }
//
//
//    public static String dateTimeStringToUTC(String localTime) throws ParseException {
//        Date date = null;
//        SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//        date = s.parse(localTime);
//        Calendar calendar = Calendar.getInstance();
//        calendar.setTime(date);
//        calendar.set(Calendar.HOUR, calendar.get(Calendar.HOUR) - 8);
//        return s.format(calendar.getTime());
//    }
//
//    /**
//     * @return 当前时间 + （firstTime -  SecondTime）
//     * @author: saiuna
//     * @Date: 2021/1/12  17:35
//     */
//    public static String addDiffTime(String firstTime, String SecondTime) {
//        return addDiffTime(null, firstTime, SecondTime);
//    }
//
//    /**
//     * @return 当前时间 + （firstTime -  SecondTime）, return null if firstTime or secondTime is null
//     * @author: saiuna
//     * @Date: 2021/1/12  17:35
//     */
//    public static String addDiffTime(SimpleDateFormat sdf, String firstTime, String secondTime) {
//        if (StringUtil.isBlank(firstTime) || StringUtil.isBlank(secondTime)) {
//            return null;
//        }
//        if (sdf == null) {
//            sdf = new SimpleDateFormat(GENERAL_FORMAT);
//        }
//        try {
//            Date first = sdf.parse(firstTime);
//            Date second = sdf.parse(secondTime);
//            long newTime = new Date().getTime() + (second.getTime() - first.getTime());
//            return sdf.format(newTime);
//        } catch (ParseException e) {
//            log.info("时间转换异常---firstTime == {}， secondTime == {}", firstTime, secondTime);
//        }
//        return null;
//    }
//
//    /**
//     * 获取本地时区对应的UTC时间
//     *
//     * @author: saiuna
//     * @Date: 2021/1/20  10:56
//     */
//    public static String getUTCTimeByTimeZone(Integer timeZoneOffset) {
//        return getUTCTimeByTimeZone(null, timeZoneOffset, null);
//    }
//
//    /**
//     * 将指定时区的日期转换为UTC时间
//     *
//     * @param timeZoneOffset 单位为秒
//     * @author: saiuna
//     * @Date: 2021/1/13  15:00
//     */
//    public static String getUTCTimeByTimeZone(Integer timeZoneOffset, String dateStr) {
//        return getUTCTimeByTimeZone(null, timeZoneOffset, dateStr);
//    }
//
//    public static String getUTCTimeByTimeZone(SimpleDateFormat sdf, Integer timeZoneOffset, String dateStr) {
//        if (sdf == null) {
//            sdf = new SimpleDateFormat(GENERAL_FORMAT);
//        }
//        Integer zone = (timeZoneOffset * -1) / 3600;
//        Date date = StringUtil.isBlank(dateStr) ? new Date() : StringToDateTime(dateStr);
//        Calendar calendar = GregorianCalendar.getInstance();
//        calendar.setTime(date);
//        calendar.add(Calendar.HOUR, zone);
//        return sdf.format(calendar.getTime());
//    }
//
//    /**
//     * 根据 timeZoneSecond 获取对应时区的当前时间
//     *
//     * @param timeZoneOffset 秒
//     * @return
//     */
//    public static Date getDateLocalTimeByTimeZone(Integer timeZoneOffset) {
//        return getDateLocalTimeByTimeZone(timeZoneOffset, 0, -1);
//    }
//
//    /**
//     * @param timeZoneOffset 时区
//     * @param amount         增加的数
//     * @param field          增加的单位，年，月，日，分钟，小,Calendar类的常量
//     * @author: saiuna
//     * @Date: 2021/1/13  13:59
//     */
//    public static Date getDateLocalTimeByTimeZone(Integer timeZoneOffset, int amount, int field) {
//
//        int newTime = timeZoneOffset * 1000;
//        String[] ids = TimeZone.getAvailableIDs(newTime);
//        TimeZone timeZone = ids.length == 0 ? TimeZone.getDefault() : new SimpleTimeZone(newTime, ids[0]);
//        Calendar cal = GregorianCalendar.getInstance(timeZone);
//        if (field != -1 && amount > 0) {
//            cal.add(field, amount);
//        }
//        return cal.getTime();
//    }
//
//
//    /**
//     * 获取指定天数的23：59：59分
//     *
//     * @author: saiuna
//     * @Date: 2021/1/28  15:29
//     */
//    public static String addAndInitLastTime(int amount, int field) {
//        Calendar calendar = Calendar.getInstance();
//        calendar.setTime(new Date());
//        if (amount != 0) {
//            calendar.add(field, amount);
//        }
//        calendar.set(Calendar.HOUR, 23);
//        calendar.set(Calendar.MINUTE, 59);
//        calendar.set(Calendar.SECOND, 59);
//        return DateTimeToString(calendar.getTime());
//    }
//
//    public static String addAndInitLastTime(String dateStr, int amount, int field) {
//        Date date = StringToDateTime(dateStr);
//        Calendar calendar = Calendar.getInstance();
//
//        calendar.setTime(date);
//        if (amount != 0) {
//            calendar.add(field, amount);
//        }
//        calendar.set(Calendar.HOUR_OF_DAY, 23);
//        calendar.set(Calendar.MINUTE, 59);
//        calendar.set(Calendar.SECOND, 59);
//        return DateTimeToString(calendar.getTime());
//    }
//
//    public static Date addAndInitLastTimeDate(String dateStr, int amount, int field) {
//        Date date = StringToDateTime(dateStr);
//        Calendar calendar = Calendar.getInstance();
//
//        calendar.setTime(date);
//        if (amount != 0) {
//            calendar.add(field, amount);
//        }
//        calendar.set(Calendar.HOUR_OF_DAY, 23);
//        calendar.set(Calendar.MINUTE, 59);
//        calendar.set(Calendar.SECOND, 59);
//        return calendar.getTime();
//    }
//
//    public static String addAndInitFirstime(String dateStr, int amount, int field) {
//        Date date = StringToDateTime(dateStr);
//        Calendar calendar = Calendar.getInstance();
//
//        calendar.setTime(date);
//        if (amount != 0) {
//            calendar.add(field, amount);
//        }
//        calendar.set(Calendar.HOUR_OF_DAY, 00);
//        calendar.set(Calendar.MINUTE, 00);
//        calendar.set(Calendar.SECOND, 00);
//        return DateTimeToString(calendar.getTime());
//    }
//
//    /**
//     * 是否相差一小时， return true if  greater one hour
//     *
//     * @author: saiuna
//     * @Date: 2021/1/28  15:41
//     */
//    public static boolean checkIsGreaterOneHour(String startTime, String endTime) {
//
//        long nd = 1000 * 24 * 60 * 60;
//        long nh = 1000 * 60 * 60;
////		long nm = 1000 * 60;
//        // long ns = 1000;
//        // 获得两个时间的毫秒时间差异
//        Date start = StringToDateTime(startTime);
//        Date end = StringToDateTime(endTime);
//
//        long diff = end.getTime() - start.getTime();
//        // 计算差多少天
//        if (diff / nd > 0) {
//            return true;
//        }
//        // 计算差多少小时
//        long hour = diff % nd / nh;
//        if (hour > 0) {
//            return true;
//        }
//
//        return false;
//    }
//
//
//    /**
//     * 比较第一个日期是否小于第二个日期
//     *
//     * @return true-小于;false-大于
//     * @author saiuna
//     * @Date: 2021/3/4  11:10
//     */
//    public static boolean localDateIsBefore(LocalDate firstDate, LocalDate secondDate) {
//        return firstDate.isBefore(secondDate);
//    }
//
//    /**
//     * 比较第一个日期是否小于第二个日期- 严格按照格式 "yyyy-MM-dd"
//     *
//     * @return true if this date is before the specified date, attention: false if params is isbank
//     * @author saiuna
//     * @Date: 2021/3/4  11:10
//     */
//    public static boolean localDateIsBefore(String firstDate, String secondDate) {
//        if (StringUtil.isBlank(firstDate) || StringUtil.isBlank(secondDate)) {
//            return false;
//        }
//        return localDateIsBefore(LocalDate.parse(firstDate), LocalDate.parse(secondDate));
//    }
//
//    /**
//     * 计算secondDate 与 firstDate 的天数差 - 严格按照格式 "yyyy-MM-dd"
//     *
//     * @param isSubstring 是否切割为yyyy-MM-dd
//     * @author saiuna
//     * @Date: 2021/3/4  11:10
//     */
//    public static long diffLocalDate(String firstDate, String secondDate, boolean isSubstring) {
//        if (isSubstring) {
//            firstDate = firstDate.substring(0, 10);
//            secondDate = secondDate.substring(0, 10);
//        }
//        return LocalDate.parse(secondDate).toEpochDay() - LocalDate.parse(firstDate).toEpochDay();
//    }
//
////	}
//
//
//    /**
//     * 计算secondDate 与 firstDate 的天数差 - 严格按照格式 "yyyy-MM-dd"
//     * <br/> 默认获取前10位
//     *
//     * @author saiuna
//     * @Date: 2021/3/4  11:10
//     */
//    public static long diffLocalDate(String firstDate, String secondDate) {
//        return diffLocalDate(firstDate, secondDate, true);
//    }
//
//    public static String timestampToStDate(SimpleDateFormat sdf, Long timestamp) {
//        return sdf.format(new Date(timestamp));
//    }
//
//    public static String timestampToStDate(String format, Long timestamp) {
//        SimpleDateFormat sdf = new SimpleDateFormat(format);
//        return sdf.format(new Date(timestamp));
//    }
//
//    /**
//     * 获取两个时间之间的所有月份，并以"yyyy-MM"的格式展现出来
//     */
//    public static List<String> getMonthBetween(String minDate, String maxDate) throws Exception {
//        ArrayList<String> result = new ArrayList<String>();
//        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");//格式化为年月
//
//        Calendar min = Calendar.getInstance();
//        Calendar max = Calendar.getInstance();
//
//        min.setTime(sdf.parse(minDate));
//        min.set(min.get(Calendar.YEAR), min.get(Calendar.MONTH), 1);
//
//        max.setTime(sdf.parse(maxDate));
//        max.set(max.get(Calendar.YEAR), max.get(Calendar.MONTH), 2);
//
//        Calendar curr = min;
//        while (curr.before(max)) {
//            result.add(sdf.format(curr.getTime()));
//            curr.add(Calendar.MONTH, 1);
//        }
//
//        return result;
//    }
//
//    public static String UTCToCST(String UTCStr, String sourceFormat, String targetFormat) {
//        Date date = null;
//        SimpleDateFormat sdf = new SimpleDateFormat(sourceFormat);
//        try {
//            date = sdf.parse(UTCStr);
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//
//        Calendar calendar = Calendar.getInstance();
//        calendar.setTime(date);
//        calendar.set(Calendar.HOUR, calendar.get(Calendar.HOUR) + 8);
//        //calendar.getTime() 返回的是Date类型，也可以使用calendar.getTimeInMillis()获取时间戳
//        SimpleDateFormat targetSdf = new SimpleDateFormat(targetFormat);
//        return targetSdf.format(calendar.getTime());
//    }
//
//
//    /**
//     * 获取startTime-endTime之间的所有日期，格式yyyy-MM-dd
//     *
//     * @param startTime 开始时间
//     * @param endTime   结束时间
//     * @return List<String>
//     * @throws ParseException String转Date格式有误
//     * @date 2022/01/17
//     * @author Liuyadai
//     */
//    public static List<String> getDaysByTimeInterval(String startTime, String endTime) throws ParseException {
//        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
//        // 字符串转日期类型
//        Date startDay = format.parse(startTime);
//        Date endDay = format.parse(endTime);
//        // 初始化Calendar
//        Calendar calendar = Calendar.getInstance();
//        calendar.setTime(startDay);
//
//        List<String> daysList = new ArrayList<>();
//        Date tempTime = calendar.getTime();
//        while (tempTime.before(endDay)) {
//            daysList.add(format.format(tempTime));
//            calendar.add(Calendar.DAY_OF_MONTH, 1);
//            tempTime = calendar.getTime();
//        }
//        daysList.add(format.format(endDay));
//
//        return daysList;
//    }
//
//
//    /**
//     * 校验日期格式
//     *
//     * @param sDate  日期
//     * @param format 格式
//     */
//    public static boolean validIsDate(String sDate, String format) {
//        if (sDate == null) {
//            return false;
//        }
//        DateFormat formatter = new SimpleDateFormat(format);
//        try {
//            Date date = formatter.parse(sDate);
//            return sDate.equals(formatter.format(date));
//        } catch (Exception e) {
//            return false;
//        }
//    }
//
//    /**
//     * 获取时间所在月的第一天
//     */
//    public static Date getBeginOfMonth(String date) {
//        Calendar calendar = Calendar.getInstance();
//        calendar.set(Calendar.YEAR, Integer.parseInt(date.substring(0, 4)));
//        calendar.set(Calendar.MONTH, Integer.parseInt(date.substring(5, 7)));
//        calendar.set(Calendar.DAY_OF_MONTH, 1);
//        return calendar.getTime();
//    }
//
//
//    /**
//     * 获取dateTime所在月份的所有日期，格式为yyyy-MM-dd
//     * @param dateTime 目标日期(String or Date)，精确到天
//     * @return List<String>
//     * @throws ParseException String转Date格式有误
//     * @date 2022/01/17
//     * @author Liuyadai
//     */
//    public static List<String> getMonthDaysByDateTime(Object dateTime) throws ParseException {
//        if (dateTime == null) {
//            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
//        }
//
//        SimpleDateFormat toDateFormat = new SimpleDateFormat("yyyy-MM-dd");
//        SimpleDateFormat toStringFormat = new SimpleDateFormat("yyyy-MM");
//        List<String> monthDaysList = new ArrayList<>();
//        Date targetDate = null;
//        // 获取目标日期
//        if (dateTime instanceof Date) {
//            targetDate = (Date) dateTime;
//        } else {
//            targetDate = toDateFormat.parse(dateTime.toString());
//        }
//        // 获取目标月份天数
//        Calendar calendar = Calendar.getInstance();
//        calendar.setTime(targetDate);
//        int actualMaximum = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
//        // 获取年月yyyy-MM
//        String monthFormat = toStringFormat.format(targetDate);
//        // 循环拼接日期
//        for (int i = 1; i <= actualMaximum; i++) {
//            String dayFormat = monthFormat + String.format("-%02d", i);
//            monthDaysList.add(dayFormat);
//        }
//
//        return monthDaysList;
//    }
//
//
//
//    /**
//     * 校准时间，去除后缀的字母 IOS 会携带字母.....
//     * @param time 日期字符串
//     * @param pattern 日期格式-- defalut value (yyyy-MM-dd HH:mm:ss)
//     * @return 纠正侯的字符串日期
//     * @author: saiuna
//     * @Date: 2020/12/15  14:21
//     */
//    public static String getCorrectTime(String time, String pattern) {
//        boolean letter = ValidatorUtils.checkLetter(time);
//        if (letter) {
//            pattern = StringUtil.isBlank(pattern) ? GENERAL_FORMAT : pattern;
//            SimpleDateFormat sdf = new SimpleDateFormat(pattern);
//            try {
//                return sdf.format(sdf.parse(time));
//            } catch (ParseException e) {
//                throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
//            }
//        }
//        return time;
//    }
//
//
//    /**
//     * 校准时间 默认日期格式为： yyyy-MM-dd HH:mm:ss
//     * @author: saiuna
//     * @Date: 2020/12/15  14:21
//     */
//    public static String getCorrectTime(String time) {
//        return getCorrectTime(time, GENERAL_FORMAT);
//    }
//
//    /**获取当前GMT时间*/
//    public static String getNowTimeHour() {
//        Date date = new Date();
//        SimpleDateFormat format = new SimpleDateFormat("HH");
//        return format.format(date);
//    }
//
//    public static String getNowTimeyyyyMMddHHmmss() {
//        SimpleDateFormat s = new SimpleDateFormat("yyyyMMddHHmmss");
//        return s.format(new Date());
//    }
//
//    /**
//     * 添加分钟
//     * @author: saiuna
//     * @Date: 2020/11/24  18:30
//     */
//    public static String addMinutes(String dateStr, int minutes) {
//        return add(dateStr, minutes, Calendar.MINUTE);
//    }
//
//    public static SimpleDateFormat getUTCSimpleDateFormat(String pattern) {
//        TimeZone gmtTime = TimeZone.getTimeZone("GMT");
//        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
//        sdf.setTimeZone(gmtTime);
//        return sdf;
//    }
//
//    /**
//     * 返回相差的分总数(注意时区)
//     * @author: saiuna
//     * @Date: 2020/11/23  20:11
//     */
//    public static long diffMinute(SimpleDateFormat sdf, String nowTime, String compareTime) {
//        try {
//            Date time = sdf.parse(nowTime);
//            Date create = sdf.parse(compareTime);
//
//            long diff = time.getTime() - create.getTime();
//            if (diff > 0) {
//                return (time.getTime() - create.getTime()) / ( 60 * 1000);
//            } else {
//                return (create.getTime() - time.getTime()) / (60 * 1000);
//            }
//        } catch (ParseException e) {
//            throw new RuntimeException(e);
//        }
//    }
//
//    /**
//     * 将字符串格式时间转换为ftp命名格式：如 yyyy-MM-dd HH:mm:ss 转换为 yyyyMMddHHmmss
//     * @param time 原始时间
//     * @return name格式的时间
//     */
//    public static String toFtpName(String time) {
//        if (StringUtil.isBlank(time)) {
//            return "";
//        }
//        return time.replaceAll("-", "").replaceAll(":", "").replaceAll(" ", "");
//    }
//
//    /**
//     * 去掉日期中的毫秒值
//     */
//    public static String removeMillisecond(String date) {
//        if (StringUtil.isBlank(date)) {
//            return "";
//        }
//        return date.substring(0, GENERAL_FORMAT_LENGTH);
//    }
//
//    /**
//     * 验证传入的前两个开始时间和结束时间，是否在两个检索时间中间某段
//     * @param startTime 目标开始时间
//     * @param endTime 目标结束时间
//     * @param beginTime 检索时间段的开始
//     * @param stopTime 检索时间段的结束
//     * @return 是否在时间段内
//     */
//    public static boolean isBetweenDoubleTime(String startTime, String endTime, String beginTime, String stopTime) {
//        return compare_date2(startTime, endTime) &&
//                isBetweenTime(startTime, beginTime, stopTime) &&
//                isBetweenTime(endTime, beginTime, stopTime);
//    }
//
//    /**
//     * 判断目标时间是否在时间段内
//     * @param targetTime 目标时间
//     * @param beginTime 检索时间段的开始
//     * @param stopTime	检索时间段的结束
//     * @return 是否在时间段内
//     */
//    public static boolean isBetweenTime(String targetTime, String beginTime, String stopTime) {
//        return compare_date2(beginTime, targetTime) && compare_date2(targetTime, stopTime);
//    }
//}
