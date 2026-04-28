package com.swd.ljdw.alarm.entity.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @Description TempHumidAlarmVo
 * @Author wangyi
 * @Date 2024-08-08
 */
@Data
@Builder
@AllArgsConstructor
public class TempHumidAlarmVo {
    // 设备总数（含子标签）
    private Integer totalMachine;
    // 报警总数（含子标签）
    private Integer totalAlarm;
    // 报警总数（超高温）
    private Integer totalHighAlarm;
    // 报警总数（超低温）
    private Integer totalLowAlarm;
    // 报警总时长（s）（含子标签）
    private Long totalAlarmDuration;
    // 高温报警总时长（s）
    private Long totalHighDuration;
    // 低温报警总时长（s）
    private Long totalLowDuration;
    // 结果集合
    private List<CarTempHumidAlarm> alarmList;
    
    public TempHumidAlarmVo() {
        this.totalMachine = 0;
        this.totalAlarm = 0;
        this.totalHighAlarm = 0;
        this.totalLowAlarm = 0;
        this.totalAlarmDuration = 0L;
        this.totalHighDuration = 0L;
        this.totalLowDuration = 0L;
        this.alarmList = new ArrayList<>();
    }
}
