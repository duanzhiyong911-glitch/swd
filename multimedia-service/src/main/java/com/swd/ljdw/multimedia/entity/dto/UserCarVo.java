package com.swd.ljdw.multimedia.entity.dto;

import lombok.Data;

/**
 *
 * @author: saiuna
 * @Date: 2020/11/18  19:18
 */
@Data
public class UserCarVo {

    /** 用户id */
    private Long fkId;

    /** 用户类型 */
    private Integer fkIdType;

    /** 车辆id */
    private Long carId;

    /** 用户id */
    private Long userId;

    private String imei;

    /**
     * 用户类型
     */
    private Integer userType;

    /** 设备名称 */
    private String machineName;

    /**
     * 指令流水号
     */
    private String serNO;

    /**录音类型 0 手动录音， 1: 开启自动录音，  2： 关闭自动录音 */
    private Integer voiceType;

}
