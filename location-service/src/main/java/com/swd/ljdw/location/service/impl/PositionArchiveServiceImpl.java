package com.swd.ljdw.location.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.swd.ljdw.api.pojo.location.business.OverViewMileageReqDto;
import com.swd.ljdw.api.pojo.location.mileage.DataStatisticDto;
import com.swd.ljdw.api.pojo.location.mileage.MileageDaySta;
import com.swd.ljdw.api.pojo.location.position.PositionArchiveStatisticalDto;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.location.entity.dto.third.CommonBaseReq;
import com.swd.ljdw.location.entity.po.PositionArchive;
import com.swd.ljdw.location.feign.service.CarService;
import com.swd.ljdw.location.mapper.loc.PositionArchiveDao;
import com.swd.ljdw.location.service.PositionArchiveService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;


/**
 * 轨迹归档
 *
 * @author saiuna
 * @date 2021-01-11 11:08:09
 */
@Service("positionArchiveService")
public class PositionArchiveServiceImpl implements PositionArchiveService {

    @Autowired(required = false)
    private PositionArchiveDao positionArchiveDao;

    @Autowired
    @Lazy
    private CarService carService;

    /**
     * 获取归档列表
     *
     * @author saiuna
     * @date 2021-01-11 11:08:09
     */
    @Override
    public List<PositionArchive> getList(Map<String, Object> params) {
        return positionArchiveDao.getList(params);
    }

    @Override
    public void update(PositionArchive positionarchive) {
        positionArchiveDao.update(positionarchive);
    }

    @Override
    public PositionArchive selectById(String imei) {
        return positionArchiveDao.selectById(imei);
    }

    @Override
    public void deleteByImei(String imei) {
        positionArchiveDao.deleteByImei(imei);
    }

    @Override
    public void removeByIds(List<String> imeis) {
        positionArchiveDao.removeByIds(imeis);
    }

    @Override
    public DataStatisticDto getOverViewMieageByUser(CommonBaseReq baseReq, List<String> imeis) {
        DataStatisticDto data = new DataStatisticDto(0,0D,0,0);
        if (baseReq.getUserId() == null || CharSequenceUtil.isBlank(baseReq.getStartTime()) || CharSequenceUtil.isBlank(baseReq.getEndTime())) {
            return data;
        }

        Integer count = 0;
        //默认获取当前月

        //1.1 切割时间
        String startTime = baseReq.getStartTime();
        String endTime = baseReq.getEndTime();
        Long userId = baseReq.getUserId();
        if (CollUtil.isEmpty(imeis)) {
           imeis = new ArrayList<>();
            if (!baseReq.getUserType().equals(UserConstant.ACCOUNT_CAR)) {
                imeis = carService.getActiveImeisByUser(userId);
                count = imeis.size();
            } else {
                CarDto car = carService.getByCarId(userId);
                if (car != null) {
                    count = 1;
                    imeis.add(car.getImei());
                }
            }
        }

        if (imeis.size() == 0) {
            return data;
        }

        //1.2 归档数据
        PositionArchive positionArchive = this.getSumByImeis(startTime, endTime, imeis);
        if (positionArchive == null) {
            return data;
        }

        data.setCount(count);
        data.setSpeeds(positionArchive.getSpeeds());
        data.setStops(positionArchive.getStops());
        data.setTotalMileage(positionArchive.getMileages()/1000D);
        return data;
    }

    @Override
    public PositionArchive getSumByImeis(String startTime, String endTime, List<String> imeis) {
        Map<String, Object> map = new HashMap<>();
        map.put("imeis", getArrayListString(imeis));
        map.put("startTime", startTime);
        map.put("endTime", endTime);
        return positionArchiveDao.getSumByImeis(map);
    }
    private String getArrayListString(List<String> paramList) {
        StringBuffer result = new StringBuffer();

        for (int i = 0, length = paramList.size(); i < length; i++) {
            result.append("'" + paramList.get(i) + "'");

            if (i != (length - 1)) {
                result.append(",");
            }
        }

        return result.toString();
    }

