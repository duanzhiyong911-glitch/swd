package com.swd.ljdw.api.pojo.alarm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * @author lrk
 * @date 2025/5/22
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RemoteVideoMachineAlarmLogDto {

    private Long carId;

    private String alarmId;

    private String operator;

    private Integer logType;

    private String content;

    private Date createTime;

}
