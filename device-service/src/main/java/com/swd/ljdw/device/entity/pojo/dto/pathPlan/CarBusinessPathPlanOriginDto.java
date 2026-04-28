package com.swd.ljdw.device.entity.pojo.dto.pathPlan;

import lombok.Data;

@Data
public class CarBusinessPathPlanOriginDto {
    private Long carId;
    private String imei;
    private Long userId;
    private String machineName;
    private String userName;
    private String name;
    private Long entId;
    private Long deptId;
}