    @Override
    public List<PositionArchive> getByCarIds(String startTime, String endTime, List<Long> carIds) {
        Map<String, Object> map = new HashMap<>();
        map.put("carIds", carIds);
        map.put("startTime", startTime);
        map.put("endTime", endTime);
        return positionArchiveDao.getByCarIds(map);
    }

    @Override
    public List<PositionArchive> getByImeis(String startTime, String endTime, List<String> imeis) {
        Map<String, Object> map = new HashMap<>();
        map.put("imeis", getArrayListString(imeis));
        map.put("startTime", startTime);
        map.put("endTime", endTime);
        return positionArchiveDao.getByImeis(map);
    }

    @Override
    public List<MileageDaySta> getSumByDayAndTimeZone(List<String> imeis, String startTime, String endTime) {
        Map<String, Object> map = new HashMap<>();
        map.put("imeis", getArrayListString(imeis));
        map.put("startTime", startTime);
        map.put("endTime", endTime);
        return positionArchiveDao.getSumByDayAndTimeZone(map);
    }

    @Override
    public List<PositionArchive> getByImeiAndTime(String imei, String startTime, String endTime) {
        return positionArchiveDao.getByImeiAndTime(imei, startTime, endTime);
    }

    @Override
    public void insertBatch(List<PositionArchive> positionArchives) {
        positionArchiveDao.insertBatch(positionArchives);
    }

    @Override
    public List<PositionArchiveStatisticalDto> queryStatisticalPositionArchive (OverViewMileageReqDto reqDto) {
        if (CollUtil.isEmpty(reqDto.getImeis()) || StringUtils.isBlank(reqDto.getStartTime()) || StringUtils.isBlank(reqDto.getEndTime())) {
            return Collections.emptyList();
        }
        List<PositionArchive> positionArchives = positionArchiveDao.queryStatisticalPositionArchive(reqDto.getImeis(), reqDto.getStartTime(), reqDto.getEndTime());
        if(CollectionUtils.isEmpty(positionArchives)) {
            return Collections.emptyList();
        }
        //过滤
        positionArchives = positionArchives.stream()
                .filter(p -> Objects.nonNull(p.getMileages()) && p.getMileages() > 0 && Objects.nonNull(p.getCreateTime()))
                .collect(Collectors.toList());

        //转为东八区
        positionArchives.forEach(position-> position.setCreateTime(DateTimeUtil.convertUtc0ToLocalTime(position.getCreateTime(),DateTimeUtil.UTC8_TIME_ZONE_SECOND)));

        //以 yyyy-MM-dd 分组
        Map<String, List<PositionArchive>> groupByDate = positionArchives.stream()
                .collect(Collectors.groupingBy(p -> p.getCreateTime().substring(0, 10)));

        //汇总
        List<PositionArchiveStatisticalDto> positionArchiveStatisticalList = new ArrayList<>();
        groupByDate.forEach((date,archives)->{
            //设备数量
            long count = archives.stream().filter(p ->Objects.nonNull(p.getMileages()) && p.getMileages() > 0)
                    .map(PositionArchive::getImei).distinct().count();
            //总里程数
            int totalMileage = archives.stream().mapToInt(PositionArchive::getMileages).sum();
            PositionArchiveStatisticalDto archiveStatisticalDto = new PositionArchiveStatisticalDto()
                    .setDeviceCount(count)
                    .setTotalMileage(totalMileage)
                    .setStatTime(date);
            positionArchiveStatisticalList.add(archiveStatisticalDto);
        });

        return positionArchiveStatisticalList;
    }

    @Override
    public List<String> getByImeisAndTime(String startTime, List<String> imeis) {
        return positionArchiveDao.getByImeisAndTime(startTime,imeis);
    }

}