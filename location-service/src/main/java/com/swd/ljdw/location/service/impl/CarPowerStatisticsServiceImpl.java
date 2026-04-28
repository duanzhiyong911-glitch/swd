package com.swd.ljdw.location.service.impl;

import com.swd.ljdw.location.entity.dto.business.CarPowerStatisticsDto;
import com.swd.ljdw.location.entity.dto.business.CarPowerStatisticsVo;
import com.swd.ljdw.location.mapper.loc.CarPowerStatisticsDao;
import com.swd.ljdw.location.service.CarPowerStatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 使用alarm模块的
 * @Description 车辆充电统计
 * @Author ZCone
 * @Since 2023/5/25 17:42
 */
@Service
@Deprecated
public class CarPowerStatisticsServiceImpl implements CarPowerStatisticsService {

    @Autowired
    private CarPowerStatisticsDao carPowerStatisticsDao;

    @Override
    public List<CarPowerStatisticsVo> getList(List<String> imeis,String startTime,String endTime,Integer pageIndex, Integer pageSize) {
        Integer offset = (pageIndex-1)*pageSize;
        return carPowerStatisticsDao.getList(imeis,startTime,endTime,offset,pageSize);
    }

    @Override
    public Integer getListCount(List<String> imeis,String startTime,String endTime) {
        return carPowerStatisticsDao.getListCount(imeis,startTime,endTime);
    }

    @Override
    public List<CarPowerStatisticsVo> getByImei(String imei, String startTime, String endTime) {
        return carPowerStatisticsDao.getByImei(imei, startTime, endTime);
    }
}
