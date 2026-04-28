package com.swd.ljdw.api.pojo.alarm;

import lombok.Data;

/**
 * @author zcone
 */
@Data
public class MachineAlarmQueryGroupByDayDto {

    private Long carId;

    private String startTime;

    private String endTime;

    private Integer timeZoneSecond;

}
