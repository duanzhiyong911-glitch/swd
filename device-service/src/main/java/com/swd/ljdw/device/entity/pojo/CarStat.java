package com.swd.ljdw.device.entity.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description 车辆统计
 * @Author ZCone
 * @Since 2023/3/7 17:56
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CarStat {

    /**设备总数*/
    private Integer allCount;
    /**库存数量, 直属设备数量*/
    private Integer underCount;
    /**在线数量*/
    private Integer onlineCount;
    /**离线数量*/
    private Integer offlineCount;
    /**未激活数量*/
    private Integer notActiveCount;
    /**过期数量*/
    private Integer expireCount;

}
