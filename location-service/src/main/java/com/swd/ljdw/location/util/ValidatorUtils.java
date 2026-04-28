package com.swd.ljdw.location.util;

import cn.hutool.core.text.CharSequenceUtil;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


/**
 * hibernate-validator校验工具类
 *
 * @author: saiuna
 * @Date: 2020/9/2  11:52
 */
public class ValidatorUtils {


    /**
     * 是否含字母
     */
    private static final String REGEX_ISWORLD = ".*[a-zA-Z]+.*";

    private static final Pattern is_number = Pattern.compile("^[-\\+]?[\\d]*$");

    /**
     * 验证用户名
     */
    private static final String REGEX_USERNAME = "^[a-z0-9A-Z]\\w{5,30}$";
    private static final String REGEX_CAPTCHA = "^[a-zA-Z0-9]+$";

    /**
     * 验证邮箱
     */
    private static final String REGEX_EMAIL = "^([a-z0-9A-Z]+[-|\\.]?)+[a-z0-9A-Z]@([a-z0-9A-Z]+(-[a-z0-9A-Z]+)?\\.)+[a-zA-Z]{2,}$";
//    private static final String REGEX_EMAIL = "\\w[-\\w.+]*@([A-Za-z0-9][-A-Za-z0-9]+\\.)+[A-Za-z]{2,14}$";

    /**
     * 密码
     */
    private static final String REGEX_PASSWORD = "^[0-9a-zA-Z_.\\-+!@/#$%^&*(),\\[\\]{}/]{6,20}$";

    public static final Integer TIME_YMD_LENGTH =10;
    public static final Integer TIME_HMS_LENGTH =8;



     

    /**
     * 判断文件大小
     *
     * @param len  文件长度
     * @param size 限制大小
     * @param unit 限制单位（B,K,M,G）
     * @return
     */
    public static boolean checkFileSize(Long len, int size, String unit) {
        unit = unit.toUpperCase();
        double fileSize = 0;
        if (CharSequenceUtil.isBlank(unit)) {
            unit = "B";
        }
        switch (unit) {
            case "B":
                fileSize = (double) len;
                break;
            case "K":
                fileSize = (double) len / 1024;
                break;
            case "M":
                fileSize = (double) len / (1024 * 1024);
                break;
            case "G":
                fileSize = (double) len / (1024 * 1024 * 1024);
                break;
            default:
                fileSize = (double) len;
                break;
        }
        return fileSize > size ? false : true;
    }


    /**
     * 判断字符串中是否包含字母
     *
     * @param str 待检验的字符串
     * @return 返回是否包含
     * true: 包含字母 ;false 不包含字母
     */
    public static boolean checkLetter(String str) {
        if (CharSequenceUtil.isBlank(str)) {
            throw new NullPointerException();
        }
        return Pattern.matches(REGEX_ISWORLD, str);
    }

    /**
     * 手机号码校验
     *
     * @param phone
     * @return
     */
    public static boolean checkPhoneNumber(String phone) {
        String regex = "^((13[0-9])|(14[5|7])|(15([0-3]|[5-9]))|(17[013678])|(18[0,5-9]))\\d{8}$";
        if (phone.length() != 11) {
            return false;
        } else {
            Pattern p = Pattern.compile(regex);
            Matcher m = p.matcher(phone);
            boolean isMatch = m.matches();
            if (isMatch) {
                return true;
            } else {
                return false;
            }
        }
    }


    public static boolean isInteger(String str) {
        if (CharSequenceUtil.isBlank(str)) {
            return false;
        }
        return is_number.matcher(str).matches();
    }

    /**
     * 校验参数中的 日期及 长度是否合法
     *
     * @throws BaseException if the startTime or endTime is blank, or morethan Length limitthe (when limitLength is not null)
     * @author saiuna
     * @Date: 2021/3/4  14:42
     */
    public static void validParmsOfTime(String startTime, String endTime, Integer limitLength) {
        if (CharSequenceUtil.isBlank(startTime) || CharSequenceUtil.isBlank(endTime)) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        if (limitLength != null) {
            if (startTime.length() != limitLength || endTime.length() != limitLength) {
                String msg = "yyyy-MM-dd HH:mm:ss";
                if (limitLength.equals(TIME_YMD_LENGTH) ) {
                    msg = "yyyy-MM-dd";
                } else if (limitLength.equals(TIME_HMS_LENGTH)) {
                    msg = "HH:mm:ss";
                }
                throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
            }
        }
    }

