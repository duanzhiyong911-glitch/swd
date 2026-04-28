package com.swd.ljdw.protocol.util;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import lombok.extern.slf4j.Slf4j;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
/**
 * 时间工具类
 * @author Leon
 * 2018年12月20日 下午3:17:51
 */
@Slf4j
public class DateTimeUtil {
	// 定义 UTC+8 时区 (中国标准时间、北京时间)
	private static final ZoneId ZONE_UTC8 = ZoneId.of("Asia/Shanghai");
	// 定义 UTC 时区
	private static final ZoneId ZONE_UTC = ZoneId.of("UTC");
	// 默认日期时间格式
	private static final String DEFAULT_PATTERN = "yyyy-MM-dd HH:mm:ss";
	// 预定义的格式化器
	private static final DateTimeFormatter DEFAULT_FORMATTER = DateTimeFormatter.ofPattern(DEFAULT_PATTERN);

	public static final String PURE_DATETIME_MINUTE_PATTERN = "yyMMddHHmmss";

	/**获取当前时间*/
	public static String getNowTime() {
		SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		return s.format(new Date());
	}

	/**获取当前时间*/
	public static String getNowTimeyyyyMMdd() {
		SimpleDateFormat sDay1 = new SimpleDateFormat("yyyyMMdd");
		return sDay1.format(new Date());
	}

