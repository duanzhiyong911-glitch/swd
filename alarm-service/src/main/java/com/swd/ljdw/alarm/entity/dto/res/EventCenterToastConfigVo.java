package com.swd.ljdw.alarm.entity.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author lrk
 * @date 2025/3/18
 */
@Data
@Builder
public class EventCenterToastConfigVo {

    /**
     * 事件中心 - 实时弹窗通知 - 事件总开关
     */
    private Boolean isToastOpen;

    /**
     * 事件中心 - 实时弹窗通知 - 声音总开关
     */
    private Boolean isToastVoiceOpen;

    private List<AlarmConfig> alarmConfigs;

    @Data
    @AllArgsConstructor
    public static class AlarmConfig {
        private Integer alarmType;
        private Boolean isAlarmOpen;
        private Boolean isVoiceOpen;
    }

}
