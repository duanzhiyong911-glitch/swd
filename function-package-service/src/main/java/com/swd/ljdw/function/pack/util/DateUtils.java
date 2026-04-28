package com.swd.ljdw.function.pack.util;

import cn.hutool.core.date.DateField;
import cn.hutool.core.date.DateUtil;
import cn.hutool.json.JSONUtil;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.function.pack.service.RedisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.Objects;
import java.util.Optional;

/**
 * @ClassName DateUtils
 * @Author wuyz
 * @Date 2023/4/7 16:19
 **/
@Component
public class DateUtils {


    private static RedisService redisService;

    public static Date currentExpireToNextMonthZeroTime(Long carId, Date validDate) {
        String s = redisService.get(RedisConstant.REDIS_TOKEN_CAR + carId);
        if (Objects.isNull(s)){
            Date nextMonth = DateUtil.offset(validDate, DateField.MONTH, 1);
            Date beginOfDay = DateUtil.beginOfDay(DateUtil.beginOfMonth(nextMonth));
            return beginOfDay;
        }
        int timeZoneSecond = (int)Optional.ofNullable(JSONUtil.parseObj(s).get("timeZoneSecond")).orElse(0);
        if (timeZoneSecond == 0) {
            Date nextMonth = DateUtil.offset(validDate, DateField.MONTH, 1);
            Date beginOfDay = DateUtil.beginOfDay(DateUtil.beginOfMonth(nextMonth));
            return beginOfDay;
        }else if (timeZoneSecond > 0) {
            Date nextMonth = DateUtil.offset(validDate, DateField.MONTH, 2);
            Date beginOfDay = DateUtil.beginOfDay(DateUtil.beginOfMonth(nextMonth));
            return DateUtil.offsetSecond(beginOfDay,- timeZoneSecond);
        }else {
            Date nextMonth = DateUtil.offset(validDate, DateField.MONTH, 1);
            Date beginOfDay = DateUtil.beginOfDay(DateUtil.beginOfMonth(nextMonth));
            return DateUtil.offsetSecond(beginOfDay,- timeZoneSecond);
        }
    }

    public static Date currentLastExpireTime(Date validDate, Long carId, Integer month) {
        String s = redisService.get(RedisConstant.REDIS_TOKEN_CAR + carId);
        int timeZoneSecond = (int)Optional.ofNullable(JSONUtil.parseObj(s).get("timeZoneSecond")).orElse(0);
        if (timeZoneSecond == 0) {
            return DateUtil.offset(validDate, DateField.MONTH, month);
        }else if (timeZoneSecond > 0) {
            return DateUtil.offset(validDate, DateField.MONTH, ++month);
        }else {
            return DateUtil.offset(validDate, DateField.MONTH, month);
        }
    }

    @Autowired
    public void setRedisService(RedisService redisService){
        DateUtils.redisService = redisService;
    }


    public static Date getUTC(){
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        return DateTimeUtil.stringToDateTime(utcNowTime);
    }

    public static Date calculateExpireTime(Integer dateFieldNumber,Integer param,Date validDate){
        DateField dateField;
        switch (dateFieldNumber) {
            case 3:
                dateField = DateField.YEAR;
                break;
            case 2:
                dateField = DateField.MONTH;
                break;
            case 1:
                dateField = DateField.DAY_OF_YEAR;
                break;
            default:
                throw new IllegalArgumentException("无效的有效时长单位");
        }
        //到期时间
        return DateUtil.offset(validDate, dateField, param);
    }

    public static Date nextMonthOfFirstDay(Date startTime){
        Date nextMonth = DateUtil.offset(startTime, DateField.MONTH, 1);
        return DateUtil.beginOfDay(DateUtil.beginOfMonth(nextMonth));
    }

    public static Date getCurrentDayHour() {
        return DateUtil.beginOfHour(getUTC());
    }

    public static Date getNextMonthZeroTime(Long carId,Date currentTime){
        Date nextMonth = DateUtil.offset(currentTime, DateField.MONTH, 1);
        Date beginOfDay = DateUtil.beginOfDay(DateUtil.beginOfMonth(nextMonth));
        String s = redisService.get(RedisConstant.REDIS_TOKEN_CAR + carId);
        if (Objects.isNull(s)){
            return beginOfDay;
        }
        int timeZoneSecond = (int)Optional.ofNullable(JSONUtil.parseObj(s).get("timeZoneSecond")).orElse(0);
        return DateUtil.offsetSecond(beginOfDay,- timeZoneSecond);
    }
}
