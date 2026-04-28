package com.swd.ljdw.commons.constant;

import lombok.NoArgsConstructor;

/**
 * @Description LabelConstant
 * @Author wangyi
 * @Date 2024-08-02
 */
@NoArgsConstructor(access = lombok.AccessLevel.PRIVATE)
public class LabelConstant {
    
    /**
     * 蓝牙标签信息
     */
    public static final String EXT_BLUETOOTH_TAG = "bt_";
    
    /**
     * 状态扩展包时间
     */
    public static final String EXT_POINT_DATE_BLUETOOTH = "pointDt";
    
    /**
     * redis的Value分割符：linkId;tagId
     */
    public static final String REDIS_VALUE_SPLIT_CHAR = ";";
    
    /**
     * exDataMap的value分割符 temperature;humidity;power
     */
    public static final String EXDATAMAP_VALUE_SPLIT_CHAR = ",";
    /**
     * alarm的value分割符 alarmTypeId,tagId
     */
    public static final String ALARM_VALUE_SPLIT_CHAR = ",";
    /**
     * 车辆用户类型 5
     */
    public static final Integer CAR_USER_TYPE = 5;
    
    /**
     * 关联状态：已取消
     */
    public static final Integer LINK_STATUS_CANCEL = 0;
    
    /**
     * 关联状态：关联中
     */
    public static final Integer LINK_STATUS_LINKING = 1;
    
    // =================================MQ的id====================================
    public static final Integer MQ_ID_CHECK_LABEL_LINK = 5051;
    public static final Integer MQ_ID_INSERT_POINT = 5052;
    /**
     * 指令开头
     */
    public static final String BASE_ORDER_NAME = "WHITELIST";
    /**
     * 查询指令
     */
    public static final String INQUIRE_ORDER_NAME = "WHITELIST#";
    /**
     * 设置指令前缀
     */
    public static final String WHITELIST_ON = "WHITELIST,ON";
    /**
     * 清除指令前缀
     */
    public static final String WHITELIST_OFF = "WHITELIST,OFF";
    /**
     * 指令下发成功回复
     */
    public static final String OK = "OK!";
    /**
     * 查询指令回复前缀
     */
    public static final String WHITELIST_RESPONSE = "WHITELIST:ON";

    /**
     * 无用参数
     */
    public static final String INVALID_PARAM = "-32767";
    
}
