package com.swd.ljdw.api.pojo.alarm.statistics;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteCarPowerStatisticsDto {

    private Long carId;

    private String startTime;

    private String endTime;

    private Integer mapType;

}
