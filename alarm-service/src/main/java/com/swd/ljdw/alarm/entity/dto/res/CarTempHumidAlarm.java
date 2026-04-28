package com.swd.ljdw.alarm.entity.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description TempHumidAlarmDetail
 * @Author wangyi
 * @Date 2024-08-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CarTempHumidAlarm {
    // 车辆id
    private String carId;
    // 主设备名称
    private String machineName;
    // 设备总超高温次数
    private Integer highAlarmCount;
    // 设备总超高温时长（s）
    private Long highAlarmDuration;
    // 设备总超低温次数
    private Integer lowAlarmCount;
    // 设备总超低温时长（s）
    private Long lowAlarmDuration;
    
    public CarTempHumidAlarm(String carId, String machineName) {
        this.carId = carId;
        this.machineName = machineName;
        this.highAlarmCount = 0;
        this.highAlarmDuration = 0L;
        this.lowAlarmCount = 0;
        this.lowAlarmDuration = 0L;
    }
}
