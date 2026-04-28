package com.swd.ljdw.alarm.entity.dto.res;

import lombok.Data;

/**
 * @author lrk
 * @date 2025/3/21
 */
@Data
public class AlarmDetailExportTaskVo {

    private Long id;

    private Integer alarmType;

    private String machineName;

    private String imei;

    private Integer status;

    private String exportTime;

    private String downloadUrl;

}
