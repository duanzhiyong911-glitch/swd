package com.swd.ljdw.alarm.entity.dto.mid;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lrk
 * @date 2025/3/20
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlarmDetailExportTaskEntity {

    private Long id;

    private Long userId;

    private Long carId;

    private String alarmId;

    private Integer alarmType;

    private String machineName;

    private String imei;

    /**
     * 任务状态，1:执行中；2:已完成；3:失败；4:已失效
     */
    private Integer status;

    private String exportTime;

    private String downloadUrl;

}
