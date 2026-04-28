package com.swd.ljdw.device.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.api.pojo.device.api.CarDto;
import com.swd.ljdw.commons.constant.CarConstant;
import com.swd.ljdw.commons.constant.VersionConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.entity.VideoDataPeriod;
import com.swd.ljdw.device.mapper.core.VideoDataPeriodMapper;
import com.swd.ljdw.device.service.VideoDataPeriodService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author 20438
 * @description 针对表【t_video_data_period(免费流量周期表)】的数据库操作Service实现
 * @createDate 2025-05-15 17:44:17
 */
@Service
public class VideoDataPeriodServiceImpl extends ServiceImpl<VideoDataPeriodMapper, VideoDataPeriod>
        implements VideoDataPeriodService {

    @Value("${video.data.freeData}")
    private Integer freeData;

    private Long freeSize;

    @PostConstruct
    public void init() {
        this.freeSize = freeData * 1024L * 1024L * 1024L;
    }

    @Override
    public VideoDataPeriod getByCarIdAndDataSize(Long carId, Long freeDataSize) {
        QueryWrapper<VideoDataPeriod> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("car_id", carId);
        queryWrapper.eq("free_data_size", freeDataSize);
        return this.getOne(queryWrapper);
    }

    @Override
    public Map<Long, VideoDataPeriod> getByCarIdsAndDataSize(List<Long> carIds, Long freeDataSize) {
        QueryWrapper<VideoDataPeriod> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("car_id", carIds);
        queryWrapper.eq("free_data_size", freeDataSize);
        List<VideoDataPeriod> list = this.list(queryWrapper);
        return list.stream().collect(Collectors.toMap(VideoDataPeriod::getCarId, v -> v, (v1, v2) -> v1));
    }


    @Override
    public void handleVideoVersionCar(List<Long> successCars, Long versionId, Integer lifeTime) {
        if (Objects.equals(lifeTime, CarConstant.ONE_YEAR) && Objects.equals(versionId, VersionConstant.VIDEO_VERSION_ID)) {
            List<VideoDataPeriod> videoDataPeriods = new ArrayList<>();
            successCars.forEach(carId -> {
                VideoDataPeriod videoDataPeriod = new VideoDataPeriod();
                videoDataPeriod.setCarId(carId);
                videoDataPeriod.setFreeDataSize(freeSize);
                videoDataPeriod.setStartTime(DateTimeUtil.getUTCDate());
                videoDataPeriod.setEndTime(DateTimeUtil.getUTCNextYearDate());
                videoDataPeriod.setCreateTime(DateTimeUtil.getUTCDate());
                videoDataPeriods.add(videoDataPeriod);
            });

            super.saveBatch(videoDataPeriods, 1000);
        }
    }

    @Override
    public void handleVideoVersionCarRenew(List<CarDto> renewSucCars, Integer lifeTime) {
        if (Objects.equals(lifeTime, CarConstant.CAR_CARD_YEAR)) {
            List<Long> carIds = renewSucCars.stream()
                    .filter(car -> Objects.equals(car.getPackVersion(), VersionConstant.VIDEO_VERSION))
                    .map(CarDto::getCarId)
                    .collect(Collectors.toList());

            if (!carIds.isEmpty()) {
                // 批量查询现有记录
                Map<Long, VideoDataPeriod> existingPeriods = this.getByCarIdsAndDataSize(carIds, freeSize);

                List<VideoDataPeriod> toUpdateOrSave = new ArrayList<>();
                Date now = DateTimeUtil.getUTCDate();

                for (Long carId : carIds) {
                    VideoDataPeriod existingPeriod = existingPeriods.get(carId);
                    if (existingPeriod != null) {
                        // 更新现有记录
                        Date currentEndTime = existingPeriod.getEndTime();
                        Date newEndTime = DateTimeUtil.getUTCNextYearDate(currentEndTime);
                        existingPeriod.setEndTime(newEndTime);
                        existingPeriod.setUpdateTime(now);
                        toUpdateOrSave.add(existingPeriod);
                    } else {
                        // 创建新记录
                        VideoDataPeriod newPeriod = new VideoDataPeriod();
                        newPeriod.setCarId(carId);
                        newPeriod.setFreeDataSize(freeSize);
                        newPeriod.setStartTime(now);
                        newPeriod.setEndTime(DateTimeUtil.getUTCNextYearDate());
                        newPeriod.setCreateTime(now);
                        toUpdateOrSave.add(newPeriod);
                    }
                }

                // 批量保存或更新
                if (!toUpdateOrSave.isEmpty()) {
                    super.saveOrUpdateBatch(toUpdateOrSave);
                }
            }
        }
    }

    public Map<Long, Long> getFreeDataSize(List<Long> carIds, String statMonth) {
        // 构建月份的开始和结束时间
        String monthStart = statMonth + "-01 00:00:00";
        String monthEnd = statMonth + "-31 23:59:59";

        // 查询该月份内的所有周期记录
        QueryWrapper<VideoDataPeriod> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("car_id", carIds);
        queryWrapper.le("start_time", monthEnd);
        queryWrapper.ge("end_time", monthStart);
        queryWrapper.orderByAsc("start_time");
        List<VideoDataPeriod> periods = list(queryWrapper);

        // 初始化结果Map，所有carId的freeDataSize默认为0
        Map<Long, Long> result = carIds.stream()
                .collect(Collectors.toMap(
                        carId -> carId,
                        freeDataSize -> 0L,
                        (v1, v2) -> v1
                ));

        if (CollectionUtils.isEmpty(periods)) {
            return result;
        }

        // 更新有记录的carId的freeDataSize
        periods.forEach(period ->
                result.put(period.getCarId(), period.getFreeDataSize())
        );

        return result;
    }

}




