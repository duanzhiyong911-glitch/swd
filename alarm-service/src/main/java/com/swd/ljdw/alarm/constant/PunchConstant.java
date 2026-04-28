package com.swd.ljdw.alarm.constant;

public class PunchConstant {
    public static int PUNCH_IN_TYPE = 1;
    public static int PUNCH_OUT_TYPE = 2;
    public static int PUNCH_STATE_NORMAL = 0;//正常
    public static int PUNCH_STATE_LEAVE_EARLY = 1;//早退
    public static int PUNCH_STATE_ARRIVE_LATE = 2;//迟到
    public static String PUNCH_IN_POS_NOT_NEED_CHANGE = "0";//不需要更新经纬度
    public static String PUNCH_IN_POS_NEED_CHANGE = "1";//需要更新经纬度
}
