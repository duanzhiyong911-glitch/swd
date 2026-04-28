package com.swd.ljdw.api.pojo.device;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description RemoteCarImeiDto
 * @Author wangyi
 * @Date 2024-11-02
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RemoteCarImeiDto {
    /** 车辆id */
    private Long carId;
    /** imei */
    private String imei;
    
    private Integer machineType;
}
