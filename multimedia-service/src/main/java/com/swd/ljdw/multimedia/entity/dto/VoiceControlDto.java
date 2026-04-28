package com.swd.ljdw.multimedia.entity.dto;

import lombok.Data;

/**
 * 录音 远程控制
 *
 * @author: saiuna
 * @Date: 2020/11/19  16:35
 */
@Data
public class VoiceControlDto {
    /**
     * 用户类型
     */
    private Integer fkIdType;
    /**
     * 用户id
     */
    private Long fkId;
    /**
     * 车辆id
     */
    private Long carId;
    /**
     * IMEI
     */
    private String imei;
    /**
     * 控制类型 (0查询指令；1设置指令；2控制指令；3录音, 4 :自定义)
     */
    private Integer controlType;
    /**
     * 参数名
     */
    private String paramName;
    /**
     * 参数值
     */
    private String paramValue;
    //以JsonString格式保存map
    private String paramKv;
    /**
     * 结果代码（-1：终端未回复）
     */
    private Integer resCode = -1;
    /**
     * 指令流水号
     */
    private String serNO;
    /**
     * 用户登录语言
     */
    private String lang;

    /**
     * 车牌号 传递
     */
    private String carNO;

    /**
     * 设备名称
     */
    private String machineName;

    /**
     * 录音类型 0 手动录音， 1: 开启自动录音，  2： 关闭自动录音
     */
    private Integer voiceType;

}
