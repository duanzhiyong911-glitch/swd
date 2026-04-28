package com.swd.ljdw.protocol.constant;

import java.util.*;

public class WorkModeConstant {

    /**定时定位模式*/
    public static int timingPositionMode = 0x00;
    /**智能定位模式*/
    public static int intelligentPositionMode = 0x01;
    /**超级省电模式*/
    public static int superPowerSavingMode = 0x02;
    /**闹钟模式*/
    public static int alarmMode = 0x03;


    public static final Map<Integer,Integer> workModeMap = new HashMap<>();

    static{
        workModeMap.put(timingPositionMode,timingPositionMode);
        workModeMap.put(intelligentPositionMode,intelligentPositionMode);
        workModeMap.put(superPowerSavingMode,superPowerSavingMode);
        workModeMap.put(alarmMode,alarmMode);
    }

}
