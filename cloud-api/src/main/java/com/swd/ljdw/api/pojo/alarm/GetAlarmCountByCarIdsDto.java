package com.swd.ljdw.api.pojo.alarm;

import lombok.Data;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/17
 */
@Data
public class GetAlarmCountByCarIdsDto {
    private List<Long> carIds;
    private String startTime;
    private String endTime;
}
