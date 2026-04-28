package com.swd.ljdw.user.util;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;

/**
 * @author yanzu
 * @description 雪花算法工具类
 * @create 2023-11-21 10:51
 **/
public class SnowflakeUtils {

    public static long generateSnowflakeId() {
        try {
            //long workerId = ipToLong(ipAddress);
            long workerId = (long)(Math.random()*30-1);
            // 使用工作机器 ID 创建 Snowflake 对象
            Snowflake snowflake = IdUtil.getSnowflake(workerId, 0L);
            // 生成下一个唯一 ID
            return snowflake.nextId();
        } catch (Exception e) {
            e.printStackTrace();
            Snowflake snowflake = IdUtil.getSnowflake();
            // 生成下一个唯一 ID
            return snowflake.nextId();
        }
    }

    private static long ipToLong(String ipAddress) {
        // 按点分割 IP 地址
        String[] ipSegments = ipAddress.split("\\.");

        // 取 IP 地址的最后一段
        String lastSegment = ipSegments[ipSegments.length - 1];

        // 将最后一段转换为整数
        int number = Integer.parseInt(lastSegment);

        // 映射到 1 到 30 的范围
        return (number % 30) + 1;
    }

}
