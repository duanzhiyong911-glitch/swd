package com.swd.ljdw.base.core.util;

import com.swd.ljdw.commons.enums.Env;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;

import javax.servlet.http.HttpServletRequest;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * 通用工具类
 *
 * @author: saiuna
 * @Date: 2020/9/7  17:08
 */
@Slf4j
public class CommonUtil {

    /**
     * 未知
     */
    private static final String UNKNOWN = "unknown";

    public static final String USER_AGENT = "User-Agent";
    public static final String CLIENT_TYPE = "clientType";
    public static final String USER_SOURCE = "User-Source";
    public static final String APP_VERSION = "appVersion";

    public static final List<String> abroadEnv = Arrays.asList(
            Env.ABROAD_DEV.getEnv(), Env.ABROAD_TEST.getEnv(), Env.ABROAD_PRE.getEnv(), Env.ABROAD_PROD.getEnv());

    public static String getHeader(HttpServletRequest request, String headerName){
        String userAgent = request.getHeader(headerName);
        return userAgent == null?"":userAgent;
    }


    /**
     * 获取访问IP
     *
     * @Author saiuna
     * @Date 2020/9/8 9:05
     * @Param
     */
    public static String getIpAddr(HttpServletRequest request) {
        String ip = request.getHeader("X-Real-IP");
        if (StringUtils.isBlank(ip) || UNKNOWN.equalsIgnoreCase(ip)) {
            ip = request.getHeader("x-forwarded-for");
        }
        if (StringUtils.isBlank(ip) || UNKNOWN.equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Forward-For");
        }
        if (StringUtils.isBlank(ip) || UNKNOWN.equalsIgnoreCase(ip)) {
            ip = request.getHeader("x-forward-for");
        }
        if (StringUtils.isBlank(ip) || UNKNOWN.equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (StringUtils.isBlank(ip) || UNKNOWN.equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (StringUtils.isBlank(ip) || UNKNOWN.equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (StringUtils.isBlank(ip) || UNKNOWN.equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (StringUtils.isBlank(ip) || UNKNOWN.equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }


    /**
     * 防止sql 注入 部分
     *
     * @Author saiuna
     * @Date 2020/9/9 14:02
     * @Param
     * @Return
     * @Exception
     */
    public static String formatErrorMsg(String str, int maxLen) {
        String[] arr = str.split("\n");
        StringBuilder sb = new StringBuilder();
        for (String  va : arr) {
            if (StringUtils.isNotBlank(va)){
                String replaceAll = va.replaceAll("#", "");
                if (replaceAll.length() > maxLen){
                    sb.append(replaceAll, 0, maxLen);
                    break;
                }
            }
        }

        return sb.length() > maxLen ? sb.toString().substring(0, maxLen) : sb.toString();
    }

    public static String getLangForPCUrl(String acceptLanguage) {
        if (StringUtils.isBlank(acceptLanguage)) {
            return "en";
        }
        try {
            acceptLanguage = acceptLanguage.replaceAll("_", "-");
            Optional<Locale.LanguageRange> first = Locale.LanguageRange.parse(acceptLanguage).stream().findFirst();
            if (first.isPresent()) {
                String range = first.get().getRange();
                if (range.toLowerCase().startsWith("zh") || StringUtils.equalsIgnoreCase(range, "cn")) {
                    return "cn";
                }
            }
        } catch (Exception e) {
            return "en";
        }
        return "en";
    }
}
