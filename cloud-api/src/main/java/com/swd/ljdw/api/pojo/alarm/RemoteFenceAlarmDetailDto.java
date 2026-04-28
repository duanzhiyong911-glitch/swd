package com.swd.ljdw.api.pojo.alarm;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteFenceAlarmDetailDto {

    private Long fkId;

    private Integer fkIdType;

    private String startTime;

    private String endTime;

    private String imei;

    private String carFenceIds;

    private List<Integer> alarmTypes;

}
