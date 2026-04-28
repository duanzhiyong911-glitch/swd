package com.swd.ljdw.alarm.entity.dto.res;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lrk
 * @date 2025/3/21
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VideoMachineAlarmHandleLogTypeVo {

    private String userName;

    private Integer handleType;

    private Integer handleResult;

    private String handleRemark;

}
