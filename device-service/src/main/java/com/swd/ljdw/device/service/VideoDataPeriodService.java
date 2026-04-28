package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.api.pojo.device.api.CarDto;
import com.swd.ljdw.device.entity.VideoDataPeriod;

import java.util.List;
import java.util.Map;

/**
* @author 20438
* @description 针对表【t_video_data_period(免费流量周期表)】的数据库操作Service
* @createDate 2025-05-15 17:44:17
*/
public interface VideoDataPeriodService extends IService<VideoDataPeriod> {

    /**
     * 根据设备ID和免费流量大小查询记录
     *
     * @param carId        设备ID
     * @param freeDataSize 免费流量大小
     * @return VideoDataPeriod
     */
    VideoDataPeriod getByCarIdAndDataSize(Long carId, Long freeDataSize);

    /**
     * 批量查询设备ID和免费流量大小对应的记录
     *
     * @param carIds       设备ID列表
     * @param freeDataSize 免费流量大小
     * @return Map<Long, VideoDataPeriod> key为carId
     */
    Map<Long, VideoDataPeriod> getByCarIdsAndDataSize(List<Long> carIds, Long freeDataSize);

    /**
     * 处理视频Pro版的设备
     *
     * @param successCars 成功导入/升级/重置的设备
     * @param versionId   版本
     * @param lifeTime    服务周期
     */
    void handleVideoVersionCar(List<Long> successCars, Long versionId, Integer lifeTime);

    /**
     * 处理视频Pro设备的流量周期
     *
     * @param renewSucCars 续费成功的车辆列表
     * @param lifeTime     服务周期
     */
    void handleVideoVersionCarRenew(List<CarDto> renewSucCars, Integer lifeTime);

    /**
     * 获取指定时间点的免费流量额度
     *
     * @param carId   设备ID
     * @param utcTime UTC时间
     * @return Map<carId, freeDataSize>
     */
    Map<Long, Long> getFreeDataSize(List<Long> carId, String utcTime);

}
