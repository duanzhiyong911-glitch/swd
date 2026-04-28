package com.swd.ljdw.commons.util;

import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONArray;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.pojo.CarAlarmSwitchDto;
import org.apache.commons.lang3.StringUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author Jaffer
 */
public class CarUtils {

    public static Integer getCarExpireDay(Integer serviceState, String customExpireTime){
        // 更新车辆服务状态、计算过期天数
        String nowTime = DateTimeUtil.getNowTime();
        long betweenDay = Math.abs(DateTimeUtil.diffDays(nowTime, customExpireTime));
        if (CarServiceStateConstant.NORMAL.equals(serviceState)) {
            // serviceState为0时，0<=天数差<15为即将到期
            if (betweenDay >= 0 && betweenDay < 15) {
                return (int) betweenDay;
            }
        } else {
            // serviceState为1/2时，0<天数差≤7天更新为缓冲期，天数差>7更新为已过期
            return (int) betweenDay;
        }
        return null;
    }

    public static Integer getCarServiceState(Integer serviceState, String customExpireTime){
        // 更新车辆服务状态、计算过期天数
        String nowTime = DateTimeUtil.getNowTime();
        long betweenDay = Math.abs(DateTimeUtil.diffDays(nowTime, customExpireTime));
        if (CarServiceStateConstant.NORMAL.equals(serviceState)) {
            // serviceState为0时，0<=天数差<15为即将到期
            if (betweenDay >= 0 && betweenDay < 15) {
                return CarServiceStateConstant.DUE;
            }
        } else {
            // serviceState为1/2时，0<天数差≤7天更新为缓冲期，天数差>7更新为已过期
//            if (betweenDay > PlatformConstant.EXPIRE_DELAY_DAYS) {
                return CarServiceStateConstant.EXPIRED;
//            } else if (betweenDay > 0) {
//
//                return CarServiceStateConstant.BUFFER_PERIOD;
//            }
        }
        return serviceState;
    }

    public static void main(String[] args) {
        long betweenDay = Math.abs(DateTimeUtil.diffDays("2025-02-07 08:43:14", "2025-01-08 08:43:14"));
        System.err.println(betweenDay);
    }


    public static Integer getCarActiveStatus(String activeTime){
        return StringUtils.isNotBlank(activeTime) ? YesOrNoConstant.YES : YesOrNoConstant.NO;
    }

    /**
     * @param typeStr
     * @return Integer
     */
    public static Integer getMachineType(String typeStr){
        if (StringUtils.isBlank(typeStr)){
            return null;
        }
        String[] type = typeStr.split(",");
        if (type.length == 0){
            return null;
        }
        return Integer.parseInt(type[0]);
    }

    /**
     * @param typeStr
     * @return Integer
     */
    public static Integer getWireless(String typeStr){
        if (StringUtils.isBlank(typeStr)){
            return null;
        }
        String[] type = typeStr.split(",");
        if (type.length == 0||type.length != 2){
            return null;
        }
        return Integer.parseInt(type[1]);
    }

    /**
     * @param accChange
     * @return Integer
     */
    public static Integer getAccStatus(String accChange){
        String[] accArry = accChange.split(",");
        return Integer.parseInt(accArry[1]);
    }

    /**
     * @param accChange
     * @return Integer
     */
    public static Long getAccTime(String accChange){
        String[] accArry = accChange.split(",");
        return DateTimeUtil.StringToNumber(accArry[0]);
    }

    /**
     * 是否有线设备
     * @param typeStr
     * @return
     */
    public static Boolean checkWireless(String typeStr){
        Integer wireless = getWireless(typeStr);
        if (wireless == null){
            return false;
        }
        return wireless.equals(1);
    }

    /**
     * 是否有线设备
     * @param speed
     * @return
     */
    public static Boolean checkOverSpeed(Integer speed){
        return Objects.isNull(speed)?false:speed>120;
    }

    /**
     * 无线设备是否在线
     * 无线设备就是30分钟
     * @param heartTime
     * @return
     */
    public static Integer getWirelessOnlineStatus(Long heartTime){
        return Math.abs(System.currentTimeMillis() - heartTime) < 1800000 ?
                YesOrNoConstant.YES :
                YesOrNoConstant.NO;
    }

    /**
     * 有线设备是否在线状态
     * 有线设备就是10分钟
     * @param heartTime
     * @return
     */
    public static Integer getWireOnlineStatus(Long heartTime){
        return Math.abs(System.currentTimeMillis() - heartTime) < 600000 ?
                YesOrNoConstant.YES :
                YesOrNoConstant.NO;
    }

