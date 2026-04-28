package com.swd.ljdw.base.core.util;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.MinIoConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.util.DateTimeUtil;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.regex.Pattern;


/**
 * hibernate-validator校验工具类
 *
 * @author: saiuna
 * @Date: 2020/9/2  11:52
 */
public class ValidatorUtils {

    /**
     * 验证邮箱
     */
    private static final String REGEX_EMAIL = "^([a-z0-9A-Z]+[-|\\.]?)+[a-z0-9A-Z]@([a-z0-9A-Z]+(-[a-z0-9A-Z]+)?\\.)+[a-zA-Z]{2,}$";

    public static final Integer TIME_YMD_LENGTH =10;
    public static final Integer TIME_HMS_LENGTH =8;

    /**
     * 是否含字母
     */
    private static final String REGEX_ISWORLD = ".*[a-zA-Z]+.*";

    /**
     * 验证时间格式是否是 HH:mm
     */
    private static final String REGEX_TIME = "^([0-1][0-9]|2[0-3]):[0-5][0-9]$";

    /**
     * 校验邮箱
     *
     * @param email
     * @return ture if valid
     */
    public static boolean isEmail(String email) {
        return !StringUtils.isBlank(email) && Pattern.matches(REGEX_EMAIL, email);
    }


    /**
     * 校验参数中的 日期及 长度是否合法
     *
     * @throws BaseException if the startTime or endTime is blank, or morethan Length limitthe (when limitLength is not null)
     * @author saiuna
     * @Date: 2021/3/4  14:42
     */
    public static void validParmsOfTime(String startTime, String endTime, Integer limitLength) {
        if (StringUtils.isBlank(startTime) || StringUtils.isBlank(endTime)) {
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
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
    }

    /**
     * 判断字符串中是否包含字母
     *
     * @param str 待检验的字符串
     * @return 返回是否包含
     * true: 包含字母 ;false 不包含字母
     */
    public static boolean checkLetter(String str) {
        if (StringUtils.isBlank(str)) {
            throw new NullPointerException();
        }
        return Pattern.matches(REGEX_ISWORLD, str);
    }

        /**
     * OCR图片格式检测 支持图片格式：bmp、jpg、jpeg、png
     * @param fileName 文件名
     * @return
     */
    public static boolean validateImageFormat(String fileName) {
        String extension = FilenameUtils.getExtension(fileName);
        String upExtension = extension.toUpperCase();
        // 支持图片格式：bmp、jpg、jpeg、png
        if (MinIoConstant.IMG_TYPE_JPEG.equals(upExtension) ||
                MinIoConstant.IMG_TYPE_JPG.equals(upExtension) ||
                MinIoConstant.IMG_TYPE_PNG.equals(upExtension) ||
                MinIoConstant.IMG_TYPE_DMG.equals(upExtension)){
            return true;
        }
        return false;
    }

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
        if (StringUtils.isBlank(unit)) {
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

    public static boolean validPdf(String fileName){
        String extension = FilenameUtils.getExtension(fileName);
        String upExtension = extension.toUpperCase();
        if(!upExtension.equals("PDF")){
            return false;
        }
        return true;
    }

    /**
     * 校验图片
     *
     * @param fileName 文件名称
     * @author: saiuna
     * @Date: 2020/12/11  9:12
     */
    public static boolean validImage(String fileName) {
        String extension = FilenameUtils.getExtension(fileName);
        if (StringUtils.isBlank(extension)) {
            return false;
        }

        extension = extension.toUpperCase();
        if (!(MinIoConstant.IMG_TYPE_DMG.equals(extension) || MinIoConstant.IMG_TYPE_GIF.equals(extension) ||
                MinIoConstant.IMG_TYPE_JPEG.equals(extension) || MinIoConstant.IMG_TYPE_JPG.equals(extension) ||
                MinIoConstant.IMG_TYPE_PNG.equals(extension) || MinIoConstant.IMG_TYPE_SVG.equals(extension))) {
            return true;
        }
        return false;
    }

    /**
     * 检查是否符合时间格式（"HH:mm"）
     * @param startTime
     * @param endTime
     * @param lang
     */
    public static void checkTimeFormat(String startTime, String endTime, String lang) {
        if (StringUtils.isBlank(startTime) || StringUtils.isBlank(endTime)) {
            throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
        }
        if (!Pattern.matches(REGEX_TIME, startTime) || !Pattern.matches(REGEX_TIME, endTime)){
            throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR, lang);
        }
    }
}
