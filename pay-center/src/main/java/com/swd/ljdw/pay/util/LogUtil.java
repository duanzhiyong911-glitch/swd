package com.swd.ljdw.pay.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * <p>日志工具类: </p>
 *
 * @author xuejun
 * @date 2019年12月18日 下午4:44:31
 */
public class LogUtil {

    private final static Logger log = LoggerFactory.getLogger(LogUtil.class);
    /**
     * 查询订单日志
     */
    private final static Logger queryOrderLog = log;
    /**
     * 调起支付二维码日志
     */
    private final static Logger qrCodeLog = log;
    /**
     * 微信回调日志
     */
    private final static Logger wxPayNotifyLog = log;
    /**
     * 阿里支付回调日志
     */
    private final static Logger aliNotifyLog = log;


    public static void debug(String msg) {
        log.debug(msg);
    }

    public static void debug(String format, Object... arguments) {
        log.debug(format, arguments);
    }

    /**
     * info信息
     */
    public static void info(String msg) {
        log.info(msg);
    }

    public static void info(String format, Object... arguments) {
        log.info(format, arguments);
    }


    /**
     * warn信息
     */
    public static void warn(String msg) {
        log.warn(msg);
    }

    public static void warn(String format, Object... arguments) {
        log.warn(format, arguments);
    }

    /**
     * error信息
     */
    public static void error(String msg, Exception e) {
        log.error(msg, e);
    }

    public static void error(String format, Object arg) {
        log.error(format, arg);
    }

    public static void error(String format, Object... arguments) {
        log.error(format, arguments);
    }

    public static Logger getLog() {
        return log;
    }

    public static Logger getQueryOrderLog() {
        return queryOrderLog;
    }

    public static Logger getQrCodeLog() {
        return qrCodeLog;
    }

    public static Logger getWxPayNotifyLog() {
        return wxPayNotifyLog;
    }

    public static Logger getAliNotifyLog() {
        return aliNotifyLog;
    }
}

