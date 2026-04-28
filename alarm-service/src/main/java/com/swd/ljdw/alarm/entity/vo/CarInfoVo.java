package com.swd.ljdw.alarm.entity.vo;

import com.swd.ljdw.alarm.entity.dto.cache.Terminal;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import lombok.Data;

import java.util.Map;

/**
 * @author ningrq
 * @date 2024-10-19
 **/
@Data
public class CarInfoVo {
    /**
     * ID
     */
    private String carId;

    /**
     * 告警
     */
    private String alarm;

    /**
     * 最后一次告警时间
     */
    private Map<String, String> lastAlarmsTime;
    /**
     * 设备信息
     */
    private Terminal terminal;

    /**
     * 告警开关
     */
    private Map<Integer, CarAlarmSwitch> carAlarmSwitchMap;
}