    /**
     * 校验参数中的日期是否合法 - 默认校验长度为 19 （length of "yyyy-MM-dd HH:mm:ss"）
     * @throws BaseException if the startTime or endTime is blank, or morethan Length limitthe (when limitLength is not null)
     * @author saiuna
     * @Date: 2021/3/4  14:42
     */
    public static void validParmsOfTime(String startTime, String endTime) {
        validParmsOfTime(startTime, endTime, 19);
    }

    /**
     * 严格按照格式 "yyyy-MM-dd"
     * 校验时间跨度, 默认31天内
     * @author saiuna
     * @Date: 2021/4/16  9:12
     */
    public static void validTimeSpan(String startTime, String endTime, Boolean isSubstring) {
        validTimeSpan(startTime, endTime, isSubstring, 31);
    }

    /**
     * 严格按照格式 "yyyy-MM-dd"
     * 校验时间跨度, 时间范围是否在规定的期间内 （ 默认31天内 ）
     * @author saiuna
     * @Date: 2021/4/16  9:12
     */
    public static void validTimeSpan(String startTime, String endTime, Boolean isSubstring, Integer diffDay) {
        long diffDays = DateTimeUtil.diffLocalDate(startTime, endTime, isSubstring);
        diffDay = diffDay == null ? 31 : diffDay;
        if (diffDays < 0 || diffDays > diffDay) {
            throw new BaseException(ErrorTranslateCode.TIME_SPAN_ERROR);
        }
    }

    public static void validTimeSpan(String startTime, String endTime, Boolean isSubstring, Integer diffDay, String transCode ,String code, String msg, Object errData) {
        long diffDays = DateTimeUtil.diffLocalDate(startTime, endTime, isSubstring);
        diffDay = diffDay == null ? 31 : diffDay;
        if (diffDays < 0 || diffDays > diffDay) {
            throw new BaseException(transCode,code, msg, errData);
        }
    }
    
    public static void validTimeSpanApi(String startTime, String endTime, Boolean isSubstring, Integer diffDay, ErrorTranslateCode errorTranslateCode) {
        long diffDays = DateTimeUtil.diffLocalDate(startTime, endTime, isSubstring);
        diffDay = diffDay == null ? 31 : diffDay;
        if (diffDays < 0 || diffDays > diffDay) {
            throw new BaseException(errorTranslateCode);
        }
    }

    /**
     * 校验邮箱
     *
     * @param email
     * @return ture if valid
     */
    public static boolean isEmail(String email) {
        return CharSequenceUtil.isBlank(email) ? false : Pattern.matches(REGEX_EMAIL, email);
    }


    /**
     * 校验用户名- 可由 字母、数字、下划线组成  6-30位数
     *
     * @param username
     * @return 校验通过返回true，否则返回false
     */
    public static boolean isUsername(String username) {
        return CharSequenceUtil.isBlank(username) ? false : Pattern.matches(REGEX_USERNAME, username);
    }

    /**
     * 校验imei是否合法,并返回不合法的imei
     * @param imeis
     * @return 返回不合法的imei
     */
    public static List<String> getAndValidImeis(Collection<String> imeis) {
        List<String> invalidImeis = new ArrayList<>();
        for (String imei : imeis) {
            if (imei.length() != 15 || !NumberUtils.isNumericzidai(imei)) {
                invalidImeis.add(imei);
            }
        }
        return invalidImeis;
    }



    public static boolean checkPassword(String password) {
        return CharSequenceUtil.isBlank(password) ? false : Pattern.matches(REGEX_PASSWORD, password);
    }

    public static boolean worldOrNum(String value) {
        return CharSequenceUtil.isBlank(value) ? false : Pattern.matches(REGEX_CAPTCHA, value);
    }

}
