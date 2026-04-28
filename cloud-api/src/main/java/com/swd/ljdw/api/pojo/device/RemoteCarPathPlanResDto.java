package com.swd.ljdw.api.pojo.device;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/23 16:06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteCarPathPlanResDto {
    private Long carId;
    private String imei;
    private Long userId;
    private String machineName;
    private String userName;
    private String name;
}
