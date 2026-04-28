package com.swd.ljdw.pay.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.UUID;

/**
 * @ClassName UUIDUtils
 * @Description uuid工具类
 * @Author wuyz
 * @Date 2022/11/9 14:22
 **/
public class UUIDUtils {
    /**
     * 获取string的uuid ， 去除-符号
     *
     * @return
     */
    public static String getUUID() {
        UUID uuid = UUID.randomUUID();
        return uuid.toString().replaceAll("-", "");
    }
}
