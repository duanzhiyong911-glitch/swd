package com.swd.ljdw.location.service.fleet.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.location.entity.po.CarTravelStatisticsArchive;
import com.swd.ljdw.location.mapper.pos.CarTravelStatisticsArchiveDao;
import com.swd.ljdw.location.service.fleet.CarTravelStatisticsArchiveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

/**
 * <p>
 * 服务实现类
 * </p>
 *
 * @author ch
 * @since 2024-05-09
 */
@Service
public class CarTravelStatisticsArchiveServiceImpl extends ServiceImpl<CarTravelStatisticsArchiveDao, CarTravelStatisticsArchive> implements CarTravelStatisticsArchiveService {

    @Autowired
    private CarTravelStatisticsArchiveDao carTravelStatisticsArchiveDao;

    @Override
    public List<CarTravelStatisticsArchive> getCarsSumContinuousStateChangeTime(List<Long> carIds, Date startTime, Date endTime) {
        return carTravelStatisticsArchiveDao.getCarsSumContinuousStateChangeTime(carIds, startTime, endTime);
    }

}
