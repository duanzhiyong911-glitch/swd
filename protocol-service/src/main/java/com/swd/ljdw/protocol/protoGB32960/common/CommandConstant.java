package com.swd.ljdw.protocol.protoGB32960.common;

public class CommandConstant {
    // 位置上报间隔时间，单位：秒。
    public static final String FREQ = "KWGET,FREQ#";

    // GB32960 控制命令ID定义
    public static final int CMD_QUERY_PARAM = 0x80; // 查询参数
    public static final int CMD_SET_PARAM = 0x81; // 设置参数
    public static final int CMD_QUERY_TIME = 0x82; // 查询时间
    public static final int CMD_SET_TIME = 0x83; // 设置时间

    // 查询参数类型
    public static final String QUERY_VEHICLE_INFO = "VEHICLE_INFO"; // 查询车辆信息
    public static final String QUERY_TERMINAL_INFO = "TERMINAL_INFO"; // 查询终端信息
    public static final String QUERY_ALARM_INFO = "ALARM_INFO"; // 查询报警信息
    public static final String QUERY_LOCATION_INFO = "LOCATION_INFO"; // 查询位置信息

}
