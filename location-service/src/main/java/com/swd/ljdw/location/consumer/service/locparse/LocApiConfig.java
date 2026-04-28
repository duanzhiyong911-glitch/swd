package com.swd.ljdw.location.consumer.service.locparse;

import org.springframework.core.env.Environment;

/**
 * @author LSY
 * @since 2022/7/5
 */
public class LocApiConfig {
    /** 申请服务版本号 */
    private static String VER;
    /** 是否开启trace */
    private static Boolean TRACE;
    /** 产品线 */
    private static String PROD;
    /** 定位请求来源 */
    private static String SRC;
    /** 用户唯一表示，ak */
    private static String KEY;

    private static String URL;

    private static Boolean INLAND;

    private static final String PREFIX = "baidu.loc-api.";

    public static void init(Environment environment) {
        VER = environment.getRequiredProperty(PREFIX + "ver");
        TRACE = environment.getRequiredProperty(PREFIX + "trace", Boolean.class);
        PROD = environment.getRequiredProperty(PREFIX + "prod");
        SRC = environment.getRequiredProperty(PREFIX + "src");
        KEY = environment.getRequiredProperty(PREFIX + "key");
        URL = environment.getRequiredProperty(PREFIX + "url");
        INLAND = environment.getRequiredProperty(PREFIX + "inland", Boolean.class);
    }

    public static String getVer() {
        return VER;
    }

    public static Boolean getTrace() {
        return TRACE;
    }

    public static String getProd() {
        return PROD;
    }

    public static String getSrc() {
        return SRC;
    }

    public static String getKey() {
        return KEY;
    }

    public static String getUrl() {
        return URL;
    }

    public static Boolean getInland() {
        return INLAND;
    }
}
