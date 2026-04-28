package com.swd.ljdw.api.pojo.alarm;

import lombok.Data;

/**
 * 首页消息，报警、站内、活动消息汇总
 */
@Data
public class ActivityUserMsgDigestVo {
    private Long fkId;

    private Integer primaryKind;

    private Integer minorKind;

    private Long activityId;

    /**
     * 活动关联编号
     */
    private Long relationId;

    private int fkIdType;

    private String title;

    private Boolean readFlag;

    private String detailId;
    /**扩展数据*/
    private String exData;

    private String createTime;

    /** 用户显示名称 */
    private String name;

    private String alarmId;

    private String machineName;

    private int alarmType;

    private Boolean isNew;

    /**
     * 系统公告关联编号
     */
    private Long proclamatId;
}
