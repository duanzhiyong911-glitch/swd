package com.swd.ljdw.function.pack.constant;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @Description C端-功能id
 * @Author ZCone
 * @Since 2022/12/5 10:45
 */
public class FunctionIdConstant {

    public static final Long func = 1L;
    public static final Long message = 2L;
    public static final Long user = 3L;
    public static final Long func_car = 4L;
    public static final Long func_car_info = 5L;
    public static final Long func_car_status = 6L;
    public static final Long func_car_update = 7L;
    public static final Long func_location = 8L;
    public static final Long func_location_duration = 9L;
    public static final Long func_track = 10L;
    public static final Long func_track_preference = 11L;
    public static final Long func_track_preference_add = 12L;
    public static final Long func_track_preference_info = 13L;
    public static final Long func_track_range = 14L;
    public static final Long func_voice = 15L;
    public static final Long func_voice_command = 16L;
    public static final Long func_voice_list = 17L;
    public static final Long func_voice_delete = 18L;
    public static final Long func_voice_read = 19L;
    public static final Long func_voice_balance = 20L;
    public static final Long func_instruction = 21L;
    public static final Long func_instruction_command = 22L;
    public static final Long func_instruction_list = 23L;
    public static final Long func_instruction_log = 24L;
    public static final Long func_fence = 25L;
    public static final Long func_fence_list = 26L;
    public static final Long func_fence_add = 27L;
    public static final Long func_fence_update = 28L;
    public static final Long func_fence_delete = 29L;
    public static final Long func_fence_bound = 30L;
    public static final Long func_fence_unbound = 31L;
    public static final Long func_fence_area = 32L;
    public static final Long func_alarmSetting = 33L;
    public static final Long func_alarmSetting_info = 34L;
    public static final Long func_alarmSetting_update = 35L;
    public static final Long func_sta = 36L;
    public static final Long func_sta_staOverview = 37L;
    public static final Long func_sta_mileageSta = 38L;
    public static final Long func_sta_mileageDetail = 39L;
    public static final Long func_sta_distanceSta = 40L;
    public static final Long func_sta_distanceDetail = 41L;
    public static final Long func_sta_overSpeedDetail = 42L;
    public static final Long func_sta_StopDetail = 43L;
    public static final Long func_package = 44L;
    public static final Long func_package_list = 45L;
    public static final Long message_carAlarm = 46L;
    public static final Long message_carAlarm_list = 47L;
    public static final Long message_carAlarm_read = 48L;
    public static final Long message_carAlarm_delete = 49L;
    public static final Long message_appPush = 50L;
    public static final Long message_appPush_list = 51L;
    public static final Long message_appPush_update = 52L;
    public static final Long message_appPush_bound = 53L;
    public static final Long message_appPush_unbound = 54L;
    public static final Long message_appPush_updateRing = 55L;
    public static final Long message_userReceive = 56L;
    public static final Long message_userReceive_list = 57L;
    public static final Long message_userReceive_update = 58L;
    public static final Long user_order = 59L;
    public static final Long user_order_list = 60L;
    public static final Long user_sp = 61L;
    public static final Long user_updatePwd = 62L;
    public static final Long func_voice_hd_balance = 63L;
    public static final Long func_package_active = 64L;
    public static final Long func_package_activeLong = 65L;
    public static final Long phone_service_relate = 67L;
    public static final Long func_voice_recovery = 68L;
    public static final Long phone_service_addFriends_count = 69L;

    public static final Long func_voice_range = 70L;



    public static final List<Long> addCarFuncList = new ArrayList<>(
            Arrays.asList(
                    // 首页、消息、我的
                    //func, message, user,
                    // 首页-车辆
                    //func_car, func_car_info, func_car_status, func_car_update,
                    // 首页-定位
                    //func_location,
                    func_location_duration,
                    // 首页-轨迹
                    //func_track, func_track_preference, func_track_preference_add, func_track_preference_info,
                    func_track_range,
                    // 首页-录音
                    //func_voice, func_voice_command, func_voice_list, func_voice_delete, func_voice_read,
                    func_voice_balance,
                    // 首页-指令
                    //func_instruction, func_instruction_command, func_instruction_list, func_instruction_log,
                    // 围栏
                    //func_fence, func_fence_list, func_fence_add, func_fence_update, func_fence_delete, func_fence_bound, func_fence_unbound, func_fence_area,
                    // 报警
                    //func_alarmSetting, func_alarmSetting_info, func_alarmSetting_update,
                    // 统计
                    //func_sta, func_sta_staOverview, func_sta_mileageSta, func_sta_mileageDetail, func_sta_distanceSta, func_sta_distanceDetail, func_sta_overSpeedDetail, func_sta_StopDetail,
                    // 首页-增值服务
                    //func_package, func_package_list,
                    // 消息-报警消息
                    //message_carAlarm, message_carAlarm_list, message_carAlarm_read, message_carAlarm_delete,
                    // 消息-报警消息通知设置
                    //message_appPush, message_appPush_list, message_appPush_update, message_appPush_bound, message_appPush_unbound, message_appPush_updateRing,
                    // 消息-用户接收报警类型设置
                    //message_userReceive, message_userReceive_list, message_userReceive_update,
                    // 我的-订单
                    //user_order, user_order_list,
                    // 我的-服务商，我的-修改密码
                    //user_sp, user_updatePwd,
                    // 首页-录音-高清录音
                    func_voice_hd_balance,
                    func_package_active,
                    func_package_activeLong,
                    func_voice_recovery,
                    func_voice_range
            )
    );

    /**围栏服务*/
    public static final List<Long> fencePackageList = new ArrayList<>(
            Arrays.asList(func_fence, func_fence_list, func_fence_add, func_fence_update, func_fence_delete, func_fence_bound, func_fence_unbound, func_fence_area)
    );

    /**报警服务*/
    public static final List<Long> alarmSettingPackageList = new ArrayList<>(
            Arrays.asList(func_alarmSetting, func_alarmSetting_info, func_alarmSetting_update)
    );

    /**统计服务*/
    public static final List<Long> staPackageList = new ArrayList<>(
            Arrays.asList(func_sta, func_sta_staOverview, func_sta_mileageSta, func_sta_mileageDetail, func_sta_distanceSta, func_sta_distanceDetail, func_sta_overSpeedDetail, func_sta_StopDetail)
    );
}
