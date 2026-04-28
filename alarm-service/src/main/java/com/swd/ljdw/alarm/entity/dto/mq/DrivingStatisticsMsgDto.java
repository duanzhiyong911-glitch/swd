package com.swd.ljdw.alarm.entity.dto.mq;

import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2023/11/2
 */
@Data
public class DrivingStatisticsMsgDto {
    private List<Long> carIds;
    private String statisticsTime;
}
