package com.swd.ljdw.location.service.fleet;


import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.location.entity.po.CarTravelStatisticsArchive;

import java.util.Date;
import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author ch
 * @since 2024-05-09
 */
public interface CarTravelStatisticsArchiveService extends IService<CarTravelStatisticsArchive> {

    List<CarTravelStatisticsArchive> getCarsSumContinuousStateChangeTime(List<Long> carIds, Date startTime, Date endTime);

}
