package com.swd.ljdw.device.entity.pojo.appToClient.car;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Description C端设备服务状态
 * @Author ZCone
 * @Since 2023/4/22 9:32
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ServiceStatusUpdateDTO {

    /**
     * 车辆id
     */
    private Long carId;

    /**
     * 车辆ids
     */
    private List<Long> carIds;

    /**
     * C端服务状态
     */
    private Integer clientServiceStatus;

}