	/**获取当前时间(yyyy-MM-dd)*/
	public static String getNowTimeYMD() {
		SimpleDateFormat sDay = new SimpleDateFormat("yyyy-MM-dd");
		return sDay.format(new Date());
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

	/**指定时间(yyyy-MM-dd HH:mm:ss)*/
	public static String getTimeByByte(byte[] dateTime) {
		String[] time = HexStringUtils.splitHexString(dateTime).split("-");
		return "20"+time[0]+"-"+time[1]+"-"+time[2]+" "+time[3]+":"+time[4]+":"+time[5];
	}

	/**获取两个时间差：秒*/
	public static int getTime(String time1, String time2) {
		SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		int time = 0;
		try {
			time = (int) (s.parse(time2).getTime() - s.parse(time1).getTime()) / 1000;
		} catch (ParseException e) {
			log.error("时间转换出错", e);
		}
		return time;
	}

	/** 日期转字符串 */
	public static Date stringToDateTime(String dateTime) {
		SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		Date date;
		try {
			date = s.parse(dateTime);
			return date;
		} catch (ParseException e) {
			throw new RuntimeException(e);
		}
	}

	public static Date bcdStringToDateTime(String bcdDateTime) {
		SimpleDateFormat s = new SimpleDateFormat("yyMMddHHmmss");
		Date date = null;
		try {
			date = s.parse(bcdDateTime);
		} catch (ParseException e) {
			throw new RuntimeException(e);
		}
		return date;
	}

	public static String bcdStringToDateStr(String bcdDateTime) {
		// 定义输入格式和输出格式
		SimpleDateFormat inputFormat = new SimpleDateFormat("yyMMddHHmmss");
		SimpleDateFormat outputFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		String formattedDate = null;
		try {
			// 解析输入字符串为 Date 对象
			Date date = inputFormat.parse(bcdDateTime);
			// 格式化 Date 对象为输出格式的字符串
			formattedDate = outputFormat.format(date);
		} catch (ParseException e) {
			throw new RuntimeException(e);
		}
		return formattedDate;
	}

	public static Date bcdUTCStringToDateTime(String bcdDateTime) {
		SimpleDateFormat s = new SimpleDateFormat("yyMMddHHmmss");
		s.setTimeZone(TimeZone.getTimeZone("GMT"));
		Date date = null;
		try {
			date = s.parse(bcdDateTime);
			return date;
		} catch (ParseException e) {
			throw new RuntimeException(e);
		}
	}

	public static Date UTCStringToDateTime(String dateTime) {
		SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		s.setTimeZone(TimeZone.getTimeZone("GMT"));
		Date date = new Date();
		try {
			date = s.parse(dateTime);
			return date;
		} catch (ParseException e) {
			throw new RuntimeException(e);
		}
	}

	/** 字符串转日期类型 */
	public static String DateTimeToString(Date d) {
		SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		return s.format(d);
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
     * @param afterStr
     *            作为减数
     * @param beforeStr
     *            作为被减数
     * @return 两个日期相差天数
     */
    public static long diffDays(String afterStr, String beforeStr) {
    	SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
    	Date after = new Date();
    	Date before= new Date();
		try {
			after = sdf.parse(afterStr);
			before = sdf.parse(beforeStr);
		} catch (ParseException e) {
			throw new RuntimeException(e);
		}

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

		return DateTimeToString(calendar.getTime());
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
		Date dBefore = new Date();
		Calendar calendar = Calendar.getInstance(); //得到日历
		calendar.setTime(dNow);//把当前时间赋给日历
		calendar.add(calendar.MONTH, -interval); //设置为前3月
		dBefore = calendar.getTime(); //得到前3月的时间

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
		SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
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

	/**获取当前GMT时间*/
	public static String getUTCTime(Long time) {
		TimeZone gmtTime = TimeZone.getTimeZone("GMT");
		Date date = new Date(time);
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		format.setTimeZone(gmtTime);
		return format.format(date);
	}
	/**时间戳转日期格式字符串*/
	public static String timeStampDate(Long time) {
		Date date = new Date(time);
		SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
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

	public static String getBcdUTCNowTime() {
		TimeZone gmtTime = TimeZone.getTimeZone("GMT");
		Date date = new Date();
		SimpleDateFormat format = new SimpleDateFormat("yyMMddHHmmss");
		format.setTimeZone(gmtTime);
		return format.format(date);
	}

	public static String dateToBcdUTCTime(Date time) {
		SimpleDateFormat format = new SimpleDateFormat("yyMMddHHmmss");
		return format.format(time);
	}

	/**获取当前GMT时间*/
	public static String getUTCNowTimeWithoutMark() {
		TimeZone gmtTime = TimeZone.getTimeZone("GMT");
		Date date = new Date();
		SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmmss");
		format.setTimeZone(gmtTime);
		return format.format(date);
	}

	/**获取当前GMT时间*/
	public static String getUTCNowTimeHHMMSS() {
		TimeZone gmtTime = TimeZone.getTimeZone("GMT");
		Date date = new Date();
		SimpleDateFormat format = new SimpleDateFormat("HHmmss");
		format.setTimeZone(gmtTime);
		return format.format(date);
	}
	/**UTC0时间转换为客户本地时间*/
	public static String converUtC0ToLoaclTime(String dateTime,Integer timeZoneSecond) {
		try {
			SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
			Long time = format.parse(dateTime).getTime()+timeZoneSecond*1000;
			return format.format(new Date(time));
		} catch (ParseException e) {
			e.printStackTrace();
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
		SimpleDateFormat s = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
		List<String> result = new ArrayList<String>();

		try{
			SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
			/**开始日期*/
			Calendar tempStart = Calendar.getInstance();
			tempStart.setTime(s.parse(start));
			/**结束日期*/
			Calendar tempEnd = Calendar.getInstance();
			tempEnd.setTime(s.parse(end));

			while (tempStart.before(tempEnd)) {
				result.add(sdf.format(new Date(tempStart.getTimeInMillis())));
				tempStart.add(Calendar.DAY_OF_YEAR, 1);
			}
		}catch(Exception e){
			e.printStackTrace();
		}
	    return result;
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

	/**
	 * 老旧的硬件设备会因为GPS周期翻转导致时间错误（1024周，约等于19.7年），供应商重启授时服务器或者GPS授时也处理不了问题
	 * 平台这里做了兼容处理，1024周=7168天
	 */
	public static long fixGpsTimeReset(long longTime) {
		Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("GMT"));
		cal.setTimeInMillis(longTime);
		int year = cal.get(Calendar.YEAR);
		if (year < 2015) {
			cal.add(Calendar.DATE, 7168);
			return cal.getTimeInMillis();
		} else {
			return longTime;
		}
	}

	public static void main(String[] args) {
		System.out.println(getUTCNowTimeHHMMSS());
	}

	/**
	 * 根据时间获得byte数组
	 * @param time 时间
	 * @return YY-MM-DD-HH-MM-SS 字节数组
	 */
	public static byte[] getBytesByString(Date time) {
		return BCD8421Operater.stringBcd(dateToBcdUTCTime(time));
	}

	/**
	 * 根据时间获取日期
	 * @param time
	 * @return
	 */
	public static String getDate(Date time) {
		if (time != null) {
			SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
			return format.format(time);
		}
		return null;
	}

	/**
	 * 获取日期时间 格式：yyyyMMddHHmmss
	 * @param time
	 * @return
	 */
	public static String getDateTime(Date time) {
		if (time != null) {
			SimpleDateFormat format = new SimpleDateFormat("yyyyMMddHHmmss");
			return format.format(time);
		}
		return null;
	}

	public static String convertToDateTime(String inputDate) {
		SimpleDateFormat format = new SimpleDateFormat(PURE_DATETIME_MINUTE_PATTERN);
		return DateUtil.format(DateUtil.parse(inputDate, format), DatePattern.NORM_DATETIME_PATTERN);
    }

	/**
	 * 将 UTC+8 时间字符串转换为 UTC 时间字符串 (默认格式)
	 * @param utc8TimeString UTC+8 时间字符串 (格式: "yyyy-MM-dd HH:mm:ss")
	 * @return UTC 时间字符串 (格式: "yyyy-MM-dd HH:mm:ss")
	 */
	public static String convertUTC8StringToUTCString(String utc8TimeString) {
		LocalDateTime localDateTime = LocalDateTime.parse(utc8TimeString, DEFAULT_FORMATTER);
		ZonedDateTime utc8ZonedDateTime = localDateTime.atZone(ZONE_UTC8);
		ZonedDateTime utcZonedDateTime = utc8ZonedDateTime.withZoneSameInstant(ZONE_UTC);
		return utcZonedDateTime.format(DEFAULT_FORMATTER);
	}

	/**
	 * 将 UTC+8 时间字符串转换为 UTC 时间字符串 (自定义格式)
	 * @param utc8TimeString UTC+8 时间字符串
	 * @param pattern 时间格式模式
	 * @return UTC 时间字符串
	 */
	public static String convertUTC8StringToUTCString(String utc8TimeString, String pattern) {
		DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
		LocalDateTime localDateTime = LocalDateTime.parse(utc8TimeString, formatter);
		ZonedDateTime utc8ZonedDateTime = localDateTime.atZone(ZONE_UTC8);
		ZonedDateTime utcZonedDateTime = utc8ZonedDateTime.withZoneSameInstant(ZONE_UTC);
		return utcZonedDateTime.format(formatter);
	}
}
