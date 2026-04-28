package com.swd.ljdw.location.service.timeZones;


import com.swd.ljdw.commons.constant.MachineTypeID;
import com.swd.ljdw.location.entity.dto.comsumer.GwPosition;
import com.swd.ljdw.location.entity.vo.CarInfoVo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.ZoneId;

public interface AdaptiveTimeZonesServices {

    // 创建一个日志记录器
    Logger log = LoggerFactory.getLogger(AdaptiveTimeZonesServices.class);

    /**
     * 根据经纬度获取时区
     *
     * @param latitude  经度
     * @param longitude 纬度
     * @return 时区
     */
    ZoneId getZoneId(Double latitude, Double longitude);

    /**
     * 根据经纬度获取时区字符串
     *
     * @param latitude  经度
     * @param longitude 纬度
     * @return 时区字符串
     */
    String getZoneIdStr(Double latitude, Double longitude);

    /**
     * 获取经纬度对应的时区，并设置到目标位置
     *
     * @param targetPosition 目标位置
     * @param carInfoVo      车辆 信息
     * @param prePosition
     */
    void doAdaptiveTimeZones(GwPosition targetPosition, CarInfoVo carInfoVo, GwPosition prePosition);

    /**
     * 获取经纬度对应的时区，并设置到目标位置
     *
     * @param position    点位
     * @param carInfoVo   车辆信息
     * @param prePosition
     */
    default void adaptiveTimeZones(GwPosition position, CarInfoVo carInfoVo, GwPosition prePosition) {
        if (shouldAdaptive(carInfoVo.getMachineTypeId())) {
            doAdaptiveTimeZones(position, carInfoVo, prePosition);
        } else {
            log.debug("设备：{}，不支持时区转换", position.getImei());
        }
    }

    /**
     * 是否需要时区转换
     *
     * @param machineTypeId 设备类型
     * @return 是否需要时区转换
     */
    default boolean shouldAdaptive(Integer machineTypeId) {
        return MachineTypeID.adaptiveDevices.contains(machineTypeId);
    }
}
