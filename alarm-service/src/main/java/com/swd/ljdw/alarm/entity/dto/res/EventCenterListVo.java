package com.swd.ljdw.alarm.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lrk
 * @date 2025/03/14
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EventCenterListVo {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long carId;

    private String imei;

    private String alarmId;

    private Integer alarmType;

    private String machineName;

    private Integer handleStatus;

    private Integer riskLevel;

    private String lon;

    private String lat;

    private String alarmTime;

    private String machineTypeName;

    private Integer speed;

    private String imageUrl;

    private String lonc;

    private String latc;

    private Integer machineType;

    private String handleTime;

    private String userName;

    private String videoUrl;

    private String imageUrls;

}
