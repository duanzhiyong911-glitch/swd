package com.swd.ljdw.alarm.service;

import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;

/**
 * @Description 充电
 * @Author ZCone
 * @Since 2023/5/24 11:50
 */
public interface Charging {

    /**
     * 充电通用接口
     * @param position 定位包
     */
    void chargingHandle(PositionDto position);

}
