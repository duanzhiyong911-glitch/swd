package com.swd.ljdw.alarm.entity.dto.res;

import io.swagger.annotations.ApiModelProperty;

/**
 * 告警类型  DTO
 * @author: saiuna
 * @Date: 2020/10/21  14:30
 */
public class CarAlarmCategoryVO {

    /**告警类型*/
    @ApiModelProperty(value = "告警类型")
    private Integer alarmType;

    /**一类型 的总消息数*/
    @ApiModelProperty(value = "总消息数")
    private Integer allCount;


    /** 未读消息数量*/
    @ApiModelProperty(value = "未读消息数量")
    private Integer unReadCount;

    /**最新告警时间*/
    @ApiModelProperty(value = "最新告警时间")
    private String alarmTime;

    public Integer getAlarmType() {
        return alarmType;
    }

    public void setAlarmType(Integer alarmType) {
        this.alarmType = alarmType;
    }

    public Integer getAllCount() {
        return allCount;
    }

    public void setAllCount(Integer allCount) {
        this.allCount = allCount;
    }

    public Integer getUnReadCount() {
        return unReadCount;
    }

    public void setUnReadCount(Integer unReadCount) {
        this.unReadCount = unReadCount;
    }

    public String getAlarmTime() {
        return alarmTime;
    }

    public void setAlarmTime(String alarmTime) {
        this.alarmTime = alarmTime;
    }
}
