package com.swd.ljdw.alarm.entity.dto.res;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.alarm.entity.po.VideoMachineAlarmLog;
import com.swd.ljdw.alarm.enums.AlarmEventHandleLogTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Objects;

/**
 * @author lrk
 * @date 2025/3/21
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HandleLogTypeVo {

    private String userName;

    private Integer handleType;

    private Integer handleResult;

    private String handleRemark;

    public static HandleLogTypeVo convert(VideoMachineAlarmLog alarmLogDto) {
        if (Objects.equals(alarmLogDto.getLogType(), AlarmEventHandleLogTypeEnum.HANDLE.getType())) {
            return JSON.parseObject(alarmLogDto.getContent(), HandleLogTypeVo.class);
        }
        return null;
    }

}
