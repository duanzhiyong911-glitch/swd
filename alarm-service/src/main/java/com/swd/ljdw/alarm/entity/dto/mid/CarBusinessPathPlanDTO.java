package com.swd.ljdw.alarm.entity.dto.mid;

import lombok.Data;

@Data
public class CarBusinessPathPlanDTO {
    private Long carId;
    private String imei;
    private Long userId;
    private String machineName;
    private String userName;
    private String name;
}
