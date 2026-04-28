package com.swd.ljdw.alarm.entity.dto.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author 20438
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VideoMachineAlarmTask {
    // carId集合
    private List<Long> carIds;
    // 开始时间
    private String startTime;
    // 结束时间
    private String endTime;
}
