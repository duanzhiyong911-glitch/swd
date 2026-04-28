package com.swd.ljdw.commons.util;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import jodd.util.StringUtil;
import lombok.extern.slf4j.Slf4j;

import java.text.DateFormat;
import java.text.DateFormatSymbols;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.GregorianCalendar;
import java.util.List;
import java.util.Objects;
import java.util.SimpleTimeZone;
import java.util.TimeZone;
import java.util.regex.Pattern;

/**
 * 时间工具类
 * @author Leon
 * 2018年12月20日 下午3:17:51
 */
@Slf4j
public class DateTimeUtil {
//	private static SimpleDateFormat sDay = new SimpleDateFormat("yyyy-MM-dd");
//	private static SimpleDateFormat sDay1 = new SimpleDateFormat("yyyyMMdd");
//	private static SimpleDateFormat sDay2 = new SimpleDateFormat("yyyyMM");
//	private static SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
//	private static SimpleDateFormat syymmdd = new SimpleDateFormat("yyyy-MM-dd");

	public static final Integer UTC8_TIME_ZONE_SECOND = 28800;
	public static final String YMD_FORMAT = "yyyy-MM-dd";

	public static final String HMS_FORMAT = "HH:mm:ss";
	/**yyyy-MM-dd 的长度*/
	public static final Integer YMD_FORMAT_LENGTH = 10;

	/**通用日期格式*/
	public static final String GENERAL_FORMAT = "yyyy-MM-dd HH:mm:ss";
	/**yyyy-MM-dd HH:mm:ss 的长度*/
	public static final Integer GENERAL_FORMAT_LENGTH = 19;
	public static final String FORMAT_SLASH = "yyyy/MM/dd HH:mm:ss";
	/**
	 * 12小时制格式
	 */
	public static final String GENERAL_12_FORMAT = "yyyy-MM-dd hh:mm:ss a";
	/**yyyy-MM-dd HH格式*/
	public static final String YMD_H_FORMAT = "yyyy-MM-dd HH";
	public static final String YYYYMM_FORMAT = "yyyyMM";

	public static final String CN_DURATION_FORMAT = "%d天 %d时 %d分";

	public static final String HK_DURATION_FORMAT = "%d天 %d時 %d分";

	public static final String EN_DURATION_FORMAT = "%d days %d hours %d minutes";

	public static final long ONE_DAY_MILLISECOND = 24 * 60 * 60 * 1000;

	public static final DateTimeFormatter FULL_DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern(GENERAL_FORMAT);

	public static final DateTimeFormatter HMS_TIME_FORMATTER = DateTimeFormatter.ofPattern(HMS_FORMAT);
	public static final DateTimeFormatter YYYYMM_FORMATTER = DateTimeFormatter.ofPattern(YYYYMM_FORMAT);
	public static final DateTimeFormatter YMD_FORMATTER = DateTimeFormatter.ofPattern(YMD_FORMAT);

	public static final DateTimeFormatter GENERAL_FORMATTER = DateTimeFormatter.ofPattern(GENERAL_FORMAT);

	public static final String YMD_H_M_FORMAT = "yyyy-MM-dd HH:mm";


	public static String formatDate2String(Date date, String pattern){

		// 指定日期格式
		SimpleDateFormat sdf = new SimpleDateFormat(pattern);

		// 格式化日期并转换为字符串
		return sdf.format(date);
	}

	    /**
     * 验证传入的前两个开始时间和结束时间，是否在两个检索时间中间某段
     * @param startTime 目标开始时间
     * @param endTime 目标结束时间
     * @param beginTime 检索时间段的开始
     * @param stopTime 检索时间段的结束
     * @return 是否在时间段内
     */
    public static boolean isBetweenDoubleTime(String startTime, String endTime, String beginTime, String stopTime) {
        return compare_date2(startTime, endTime) &&
                isBetweenTime(startTime, beginTime, stopTime) &&
                isBetweenTime(endTime, beginTime, stopTime);
    }

	/**
     * 判断目标时间是否在时间段内
     * @param targetTime 目标时间
     * @param beginTime 检索时间段的开始
     * @param stopTime	检索时间段的结束
     * @return 是否在时间段内
     */
    public static boolean isBetweenTime(String targetTime, String beginTime, String stopTime) {
        return compare_date2(beginTime, targetTime) && compare_date2(targetTime, stopTime);
    }

	public static boolean isBetweenTime(String pattern, String targetTime, String beginTime, String endTime) {
		return compare_date2(new SimpleDateFormat(pattern), beginTime, targetTime) && compare_date2(new SimpleDateFormat(pattern), targetTime, endTime);
	}

	/**
     * 返回相差的分总数(注意时区)
     * @author: saiuna
     * @Date: 2020/11/23  20:11
     */
    public static long diffMinute(SimpleDateFormat sdf, String nowTime, String compareTime) {
        try {
            Date time = sdf.parse(nowTime);
            Date create = sdf.parse(compareTime);

            long diff = time.getTime() - create.getTime();
            if (diff > 0) {
                return (time.getTime() - create.getTime()) / ( 60 * 1000);
            } else {
                return (create.getTime() - time.getTime()) / (60 * 1000);
            }
        } catch (ParseException e) {
            throw new RuntimeException(e);
        }
    }

	public static SimpleDateFormat getUTCSimpleDateFormat(String pattern) {
        TimeZone gmtTime = TimeZone.getTimeZone("GMT");
        SimpleDateFormat sdf = new SimpleDateFormat(pattern);
        sdf.setTimeZone(gmtTime);
        return sdf;
    }

	/**
     * 添加分钟
     * @author: saiuna
     * @Date: 2020/11/24  18:30
     */
    public static String addMinutes(String dateStr, int minutes) {
        return add(dateStr, minutes, Calendar.MINUTE);
    }

	public static String getNowTimeyyyyMMddHHmmss() {
        SimpleDateFormat s = new SimpleDateFormat("yyyyMMddHHmmss");
        return s.format(new Date());
    }

	/**
     * 将字符串格式时间转换为ftp命名格式：如 yyyy-MM-dd HH:mm:ss 转换为 yyyyMMddHHmmss
     * @param time 原始时间
     * @return name格式的时间
     */
    public static String toFtpName(String time) {
        if (StringUtil.isBlank(time)) {
            return "";
        }
        return time.replaceAll("-", "").replaceAll(":", "").replaceAll(" ", "");
    }

	public static String initDateByMonth(){
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Calendar cale = null;
		cale = Calendar.getInstance();
		cale.add(Calendar.MONTH, 0);
		cale.set(Calendar.DAY_OF_MONTH, 1);
		cale.set(Calendar.HOUR_OF_DAY,0);
		cale.set(Calendar.MINUTE,0);
		cale.set(Calendar.SECOND,0);
		return format.format(cale.getTime());
	}

	public static String convertYMH(String ymh){
		String s1 = ymh.substring(0, 11);
		String s2 = ymh.substring(11);
		s2 = s2.startsWith("0") ? ymh.substring(11).substring(1) : ymh.substring(11);
		return s1 + s2;
	}

	/**
	 * 计算当前时间距离 UTC 当天 0 点还有多少秒
	 * @return 剩余秒数
	 */
	public static Long getSecondsUntilUTCZero() {
		// 获取当前UTC时间
		ZonedDateTime now = ZonedDateTime.now(ZoneOffset.UTC);
		// 获取明天的0点时间
		ZonedDateTime tomorrowMidnight = now.toLocalDate().plusDays(1).atStartOfDay(ZoneOffset.UTC);
		// 计算当前时间距离明天0点的秒数
		return ChronoUnit.SECONDS.between(now, tomorrowMidnight);
	}

		/**
	 * utc时间转换成客户时间，格式是yyyy-MM-dd HH:mm
	 * @return
	 */
	public static String converUtcLoaclTimeByYmdHm(SimpleDateFormat format, String dateTime, Integer timeZoneSecond) {
		if (format == null) {
			format = new SimpleDateFormat(YMD_H_M_FORMAT);
		}
		try {
			Long time = format.parse(dateTime).getTime() + timeZoneSecond * 1000;
			return format.format(new Date(time));
		} catch (ParseException e) {
			e.printStackTrace();
		}

		return dateTime;
	}

