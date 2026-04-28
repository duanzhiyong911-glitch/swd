package com.swd.ljdw.location.service.fleet.impl;


import cn.hutool.core.date.DateUnit;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.api.pojo.location.statistics.RemoteCarStatisticsVo;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.location.constant.FleetStateTypeEnum;
import com.swd.ljdw.location.entity.po.CarStatusStatisticsReport;
import com.swd.ljdw.location.mapper.pos.CarStatusStatisticsReportDao;
import com.swd.ljdw.location.service.fleet.CarStatusStatisticsReportService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author ch
 * @since 2024-05-07
 */
@Slf4j
@Service
public class CarStatusStatisticsReportServiceImpl extends ServiceImpl<CarStatusStatisticsReportDao, CarStatusStatisticsReport> implements CarStatusStatisticsReportService {

    @Override
    public void updateFleetCarStatusById(String imei, String dataDt){
        LambdaQueryWrapper<CarStatusStatisticsReport> queryWrapper = Wrappers.lambdaQuery(CarStatusStatisticsReport.class);
        queryWrapper.eq(CarStatusStatisticsReport::getImei, imei)
                .orderByDesc(CarStatusStatisticsReport::getStartTime)
                .last("LIMIT 1");
        CarStatusStatisticsReport offLineStatistics = this.getOne(queryWrapper);
        if (!Objects.isNull(offLineStatistics) && Objects.isNull(offLineStatistics.getEndTime())) {
            String startTime = DateTimeUtil.dateTimeToString(offLineStatistics.getStartTime());
            String endTime = DateTimeUtil.getUTCNowTime();
            long between = DateUtil.between(DateTimeUtil.stringToDateTime(startTime), DateTimeUtil.stringToDateTime(endTime), DateUnit.SECOND);
            CarStatusStatisticsReport build = CarStatusStatisticsReport.builder()
                    .id(offLineStatistics.getId())
                    .duration(String.valueOf(between))
                    .endTime(DateTimeUtil.stringToDateTime(dataDt)).build();
            this.updateById(build);
            log.info("设备：{},更新离线时间为：{}", imei, dataDt);
        }
    }

    @Override
    public void saveFleetCarStatusById(RemoteCarStatisticsVo vo){
        CarDto car = vo.getCarDto();
        String location = vo.getLocation();
        String dataDt = vo.getDataDt();
        String imei = car.getImei();
        LambdaQueryWrapper<CarStatusStatisticsReport> queryWrapper = Wrappers.lambdaQuery(CarStatusStatisticsReport.class);
        queryWrapper.eq(CarStatusStatisticsReport::getStartTime, dataDt)
                .eq(CarStatusStatisticsReport::getType, FleetStateTypeEnum.OFF_LINE.getStatusType())
                .eq(CarStatusStatisticsReport::getImei, imei);
        CarStatusStatisticsReport one = this.getOne(queryWrapper);
        if (Objects.isNull(one)){
            CarStatusStatisticsReport statusStatisticsReport = CarStatusStatisticsReport.builder()
                    .carId(car.getCarId())
                    .imei(car.getImei())
                    .mileage(0)
                    .oil(0)
                    .startTime(DateTimeUtil.stringToDateTime(dataDt))
                    .type(FleetStateTypeEnum.OFF_LINE.getStatusType())
                    .location(location)
                    .createTime(DateTimeUtil.getUTCNowTimeDate())
                    .build();
            this.save(statusStatisticsReport);
            log.info("设备：{}，保存离线状态记录成功：{}", imei, JSONObject.toJSONString(statusStatisticsReport));
        } else {
            log.info("设备：{}，离线记录重复", imei);
        }
    }

}
