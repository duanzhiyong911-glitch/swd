package com.swd.ljdw.device.entity.pojo;


import lombok.Data;
import lombok.ToString;

@Data
@ToString
public class CarFrontierData {

    /** 车辆id */
    private Long carId;
    /** 车辆imei */
    private String imei;

    /** 车牌号 */
    private String carNO;
    /** 设备名称 */
    private String machineName;
    /** 设备类型 */
    private Integer machineType;


    /**车辆状态*/
    private CarStatus carStatus;
    /**历史轨迹*/
   // private List<Position> positions;


}