	public static String getBetweenDay(String date1, String date2) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
		LocalDate localDate1 = LocalDate.parse(date1, formatter);
		LocalDate localDate2 = LocalDate.parse(date2, formatter);
		long day = ChronoUnit.DAYS.between(localDate1, localDate2);
		return Objects.toString(day);
	}

	public static String getCurrentNowDay() {
		Date date = new Date();
		SimpleDateFormat dateFormat = new SimpleDateFormat(YMD_FORMAT);
		return dateFormat.format(date);
	}

		/** 日期转字符串 */
	public static Date StringToDateTime(String dateTime) {
		SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		try {
			return s.parse(dateTime);
		} catch (ParseException e) {
			throw new RuntimeException(e);
//			log.error("时间转换出错", e);
		}
	}

	/**UTC0时间转换为客户本地时间*/
	public static String converUtC0ToLoaclTime(String dateTime,Integer timeZoneSecond) {
		return converUtC0ToLoaclTime(null, dateTime, timeZoneSecond);
	}

	/**UTC0时间转换为客户本地时间*/
	public static String converUtC0ToLoaclTime(SimpleDateFormat format, String dateTime, Integer timeZoneSecond) {
		if (format == null) {
			format = new SimpleDateFormat(GENERAL_FORMAT);
		}
		try {
			Long time = format.parse(dateTime).getTime() + timeZoneSecond * 1000;
			return format.format(new Date(time));
		} catch (ParseException e) {
			e.printStackTrace();
		}

		return dateTime;
	}

	/**UTC0时间转换为客户本地时间，并根据时间制转换*/
	public static String converUtC0ToLoaclTime(String dateTime,Integer timeZoneSecond, String timeScale) {
		if (StrUtil.isBlank(dateTime)) {
			return dateTime;
		}
		return converUtC0ToLoaclTime(null, dateTime, timeZoneSecond, timeScale);
	}

	/**UTC0时间转换为客户本地时间，并根据时间制转换*/
	public static String converUtC0ToLoaclTime(SimpleDateFormat format, String dateTime,Integer timeZoneSecond, String timeScale) {
		String localTimeStr;
		if (format == null) {
			format = new SimpleDateFormat(GENERAL_FORMAT);
		}
		localTimeStr = converUtC0ToLoaclTime(format, dateTime, timeZoneSecond);
		return convertLocalTimeTo12Scale(format, localTimeStr, timeScale);
	}

    /**
     * 获取当前时间（yyyy-MM-dd HH:mm:ss）
     * */
	public static String getNowTime() {
		SimpleDateFormat s = new SimpleDateFormat(GENERAL_FORMAT);
		return s.format(new Date());
	}

	public static String getNowTimeFormatter(String formatter) {
		SimpleDateFormat s = new SimpleDateFormat(formatter);
		return s.format(new Date());
	}

	/**
	 * 获取两个时间差： afterStr - beforeStr的时间差
	 * 秒*/
	public static long diffSeconds(String afterStr, String beforeStr) {
		SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Long time = 0L;
		try {
			time = (s.parse(afterStr).getTime() - s.parse(beforeStr).getTime())/1000;
		} catch (ParseException e) {
			log.error("时间转换出错", e);
			throw new RuntimeException(e);
		}
		return time;
	}

	/**获取当前时间*/
	public static String getNowTime(Integer timeZoneSecond) {
		String nowTime = getNowTime();
		return convertUtc0ToLocalTime(nowTime, timeZoneSecond);
	}

	public static Date getUTCNowTimeDate() {
		Calendar cal = Calendar.getInstance();
		int zoneOffset = cal.get(Calendar.ZONE_OFFSET);
		int dstOffset = cal.get(java.util.Calendar.DST_OFFSET);
		cal.add(Calendar.MILLISECOND, -(zoneOffset + dstOffset));
		return cal.getTime();
	}

	/**获取当前时间*/
	public static String getNowTime(Long time) {
		Date date = new Date(time);
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		return format.format(date);
	}

	/**获取当前时间*/
	public static String getNowTimeWholeHour() {
		SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:00:00");
		return s.format(new Date());
	}

	/**获取当前时间*/
	public static String getNowTimeyyyyMMdd() {
		SimpleDateFormat sDay1 = new SimpleDateFormat("yyyyMMdd");
		return sDay1.format(new Date());
	}

	/**获取当前GMT时间*/
	public static String getNowTimeHour() {
		Date date = new Date();
		SimpleDateFormat format = new SimpleDateFormat("HH");
		return format.format(date);
	}

	/**获取指定时间年月*/
	public static String getyyyyMMdd(Date dateTime) {
		SimpleDateFormat sDay2 = new SimpleDateFormat("yyyyMMdd");
		return sDay2.format(dateTime);
	}

	/**获取当前时间(yyyy-MM-dd)*/
	public static String getNowTimeYMD() {
		SimpleDateFormat sDay = new SimpleDateFormat("yyyy-MM-dd");
		return sDay.format(new Date());
	}

	/**获取当前时间(自定义时间格式)*/
	public static String getNowTimeFormat(String pattern) {
		Date date = new Date();
		SimpleDateFormat format = new SimpleDateFormat(pattern);
		return format.format(date);
	}

	/**获取当月首日凌晨时间时间(yyyy-MM-dd HH:mm:ss)*/
	public static String getNowMonthFD() {
//		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
//		Calendar cale = Calendar.getInstance();
//		cale.add(Calendar.MONTH, 0);
//		cale.set(Calendar.DAY_OF_MONTH, 1);
//		String firstDay = format.format(cale.getTime())+" 00:00:00";
//		return firstDay;
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-01 00:00:00");
		return format.format(new Date());
	}

	/**获取指定时间年月*/
	public static String getYYMM(String dateTime) {
		SimpleDateFormat sDay2 = new SimpleDateFormat("yyyyMM");
		SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		if(dateTime==null){
			return sDay2.format(new Date());
		}else{
			try {
				return sDay2.format(s.parse(dateTime));
			} catch (ParseException e) {
				e.printStackTrace();
			}

			return sDay2.format(new Date());
		}
	}
	/**获取毫秒数*/
	public static long getMillisTime(SimpleDateFormat sdf, String time1) {
		try {
			return sdf.parse(time1).getTime();
		} catch (ParseException e) {
			log.error("时间转换出错", e);
		}
		return 0;
	}

	/**获取两个时间差：秒*/
	public static int getTime(String time1, String time2) {
		return getTime(new SimpleDateFormat(GENERAL_FORMAT), time1, time2);
	}
	/**获取两个时间差：秒, time2 - time1*/
	public static int getTime(SimpleDateFormat sdf, String time1, String time2) {
		int time = 0;
		try {
			time = (int) ((sdf.parse(time2).getTime() - sdf.parse(time1).getTime()) / 1000);
		} catch (ParseException e) {
			log.error("时间转换出错", e);
		}
		return time;
	}

	/** 日期转字符串 */
	public static Date stringToDateTime(String dateTime) {
		SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		try {
			return s.parse(dateTime);
		} catch (ParseException e) {
			throw new RuntimeException(e);
//			log.error("时间转换出错", e);
		}
	}

	/**
	 * 用于将给定的时间戳（‌假设为毫秒）‌转换为yyyy-MM-dd HH:mm:ss格式的时间字符串：‌
	 * @param timeStamp
	 * @return
	 */
	public static String convertTimeStampToString(long timeStamp) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		return sdf.format(new Date(timeStamp));
	}

	/** 日期转字符串 */
	public static Date StringToDateTimeYYYYMM(String dateTime) {
		SimpleDateFormat s = new SimpleDateFormat("yyyy-MM");
		try {
			return s.parse(dateTime);
		} catch (ParseException e) {
			throw new RuntimeException(e);
//			log.error("时间转换出错", e);
		}
	}

	public static Date UTCStringToDateTime(String dateTime) {
		SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		s.setTimeZone(TimeZone.getTimeZone("GMT"));
		Date date = new Date();
		try {
			date = s.parse(dateTime);
		} catch (ParseException e) {
			log.error("时间转换出错", e);
		}
		return date;
	}

	/** 字符串转日期类型 */
	public static String dateTimeToString(Date d) {
		if (Objects.isNull(d)){
			return "";
		}
		SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		return s.format(d);
	}

	/** 日期类型转字符串 - 指定格式 */
	public static String dateTimeToString(Date date, String formatPattern) {
		SimpleDateFormat format = new SimpleDateFormat(formatPattern);
		return format.format(date);
	}

	/** 日期获取当天 */
	public static int getDayOfMonth(Date date) {
		Calendar c = new GregorianCalendar();
		c.setTime(date);
		return c.get(Calendar.DAY_OF_MONTH);
	}

	/** 获取月份的天数 */
	public static int getDayNumOfMonth(Date date) {
		Calendar c = new GregorianCalendar();
		c.setTime(date);
		//判断是不是当月
		Calendar c1 = new GregorianCalendar();
		c1.setTime(new Date());
		if(c.get(Calendar.YEAR)==c1.get(Calendar.YEAR)&&c.get(Calendar.MONTH)==c1.get(Calendar.MONTH)){
			return c1.get(Calendar.DAY_OF_MONTH);
		}
		return c.getActualMaximum(Calendar.DAY_OF_MONTH);
	}

	/**根据时间区间求天数*/
	public static int getDayCountByRange(String startDay, String endDay) {
		SimpleDateFormat sDay = new SimpleDateFormat("yyyy-MM-dd");
		/* 如果是同一天 */
		if (startDay.equals(endDay)) {
			return 1;
		} else {
			int days = 0;
			try {
				days = (int) ((sDay.parse(endDay).getTime() - sDay.parse(startDay).getTime()) / (24 * 3600 * 1000) + 1);
			} catch (ParseException e) {
				e.printStackTrace();
			}
			return days;
		}
	}

	/**根据时间区间求天数组*/
	public static String[] getDays(String startDay, String endDay) {
		SimpleDateFormat sDay = new SimpleDateFormat("yyyy-MM-dd");
		String days[] = new String[getDayCountByRange(startDay, endDay)];

		/* 是否只有一天 */
		int length = days.length;
		if (length == 1) {
			days[0] = startDay;
		} else {
			days[0] = startDay;
			for (int i = 1; i < length - 1; i++) {
				try {
					days[i] = sDay.format(new Date(sDay.parse(startDay).getTime()+ i * 24 * 3600 * 1000L));
				} catch (ParseException e) {
					e.printStackTrace();
				}
			}
			days[length - 1] = endDay;
		}

		return days;
	}

    /**
     * 计算两个日期相差天数 用第一个日期减去第二个。如果after日期小于before日期，则返回负数
     *
     * @param beforeStr
     *            作为减数
     * @param afterStr
     *            作为被减数
     * @return 两个日期相差天数
     */
    public static long diffDays(String afterStr, String beforeStr) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		try {
			Date after = sdf.parse(afterStr);
			Date before = sdf.parse(beforeStr);
			return (after.getTime() - before.getTime()) / (24 * 60 * 60 * 1000);
		} catch (ParseException e) {
			throw new RuntimeException(e + "日期  " + afterStr);
		}
    }

	/**
	 * 获取相差的天数
	 * @return after - before
	 */
	public static long diffDays(Date after, Date before) {
		return (after.getTime() - before.getTime()) / (24 * 60 * 60 * 1000);
	}

	/**判断是否在指定时间一个小时前到达*/
	@SuppressWarnings("deprecation")
	public static boolean inCheckPointTime(String dateTime,long time){
		SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		long oneHour=1*3600*1000;
		try {
			Date d=s.parse(dateTime);
			long checkTime=d.getHours()*3600*1000+d.getMinutes()*60*1000+d.getSeconds()*1000;
			long timeRange=time-checkTime;
			if(timeRange>=0&&timeRange<=oneHour){
				return true;
			}
		} catch (ParseException e) {
			e.printStackTrace();
		}
		return false;
	}

	/**指定日期加月份*/
	public static Date addMonth(Date dateTime,int months){
		Calendar calender = Calendar.getInstance();
        calender.setTime(dateTime);
        calender.add(Calendar.MONTH, months);

        return calender.getTime();
	}


	/**
	 * 为指定日期增加相应的天数或月数
	 *
	 * @param dateStr   基准日期
	 * @param amount 增加的数
	 * @param field  增加的单位，年，月，日，分钟，小,Calendar类的常量
	 * @return 增加以后的日
	 */
	public static String add(String dateStr, int amount, int field) {
		Date date = stringToDateTime(dateStr);
		Calendar calendar = Calendar.getInstance();

		calendar.setTime(date);
		calendar.add(field, amount);

		return dateTimeToString(calendar.getTime());
	}

	public static String addYearMonthDay(String dateStr, int[] ymdAmount) {
		Date date = stringToDateTime(dateStr);
		Calendar calendar = Calendar.getInstance();

		calendar.setTime(date);
		calendar.add(Calendar.YEAR, ymdAmount[0]);
		calendar.add(Calendar.MONTH, ymdAmount[1]);
		calendar.add(Calendar.DATE, ymdAmount[2]);

		return dateTimeToString(calendar.getTime());
	}

	/**
	 * 取得当前日期以后若干天的日期。如果要得到以前的日期，参数用负数，例如要得到上星期同一天的日期，参数则-7
	 *
	 * @param days 增加的日期数
	 * @return 增加以后的日
	 */
	public static String addDays(int days) {
		return add(getNowTime(), days, Calendar.DATE);
	}



	/**
	 * 取得指定日期以后若干天的日期。如果要得到以前的日期，参数用负数
	 *
	 * @param dateStr 基准日期
	 * @param days 增加的日期数
	 * @return 增加以后的日
	 */
	public static String addDays(String dateStr, int days) {
		return add(dateStr, days, Calendar.DATE);
	}


	/**
	 * 加一年
	 * @author: saiuna
	 * @Date: 2021/1/19  15:04
	 */
	public static String addYear(String dateStr, int years) {
		return add(dateStr, years, Calendar.YEAR);
	}

	/**
	 * 获取指定日期的若干小时后的日期
	 */
	public static String addHours(String dateStr,int hours) {
		return add(dateStr, hours, Calendar.HOUR);
	}

	/**获取下一年的日期*/
	public static String getNextYear(){
		SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Calendar calender = Calendar.getInstance();
		calender.add(Calendar.YEAR, 1);

		return s.format(calender.getTime());
	}

	/**获取下一年的日期，参考当前时间*/
	public static String getNextYear(String baseTime){
		SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		SimpleDateFormat syymmdd = new SimpleDateFormat("yyyy-MM-dd");
		/**判断平台时间是大于当前时间还是小于当前时间*/
		Date dateNow=new Date();
		try {
			Date dateBase=syymmdd.parse(baseTime);
			if(dateNow.before(dateBase)){
				Calendar calender = Calendar.getInstance();
				calender.setTime(dateBase);
				calender.add(Calendar.YEAR, 1);

				return s.format(calender.getTime());
			}else{
				Calendar calender = Calendar.getInstance();
				calender.setTime(dateNow);
				calender.add(Calendar.YEAR, 1);

				return s.format(calender.getTime());
			}

		} catch (ParseException e) {
			e.printStackTrace();
		}

		return null;
	}

	/**获取两个时间的月份差*/
	public static int getMonths(String startDay,String endDay){
		Date startDate= stringToDateTime(startDay);
		Calendar startCalender = Calendar.getInstance();
		startCalender.setTime(startDate);
		int startMonths=startCalender.get(Calendar.YEAR)*12+startCalender.get(Calendar.MONTH)+1;

		Date endDate= stringToDateTime(endDay);
		Calendar endCalender = Calendar.getInstance();
		endCalender.setTime(endDate);
		int endMonths=endCalender.get(Calendar.YEAR)*12+endCalender.get(Calendar.MONTH)+1;

		return endMonths-startMonths;
	}

	/**获取某时间的几天前的日期*/
	public static String getDaysAgo(int past,String date){
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		try {
			Date dayTime = sdf.parse(date);
			Calendar calendar = Calendar.getInstance();
			calendar.setTime(dayTime);
			calendar.set(Calendar.DATE, calendar.get(Calendar.DATE) - past);
			Date today = calendar.getTime();
			String result = sdf.format(today);
			return result;
		} catch (ParseException e) {
			throw new RuntimeException(e);

		}
	}

	/**获取一周前的日期*/
	public static String getAWeedAgo(){
		SimpleDateFormat sDay = new SimpleDateFormat("yyyy-MM-dd");
		return sDay.format(new Date(System.currentTimeMillis()-7*24*3600*1000));
	}

	/**获取一个月前的日期*/
	@SuppressWarnings("static-access")
	public static String getAMonthAgo(){
		SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Date dNow = new Date(); //当前时间
		Date dBefore = new Date();
		Calendar calendar = Calendar.getInstance(); //得到日历
		calendar.setTime(dNow);//把当前时间赋给日历
		calendar.add(calendar.MONTH, -1); //设置为前1月
		dBefore = calendar.getTime(); //得到前1月的时间

		return s.format(dBefore);
	}


	/**获取二个月前的日期*/
	@SuppressWarnings("static-access")
	public static String get2MonthAgo(){
		SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Date dNow = new Date(); //当前时间
		Date dBefore = new Date();
		Calendar calendar = Calendar.getInstance(); //得到日历
		calendar.setTime(dNow);//把当前时间赋给日历
		calendar.add(calendar.MONTH, -2); //设置为前3月
		dBefore = calendar.getTime(); //得到前3月的时间

		return s.format(dBefore);
	}

	/**获取N个月前的日期*/
	@SuppressWarnings("static-access")
	public static String getMonthsAgo(int interval){
		SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Date dNow = new Date(); //当前时间
//		Date dBefore = new Date();
		Calendar calendar = Calendar.getInstance(); //得到日历
		calendar.setTime(dNow);//把当前时间赋给日历
		calendar.add(calendar.MONTH, -interval); //设置为前3月
		Date dBefore = calendar.getTime(); //得到前3月的时间

		return s.format(dBefore);
	}

	/**获取和当前的小时差*/
	public static Integer getHour(String startTime){
		SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		try{
			Date date1=s.parse(startTime);
			Date date2=new Date();

			Long time1=date1.getTime();
			Long time2=date2.getTime();

			Long time=time2-time1;

			Integer baseHour=(int) (time/(60*60*1000));

			if(time%(60*60*1000)>0){
				baseHour++;
			}

			return baseHour;
		}catch(Exception e){
			e.printStackTrace();
		}

		return 0;
	}

	/**获取和当前的小时差*/
	public static String getSecondBefore(String dateTime,Integer seconds){
		return getSecondBefore( new SimpleDateFormat(GENERAL_FORMAT), dateTime, seconds);
	}

	/***
	 * 获取和当前的小时差
	 * @param dateTime 日期
	 * @param seconds 秒
	 * @return
	 */
	public static String getSecondBefore(SimpleDateFormat s, String dateTime,Integer seconds){
		try{
			Date date=s.parse(dateTime);
			return s.format(new Date(date.getTime()-seconds*1000));
		}catch(Exception e){
			e.printStackTrace();
		}

		return null;
	}



	/**获取两个时间小时差*/
	public static Integer getHours(String startTime,String endTime){
		SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		try{
			Date date1=s.parse(startTime);
			Date date2=s.parse(endTime);

			Long time1=date1.getTime();
			Long time2=date2.getTime();

			Long time=time2-time1;

			Integer baseHour=(int) (time/(60*60*1000));

			if(time%(60*60*1000)>0){
				baseHour++;
			}

			return baseHour;
		}catch(Exception e){
			e.printStackTrace();
		}

		return 0;
	}
	/**
	 * 两个日期相差多少秒
	 * @param startTime
	 * @param endTime
	 * @return
	 */
	public static int getSeconds(String startTime,String endTime) {
		  Date staDate = parseDate(startTime, "yyyy-MM-dd HH:mm:ss");
		  Date endDate = parseDate(endTime, "yyyy-MM-dd HH:mm:ss");
		  return getTimeDelta(staDate, endDate);
	}

	/**
	 * 两个日期相差多少秒
	 * @param staDate
	 * @param enDate
	 * @return
	 */
	public static int getTimeDelta(Date staDate,Date enDate) {
		long timeDelta=(staDate.getTime()-enDate.getTime())/1000;//单位是秒
//		int secondsDelta=timeDelta>0?(int)timeDelta:(int)Math.abs(timeDelta);
		return (int)Math.abs(timeDelta);
	}

	public static Date parseDate(String date,String dateformatter) {
		SimpleDateFormat sdf = new SimpleDateFormat(dateformatter);
		try {
			return sdf.parse(date);
		} catch (ParseException e) {
			 e.printStackTrace();
		}
		return null;
	}

	/**获取当前GMT时间*/
	public static String getUTCNowTime(Long time) {
		TimeZone gmtTime = TimeZone.getTimeZone("GMT");
		Date date = new Date(time);
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		format.setTimeZone(gmtTime);
		return format.format(date);
	}

	public static Long getUTCNowLongTime(Long time) {
		TimeZone gmtTime = TimeZone.getTimeZone("GMT");
		Date date = new Date(time);
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		format.setTimeZone(gmtTime);

		try {
			Date utcDate = format.parse(format.format(date));
			return utcDate.getTime();
		} catch (ParseException e) {
			e.printStackTrace();
			return null;
		}
	}

	/**获取当前GMT时间*/
	public static String getUTCNowTime(SimpleDateFormat format, Long time) {
		Date date = new Date(time);
		return format.format(date);
	}

	/**获取当前GMT时间*/
	public static String getUTCNowTime(String pattern) {
		if (CharSequenceUtil.isBlank(pattern)) {
			pattern = GENERAL_FORMAT;
		}
		TimeZone gmtTime = TimeZone.getTimeZone("GMT");
		Date date = new Date();
		SimpleDateFormat format = new SimpleDateFormat(pattern);
		format.setTimeZone(gmtTime);
		return format.format(date);
	}

	/**获取当前GMT时间*/
	public static String getUTCNowTime() {
		TimeZone gmtTime = TimeZone.getTimeZone("GMT");
		Date date = new Date();
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		format.setTimeZone(gmtTime);
		return format.format(date);
	}

	/**
	 *  获取UTC的date格式，请忽略Date上的时区，实现是将utc的字符串转换成Date格式
	 * @return Date
	 */
	public static Date getUTCDate() {
		TimeZone gmtTime = TimeZone.getTimeZone("GMT");
		Date date = new Date();
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		format.setTimeZone(gmtTime);
		String utcTimeStr = format.format(date);
		DateTime dateTime = DateUtil.parseDateTime(utcTimeStr);
		return dateTime.toJdkDate();
	}

	/**
	 * 获取UTC下一年的日期
	 */
	public static Date getUTCNextYearDate() {
		TimeZone gmtTime = TimeZone.getTimeZone("GMT");
		Calendar calendar = Calendar.getInstance(gmtTime);
		calendar.add(Calendar.YEAR, 1);
		Date date = calendar.getTime();

		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		format.setTimeZone(gmtTime);
		String utcTimeStr = format.format(date);
		DateTime dateTime = DateUtil.parseDateTime(utcTimeStr);
		return dateTime.toJdkDate();
	}

	/**
	 * 获取UTC下一年的日期
	 *
	 * @param baseTime 基准时间，如果为null则使用当前时间
	 * @return 下一年的日期
	 */
	public static Date getUTCNextYearDate(Date baseTime) {
		Calendar calendar = Calendar.getInstance();
		Date now = getUTCDate();

		if (baseTime != null && now.before(baseTime)) {
			// 如果当前时间小于基准时间，则在基准时间基础上加一年
			calendar.setTime(baseTime);
		} else {
			calendar.setTime(now);
		}
		calendar.add(Calendar.YEAR, 1);
		return calendar.getTime();
	}

	/**
	 * 获取当前GMT月份时间
	 */
	public static String getUTCNowMonth() {
		TimeZone gmtTime = TimeZone.getTimeZone("GMT");
		Date date = new Date();
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM");
		format.setTimeZone(gmtTime);
		return format.format(date);
	}

	/**
	 *  获取UTC的date格式，请忽略Date上的时区，实现是将utc的字符串转换成Date格式
	 * @return Date
	 */
	public static Long getUTCTimestamp() {
		TimeZone gmtTime = TimeZone.getTimeZone("GMT");
		Date date = new Date();
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		format.setTimeZone(gmtTime);
		String utcTimeStr = format.format(date);
		DateTime dateTime = DateUtil.parseDateTime(utcTimeStr);
		return dateTime.toJdkDate().getTime();
	}

	public static String getUTCTime(String dateStr) {
		return getUTCTime(null, dateStr);
	}

	public static String getUTCTime(SimpleDateFormat sdf, String dateStr) {
		Date date = stringToDateTime(dateStr);
		return getUTCTime(sdf, date);
	}

	public static String getUTCTime(Date date) {
		return getUTCTime(null, date);
	}

	public static String getUTCTime(SimpleDateFormat sdf, Date date) {
		if (sdf == null) {
			sdf = new SimpleDateFormat(GENERAL_FORMAT);
		}
		TimeZone gmtTime = TimeZone.getTimeZone("GMT");
		sdf.setTimeZone(gmtTime);
		return sdf.format(date);
	}


	/** 获取当前客户段的时间*/
	public static String getLocalNowTime(Integer timeZoneSecond) {
		String utcNowTime = getUTCNowTime();
		return convertUtc0ToLocalTime(utcNowTime, timeZoneSecond);
	}

	/**获取当天0点的GMT时间*/
	public static String getLocalZeroTime(Integer timeZoneSecond){
		String utcNowTime = getUTCNowTime();
		//得到客户本地时间
		String localNowTime = convertUtc0ToLocalTime(utcNowTime, timeZoneSecond);
		return convertLocalTimeToUTC0(localNowTime.substring(0, 10) +" 00:00:00", timeZoneSecond);
	}

	/**客户本地时间转UTC0时间*/
	public static String convertLocalTimeToUTC0(String dateTime, Integer timeZoneSecond){
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		try {
			Long time = format.parse(dateTime).getTime() - timeZoneSecond * 1000;
			return format.format(new Date(time));
		} catch (ParseException e) {
			e.printStackTrace();
		}
		return dateTime;
	}
	/** 字符串转日期类型 */
	public static String DateTimeToString(Date d) {
		SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		return s.format(d);
	}
	
	/** 日期类型转字符串 - 指定格式 */
	public static String DateTimeToString(Date date, SimpleDateFormat format) {
		return format.format(date);
	}
	/**UTC0时间转换为客户本地时间*/
	public static String convertUtc0ToLocalTime(String dateTime, Integer timeZoneSecond) {
		return convertUtc0ToLocalTime(null, dateTime, timeZoneSecond);
	}
	
	public static String convertUtc0ToLocalTime(Date date, Integer timeZoneSecond) {
		return convertUtc0ToLocalTime(null, date, timeZoneSecond);
	}

	public static LocalDateTime string2LocalDateTime(String strLocalTime){
		if (strLocalTime == null || strLocalTime.isEmpty()) {
			return null;
		}
		
		try {
			if (strLocalTime.length() == GENERAL_FORMAT_LENGTH) {
				return LocalDateTime.parse(strLocalTime, GENERAL_FORMATTER);
			} else if (strLocalTime.length() == YMD_FORMAT_LENGTH) {
				// 将日期转换为日期时间
				LocalDate localDate = LocalDate.parse(strLocalTime, YMD_FORMATTER);
				return localDate.atStartOfDay();
			}
		} catch (DateTimeParseException e) {
			// 记录日志
			log.error("Invalid date format: " + strLocalTime);
			return null;
		}
		
		return null;
	}

	public static String convertUtc0ToLocalTime(SimpleDateFormat format, Date date, Integer timeZoneSecond) {
		if (format == null) {
			format = new SimpleDateFormat(GENERAL_FORMAT);
		}
		Long time = date.getTime() + timeZoneSecond * 1000;
		return format.format(new Date(time));
	}
	
	public static String convertUtc0ToLocalTime(Date date, Integer timeZoneSecond, String timeScale) {
		return convertUtc0ToLocalTime(null, date, timeZoneSecond, timeScale);
	}
	
	public static String convertUtc0ToLocalTime(SimpleDateFormat format, Date date, Integer timeZoneSecond, String timeScale) {
		if (format == null) {
			format = new SimpleDateFormat(GENERAL_FORMAT);
		}
		String utcTime = DateTimeToString(date, format);
		return convertUtc0ToLocalTime(format, utcTime, timeZoneSecond, timeScale);
	}
	
	/**
	 * 校准时间 默认日期格式为： yyyy-MM-dd HH:mm:ss
	 * @author: saiuna
	 * @Date: 2020/12/15  14:21
	 */
	public static String getCorrectTime(String time) {
		return getCorrectTime(time, GENERAL_FORMAT);
	}
	
	/**
	 * 校准时间，去除后缀的字母 IOS 会携带字母.....
	 * @param time 日期字符串
	 * @param pattern 日期格式-- defalut value (yyyy-MM-dd HH:mm:ss)
	 * @return 纠正侯的字符串日期
	 * @author: saiuna
	 * @Date: 2020/12/15  14:21
	 */
	public static String getCorrectTime(String time, String pattern) {
		boolean letter = checkLetter(time);
		if (letter) {
			pattern = CharSequenceUtil.isBlank(pattern) ? GENERAL_FORMAT : pattern;
			SimpleDateFormat sdf = new SimpleDateFormat(pattern);
			try {
				return sdf.format(sdf.parse(time));
			} catch (ParseException e) {
				//				throw new BaseException(EErrorType.TIME_FORMAT_ERROR, null, time);
				throw new RuntimeException(e + "日期  " + time);
			}
		}
		return time;
	}
	
	public static boolean checkLetter(String str) {
		if (CharSequenceUtil.isBlank(str)) {
			throw new NullPointerException();
		}
		return Pattern.matches(".*[a-zA-Z]+.*", str);
	}
	
	public static String formatStringDate(String inputFormatter, String outputFormatter, String date){
		try {
			DateTimeFormatter input = DateTimeFormatter.ofPattern(inputFormatter);
			DateTimeFormatter output= DateTimeFormatter.ofPattern(outputFormatter);
			
			LocalDateTime dateTime = LocalDateTime.parse(date, input);
			return dateTime.format(output);
		}catch (Exception e){
			//LogUtil.error("formatStringDate Exception", e);
		}
		return date;
	}
	
	public static LocalDateTime convertUtc0ToLocalTime(LocalDateTime dateTime, Integer timeZoneSecond) {
		String utcTimeStr = dateTime.format(DateTimeUtil.FULL_DATE_TIME_FORMATTER);
		String userTimeStr = DateTimeUtil.convertUtc0ToLocalTime(utcTimeStr, timeZoneSecond);
		return LocalDateTime.parse(userTimeStr, DateTimeUtil.FULL_DATE_TIME_FORMATTER);
	}

	public static String localTime2String(LocalTime dateTime, DateTimeFormatter formatter) {
		return dateTime.format(formatter);
	}

	/**UTC0时间转换为客户本地时间*/
	public static String convertUtc0ToLocalTime(SimpleDateFormat format, String dateTime, Integer timeZoneSecond) {
		if (format == null) {
			format = new SimpleDateFormat(GENERAL_FORMAT);
		}
		try {
			Long time = format.parse(dateTime).getTime() + timeZoneSecond * 1000;
			return format.format(new Date(time));
		} catch (ParseException e) {
			e.printStackTrace();
		}

		return dateTime;
	}
	
	/**
	 * 本地时间转换为12小时制
	 * @param dateTime
	 * @param timeScale
	 * @return
	 */
	public static String convertLocalTimeTo12Scale(String dateTime, String timeScale) {
		if (StrUtil.isBlank(dateTime)) {
			return dateTime;
		}
		return convertLocalTimeTo12Scale(null, dateTime, timeScale);
	}
	
	/**UTC0时间转换为客户本地时间，并根据时间制转换*/
	public static String convertUtc0ToLocalTime(String dateTime, Integer timeZoneSecond, String timeScale) {
		if (StrUtil.isBlank(dateTime)) {
			return dateTime;
		}
		return convertUtc0ToLocalTime(null, dateTime, timeZoneSecond, timeScale);
	}
	
	/**UTC0时间转换为客户本地时间，并根据时间制转换*/
	public static String convertUtc0ToLocalTime(SimpleDateFormat format, String dateTime, Integer timeZoneSecond, String timeScale) {
		String localTimeStr;
		if (format == null) {
			format = new SimpleDateFormat(GENERAL_FORMAT);
		}
		localTimeStr = convertUtc0ToLocalTime(format, dateTime, timeZoneSecond);
		return convertLocalTimeTo12Scale(format, localTimeStr, timeScale);
	}
	
	/**
	 * 时间制转换
	 * @param dateTime 本地时间
	 * @param timeScale 时间制
	 * @return
	 */
	public static String convertLocalTimeTo12Scale(SimpleDateFormat format, String dateTime, String timeScale){
		if (format == null) {
			format = new SimpleDateFormat(GENERAL_FORMAT);
		}
		if ("1".equals(timeScale)) {
			SimpleDateFormat sdf = new SimpleDateFormat(GENERAL_12_FORMAT);
			DateFormatSymbols symbol = new DateFormatSymbols();
			symbol.setAmPmStrings(new String[]{"AM", "PM"});
			sdf.setDateFormatSymbols(symbol);
			try {
				dateTime = sdf.format(DateUtil.parse(dateTime, format));
			} catch (Exception ex) {
				log.error("12小时制时间格式转换异常", ex); // 可能传入的dateTime异常
			}
		}
		return dateTime;
	}

	/**
	 * 获取两个日期之间的日期
	 * @param start 开始日期
	 * @param end 结束日期
	 * @return 日期集合
	 */
	public static List<String> getBetweenDates(String start, String end) {
		List<String> result = new ArrayList<>();
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		Calendar tempStart = Calendar.getInstance();
		Calendar tempEnd = Calendar.getInstance();
		try{
			tempStart.setTime(sdf.parse(start));
			tempEnd.setTime(sdf.parse(end));
			while (tempStart.compareTo(tempEnd) <= 0) {
				result.add(sdf.format(tempStart.getTime()));
				tempStart.add(Calendar.DATE, 1);
			}
		}catch(Exception e){
			e.printStackTrace();
		}
	    return result;
	}


	/**
	 * 获取两个日期之间的所有月份 (年月)
	 *
	 * @param startTime
	 * @param endTime
	 * @return：YYYY-MM
	 */
	public static List<String> getMonthBetweenDate(String startTime, String endTime){
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");
		// 声明保存日期集合
		List<String> list = new ArrayList<String>();
		try {
			// 转化成日期类型
			Date startDate = sdf.parse(startTime);
			Date endDate = sdf.parse(endTime);

			//用Calendar 进行日期比较判断
			Calendar calendar = Calendar.getInstance();
			while (startDate.getTime()<=endDate.getTime()){
				// 把日期添加到集合
				list.add(sdf.format(startDate));
				// 设置日期
				calendar.setTime(startDate);
				//把日期增加一天
				calendar.add(Calendar.MONTH, 1);
				// 获取增加后的日期
				startDate=calendar.getTime();
			}
		} catch (ParseException e) {
			e.printStackTrace();
		}
		return list;
	}

	/**
	 * 获取两个日期之间的所有整点小时段 (yyyy-MM-dd hh:00:00)
	 */
	public static List<String> getTimeBetweenDateTime(String start, String end){
		SimpleDateFormat sdf = new SimpleDateFormat(GENERAL_FORMAT);
		List<String> list = new ArrayList<>();
		try {
			// 转化成日期类型
			Date startDate = sdf.parse(start);
			Date endDate = sdf.parse(end);
			// 获取小时
			int timeFromStart = Integer.parseInt(start.substring(11, 13));
			int timeFromEnd = Integer.parseInt(end.substring(11, 13));

			Calendar tempStart = Calendar.getInstance();
			Calendar tempEnd = Calendar.getInstance();

			tempStart.setTime(startDate);
			tempStart.set(Calendar.HOUR_OF_DAY, timeFromStart);
			tempEnd.setTime(endDate);
			tempEnd.set(Calendar.HOUR_OF_DAY, timeFromEnd);
			// 比较开始时间和结束时间
			while (tempStart.getTime().compareTo(tempEnd.getTime()) <= 0){
				// 把日期添加到集合
				tempStart.set(Calendar.MINUTE, 0);
				tempStart.set(Calendar.SECOND, 0);
				tempStart.set(Calendar.MILLISECOND, 0);
				list.add(sdf.format(tempStart.getTime()));
				// 增加一小时
				tempStart.add(Calendar.HOUR_OF_DAY, 1);
			}
		} catch (ParseException e) {
			e.printStackTrace();
		}
		return list;
	}

	/**
	 * 获取两个日期之间的天
	 * @param start 开始日期
	 * @param end 结束日期
	 * @return 日期集合
	 */
	public static List<String> getBetweenDays(String start, String end) {
		SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		List<String> result = new ArrayList<String>();

		try{
			/**开始日期*/
			Calendar tempStart = Calendar.getInstance();
			tempStart.setTime(s.parse(start));
			/**结束日期*/
			Calendar tempEnd = Calendar.getInstance();
			tempEnd.setTime(s.parse(end));

			while (tempStart.before(tempEnd)) {
				result.add(String.valueOf(tempStart.get(GregorianCalendar.DAY_OF_MONTH)));
				tempStart.add(Calendar.DAY_OF_YEAR, 1);
			}
		}catch(Exception e){
			e.printStackTrace();
		}
		return result;
	}


	/** 日期转字符串 */
	public static Boolean isExpired(String dateTime) {
		SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Date now = new Date();
		Date date = new Date();
		try {
			date = s.parse(dateTime);
		} catch (ParseException e) {
			log.error("时间转换出错", e);
		}
		return date.before(now);
	}

	public static Boolean isValidDate(String dateTime) {
		boolean convertSuccess = true;
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		try {
			// 设置lenient为false. 否则SimpleDateFormat会比较宽松地验证日期，比如2007/02/29会被接受，并转换成2007/03/01
			format.setLenient(false);
			format.parse(dateTime);
		} catch (ParseException e) {
			convertSuccess = false;
		}
		return convertSuccess;
	}

	public static Boolean isValidDate(String dateTime, String formatStr) {
		boolean convertSuccess = true;
		SimpleDateFormat format = new SimpleDateFormat(formatStr);
		try {
			// 设置lenient为false. 否则SimpleDateFormat会比较宽松地验证日期，比如2007/02/29会被接受，并转换成2007/03/01
			format.setLenient(false);
			format.parse(dateTime);
		} catch (ParseException e) {
			convertSuccess = false;
		}
		return convertSuccess;
	}

	/**
	 * 比较两个时间字符串大小
	 *
	 * @param DATE1
	 * @param DATE2
	 * @return Boolean return true if DATE2 > DATE1 , but false
	 */
	public static Boolean compare_date(String DATE1, String DATE2) {
		return compare_date(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"), DATE1, DATE2);
	}

	/**
	 * 比较两个时间字符串大小等于
	 *
	 * @param DATE1
	 * @param DATE2
	 * @return Boolean return true if DATE2 >= DATE1 , but false
	 */
	public static Boolean compare_date2(String DATE1, String DATE2) {
		return compare_date2(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss"), DATE1, DATE2);
	}

	/**
	 * 比较两个时间字符串大小
	 *
	 * @param DATE1
	 * @param DATE2
	 * @return  return true if DATE2 > DATE1 , but false
	 */
	public static Boolean compare_date(SimpleDateFormat sdf, String DATE1, String DATE2) {
		if (sdf == null) {
			sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		}
		try {
			Date dt1 = sdf.parse(DATE1);
			Date dt2 = sdf.parse(DATE2);
			return dt1.getTime() < dt2.getTime();
		} catch (Exception exception) {
			exception.printStackTrace();
		}
		return true;
	}
	/**
	 * 比较两个时间字符串大小等于
	 *
	 * @param DATE1
	 * @param DATE2
	 * @return  return true if DATE2 >= DATE1 , but false
	 */
	public static Boolean compare_date2(SimpleDateFormat sdf, String DATE1, String DATE2) {
		if (sdf == null) {
			sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		}
		try {
			Date dt1 = sdf.parse(DATE1);
			Date dt2 = sdf.parse(DATE2);
			return dt1.getTime() <= dt2.getTime();
		} catch (Exception exception) {
			exception.printStackTrace();
		}
		return true;
	}


	 public static String getDistanceTimes(String str1,String str2,String lang) {
		 SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		 Date startDate;
		 Date enDate;
		 long day =0;
		 long hour = 0;
		 long min = 0;
		 long sec =0;
		 try {
			startDate = df.parse(str1);
			enDate = df.parse(str2);
			long time1 = startDate.getTime();
			long time2 = enDate.getTime();
			long diff;
			if (time1<time2) {
				diff = time2 - time1;
			}else {
				diff = time1 - time2;
			}
			day = diff/ (24 * 60 * 60 * 1000);
			hour = (diff / (60 * 60 * 1000) - day * 24);
			min =  ((diff / (60 * 1000)) - day * 24 * 60 - hour * 60);
			sec =  (diff/1000-day*24*60*60-hour*60*60-min*60);
		} catch (ParseException e) {
			e.printStackTrace();
		}
		if (lang.contains("CN")) {
			return day+""+"天"+hour+""+"时"+min+""+"分"+sec+""+"秒";
		}else if (lang.contains("HK")||lang.contains("TW")) {
			return day+""+"天"+hour+""+"時"+min+""+"分"+sec+""+"秒";
		}else {
			return day+""+"days"+hour+""+"hours"+min+""+"minutes"+sec+""+"seconds";
		}
	 }

	 /**
	  * 获取时间戳
	  * @author: saiuna
	  * @Date: 2020/9/18  14:37
	  */
	 public static Long StringToNumber(String dataTime) {
		 SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		 sdf.setTimeZone(TimeZone.getTimeZone("GMT"));
		 try {
			 return sdf.parse(dataTime).getTime();
		 } catch (ParseException e) {
			 throw new RuntimeException(e);
		 }
	 }

	/**
	 * 时间戳转日期
	 * @author: saiuna
	 * @Date: 2020/9/18  14:37
	 */
	public static String NumberToString(long dataTime) {
		try {
			//当前时间毫秒的时间戳转换为日期
			Date millisecondDate= new Date(dataTime);
			//格式化时间
			SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			String millisecondStrings = formatter.format(millisecondDate);
			return millisecondStrings;
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}



	/**
	 * 获取时间戳
	 * @author: saiuna
	 * @Date: 2020/9/18  14:37
	 */
	public static String StringToNumber(SimpleDateFormat sdf, String dataTime) {
		try {
			return sdf.parse(dataTime).getTime() + "";
		} catch (ParseException e) {
			throw new RuntimeException(e);
		}
	}

	/**
	 * 时分秒转秒数
	 * */
	public static int hmsStrToSeconds(String hms){
		String[] my =hms.split(":");
		int hour =Integer.parseInt(my[0]);
		int min =Integer.parseInt(my[1]);
		int sec =Integer.parseInt(my[2]);
		return hour*3600+min*60+sec;
	}


	/**
	 * 获取GMT 的SimpleDateFormat 实例
	 * @author: saiuna
	 * @Date: 2020/9/18  15:00
	 */
	public static SimpleDateFormat getUTC0SimpleDateFormat() {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		sdf.setTimeZone(TimeZone.getTimeZone("GMT"));
		return sdf;
	}

	/**
	 * 判断两个时间戳是否相差超过24小时
	 * @param timestamp1
	 * @param timestamp2
	 * @return
	 */
	public static boolean isTimeDifferenceGreaterThan24Hours(long timestamp1, long timestamp2) {
		// 计算两个时间戳的差值（取绝对值，确保差值为正）
		long difference = Math.abs(timestamp1 - timestamp2);
		// 24 小时的毫秒数
		long twentyFourHoursInMillis = 24 * 60 * 60 * 1000;
		// 判断差值是否大于 24 小时
		return difference > twentyFourHoursInMillis;
	}

	/**
	 * 获取日期与当前日期的天数差
	 * @author: saiuna
	 * @Date: 2020/11/17  14:27
	 */
	public static long diffDaysByMinDay(SimpleDateFormat sdf, Date nowTime, String serviceTime) {
		try {
			Date after = sdf.parse(serviceTime);
			return (after.getTime() - nowTime.getTime()) / (24 * 60 * 60 * 1000)+1;
		} catch (ParseException e) {
			throw new RuntimeException(e);
		}
	}

	/**
	 * 获取最小日期与当前日期的天数差
	 * @author: saiuna
	 * @Date: 2020/11/17  14:27
	 */
	public static long diffDaysByMinDay(SimpleDateFormat sdf, Date nowTime, String serviceTime, String platformTime) {
		try {
			long minTime;
			if (platformTime.equals(serviceTime)) {
				minTime = sdf.parse(platformTime).getTime();
			} else {
				Date before = sdf.parse(platformTime);
				Date after = sdf.parse(serviceTime);
				minTime = after.getTime() - before.getTime() > 0 ? before.getTime() : after.getTime();
			}
			return (minTime - sdf.parse(sdf.format(nowTime)).getTime()) / ONE_DAY_MILLISECOND;
		} catch (ParseException e) {
			throw new RuntimeException(e);
		}
	}


	/**
	 * 获取最小日期与当前日期的天数差
	 * @author: saiuna
	 * @Date: 2020/11/17  14:27
	 */
	public static long diffDaysByMinDay(String serviceTime) {
		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
		Date nowTime = new Date();
		try {
			Date after = sdf.parse(serviceTime);
			return (after.getTime() - nowTime.getTime()) / (24 * 60 * 60 * 1000)+1;
		} catch (ParseException e) {
			throw new RuntimeException(e);
		}
	}

	public static String getFormatTime(String pattern) {
		if (pattern == null) {
			pattern = GENERAL_FORMAT;
		}
		SimpleDateFormat s = new SimpleDateFormat(pattern);
		return s.format(new Date());
	}



	public static String dateTimeStringToUTC(String localTime) throws ParseException {
		Date date = null;
		SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		date = s.parse(localTime);
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(date);
		calendar.set(Calendar.HOUR, calendar.get(Calendar.HOUR) - 8);
		return s.format(calendar.getTime());
	}

	/**
	 * @return  当前时间 + （firstTime -  SecondTime）
	 * @author: saiuna
	 * @Date: 2021/1/12  17:35
	 */
	public static String addDiffTime(String firstTime, String SecondTime) {
		return addDiffTime(null, firstTime, SecondTime);
	}

	/**
	 * @return  当前时间 + （firstTime -  SecondTime）, return null if firstTime or secondTime is null
	 * @author: saiuna
	 * @Date: 2021/1/12  17:35
	 */
	public static String addDiffTime(SimpleDateFormat sdf, String firstTime, String secondTime) {
		if (CharSequenceUtil.isBlank(firstTime) || CharSequenceUtil.isBlank(secondTime)) {
			return null;
		}
		if (sdf == null) {
			sdf = new SimpleDateFormat(GENERAL_FORMAT);
		}
		try {
			Date first = sdf.parse(firstTime);
			Date second = sdf.parse(secondTime);
			long newTime = new Date().getTime() + (second.getTime() - first.getTime());
			return sdf.format(newTime);
		} catch (ParseException e) {
			e.printStackTrace();
		}
		return null;
	}

	/**
	 * 获取本地时区对应的UTC时间
	 * @author: saiuna
	 * @Date: 2021/1/20  10:56
	 */
	public static String getUTCTimeByTimeZone(Integer timeZoneOffset) {
		return getUTCTimeByTimeZone(null, timeZoneOffset, null);
	}

	/**
	 * 将指定时区的日期转换为UTC时间
	 * @param timeZoneOffset 单位为秒
	 * @author: saiuna
	 * @Date: 2021/1/13  15:00
	 */
	public static String getUTCTimeByTimeZone(Integer timeZoneOffset, String dateStr) {
		return getUTCTimeByTimeZone(null, timeZoneOffset, dateStr);
	}

	public static String getUTCTimeByTimeZone(SimpleDateFormat sdf, Integer timeZoneOffset, String dateStr) {
		if (sdf == null) {
			sdf = new SimpleDateFormat(GENERAL_FORMAT);
		}
		Integer zone = (timeZoneOffset * -1) / 3600;
		Date date = CharSequenceUtil.isBlank(dateStr) ? new Date() : stringToDateTime(dateStr);
		Calendar calendar = GregorianCalendar.getInstance();
		calendar.setTime(date);
		calendar.add(Calendar.HOUR, zone);
		return sdf.format(calendar.getTime());
	}

	/**
	 * 根据 timeZoneSecond 获取对应时区的当前时间
	 * @param timeZoneOffset 秒
	 * @return
	 */
	public static Date getDateLocalTimeByTimeZone(Integer timeZoneOffset) {
		return getDateLocalTimeByTimeZone(timeZoneOffset, 0, -1);
	}

	/**
	 *
	 * @param timeZoneOffset 时区
	 * @param amount 增加的数
	 * @param field  增加的单位，年，月，日，分钟，小,Calendar类的常量
	 * @author: saiuna
	 * @Date: 2021/1/13  13:59
	 */
	public static Date getDateLocalTimeByTimeZone(Integer timeZoneOffset, int amount, int field) {

		int newTime = timeZoneOffset * 1000;
		String[] ids = TimeZone.getAvailableIDs(newTime);
		TimeZone timeZone  = ids.length == 0 ? TimeZone.getDefault() : new SimpleTimeZone(newTime, ids[0]);
		Calendar cal = GregorianCalendar.getInstance(timeZone);
		if (field != -1 && amount > 0) {
			cal.add(field, amount);
		}
		return cal.getTime();
	}


	/**
	 * 获取指定天数的23：59：59分
	 * @author: saiuna
	 * @Date: 2021/1/28  15:29
	 */
	public static String addAndInitLastTime(int amount, int field) {
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(new Date());
		if (amount != 0) {
			calendar.add(field, amount);
		}
		calendar.set(Calendar.HOUR, 23);
		calendar.set(Calendar.MINUTE, 59);
		calendar.set(Calendar.SECOND, 59);
		return dateTimeToString(calendar.getTime());
	}

	public static String addAndInitLastTime(String dateStr, int amount, int field) {
		Date date = stringToDateTime(dateStr);
		Calendar calendar = Calendar.getInstance();

		calendar.setTime(date);
		if (amount != 0) {
			calendar.add(field, amount);
		}
		calendar.set(Calendar.HOUR_OF_DAY, 23);
		calendar.set(Calendar.MINUTE, 59);
		calendar.set(Calendar.SECOND, 59);
		return dateTimeToString(calendar.getTime());
	}

	public static Date addAndInitLastTimeDate(String dateStr, int amount, int field) {
		Date date = stringToDateTime(dateStr);
		Calendar calendar = Calendar.getInstance();

		calendar.setTime(date);
		if (amount != 0) {
			calendar.add(field, amount);
		}
		calendar.set(Calendar.HOUR_OF_DAY, 23);
		calendar.set(Calendar.MINUTE, 59);
		calendar.set(Calendar.SECOND, 59);
		return calendar.getTime();
	}

	public static String addAndInitFirstime(String dateStr, int amount, int field) {
		Date date = stringToDateTime(dateStr);
		Calendar calendar = Calendar.getInstance();

		calendar.setTime(date);
		if (amount != 0) {
			calendar.add(field, amount);
		}
		calendar.set(Calendar.HOUR_OF_DAY, 00);
		calendar.set(Calendar.MINUTE, 00);
		calendar.set(Calendar.SECOND, 00);
		return dateTimeToString(calendar.getTime());
	}

	/**
	 * 是否相差一小时， return true if  greater one hour
	 * @author: saiuna
	 * @Date: 2021/1/28  15:41
	 */
	public static boolean checkIsGreaterOneHour(String startTime, String endTime){

		long nd = 1000 * 24 * 60 * 60;
		long nh = 1000 * 60 * 60;
//		long nm = 1000 * 60;
		// long ns = 1000;
		// 获得两个时间的毫秒时间差异
		Date start = stringToDateTime(startTime);
		Date end = stringToDateTime(endTime);

		long diff = end.getTime() - start.getTime();
		// 计算差多少天
		if (diff / nd > 0) {
			return true;
		}
		// 计算差多少小时
		long hour = diff % nd / nh;
		if (hour > 0) {
			return true;
		}

		return false;
	}

	/**
	 * 比较第一个日期是否小于第二个日期
	 * @return true-小于;false-大于
	 * @author saiuna
	 * @Date: 2021/3/4  11:10
	 */
	public static boolean localDateIsBefore(LocalDate firstDate, LocalDate secondDate) {
		return firstDate.isBefore(secondDate);
	}

	/**
	 * 比较第一个日期是否小于第二个日期- 严格按照格式 "yyyy-MM-dd"
	 * @return true if this date is before the specified date, attention: false if params is isbank
	 * @author saiuna
	 * @Date: 2021/3/4  11:10
	 */
	public static boolean localDateIsBefore(String firstDate, String secondDate) {
		if (CharSequenceUtil.isBlank(firstDate) || CharSequenceUtil.isBlank(secondDate)) {
			return false;
		}
		return localDateIsBefore(LocalDate.parse(firstDate), LocalDate.parse(secondDate));
	}

	/**
	 * 计算secondDate 与 firstDate 的天数差 - 严格按照格式 "yyyy-MM-dd"
	 * @param isSubstring 是否切割为yyyy-MM-dd
	 * @author saiuna
	 * @Date: 2021/3/4  11:10
	 */
	public static long diffLocalDate(String firstDate, String secondDate, boolean isSubstring) {
		if (isSubstring) {
			firstDate = firstDate.substring(0, 10);
			secondDate = secondDate.substring(0, 10);
		}
		return LocalDate.parse(secondDate).toEpochDay() - LocalDate.parse(firstDate).toEpochDay();
	}

//	public static long diffLocalDate(LocalDateTime firstDate, LocalDateTime secondDate) {
//		return secondDate.toLocalDate().toEpochDay() - firstDate.toLocalDate().toEpochDay();
//	}


	/**
	 * 计算secondDate 与 firstDate 的天数差 - 严格按照格式 "yyyy-MM-dd"
	 * <br/> 默认获取前10位
	 * @author saiuna
	 * @Date: 2021/3/4  11:10
	 */
	public static long diffLocalDate(String firstDate, String secondDate) {
		return diffLocalDate(firstDate, secondDate, true);
	}

	public static String timestampToStDate(SimpleDateFormat sdf, Long timestamp) {
		return sdf.format(new Date(timestamp));
	}
	public static String timestampToStDate(String format, Long timestamp) {
		SimpleDateFormat sdf=new SimpleDateFormat(format);
		return sdf.format(new Date(timestamp));
	}

	/**
	 * 获取两个时间之间的所有月份，并以"yyyy-MM"的格式展现出来
	 */
//	public static List<String> getMonthBetween(String minDate, String maxDate) throws Exception {
//		ArrayList<String> result = new ArrayList<String>();
//		SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");//格式化为年月
//
//		Calendar min = Calendar.getInstance();
//		Calendar max = Calendar.getInstance();
//
//		min.setTime(sdf.parse(minDate));
//		min.set(min.get(Calendar.YEAR), min.get(Calendar.MONTH), 1);
//
//		max.setTime(sdf.parse(maxDate));
//		max.set(max.get(Calendar.YEAR), max.get(Calendar.MONTH), 2);
//
//		Calendar curr = min;
//		while (curr.before(max)) {
//			result.add(sdf.format(curr.getTime()));
//			curr.add(Calendar.MONTH, 1);
//		}
//
//		return result;
//	}

		/**
	 * 获取两个时间之间的所有月份，并以"yyyy-MM"的格式展现出来
	 */
	public static List<String> getMonthBetween(String minDate, String maxDate){
		ArrayList<String> result = new ArrayList<String>();
		try {
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM");//格式化为年月
			Calendar min = Calendar.getInstance();
			Calendar max = Calendar.getInstance();
			min.setTime(sdf.parse(minDate));
			min.set(min.get(Calendar.YEAR), min.get(Calendar.MONTH), 1);
			max.setTime(sdf.parse(maxDate));
			max.set(max.get(Calendar.YEAR), max.get(Calendar.MONTH), 2);
			Calendar curr = min;
			while (curr.before(max)) {
				result.add(sdf.format(curr.getTime()));
				curr.add(Calendar.MONTH, 1);
			}
		} catch (Exception e){
			log.error("getMonthBetween error!!!minDate:{},maxDate:{}", minDate, maxDate, e);
		}
		return result;
	}

	public static String UTCToCST(String UTCStr, String sourceFormat,String targetFormat) {
		Date date = null;
		SimpleDateFormat sdf = new SimpleDateFormat(sourceFormat);
		try {
			date = sdf.parse(UTCStr);
		}catch (Exception e){
			e.printStackTrace();
		}

		Calendar calendar = Calendar.getInstance();
		calendar.setTime(date);
		calendar.set(Calendar.HOUR, calendar.get(Calendar.HOUR) + 8);
		//calendar.getTime() 返回的是Date类型，也可以使用calendar.getTimeInMillis()获取时间戳
		SimpleDateFormat targetSdf = new SimpleDateFormat(targetFormat);
		return targetSdf.format(calendar.getTime());
	}

	/**
	 * 获取dateTime所在月份的所有日期，格式为yyyy-MM-dd
	 * @param dateTime 目标日期(String or Date)，精确到天
	 * @return List<String>
	 * @throws ParseException String转Date格式有误
	 * @date 2022/01/17
	 * @author Liuyadai
	 */
	public static List<String> getMonthDaysByDateTime(Object dateTime) throws ParseException {
		if (dateTime == null) {
			throw new IllegalArgumentException("dateTime is not null");
		}

		SimpleDateFormat toDateFormat = new SimpleDateFormat("yyyy-MM-dd");
		SimpleDateFormat toStringFormat = new SimpleDateFormat("yyyy-MM");
		List<String> monthDaysList = new ArrayList<>();
		Date targetDate = null;
		// 获取目标日期
		if (dateTime instanceof Date) {
			targetDate = (Date) dateTime;
		} else {
			targetDate = toDateFormat.parse(dateTime.toString());
		}
		// 获取目标月份天数
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(targetDate);
		int actualMaximum = calendar.getActualMaximum(Calendar.DAY_OF_MONTH);
		// 获取年月yyyy-MM
		String monthFormat = toStringFormat.format(targetDate);
		// 循环拼接日期
		for (int i = 1; i <= actualMaximum; i++) {
			String dayFormat = monthFormat + String.format("-%02d", i);
			monthDaysList.add(dayFormat);
		}

		return monthDaysList;
	}

	/**
	 * 获取startTime-endTime之间的所有日期，格式yyyy-MM-dd
	 * @param startTime 开始时间
	 * @param endTime 	结束时间
	 * @return List<String>
	 * @throws ParseException String转Date格式有误
	 * @date 2022/01/17
	 * @author Liuyadai
	 */
	public static List<String> getDaysByTimeInterval(String startTime, String endTime) throws ParseException {
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
		// 字符串转日期类型
		Date startDay = format.parse(startTime);
		Date endDay = format.parse(endTime);
		// 初始化Calendar
		Calendar calendar = Calendar.getInstance();
		calendar.setTime(startDay);

		List<String> daysList = new ArrayList<>();
		Date tempTime = calendar.getTime();
		while (tempTime.before(endDay)) {
			daysList.add(format.format(tempTime));
			calendar.add(Calendar.DAY_OF_MONTH, 1);
			tempTime = calendar.getTime();
		}
		daysList.add(format.format(endDay));

		return daysList;
	}

	public static String getLastDayOfMonth(String yearMonth) {
		int year = Integer.parseInt(yearMonth.split("-")[0]);  //年
		int month = Integer.parseInt(yearMonth.split("-")[1]); //月
		Calendar cal = Calendar.getInstance();
		// 设置年份
		cal.set(Calendar.YEAR, year);
		// 设置月份
		// cal.set(Calendar.MONTH, month - 1);
		cal.set(Calendar.MONTH, month); //设置当前月的上一个月
		// 获取某月最大天数
		//int lastDay = cal.getActualMaximum(Calendar.DATE);
		int lastDay = cal.getMinimum(Calendar.DATE); //获取月份中的最小值，即第一天
		// 设置日历中月份的最大天数
		//cal.set(Calendar.DAY_OF_MONTH, lastDay);
		cal.set(Calendar.DAY_OF_MONTH, lastDay - 1); //上月的第一天减去1就是当月的最后一天
		// 格式化日期
		SimpleDateFormat sdf = new SimpleDateFormat(YMD_FORMAT);
		return sdf.format(cal.getTime());
	}

	/**
	 * 校验日期格式
	 * @param sDate  日期
	 * @param format 格式
	 */
	public static boolean validIsDate(String sDate, String format) {
		if (sDate == null) {
			return false;
		}
		DateFormat formatter = new SimpleDateFormat(format);
		try {
			Date date = formatter.parse(sDate);
			return sDate.equals(formatter.format(date));
		} catch (Exception e) {
			return false;
		}
	}

	/**
	 * 获取时间所在月的第一天
	 */
	public static Date getBeginOfMonth(String date) {
		Calendar calendar = Calendar.getInstance();
		calendar.set(Calendar.YEAR, Integer.parseInt(date.substring(0, 4)));
		calendar.set(Calendar.MONTH, Integer.parseInt(date.substring(5, 7)));
		calendar.set(Calendar.DAY_OF_MONTH, 1);
		return calendar.getTime();
	}

	/**
	 * 根据所传时间获取所在月的所有日期（yyyy-MM-dd）
	 *
	 * @param dateTime yyyy-MM-dd HH:mm:ss 格式
	 */
	public static List<String> getAllDaysInMonth(String dateTime) {
		LocalDate date = LocalDate.parse(dateTime, GENERAL_FORMATTER);

		int year = date.getYear();
		int month = date.getMonthValue();
		int dayOfMonthLength = date.lengthOfMonth();

		List<String> days = new ArrayList<>();
		for (int i = 1; i <= dayOfMonthLength ; i++) {
			LocalDate day = LocalDate.of(year, month, i);
			days.add(day.format(YMD_FORMATTER));
		}
		return days;
	}

	/**
	 * 根据所传时间获取所在周的一周的日期（yyyy-MM-dd）
	 */
	public static List<String> getAllDaysInWeek(String dateTime) {
		Date mdate = stringToDateTime(dateTime);
		int b = mdate.getDay();
		Date fdate;
		List<String> list = new ArrayList<>();
		Long fTime = mdate.getTime() - (long) b * 24 * 3600 * 1000;
		for (int a = 1; a <= 7; a++) {
			fdate = new Date();
			fdate.setTime(fTime + (a * 24 * 3600 * 1000));
			list.add(a-1, dateTimeToString(fdate).substring(0, 10));
		}
		return list;
	}

	/**
	 * 根据所传时间获取本周第一天零点，并转换成UTC时间
	 */
	public static String getUTCFirstDayOfWeek(Integer timeZoneSecond) {
		Calendar calendar = Calendar.getInstance();
		SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

		calendar.set(Calendar.DAY_OF_WEEK, timeZoneSecond);
		calendar.set(Calendar.HOUR_OF_DAY, 0);
		calendar.set(Calendar.MINUTE, 0);
		calendar.set(Calendar.SECOND, 0);
		String firstDayOfWeek = df.format(calendar.getTime());

		return getUTCTimeByTimeZone(timeZoneSecond, firstDayOfWeek);
	}


	public static String getDatePoor(Date startDate, Date endDate,String lang) {

		long nd = 1000 * 24 * 60 * 60;
		long nh = 1000 * 60 * 60;
		long nm = 1000 * 60;
		// long ns = 1000;
		// 获得两个时间的毫秒时间差异
		long diff = endDate.getTime() - startDate.getTime();
		// 计算差多少天
		long day = diff / nd;
		// 计算差多少小时
		long hour = diff % nd / nh;
		// 计算差多少分钟
		Long min = diff % nd % nh / nm;
//		// 计算差多少秒//输出结果
//		Long mymint = diff/1000/60;
//		int intValue = mymint.intValue();
		if (lang.contains("CN") || lang.contains("cn")) {
			return day+""+"天"+hour+""+"时"+min+""+"分";
		}else if (lang.contains("HK")||lang.contains("TW")) {
			return day+""+"天"+hour+""+"時"+min+""+"分";
		}else {
			return day+""+"days"+hour+""+"hours"+min+""+"minutes";
		}
	}

	public static Date parseString(String date) throws ParseException {
		SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Date parse = df.parse(date);
		return parse;
	}

	/**
	 * 通过自然月方式计算年月日的时间差
	 */
	public static int[] diffYearMonthDay(String afterStr, String beforeStr) {

		Calendar after = Calendar.getInstance();
		Calendar before = Calendar.getInstance();
		after.setTime(stringToDateTime(afterStr));
		before.setTime(stringToDateTime(beforeStr));

		int day = after.get(Calendar.DAY_OF_MONTH) - before.get(Calendar.DAY_OF_MONTH);
		int month = after.get(Calendar.MONTH) - before.get(Calendar.MONTH);
		int year = after.get(Calendar.YEAR) - before.get(Calendar.YEAR);

		if (day < 0) {
			month -= 1;
			after.add(Calendar.MONTH, -1);
			day = day + after.getActualMaximum(Calendar.DAY_OF_MONTH);

			if (day < 0) {
				month -= 1;
				after.add(Calendar.MONTH, -1);
				day = day + after.getActualMaximum(Calendar.DAY_OF_MONTH);
			}

		}

		if (month < 0) {
			month = (month + 12) % 12;
			year--;
		}

		int[] ymd = new int[3];
		ymd[0] = year;
		ymd[1] = month;
		ymd[2] = day;
		return ymd;
	}

	public static String getEndOfDay(){
		return getEndOfDay("yyyy-MM-dd HH:mm:ss");
	}

	// 获取当天的 23:59:59 时间
	public static String getEndOfDay(String format) {
		Calendar calendar = Calendar.getInstance();
		calendar.set(Calendar.HOUR_OF_DAY, 23);
		calendar.set(Calendar.MINUTE, 59);
		calendar.set(Calendar.SECOND, 59);
		calendar.set(Calendar.MILLISECOND, 999);
		SimpleDateFormat sdf = new SimpleDateFormat(format);
		Date time = calendar.getTime();
		return sdf.format(time);
	}
	public static String getThirtyDaysAgo() {
		return getThirtyDaysAgo("yyyy-MM-dd HH:mm:ss");
	}

	// 获取往前推 30 天的时间
	public static String getThirtyDaysAgo(String format) {
		Calendar calendar = Calendar.getInstance();
		calendar.add(Calendar.DAY_OF_MONTH, -30);
		calendar.set(Calendar.HOUR_OF_DAY, 0);
		calendar.set(Calendar.MINUTE, 0);
		calendar.set(Calendar.SECOND, 0);
		calendar.set(Calendar.MILLISECOND, 0);
		SimpleDateFormat sdf = new SimpleDateFormat(format);
		Date time = calendar.getTime();
		return sdf.format(time);
	}

	public static String removeMillisecond(String date) {
		return StringUtil.isBlank(date) ? "" : date.substring(0, GENERAL_FORMAT_LENGTH);
	}

	public static void main(String[] args) throws ParseException {


		System.out.println(string2LocalDateTime("2022-12-06"));

		System.out.println(DateUtil.parseLocalDateTime("2022-12-06", YMD_FORMAT));

		//		String sDate = "2022-18-09";
//		String format = "yyyy-mm-dd";
//
//		boolean b = validIsDate(sDate, format);
//		System.out.println(b);
//		int dayOfMonth = getDayOfMonth(new Date());
//		System.out.println(dayOfMonth);
//
//		DateTime dateTime = DateUtil.beginOfMonth(new Date());
//		System.out.println(dateTime);

//		String date = "2022-08-06";
//		String substring = date.substring(0, 4);
//		System.out.println(substring);
//		String subString = date.substring(5, 7);
//		System.out.println(subString);
//		Date beginOfMonth = getBeginOfMonth(date);
//		SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
//		String dateString = formatter.format(beginOfMonth);
//		System.out.println(dateString);

//		Date sd = DateTimeUtil.parseDate("2022-12-06", "yyyy-MM-dd");
//		String firstDayOfMonth = DateUtil.beginOfMonth(sd).toString("yyyy-MM-dd");
//		System.out.println(firstDayOfMonth);

//		System.out.println(getDayCountByRange("2022-11-01 00:00:00", "2022-11-29 23:00:00"));

//		System.out.println(getNowTimeWholeHour());
	}
	
	/**
	 * 获取当前时间前多少分钟
	 * @param field  日历字段
	 * @param amount 要添加到字段的日期或时间量
	 * @return long
	 */
	public static long getBeforeTime(int field, int amount) {
		Calendar beforeTime = Calendar.getInstance();
		beforeTime.add(field, amount);
		return beforeTime.getTime().getTime();
	}

	/**
	 * 将指定时间转换为时间戳
	 * @param formatTime
	 * @param format
	 */
	public static long getLongTime(String formatTime, String format){
		if (format == null){
			format = GENERAL_FORMAT;
		}
		return DateUtil.parse(formatTime, GENERAL_FORMAT).getTime();
	}
	/**
	 * 获取客户所在时区的当前时间戳（毫秒）
	 *
	 * @param timeZoneSecond 客户时区相对于 UTC0 的秒数差（如东八区=+28800）
	 * @return 客户时区的当前时间戳（毫秒）
	 */
	public static long getClientTimestamp(int timeZoneSecond) {
		// 1. 获取服务器当前时间（UTC+8）
		long serverCurrentTime = System.currentTimeMillis();

		// 2. 转换为 UTC0 时间戳（减去东八区偏移）
		long utc0Timestamp = serverCurrentTime - (8 * 3600 * 1000L);

		// 3. 转换为客户时区时间戳（加上客户的时区偏移）
        return utc0Timestamp + (timeZoneSecond * 1000L);
	}

	/**
	 * 将时间差（毫秒）转换为 "X天X时X分" 格式
	 *
	 * @param diffMillis 时间差（毫秒）
	 * @return 格式化后的字符串（如 "462天23时37分"）
	 */
	public static String formatTimeDuration(long diffMillis, String lang) {
		// 1. 计算天数、小时、分钟
		long seconds = diffMillis / 1000;
		// 1天 = 86400秒
		long days = seconds / 86400;
		long remainingSeconds = seconds % 86400;
		// 1小时 = 3600秒
		long hours = remainingSeconds / 3600;
		long minutes = (remainingSeconds % 3600) / 60;

		// 2. 拼接字符串
		if (lang.contains("CN") || lang.contains("cn")) {
			return String.format(CN_DURATION_FORMAT, days, hours, minutes);
		} else if (lang.contains("HK") || lang.contains("TW")) {
			return String.format(HK_DURATION_FORMAT, days, hours, minutes);
		} else {
			return String.format(EN_DURATION_FORMAT, days, hours, minutes);
		}
	}

	/**
	 * 将 UTC 时间转换为客户时区时间（传入秒级时区偏移量）
	 *
	 * @param utcTimeStr UTC 时间字符串（格式：yyyy-MM-dd HH:mm:ss）
	 * @param timeZoneOffsetSeconds 时区偏移量（秒，如 UTC+8 传入 28800）
	 * @return 客户时区的时间字符串
	 */
	public static String convertUtcToClientTime(String utcTimeStr, int timeZoneOffsetSeconds) {
		// 解析 UTC 时间字符串
		LocalDateTime utcTime = LocalDateTime.parse(utcTimeStr, FULL_DATE_TIME_FORMATTER);

		// 转换为 ZonedDateTime（UTC 时区）
		ZonedDateTime utcZoned = utcTime.atZone(ZoneOffset.UTC);

		// 计算客户时区的时间
		ZonedDateTime clientZoned = utcZoned.withZoneSameInstant(ZoneOffset.ofTotalSeconds(timeZoneOffsetSeconds));

		// 返回格式化后的时间字符串
		return clientZoned.format(FULL_DATE_TIME_FORMATTER);
	}


	/**
	 * 获取昨天16:00:00的LocalDateTime对象
	 */
	public static LocalDateTime getYesterday1600() {
		return LocalDateTime.now()
				.minusDays(1)  // 减去1天
				.withHour(16)  // 设置小时为16
				.withMinute(0) // 设置分钟为0
				.withSecond(0) // 设置秒为0
				.withNano(0);  // 设置纳秒为0
	}

	/**
	 * 获取昨天16:00:00的字符串（默认格式：yyyy-MM-dd HH:mm:ss）
	 */
	public static String getYesterday1600Str() {
		return getYesterday1600Str("yyyy-MM-dd HH:mm:ss");
	}

	/**
	 * 获取昨天16:00:00的字符串（自定义格式）
	 * @param pattern 时间格式，如："yyyy-MM-dd HH:mm:ss"
	 */
	public static String getYesterday1600Str(String pattern) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
		return getYesterday1600().format(formatter);
	}

}
