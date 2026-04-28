package com.swd.ljdw.alarm.entity.dto.res;

import lombok.Data;

import java.util.Date;

/**
 * @author lrk
 * @date 2025/11/26
 */
@Data
public class DoorEventStatRes {

    private Long carId;

    /**
     * 门磁号
     */
    private Integer doorContactNumber;

    /**
     * 门磁名称
     */
    private String doorName;

    /**
     * 开门时间
     */
    private String doorOpenTime;

    /**
     * 关门时间
     */
    private String doorCloseTime;

    /**
     * 开门时长
     */
    private Long doorOpenDuration;

    private Double lon;

    private Double lat;

    private Double latc;

    private Double lonc;

    private String machineName;

}
