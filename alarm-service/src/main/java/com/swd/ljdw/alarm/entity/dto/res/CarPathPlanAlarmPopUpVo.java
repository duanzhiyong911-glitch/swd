package com.swd.ljdw.alarm.entity.dto.res;

import lombok.Data;

/**
 * 车辆弹窗显示
 * */
@Data
public class CarPathPlanAlarmPopUpVo {
    private Integer alarmType;
    private Long pathPlanAlarmId;
    private Long pathPlanId;
    private String pathPlanName;
}
