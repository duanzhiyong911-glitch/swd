package com.swd.ljdw.alarm.entity.po;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author LSY
 * @since 2023/5/26
 */
@Data
public class PushSetting {
    private Long id;
    /** 归属id */
    private Long fkId;
    /** 归属id类型，1.企业id 2.部门id 3.成员id 4.设备id 5.C端用户id */
    private Integer fkIdType;
    /** 目标名称 */
    private String name;
    /** 位置推送开关 */
    private Boolean posSwitch;
    /** 位置推送url */
    private String posUrl;
    /** 位置推送地址解析开关 */
    private Boolean posParseAddrSwitch;
    /** 位置推送加密类型 (0:不加密) */
    private Integer posEncryptType;
    /** 告警推送开关 */
    private Boolean alarmSwitch;
    /** 告警推送url */
    private String alarmUrl;
    /** 告警推送地址解析开关 */
    private Boolean alarmParseAddrSwitch;
    /** 告警推送加密类型 (0:不加密) */
    private String alarmEncryptType;
    /** 记录创建时间 */
    private LocalDateTime createTime;
    /** 记录更新时间 */
    private LocalDateTime updateTime;
}
