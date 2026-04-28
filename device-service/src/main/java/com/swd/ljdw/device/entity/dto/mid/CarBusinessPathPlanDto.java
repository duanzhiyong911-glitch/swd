package com.swd.ljdw.device.entity.dto.mid;

import lombok.Data;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/30 17:16
 */
@Data
public class CarBusinessPathPlanDto {
    private Long carId;
    private String imei;
    private Long userId;
    private String machineName;
    private String userName;
    private String name;
}
