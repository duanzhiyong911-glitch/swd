package com.swd.ljdw.commons.constant;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * @author zcone
 */
public class CarConstant {

    public static final Integer DEFAULT_GROUP_NAME_TRANSCODE = 66;

    /**三年待机设备型号*/
    public static Map<Integer,String> treeYearMachineTypeMap=new HashMap<>();

    static{
        treeYearMachineTypeMap.put(2, "S05");
        treeYearMachineTypeMap.put(6, "S08");
        treeYearMachineTypeMap.put(30, "S18");
        treeYearMachineTypeMap.put(31, "S03");
        treeYearMachineTypeMap.put(32, "S08S");
        treeYearMachineTypeMap.put(78, "S19");
        treeYearMachineTypeMap.put(83, "S03A");
        treeYearMachineTypeMap.put(93, "S05L");
        treeYearMachineTypeMap.put(134,"S05L-A");
        treeYearMachineTypeMap.put(179, "S08L");
        treeYearMachineTypeMap.put(282, "W18L-U");
    }

    public static final String lifeLongFreeTime = "2099-09-09 00:00:00";

    /**
     * 限于app处理， 限定最大500台设备
     */
    public static final int CAR_MONITOR_MAX= 1000;

    /**年卡*/
    public static final Integer CAR_CARD_YEAR = 3;

    /**终身卡*/
    public static final Integer CAR_CARD_LIFE_LONG = 4;

    /**一年*/
    public static final Integer ONE_YEAR = 0;

    /**终身*/
    public static final Integer LIFE_LONG = 1;

    public static Set<Integer> CAR_EXPIRE_DAYS = new HashSet<>();

    //到期前区间[30, 0], 过期后 [0, -30]
    static{
        CAR_EXPIRE_DAYS.add(30);
        CAR_EXPIRE_DAYS.add(15);
        CAR_EXPIRE_DAYS.add(7);
        CAR_EXPIRE_DAYS.add(3);
        CAR_EXPIRE_DAYS.add(1);
        CAR_EXPIRE_DAYS.add(0);
        CAR_EXPIRE_DAYS.add(-1);
        CAR_EXPIRE_DAYS.add(-3);
        CAR_EXPIRE_DAYS.add(-7);
        CAR_EXPIRE_DAYS.add(-15);
        CAR_EXPIRE_DAYS.add(-30);
    }


    /**
     * 是否符合指定的到期提醒日子
     * @author saiuna
     * @Date: 2021/5/25  14:13
     */
    public static boolean isRemindMsgDay(Integer diffDay) {
        return CAR_EXPIRE_DAYS.contains(diffDay);
    }


    /**已过期30天*/
    public static final int  ALREADY_EXPIRED_DAY = 30;


    /**距离过期30天*/
    public static final int SOON_EXPIRING_DAY = 30;


    /**到期免费7天*/
    public static final int EXPIRE_FREE_SEVEN_DAY= 7;

    /**打卡设备类型*/
    public static final List<Integer> PUNCH_TYPES = Arrays.asList(60, 94, 111, 113, 114, 207, 209, 382);

    /**
     * tCar表deviceType字段 设备类型：0：普通设备(默认) 1：视频设备
     */
    public static final Integer DEVICE_TYPE_OTHER = 0;

    /**
     * tCar表deviceType字段 设备类型：0：普通设备(默认) 1：视频设备
     */
    public static final Integer DEVICE_TYPE_VIDEO = 1;

    public static final String CAMERA_PREFIX = "camera ";

}
