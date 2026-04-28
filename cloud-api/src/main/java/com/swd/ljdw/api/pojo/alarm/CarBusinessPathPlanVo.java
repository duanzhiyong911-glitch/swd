package com.swd.ljdw.api.pojo.alarm;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import lombok.Data;

@Data
public class CarBusinessPathPlanVo {
    @JsonSerialize(using = ToStringSerializer.class)
    private Long carId;
    private String imei;
    private Long userId;
    private String machineName;
    private String userName;
    private String name;
}
