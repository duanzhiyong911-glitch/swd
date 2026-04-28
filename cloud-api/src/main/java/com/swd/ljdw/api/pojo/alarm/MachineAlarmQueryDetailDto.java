package com.swd.ljdw.api.pojo.alarm;

import lombok.Data;
import lombok.experimental.Accessors;

import java.util.List;

/**
 * @author zcone
 */
@Data
@Accessors(chain = true)
public class MachineAlarmQueryDetailDto {

    private List<Long> carIds;

    private List<Integer> alarmTypesArray;

    private String startTime;

    private String endTime;

    private String alarmTime;

}
