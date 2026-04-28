package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.VideoDataMonthStat;
import com.swd.ljdw.device.entity.dto.res.BandwidthRechargeQueryVO;
import com.swd.ljdw.device.entity.dto.res.BandwidthStatDto;
import com.swd.ljdw.device.entity.dto.res.BandwidthStatVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author 20438
* @description 针对表【t_video_data_month_stat(视频设备流量月统计表)】的数据库操作Service
* @createDate 2025-04-27 17:30:36
*/
public interface VideoDataMonthStatService extends IService<VideoDataMonthStat> {

    List<VideoDataMonthStat> queryByMonthAndCarIds(@Param("carIds") List<Long> carIds, @Param("statMonth") String statMonth);

    VideoDataMonthStat queryCurMonth(Long carId);

    List<BandwidthRechargeQueryVO> getBandwidthRechargeList(List<String> imeis);

    Page<VideoDataMonthStat> pageQueryVideoMonthStats(List<Long> carIds, String utcNowMonth, Integer dataStatus, Integer pageNo, Integer pageSize);

    Page<BandwidthStatVO> getBandwidthStatList(TokenUser user, BandwidthStatDto req);
}
