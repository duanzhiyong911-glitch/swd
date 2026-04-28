package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.device.entity.VideoDataDayStat;
import com.swd.ljdw.device.entity.dto.res.BandwidthDetailDto;
import com.swd.ljdw.device.entity.dto.res.BandwidthDetailVO;

import java.util.List;

/**
* @author 20438
* @description 针对表【t_video_data_day_stat(视频设备流量日统计表)】的数据库操作Service
* @createDate 2025-04-28 17:41:19
*/
public interface VideoDataDayStatService extends IService<VideoDataDayStat> {

    /**
     * 批量插入或更新日统计数据
     *
     * @param videoDataDayStats 日统计数据列表
     */
    void insertOrUpdate(List<VideoDataDayStat> videoDataDayStats);

    /**
     * 根据车辆ID查询日统计数据
     *
     * @param req 查询条件
     * @return 日统计数据列表
     */
    List<BandwidthDetailVO> queryByCarId(BandwidthDetailDto req);

}
