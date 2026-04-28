package com.swd.ljdw.alarm.entity.po;

import com.swd.ljdw.alarm.config.SnowFlakeComponent;
import lombok.Data;

/**
 * @author LSY
 * @since 2023/11/2
 */
@Data
public class DrivingAlarmStatistics {
    private Long id;
    private Long carId;
    private Integer accelerationCount;
    private Integer slowdownCount;
    private Integer sharpTurnCount;
    private String startTime;
    private String endTime;

    public static DrivingAlarmStatistics getDrivingAlarmStatistics(Long carId, String startTime, String endTime) {
        DrivingAlarmStatistics drivingAlarmStatistics = new DrivingAlarmStatistics();
        drivingAlarmStatistics.setId(SnowFlakeComponent.getInstance().nextId());
        drivingAlarmStatistics.setCarId(carId);
        drivingAlarmStatistics.setStartTime(startTime);
        drivingAlarmStatistics.setEndTime(endTime);
        return drivingAlarmStatistics;
    }
}