    /**
     * 自定义设备是否在线
     * 有线设备就是10分钟
     * @param heartTime
     * @return
     */
    public static Integer getCustomOnlineStatus(Long heartTime, Integer switchValue){
        return Math.abs(System.currentTimeMillis() - heartTime) < switchValue * 60000L ?
                YesOrNoConstant.YES :
                YesOrNoConstant.NO;
    }


    /**
     * 计算服务时间
     * @param lifetime
     * @return
     */
    public static String calServiceTimeForUpgrade(Integer lifetime, String utcNowTime, String activeTime, String joinTime, Date periodStartTime, Date periodEndTime){
        if (YesOrNoConstant.YES.equals(lifetime)) {
            return CarConstant.lifeLongFreeTime;
        }

        long between = DateUtil.between(periodStartTime, periodEndTime, DateUnit.DAY, true);
        // 过期：当前时间+服务周期时间   未过期：服务时间+周期时间
        return Objects.isNull(activeTime) ?
                DateTimeUtil.addDays(joinTime, (int) between):
                DateTimeUtil.addDays(utcNowTime, (int) between);
    }

    /**
     * 计算服务时间
     * @param lifetime
     * @return
     */
    public static String calServiceTimeForRenew(Integer lifetime, String utcNowTime, String serviceTime, Date periodStartTime, Date periodEndTime){
        if (YesOrNoConstant.YES.equals(lifetime)) {
            return CarConstant.lifeLongFreeTime;
        }

        Date utcNowDate = DateTimeUtil.stringToDateTime(utcNowTime);
        Date serviceTimeDate = DateTimeUtil.stringToDateTime(serviceTime);

        long between = DateUtil.between(periodStartTime, periodEndTime, DateUnit.DAY, true);
        // 过期：当前时间+服务周期时间   未过期：服务时间+周期时间
        return serviceTimeDate.before(utcNowDate)?
                DateTimeUtil.addDays(utcNowTime, (int) between):
                DateTimeUtil.addDays(serviceTime, (int) between);
    }

    /**
     * 根据最后一次定位包的上传时间与当前时间判定，超过3分钟无定位包上传（速度更新），则平台强制显示速度为0
     * @param pointDt
     * @return
     */
    public static boolean isNoPositionDataInThreeMin(String pointDt) {
        long interval = System.currentTimeMillis() - Long.parseLong(pointDt);
        return interval > 3 * 1000 * 60;
    }

    /**
     * 是否怠速
     * @param idleTime
     * @return
     */
    public static boolean isIdle(Long idleTime) {
        return System.currentTimeMillis() - idleTime > 3 * 60 * 1000;
    }

    /**
     * 是否是静止
     * @param isRun
     * @return
     */
    public static boolean isStillness(String isRun) {
        return StringUtils.isBlank(isRun) || "0".equals(isRun);
    }

     /**
     * 获取怠速开关
     * @param alarmSwitchStr
     * @return
     */
    public static boolean getIdleSwitch(String alarmSwitchStr) {
        if (StringUtils.isNotBlank(alarmSwitchStr)) {
            List<CarAlarmSwitchDto> carAlarmSwitches = JSONArray.parseArray(alarmSwitchStr, CarAlarmSwitchDto.class);
            for (CarAlarmSwitchDto carAlarmSwitch : carAlarmSwitches) {
                if (carAlarmSwitch.getType().equals(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_IDLE_SHOW_OPEN)) {
                    return carAlarmSwitch.getIsOpen();
                }
            }
        }
        return false;
    }

    /**
     * 设备是否过期
     * @return true过期/false没过期
     */
    public static boolean expiredStatus(String activeTime, String serviceTimeOrigin, String customExpireTimeDay){
        String nowTime = DateTimeUtil.getNowTime();
        if (StringUtils.isNoneBlank(activeTime) &&
                (DateTimeUtil.compare_date(customExpireTimeDay, nowTime)||
                        DateTimeUtil.compare_date(serviceTimeOrigin, nowTime))){
            return true;
        }
        return false;
    }

    /**
     * 是否过期，这里的过期只判断了年月日，并没有判断时分秒
     * @param customExpireTime
     * @param nowTime
     * @return
     */
    public static boolean isLife(String customExpireTime, String nowTime){
        return StringUtils.isBlank(customExpireTime) || DateTimeUtil.compare_date(new SimpleDateFormat(DateTimeUtil.YMD_FORMAT), nowTime, customExpireTime);
    }
}
