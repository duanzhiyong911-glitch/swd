package com.swd.ljdw.function.pack.service.feign;

import com.swd.ljdw.function.pack.entity.dto.mid.CarDto;

import java.util.List;

/**
 * @author 20438
 */
public interface VideoDataPeriodService {

    /**
     * 处理视频Pro版的设备
     *
     * @param carIds    成功导入/升级/重置的设备
     * @param versionId 版本
     * @param lifeTime  服务周期
     */
    void handleVideoVersionCar(List<Long> carIds, Long versionId, Integer lifeTime);

    /**
     * 处理视频Pro设备的流量周期
     *
     * @param carDtoList 续费成功的车辆列表
     * @param lifeTime   服务周期
     */
    void handleVideoVersionCarRenew(List<CarDto> carDtoList, Integer lifeTime);

}
