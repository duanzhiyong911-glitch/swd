package com.swd.ljdw.location.mapper.pos;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.location.entity.po.CarTravelStatisticsArchive;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * <p>
 *  Mapper 接口
 * </p>
 *
 * @author ch
 * @since 2024-05-09
 */
public interface CarTravelStatisticsArchiveDao extends BaseMapper<CarTravelStatisticsArchive> {

    List<CarTravelStatisticsArchive> getCarsSumContinuousStateChangeTime(@Param("carIds") List<Long> carIds,
                                                                         @Param("startTime") Date startTime,
                                                                         @Param("endTime") Date endTime);

}
