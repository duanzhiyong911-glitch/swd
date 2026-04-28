package com.swd.ljdw.device.entity.pojo.tree;

import com.swd.ljdw.device.entity.dto.CarStatusDto;
import com.swd.ljdw.device.entity.pojo.CarStatus;
import lombok.Data;

@Data
public class TreeCarFind {
    /** 车辆id */
    private Long carId;
    /** 车辆imei */
    private String imei;

    /** 车牌号 */
    private String carNO;
    /** 设备名称 */
    private String machineName;

    /**车辆状态*/
    private CarStatusDto carStatus;

    /** 设备类型 */
    private Integer machineType;




}
