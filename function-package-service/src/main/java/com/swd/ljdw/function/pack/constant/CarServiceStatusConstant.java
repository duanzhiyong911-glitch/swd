package com.swd.ljdw.function.pack.constant;

/**
 * @Description C端APP-车辆服务状态
 * @Author ZCone
 * @Since 2022/11/12 16:20
 */
public class CarServiceStatusConstant {

    /**
     * 服务已激活
     */
    public static final Integer CAR_OPENED = 1;

    /**
     * 服务未激活
     */
    public static final Integer CAR_NOT_OPENED = 2;

    /**
     * 设备处于体验期（V1.2.3版本后废弃）
     */
    public static final Integer CAR_IN_EXPERIENCE_PERIOD = 3;

    /**
     * 设备体验期已过（V1.2.3版本后废弃）
     */
    public static final Integer CAR_EXPERIENCE_EXPIRED = 4;

    /**
     * 设备未激活（V1.2.3版本后废弃）
     */
    public static final Integer CAR_NOT_ACTIVE = 5;

    /**
     * 设备体验期已过   返回编码
     */
    public static final String CAR_EXPERIENCE_EXPIRED_RETURNCODE = "-1001" ;

}
