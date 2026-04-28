package com.swd.ljdw.commons.constant;

import java.math.BigDecimal;

/**
 * @author zhangqin
 * @description 里程相关常量
 * @date 2023/9/25
 */
public class MileageConstant {
    /** 里程偏好设置id tuserprefence表 */
    public static final Long MILEAGE_PREFENCE_ID = 100L;
    /** 公里 偏好字符串 */
    public static final String PREFENCE_KM = "0";
    /** 英里 偏好字符串 */
    public static final String PREFENCE_MI = "1";
    /** 公里 单位 */
    public static final String KILOMETRE = "km";
    /** 公里 单位 */
    public static final String KILOMETRE_LOWER = "km";
    // 1英里(mi)=1.609344公里(km)
    /** 英里 单位 */
    public static final String MILE = "mi";
    /** 英里 单位 */
    public static final String MILE_LOWER = "mi";
    /** 米 单位 */
    public static final String METRE = "M";
    // 3.280839 英尺（ft）  =  1 米（m）
    /** 英尺 单位 */
    public static final String FOOT = "FT";

    public static final BigDecimal ZERO = BigDecimal.ZERO;
    /** 英里每小时 */
    public static final String MILE_PER_HOUR = "mph";
    /** 公里每小时 */
    public static final String KILOMETER_PER_HOUR = "km/h";
    /** 公里每小时 */
    public static final String MILE_PER_HOUR_MI = "mi/h";

    public static final String MILEAGE_UNIT = "mileageUnit";
}
