package com.swd.ljdw.alarm.entity.po;

import lombok.Data;

/**
 * 路径规划车辆告警关联表
 * @date 2022/04/20
 * */
@Data
public class CarPathPlanAlarmSwitchRelation {
    private Long id;
    private Long pathPlanAlarmSwitchId;
    private Long carId;
}
