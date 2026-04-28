package com.swd.ljdw.device.entity.dto.res;

import lombok.Data;

import java.util.List;

/**
 * @author lrk
 * @date 2025/11/25
 */
@Data
public class DoorContactConfigRes {

    /**
     * 是否开启非法开门报警，alarmType：137
     */
    private boolean enableIllegalDoorOpenAlarm;

    /**
     * 非法开门时间段
     */
    private String illegalDoorOpenTimePeriod;

    /**
     * 是否开启开门超时报警，alarmType：138
     */
    private boolean enableDoorOpenTimeoutAlarm;

    /**
     * 开门超时时长，分钟
     */
    private Integer openTimeoutThreshold;

    /**
     * 门磁信息
     */
    private List<DoorContactInfo> doorContactInfoList;

    @Data
    public static class DoorContactInfo {

        /**
         * mac地址
         */
        private String mac;

        /**
         * 门磁号
         */
        private Integer doorContactNumber;

        /**
         * 门名称
         */
        private String doorName;

        /**
         * 电量，电压
         */
        private Integer power;

        /**
         * 蓝牙配对状态，数据上报状态
         */
        private Integer bluetoothStatus;

        /**
         * 指令发送状态
         */
        private Integer remoteControlState;
    }

}
