package com.swd.ljdw.api.pojo.multimedia;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lrk
 * @date 2025/3/18
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteEventCenterToastConfigReq {

    @NotNull
    private Boolean isToastOpen;

    @NotNull
    private Boolean isToastVoiceOpen;

    @NotEmpty
    private List<AlarmConfig> alarmConfigs;

    @Data
    public static class AlarmConfig {
        private Integer alarmType;
        private Boolean isAlarmOpen;
        private Boolean isVoiceOpen;
    }

}
