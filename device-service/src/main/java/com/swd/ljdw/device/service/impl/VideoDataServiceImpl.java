package com.swd.ljdw.device.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarsByUserReqDto;
import com.swd.ljdw.api.pojo.multimedia.RemoteVideoDataUsageQueryReq;
import com.swd.ljdw.api.pojo.multimedia.RemoteVideoDataUsageVo;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseDto;
import com.swd.ljdw.commons.constant.CarServiceStateConstant;
import com.swd.ljdw.commons.enums.PackVersionEnum;
import com.swd.ljdw.commons.enums.VideoDataDetailTypeEnum;
import com.swd.ljdw.commons.enums.VideoDataStatusEnum;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.VideoDataUtils;
import com.swd.ljdw.device.entity.VideoDataDayStat;
import com.swd.ljdw.device.entity.VideoDataMonthStat;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.VideoDataMonthStatDto;
import com.swd.ljdw.device.entity.dto.req.VideoDataMsgReq;
import com.swd.ljdw.device.entity.dto.res.VideoDataUsageVo;
import com.swd.ljdw.device.mapper.core.VideoDataDayStatMapper;
import com.swd.ljdw.device.mapper.core.VideoDataMonthStatMapper;
import com.swd.ljdw.device.mapper.sharding.VideoDataDetailDao;
import com.swd.ljdw.device.service.*;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @author lrk
 * @date 2025/5/12
 */
@Service
public class VideoDataServiceImpl implements VideoDataService {

    @Autowired
    private VideoDataDetailDao videoDataDetailDao;
    @Autowired
    private VideoDataDayStatMapper videoDataDayStatMapper;
    @Autowired
    private VideoDataMonthStatMapper videoDataMonthStatDao;

    @Autowired
    private CarService carService;
    @Autowired
    private VideoDataDayStatService videoDataDayStatService;
    @Autowired
    private VideoDataMonthStatService videoDataMonthStatService;
    @Autowired
    private VideoDataPeriodService videoDataPeriodService;

    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;

    @Override
    public Page<VideoDataUsageVo> videoDataMsgPageList(TokenUser user, VideoDataMsgReq req) {
        List<RemoteCarResDto> cars = carService.getAllVideoProCars(buildRemoteCarsByUserReqDto(user.getEntId()));
        if (CollectionUtils.isEmpty(cars)) {
            return new Page<>();
        }

        String utcNowMonth = DateTimeUtil.getUTCNowMonth();
        List<Long> carIds = cars.stream()
                .filter(this::filterOnlineAndOffline)
                .map(RemoteCarResDto::getCarId).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(carIds)) {
            return new Page<>();
        }

        Page<VideoDataMonthStat> videoDataMonthStatPage = videoDataMonthStatService.pageQueryVideoMonthStats(carIds,
                utcNowMonth, req.getMinorKind(), req.getPageIndex(), req.getPageSize());
        if (videoDataMonthStatPage.getTotal() <= 0) {
            return new Page<>();
        }

        Map<Long, RemoteCarResDto> carId2Car = cars.stream().collect(Collectors.toMap(RemoteCarResDto::getCarId, Function.identity(), (a, b) -> a));
        Map<Long, Long> freeDataSizeMap = videoDataPeriodService.getFreeDataSize(carIds, utcNowMonth);
        Map<Long, String> entId2EntName = getEntId2EntName(cars);
        List<VideoDataUsageVo> videoDataUsageVos = videoDataMonthStatPage.getRecords().stream()
                .map(v -> convert2VideoDataUsageVo(v, carId2Car.get(v.getCarId()), freeDataSizeMap.get(v.getCarId()), entId2EntName))
                .collect(Collectors.toList());

