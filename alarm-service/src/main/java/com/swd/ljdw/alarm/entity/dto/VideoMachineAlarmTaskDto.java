package com.swd.ljdw.alarm.entity.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author lrk
 * @date 2025/5/21
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VideoMachineAlarmTaskDto {

    // carId集合
    private List<Long> carIds;

    // 开始时间
    private String startTime;

    // 结束时间
    private String endTime;

}
