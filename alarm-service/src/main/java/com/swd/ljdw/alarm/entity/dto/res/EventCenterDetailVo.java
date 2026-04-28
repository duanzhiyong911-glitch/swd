package com.swd.ljdw.alarm.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.swd.ljdw.api.pojo.device.CarStatusDto;
import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * @author lrk
 * @date 2025/3/18
 */
@Data
@Builder
public class EventCenterDetailVo {

    @JsonSerialize(using = ToStringSerializer.class)
    private Long carId;

    private String alarmId;

    private Integer alarmType;

    private String machineName;

    private String machineNameType;

    private Integer handleStatus;

    private Integer riskLevel;

    private String address;

    private String imei;

    private String speed;

    private String lon;

    private String lat;

    private String alarmTime;

    private List<String> imageUrls;

    private String videoUrl;

    private String lonc;

    private String latc;

    private Long userId;

    private HandleLogTypeVo handleLog;

    private CarStatusDto carStatus;

    private String userName;

    @JsonSerialize(using = ToStringSerializer.class)
    private Long entId;
}
