package com.swd.ljdw.device.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseDto;
import com.swd.ljdw.commons.enums.PackVersionEnum;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.commons.util.VideoDataUtils;
import com.swd.ljdw.device.entity.VideoDataMonthStat;
import com.swd.ljdw.device.entity.dto.res.BandwidthMonthStat;
import com.swd.ljdw.device.entity.dto.res.BandwidthRechargeQueryVO;
import com.swd.ljdw.device.entity.dto.res.BandwidthStatDto;
import com.swd.ljdw.device.entity.dto.res.BandwidthStatVO;
import com.swd.ljdw.device.feign.EnterpriseService;
import com.swd.ljdw.device.mapper.core.VideoDataMonthStatMapper;
import com.swd.ljdw.device.service.VideoDataMonthStatService;
import com.swd.ljdw.device.service.VideoDataPeriodService;
import com.swd.ljdw.device.util.BeanUtil;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * @author 20438
 * @description 针对表【t_video_data_month_stat(视频设备流量月统计表)】的数据库操作Service实现
 * @createDate 2025-04-27 17:30:36
 */
@Service
public class VideoDataMonthStatServiceImpl extends ServiceImpl<VideoDataMonthStatMapper, VideoDataMonthStat>
        implements VideoDataMonthStatService {

    @Autowired
    private EnterpriseService enterpriseService;

    @Autowired
    private VideoDataMonthStatMapper videoDataMonthStatMapper;

    @Autowired
    private VideoDataPeriodService videoDataPeriodService;


    @Override
    public List<VideoDataMonthStat> queryByMonthAndCarIds(List<Long> carIds, String statMonth) {
        return Lists.partition(carIds, 1000).stream()
                .flatMap(v -> {
                    QueryWrapper<VideoDataMonthStat> queryWrapper = new QueryWrapper<>();
                    queryWrapper.in("car_id", v);
                    queryWrapper.eq("stat_month", statMonth + "-01 00:00:00");
                    return videoDataMonthStatMapper.selectList(queryWrapper).stream();
                })
                .collect(Collectors.toList());
    }

    @Override
    public VideoDataMonthStat queryCurMonth(Long carId) {
        //获取UTC0时区的当前月
        String curMonth = DateTimeUtil.getUTCNowMonth()+"-01";
        QueryWrapper<VideoDataMonthStat> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("car_id", carId);
        queryWrapper.eq("stat_month", curMonth);
        return videoDataMonthStatMapper.selectOne(queryWrapper);
    }

    @Override
    public Page<BandwidthStatVO> getBandwidthStatList(TokenUser user, BandwidthStatDto req) {
        if (Objects.isNull(req.getTargetUserId())) {
            req.setTargetUserId(user.getEntId());
        }

        req.setStatMonth(req.getStatMonth() + "-01");
        // 设置分页参数
        req.setOffset((req.getPageIndex() - 1) * req.getPageSize());
        List<RemoteEnterprise> enterpriseList = getByTokenUser(user, req);
        if (CollectionUtils.isEmpty(enterpriseList)) {
            return new Page<>(req.getPageIndex(), req.getPageSize());
        }
        Map<Long, String> entId2NameMap = enterpriseList.stream().collect(Collectors.toMap(RemoteEnterprise::getEntId, RemoteEnterprise::getEntName));
        List<Long> entIds = enterpriseList.stream().map(RemoteEnterprise::getEntId).collect(Collectors.toList());

        // 查询总数
        Integer total = videoDataMonthStatMapper.getBandwidthStatCount(req, entIds, UserUtils.singleDevice(user) ? user.getUserId() : null);

        List<BandwidthMonthStat> bandwidthStatList = videoDataMonthStatMapper.getBandwidthStatList(req, entIds, UserUtils.singleDevice(user) ? user.getUserId() : null);
        if (CollectionUtils.isEmpty(bandwidthStatList)) {
            return new Page<>(req.getPageIndex(), req.getPageSize(), total);
        }

        //  从周期表获取免费流量
        String queryMonth = req.getStatMonth().substring(0, 7);
        List<Long> cardIds = bandwidthStatList.stream().map(BandwidthMonthStat::getCarId).collect(Collectors.toList());
        Map<Long, Long> carIdfreeDataMap = videoDataPeriodService.getFreeDataSize(cardIds, queryMonth);

        List<BandwidthStatVO> bandwidthStatVOList = new ArrayList<>();
        for (BandwidthMonthStat bandwidthMonthStat : bandwidthStatList) {
            //  初始化VO
            BandwidthStatVO.BandwidthStatVOBuilder bandwidthStatVO = initBandwidthStatVO(bandwidthMonthStat,entId2NameMap);

            if (bandwidthMonthStat.getPackageVersion().equals(PackVersionEnum.STANDARD.getId())) {
                bandwidthStatVO.freeBandwidthUsed(VideoDataUtils.formatDataSize(bandwidthMonthStat.getStandardFreeUsedSize()))
                        .freeBandwidthTotal("-1")
                        .packageBandwidthUsed("")
                        .packageBandwidthTotal("");
            } else if (bandwidthMonthStat.getPackageVersion().equals(PackVersionEnum.VIDEO.getId())) {
                long freeBandwidthTotal = carIdfreeDataMap.get(bandwidthMonthStat.getCarId());
                // 计算已用流量=标准版已用+视频pro版已用+付费已用+视频pro版超流量
                long dataUsedSize = bandwidthMonthStat.getStandardFreeUsedSize() + bandwidthMonthStat.getProFreeUsedSize() + bandwidthMonthStat.getPaidUsedSize() + bandwidthMonthStat.getProOveruseSize();
                long freeBandwidthUsed;
                long packageBandwidthUsed;
                if (dataUsedSize >= freeBandwidthTotal) {
                    freeBandwidthUsed = freeBandwidthTotal;
                    packageBandwidthUsed = dataUsedSize - freeBandwidthTotal;
                } else {
                    freeBandwidthUsed = dataUsedSize;
                    packageBandwidthUsed = 0L;
                }
                bandwidthStatVO.freeBandwidthUsed(VideoDataUtils.formatDataSize(freeBandwidthUsed))
                        .freeBandwidthTotal(VideoDataUtils.formatDataSize(freeBandwidthTotal))
                        .packageBandwidthUsed(VideoDataUtils.formatDataSize(packageBandwidthUsed))
                        .packageBandwidthTotal(VideoDataUtils.formatDataSize(bandwidthMonthStat.getPaidTotalSize() + bandwidthMonthStat.getPaidRolloverSize()));
                // 特殊处理空窗期的设备
                if (freeBandwidthTotal == 0) {
                    bandwidthStatVO.freeBandwidthUsed("")
                            .freeBandwidthTotal("")
                            .packageBandwidthUsed("")
                            .packageBandwidthTotal("");
                }
            }

            bandwidthStatVOList.add(bandwidthStatVO.build());
        }

        Page<BandwidthStatVO> page = new Page<>(req.getPageIndex(), req.getPageSize(), total);
        page.setRecords(bandwidthStatVOList);
        return page;
    }

    private List<RemoteEnterprise> getByTokenUser(TokenUser user, BandwidthStatDto req) {
        if (UserUtils.singleDevice(user)) {
            return BeanUtil.copyToList(enterpriseService.getEnterpriseByEntIdList(Collections.singletonList(req.getTargetUserId())), RemoteEnterprise.class);
        } else {
            return enterpriseService.getChildrenEntIdList(req.getTargetUserId(), req.getSubFlag());
        }
    }

    private static BandwidthStatVO.BandwidthStatVOBuilder initBandwidthStatVO(BandwidthMonthStat bandwidthMonthStat,Map<Long, String> entId2NameMap) {
        return BandwidthStatVO.builder()
                .carId(bandwidthMonthStat.getCarId())
                .machineName(bandwidthMonthStat.getMachineName())
                .imei(bandwidthMonthStat.getImei())
                .carNo(bandwidthMonthStat.getCarNo())
                .packageVersion(bandwidthMonthStat.getPackageVersion())
                .dataStatus(bandwidthMonthStat.getDataStatus())
                .enterpriseName(entId2NameMap.get(bandwidthMonthStat.getEntId()))
                .machineType(bandwidthMonthStat.getMachineType());
    }

    @Override
    public List<BandwidthRechargeQueryVO> getBandwidthRechargeList(List<String> imeis) {
        //获取UTC0时区的当前月
        String statMonth = DateTimeUtil.getUTCNowMonth() + "-01";
        List<BandwidthMonthStat> bandwidthStatList = videoDataMonthStatMapper.getBandwidthQueryByImeis(statMonth, imeis);
        if(CollectionUtils.isEmpty(bandwidthStatList)){
            return new ArrayList<>();
        }

        //  从周期表获取免费流量
        List<Long> cardIds = bandwidthStatList.stream().map(BandwidthMonthStat::getCarId).collect(Collectors.toList());
        Map<Long, Long> carIdfreeDataMap = videoDataPeriodService.getFreeDataSize(cardIds, DateTimeUtil.getUTCNowMonth());

        List<Long> entIds = bandwidthStatList.stream().map(BandwidthMonthStat::getEntId).collect(Collectors.toList());
        Map<Long, String> entId2NameMap = enterpriseService.getEnterpriseByEntIdList(entIds)
                .stream().collect(Collectors.toMap(RemoteEnterpriseDto::getEntId, RemoteEnterpriseDto::getEntName));

        List<BandwidthRechargeQueryVO> bandwidthRechargeQueryVOList = new ArrayList<>();
        for (BandwidthMonthStat bandwidthMonthStat : bandwidthStatList) {
            BandwidthRechargeQueryVO bandwidthRechargeQueryVO = new BandwidthRechargeQueryVO();
            bandwidthRechargeQueryVO.setCarId(bandwidthMonthStat.getCarId());
            bandwidthRechargeQueryVO.setMachineName(bandwidthMonthStat.getMachineName());
            bandwidthRechargeQueryVO.setImei(bandwidthMonthStat.getImei());
            bandwidthRechargeQueryVO.setEnterpriseName(entId2NameMap.get(bandwidthMonthStat.getEntId()));

            long freeBandwidthTotal = carIdfreeDataMap.get(bandwidthMonthStat.getCarId());
            long dataUsedSize = bandwidthMonthStat.getStandardFreeUsedSize() + bandwidthMonthStat.getProFreeUsedSize() + bandwidthMonthStat.getPaidUsedSize() + bandwidthMonthStat.getProOveruseSize();
            long dataTotalSize = bandwidthMonthStat.getPaidTotalSize() + bandwidthMonthStat.getPaidRolloverSize();
            long restOfData;
            if (dataUsedSize >= freeBandwidthTotal) {
                restOfData = dataTotalSize - dataUsedSize + freeBandwidthTotal;
            } else {
                restOfData = dataTotalSize;
            }
            bandwidthRechargeQueryVO.setRestOfData(VideoDataUtils.formatDataSize(restOfData));
            bandwidthRechargeQueryVO.setRestOfDataBin(restOfData);
            bandwidthRechargeQueryVOList.add(bandwidthRechargeQueryVO);
        }
        return bandwidthRechargeQueryVOList;
    }

    @Override
    public Page<VideoDataMonthStat> pageQueryVideoMonthStats(List<Long> carIds, String utcNowMonth, Integer dataStatus, Integer pageNo, Integer pageSize) {
        QueryWrapper<VideoDataMonthStat> queryWrapper = new QueryWrapper<>();
        queryWrapper.in("car_id", carIds);
        queryWrapper.eq("stat_month", utcNowMonth + "-01 00:00:00");
        if (Objects.nonNull(dataStatus)) {
            queryWrapper.eq("data_status", dataStatus);
        }
        return videoDataMonthStatMapper.selectPage(new Page<>(pageNo, pageSize), queryWrapper);
    }

}




