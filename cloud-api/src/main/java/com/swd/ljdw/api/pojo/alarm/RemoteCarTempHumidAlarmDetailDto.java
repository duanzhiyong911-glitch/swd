package com.swd.ljdw.api.pojo.alarm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description CarTempHumidAlarmDetail
 * @Author wangyi
 * @Date 2024-08-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RemoteCarTempHumidAlarmDetailDto {
    // carId
    private Long carId;
    // labelId
    private Long labelId;
    // 平均温度
    private Integer tempAvg;
    // 超温类型（1，高温；2，低温）
    private Integer alarmType;
    // 超温时长（s）
    private Long duration;
    // 开始时间UTC0
    private String startTime;
    // 结束时间UTC0
    private String endTime;
    // 纬度
    private Double lat;
    // 经度
    private Double lon;
    // 纬度（校正后）
    private Double latc;
    // 经度（校正后）
    private Double lonc;
}