        Page<VideoDataUsageVo> retPage = new Page<>(videoDataMonthStatPage.getCurrent(), videoDataMonthStatPage.getSize(), videoDataMonthStatPage.getTotal());
        retPage.setRecords(videoDataUsageVos);
        return retPage;
    }

    private boolean filterOnlineAndOffline(RemoteCarResDto car) {
        if (StringUtils.isBlank(car.getActiveTime())) {
            return false;
        }
        return !CarServiceStateConstant.EXPIRED.equals(car.getServiceState());
    }

    private Map<Long, String> getEntId2EntName(List<RemoteCarResDto> cars) {
        List<Long> entIds = cars.stream().map(RemoteCarResDto::getEntId).distinct().collect(Collectors.toList());
        List<RemoteEnterpriseDto> enterpriseDtos = remoteEnterpriseService.getEntListByEntIds(entIds).getData();
        if (CollectionUtils.isEmpty(enterpriseDtos)) {
            return Collections.emptyMap();
        }
        return enterpriseDtos.stream()
                .collect(Collectors.toMap(RemoteEnterpriseDto::getEntId, RemoteEnterpriseDto::getEntName, (a, b) -> a));
    }

    @Override
    public List<RemoteVideoDataUsageVo> queryMachineDataUsage(RemoteVideoDataUsageQueryReq req) {
        String utcNowMonth = DateTimeUtil.getUTCNowMonth();
        Map<Long, Long> freeDataSizeMap = videoDataPeriodService.getFreeDataSize(req.getCarIds(), utcNowMonth);
        return videoDataMonthStatService.queryByMonthAndCarIds(req.getCarIds(), utcNowMonth)
                .stream()
                .map(v -> convert2VideoDataUsageVo(v, freeDataSizeMap.get(v.getCarId())))
                .collect(Collectors.toList());
    }

    @Override
    public void statDayAndMonth(List<Long> carIds, String detailTime) {
        if (CollectionUtils.isEmpty(carIds) || StringUtils.isBlank(detailTime)) {
            return;
        }
        statDay(carIds, detailTime);
        statMonth(carIds, detailTime);
    }

    private RemoteCarsByUserReqDto buildRemoteCarsByUserReqDto(Long entId) {
        RemoteCarsByUserReqDto reqDto = new RemoteCarsByUserReqDto();
        reqDto.setSubFlag(true);
        reqDto.setEntId(entId);
        return reqDto;
    }

    private RemoteVideoDataUsageVo convert2VideoDataUsageVo(VideoDataMonthStat monthStat, long freeDataSize) {
        RemoteVideoDataUsageVo videoDataUsageVo = new RemoteVideoDataUsageVo();
        videoDataUsageVo.setCarId(monthStat.getCarId());
        videoDataUsageVo.setDataStatus(monthStat.getDataStatus());
        if (!Objects.equals(VideoDataStatusEnum.NORMAL.getType(), videoDataUsageVo.getDataStatus())) {
            // 可用流量：上月剩余 + 本月充值 + 本月免费Pro
            long totalCanUseDataSize = monthStat.getPaidRolloverSize() + monthStat.getPaidTotalSize() + freeDataSize;
            // 已用流量：本月已用免费Pro + 本月已用付费 + 本月已用标准版 + 本月用超Pro
            long totalUsedDataSize = monthStat.getProFreeUsedSize() + monthStat.getPaidUsedSize() + monthStat.getStandardFreeUsedSize() + monthStat.getProOveruseSize();
            videoDataUsageVo.setUsedDataSize(VideoDataUtils.formatDataSize(totalUsedDataSize));
            videoDataUsageVo.setTotalDataSize(VideoDataUtils.formatDataSize(totalCanUseDataSize));
        }
        return videoDataUsageVo;
    }

    private void statMonth(List<Long> carIds, String detailTime) {
        String utcNowMonth = detailTime.substring(0, 7);
        String startDay = utcNowMonth + "-01";
        String endDay = utcNowMonth + "-31";
        List<VideoDataMonthStatDto> monthStatDtos = Lists.partition(carIds, 100).stream()
                .flatMap(v -> videoDataDayStatMapper.statOneMonth(v, startDay, endDay).stream())
                .collect(Collectors.toList());
        List<VideoDataMonthStat> monthStats = calculateAndBuildMonthStat(carIds, detailTime, monthStatDtos);
        videoDataMonthStatDao.insertOrUpdate(monthStats);
    }

    private void statDay(List<Long> carIds, String detailTime) {
        String utcNowDay = detailTime.substring(0, 10);
        String startTime = utcNowDay + " 00:00:00";
        String endTime = DateTimeUtil.addDays(detailTime, 1).substring(0, 10) + " 00:00:00";
        List<VideoDataDayStat> videoDataDayStats = Lists.partition(carIds, 100).stream()
                .flatMap(v -> videoDataDetailDao.statOneDay(v, startTime, endTime).stream())
                .collect(Collectors.toList());
        videoDataDayStats.forEach(v -> {
            v.setStatDate(utcNowDay);
            v.setCreateTime(detailTime);
            v.setUpdateTime(detailTime);
        });
        videoDataDayStatService.insertOrUpdate(videoDataDayStats);
    }

    private VideoDataUsageVo convert2VideoDataUsageVo(VideoDataMonthStat monthStat, RemoteCarResDto car, long freeDataSize, Map<Long, String> entId2EntName) {
        VideoDataUsageVo videoDataUsageVo = new VideoDataUsageVo();
        videoDataUsageVo.setCarId(car.getCarId());
        videoDataUsageVo.setMachineName(car.getMachineName());
        videoDataUsageVo.setDataStatus(monthStat.getDataStatus());
        videoDataUsageVo.setImei(car.getImei());
        videoDataUsageVo.setUserName(entId2EntName.get(car.getEntId()));
        videoDataUsageVo.setFreeDataUsage(VideoDataUtils.formatDataSize(monthStat.getProFreeUsedSize()) + "/"
                + VideoDataUtils.formatDataSize(freeDataSize));
        videoDataUsageVo.setPayDataUsage(VideoDataUtils.formatDataSize(monthStat.getPaidUsedSize()) + "/"
                + VideoDataUtils.formatDataSize(monthStat.getPaidTotalSize() + monthStat.getPaidRolloverSize()));
        return videoDataUsageVo;
    }

    /**
     * 生成月统计数据
     */
    private List<VideoDataMonthStat> calculateAndBuildMonthStat(List<Long> carIds, String detailTime, List<VideoDataMonthStatDto> monthStatDtos) {
        Set<Long> proCarIds = carService.getByCarIds(carIds)
                .stream()
                .filter(v -> PackVersionEnum.VIDEO.getId().equals(v.getPackVersion()))
                .map(CarDto::getCarId)
                .collect(Collectors.toSet());
        Map<Long, Long> carId2PaidRolloverSize = getPaidRolloverSizeMap(carIds, detailTime);
        Map<String, VideoDataMonthStatDto> carIdDetailType2MonthStat = monthStatDtos.stream()
                .collect(Collectors.toMap(v -> joinCarIdDetailType(v.getCarId(), v.getDetailType()), Function.identity(), (a, b) -> a));
        Map<Long, Long> freeDataSizeMap = videoDataPeriodService.getFreeDataSize(carIds, detailTime.substring(0, 7));

        return carIds.stream()
                .map(v -> calculateAndBuildMonthStat(freeDataSizeMap, proCarIds, v, detailTime,
                        carId2PaidRolloverSize.getOrDefault(v, 0L), carIdDetailType2MonthStat))
                .collect(Collectors.toList());
    }

    private Map<Long, Long> getPaidRolloverSizeMap(List<Long> carIds, String detailTime) {
        String lastMonth = DateTimeUtil.add(detailTime, -1, Calendar.MONTH).substring(0, 7);
        List<VideoDataMonthStat> lastMonthStats = videoDataMonthStatService.queryByMonthAndCarIds(carIds, lastMonth);
        if (CollectionUtils.isEmpty(lastMonthStats)) {
            return Collections.emptyMap();
        }
        return lastMonthStats.stream()
                .collect(Collectors.toMap(VideoDataMonthStat::getCarId, this::calculatePaidRolloverSize, (a, b) -> a));
    }

    private long calculatePaidRolloverSize(VideoDataMonthStat lastMonthStat) {
        // 当上月有用超流量时，上月剩余可用付费流量为0；
        // 否则上月剩余可用付费流量=上月付费流量+上上月剩余付费流量-已用付费流量
        if (lastMonthStat.getProOveruseSize() > 0) {
            return 0L;
        }
        long tmpCurMonthStatPaidRolloverSize = lastMonthStat.getPaidTotalSize() + lastMonthStat.getPaidRolloverSize() - lastMonthStat.getPaidUsedSize();
        return tmpCurMonthStatPaidRolloverSize > 0 ? tmpCurMonthStatPaidRolloverSize : 0L;
    }

    /**
     * 生成月统计数据
     * <p>
     * 通过归档的数据、免费流量大小等数据构建该设备当前的流量月统计情况
     *
     * @param freeDataSizeMap           视频Pro版设备月免费流量大小
     * @param proCarIds                 视频Pro版设备
     * @param carId                     当前设备
     * @param detailTime                流量明细时间
     * @param paidRolloverSize          上月流转剩余可用付费流量
     * @param carIdDetailType2MonthStat 统计数据（充值、回收、消耗）
     */
    private VideoDataMonthStat calculateAndBuildMonthStat(Map<Long, Long> freeDataSizeMap, Set<Long> proCarIds,
                                                          Long carId, String detailTime, Long paidRolloverSize,
                                                          Map<String, VideoDataMonthStatDto> carIdDetailType2MonthStat) {
        VideoDataMonthStatDto consumption = carIdDetailType2MonthStat.getOrDefault(
                joinCarIdDetailType(carId, VideoDataDetailTypeEnum.CONSUMPTION.getType()),
                VideoDataMonthStatDto.EMPTY);
        VideoDataMonthStatDto recharge = carIdDetailType2MonthStat.getOrDefault(
                joinCarIdDetailType(carId, VideoDataDetailTypeEnum.RECHARGE.getType()),
                VideoDataMonthStatDto.EMPTY);
        VideoDataMonthStatDto recycle = carIdDetailType2MonthStat.getOrDefault(
                joinCarIdDetailType(carId, VideoDataDetailTypeEnum.RECYCLE.getType()),
                VideoDataMonthStatDto.EMPTY);
        Long freeDataSize = freeDataSizeMap.get(carId);

        VideoDataMonthStat currentMonthStat = new VideoDataMonthStat();
        currentMonthStat.setCarId(carId);
        currentMonthStat.setStatMonth(detailTime.substring(0, 7) + "-01 00:00:00");
        // 已使用标准版流量
        currentMonthStat.setStandardFreeUsedSize(consumption.getStandardFreeUsedSize());
        // 已付费流量
        currentMonthStat.setPaidTotalSize(recharge.getProDataSize() - recycle.getProDataSize());
        // 上月剩余付费流量
        currentMonthStat.setPaidRolloverSize(paidRolloverSize);
        // 已用Pro免费流量
        currentMonthStat.setProFreeUsedSize(consumption.getProDataSize() <= freeDataSize ? consumption.getProDataSize() : freeDataSize);
        // 已用付费流量
        // Pro用超流量
        if (consumption.getProDataSize() > freeDataSize) {
            long used = consumption.getProDataSize() - freeDataSize;
            /*
            当上月有结余，并对这部分流量进行回收时，由于paidRolloverSize不会进行变更，所以paidTotalSize可能为负数，
            此时当月paidUsedSize不应该也为负数
             */
            if (used > currentMonthStat.getPaidTotalSize() && currentMonthStat.getPaidTotalSize() >= 0) {
                currentMonthStat.setPaidUsedSize(currentMonthStat.getPaidTotalSize());
                currentMonthStat.setProOveruseSize(used - currentMonthStat.getPaidTotalSize());
            } else if (used > currentMonthStat.getPaidTotalSize() && currentMonthStat.getPaidTotalSize() < 0) {
                currentMonthStat.setPaidUsedSize(used);
                currentMonthStat.setProOveruseSize(0L);
            } else {
                currentMonthStat.setPaidUsedSize(used);
                currentMonthStat.setProOveruseSize(0L);
            }
        } else {
            currentMonthStat.setPaidUsedSize(0L);
            currentMonthStat.setProOveruseSize(0L);
        }
        if (proCarIds.contains(carId)) {
            currentMonthStat.setDataStatus(calculateDataStatus(currentMonthStat, freeDataSize));
        } else {
            currentMonthStat.setDataStatus(VideoDataStatusEnum.NORMAL.getType());
        }
        currentMonthStat.setCreateTime(DateTimeUtil.StringToDateTime(detailTime));
        currentMonthStat.setUpdateTime(DateTimeUtil.StringToDateTime(detailTime));
        return currentMonthStat;
    }


    private int calculateDataStatus(VideoDataMonthStat currentMonthStat, long free) {
        // 可用流量总量
        long totalCanUseDataSize = currentMonthStat.getPaidRolloverSize() + currentMonthStat.getPaidTotalSize() + free;
        // 使用流量总量
        long totalUsedDataSize = currentMonthStat.getProFreeUsedSize() + currentMonthStat.getPaidUsedSize()
                + currentMonthStat.getStandardFreeUsedSize() + currentMonthStat.getProOveruseSize();
        // 剩余流量
        long restOf = totalCanUseDataSize - totalUsedDataSize;
        // 阈值
        double threshold = totalCanUseDataSize * (1 - 0.8);

        if (restOf > threshold) {
            return VideoDataStatusEnum.NORMAL.getType();
        } else if (restOf <= 0) {
            return VideoDataStatusEnum.EXHAUSTED.getType();
        } else {
            return VideoDataStatusEnum.ALERT.getType();
        }
    }

    private String joinCarIdDetailType(Long carId, Integer detailType) {
        return carId + "_" + detailType;
    }

}
