package com.swd.ljdw.device.config;

import cn.hutool.core.lang.Snowflake;
import cn.hutool.core.util.IdUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 雪花算法
 * @author ivanhuang
 */

@Slf4j
public class SnowFlakeComponent {

    @Value("${server.workerId}")
    private static long workerId;

    @Value("${server.dataCenterId}")
    private static long dataCenterId;

    private static volatile Snowflake instance ;

    public static Snowflake getInstance(){
        if(instance == null){
            synchronized (SnowFlakeComponent.class){
                if(instance == null){
                    instance = IdUtil.getSnowflake(workerId, dataCenterId);
                }
            }
        }
        return instance;
    }

    public static void main(String[] args) {
        log.info(String.valueOf(SnowFlakeComponent.getInstance().nextId()));
    }

}
