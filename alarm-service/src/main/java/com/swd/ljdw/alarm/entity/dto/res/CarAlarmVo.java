package com.swd.ljdw.alarm.entity.dto.res;

import com.swd.ljdw.alarm.entity.po.CarAlarm;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.Map;

/**
 * @author admin
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class CarAlarmVo extends CarAlarm {
    /**
     * 报警通道名称
     */
    private String channelName;

    /**
     * 门磁号
     */
    private Integer doorContactNumber;

    /**
     * 门名称
     */
    private String doorName;

    private Map<String, String> extDataMap;
}
