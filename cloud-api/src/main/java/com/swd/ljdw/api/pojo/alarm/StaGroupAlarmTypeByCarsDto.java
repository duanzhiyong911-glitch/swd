package com.swd.ljdw.api.pojo.alarm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author LSY
 * @since 2023/9/7
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StaGroupAlarmTypeByCarsDto {
    private List<Integer> alarmTypes;
    private List<Long> carIds;
    private String startTime;
    private String endTime;
}
