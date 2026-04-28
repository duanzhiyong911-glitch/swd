package com.swd.ljdw.api.pojo.alarm;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteAlarmCarStaVo {
    /** 车辆id */
    private Long carId;
    /** 告警类型 */
    private Integer alarmType;
    /** 告警总数 */
    private Integer alarmCount;

}
