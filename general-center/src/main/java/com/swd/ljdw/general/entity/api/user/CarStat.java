package com.swd.ljdw.general.entity.api.user;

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
    private Integer allCount = 0;
    /**库存数量*/
    private Integer underCount = 0;
    /**在线数量*/
    private Integer onlineCount =0;
    /**在线数量*/
    private Integer offlineCount = 0;
    /**未激活数量*/
    private Integer notActiveCount = 0;
    /**过期数量*/
    private Integer expireCount = 0;
    /**下级数量*/
    private Integer userSubCount = 0;

}
