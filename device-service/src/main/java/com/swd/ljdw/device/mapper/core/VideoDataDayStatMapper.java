package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.device.entity.VideoDataDayStat;
import com.swd.ljdw.device.entity.dto.VideoDataMonthStatDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/**
 * @author 20438
 * @description 针对表【t_video_data_day_stat(视频设备流量日统计表)】的数据库操作Mapper
 * @createDate 2025-04-28 17:41:19
 * @Entity com.video.project.entity.VideoDataDayStat
 */
@Mapper
public interface VideoDataDayStatMapper extends BaseMapper<VideoDataDayStat> {

    void insertOrUpdate(@Param("list") List<VideoDataDayStat> videoDataDayStats);


    List<VideoDataMonthStatDto> statOneMonth(@Param("carIds") Collection<Long> carIds,
                                             @Param("startDay") String startDay,
                                             @Param("endDay") String endDay);

}




