package com.swd.ljdw.function.pack.constant;

import java.util.ArrayList;
import java.util.List;

/**
 * @ClassName PackageType
 * @Description 自定义套餐类型
 * @Author wuyz
 * @Date 2023/4/6 9:53
 **/
public class CustomPackageTypeConstant {

    /**
     *基础服务类
     */
    public static Integer BASIC_SERVICE = 1;
    /**
     *免费赠送类
     */
    public static Integer FREE_OF_CHARGE = 2;
    /**
     *平台服务类
     */
    public static Integer PLATFORM_SERVICE = 3;
    /**
     *设备激活类
     */
    public static Integer DEVICE_ACTIVATION = 4;
    /**
     *防盗录音服务
     */
    public static Integer ANTI_THEFT_RECORDING = 5;
    /**
     *高清录音服务
     */
    public static Integer HIGH_DEFINITION_RECORDING = 6;
    /**
     *轨迹服务
     */
    public static Integer TRAJECTORY_SERVICE = 7;
    /**
     * 其他类
     */
    public static Integer OTHER = 8;
    /**
     *手机定位服务类
     */
    public static Integer PHONE_POSITION = 9;
    /**
     * 数据恢复类
     */
    public static Integer DATA_RECOVERY = 10;
    /**
     * 免费试用类
     */
    public static final Integer FREE_TRIAL = 11;

    /**
     * 好友增加人数
     */
    public static final Integer ADD_FRIENDS_COUNT = 12;

    /**
     * 录音查询类
     */
    public static final Integer VOICE_QUERY = 13;


    /**
     * 软件服务类
     */
    public static final Integer SOFTWARE_SERVICE = 101;
    /**
     * 设备服务类
     */
    public static final Integer EQUIPMENT_SERVICE = 102;

    public static List<Integer> softwareService = new ArrayList<>();
    public static List<Integer> equipmentService = new ArrayList<>();
    static{
        //软件服务类
        softwareService.add(PHONE_POSITION);
        softwareService.add(ADD_FRIENDS_COUNT);
        //设备服务类
        equipmentService.add(BASIC_SERVICE);
        equipmentService.add(FREE_OF_CHARGE);
        equipmentService.add(PLATFORM_SERVICE);
        equipmentService.add(DEVICE_ACTIVATION);
        equipmentService.add(ANTI_THEFT_RECORDING);
        equipmentService.add(HIGH_DEFINITION_RECORDING);
        equipmentService.add(TRAJECTORY_SERVICE);
        equipmentService.add(OTHER);
        equipmentService.add(DATA_RECOVERY);
        equipmentService.add(FREE_TRIAL);
        equipmentService.add(VOICE_QUERY);
    }

    public static Integer getCategory(Integer packageType){
        boolean flag = softwareService.contains(packageType);
        if (flag){
            return SOFTWARE_SERVICE;
        }else {
            return EQUIPMENT_SERVICE;
        }

    }
}
