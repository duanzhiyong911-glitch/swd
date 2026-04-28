//package com.swd.ljdw.alarm.util;
//
//import com.swd.ljdw.base.core.exception.BaseException;
//import com.swd.ljdw.commons.enums.DetailedErrorType;
//import org.apache.commons.lang3.StringUtils;
//
//import java.util.regex.Pattern;
//
//
///**
// * hibernate-validator校验工具类
// *
// * @author: saiuna
// * @Date: 2020/9/2  11:52
// */
//public class ValidatorUtils {
//
//    /**
//     * 验证邮箱
//     */
//    private static final String REGEX_EMAIL = "^([a-z0-9A-Z]+[-|\\.]?)+[a-z0-9A-Z]@([a-z0-9A-Z]+(-[a-z0-9A-Z]+)?\\.)+[a-zA-Z]{2,}$";
//
//    public static final Integer TIME_YMD_LENGTH =10;
//    public static final Integer TIME_HMS_LENGTH =8;
//
//    /**
//     * 校验邮箱
//     *
//     * @param email
//     * @return ture if valid
//     */
//    public static boolean isEmail(String email) {
//        return !StringUtils.isBlank(email) && Pattern.matches(REGEX_EMAIL, email);
//    }
//
//
//    /**
//     * 校验参数中的 日期及 长度是否合法
//     *
//     * @throws BaseException if the startTime or endTime is blank, or morethan Length limitthe (when limitLength is not null)
//     * @author saiuna
//     * @Date: 2021/3/4  14:42
//     */
//    public static void validParmsOfTime(String startTime, String endTime, Integer limitLength) {
//        if (StringUtil.isBlank(startTime) || StringUtil.isBlank(endTime)) {
//            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
//        }
//        if (limitLength != null) {
//            if (startTime.length() != limitLength || endTime.length() != limitLength) {
//                String msg = "yyyy-MM-dd HH:mm:ss";
//                if (limitLength.equals(TIME_YMD_LENGTH) ) {
//                    msg = "yyyy-MM-dd";
//                } else if (limitLength.equals(TIME_HMS_LENGTH)) {
//                    msg = "HH:mm:ss";
//                }
//                throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
//            }
//        }
//    }
//
//    /**
//     * 校验参数中的日期是否合法 - 默认校验长度为 19 （length of "yyyy-MM-dd HH:mm:ss"）
//     * @throws BaseException if the startTime or endTime is blank, or morethan Length limitthe (when limitLength is not null)
//     * @author saiuna
//     * @Date: 2021/3/4  14:42
//     */
//    public static void validParmsOfTime(String startTime, String endTime) {
//        validParmsOfTime(startTime, endTime, 19);
//    }
//
//    /**
//     * 严格按照格式 "yyyy-MM-dd"
//     * 校验时间跨度, 默认31天内
//     * @author saiuna
//     * @Date: 2021/4/16  9:12
//     */
//    public static void validTimeSpan(String startTime, String endTime, Boolean isSubstring) {
//        validTimeSpan(startTime, endTime, isSubstring, 31);
//    }
//
//    /**
//     * 严格按照格式 "yyyy-MM-dd"
//     * 校验时间跨度, 时间范围是否在规定的期间内 （ 默认31天内 ）
//     * @author saiuna
//     * @Date: 2021/4/16  9:12
//     */
//    public static void validTimeSpan(String startTime, String endTime, Boolean isSubstring, Integer diffDay) {
//        long diffDays = DateTimeUtil.diffLocalDate(startTime, endTime, isSubstring);
//        diffDay = diffDay == null ? 31 : diffDay;
//        if (diffDays < 0 || diffDays > diffDay) {
//            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
//        }
//    }
//
//}
