package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.device.entity.VideoDataMonthStat;
import com.swd.ljdw.device.entity.dto.res.BandwidthMonthStat;
import com.swd.ljdw.device.entity.dto.res.BandwidthStatDto;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

/**
 * @author 20438
 * @description 针对表【t_video_data_month_stat(视频设备流量月统计表)】的数据库操作Mapper
 * @createDate 2025-04-27 17:30:36
 * @Entity com.video.project.entity.VideoDataMonthStat
 */
@Mapper
public interface VideoDataMonthStatMapper extends BaseMapper<VideoDataMonthStat> {

    void insertOrUpdate(@Param("stats") Collection<VideoDataMonthStat> videoDataMonthStats);

    /**
     * 获取带宽流量统计总数
     *
     * @param req    查询条件
     * @param entIds 下级组织列表
     * @param carId  车辆ID
     * @return 总数
     */
    Integer getBandwidthStatCount(@Param("req") BandwidthStatDto req, @Param("entIds") List<Long> entIds, @Param("carId") Long carId);

    /**
     * 获取带宽流量统计列表
     *
     * @param req    查询条件
     * @param entIds 下级组织列表
     * @param carId  车辆ID
     * @return 统计列表
     */
    List<BandwidthMonthStat> getBandwidthStatList(@Param("req") BandwidthStatDto req, @Param("entIds") List<Long> entIds, @Param("carId") Long carId);

    /**
     * 通过imei获取带宽流量列表
     *
     * @param imeis imei列表
     * @return 统计列表
     */
    List<BandwidthMonthStat> getBandwidthQueryByImeis(@Param("statMonth") String statMonth, @Param("imeis") List<String> imeis);

    /**
     * 查询处于流量预警和流量耗尽状态的记录
     */
    List<VideoDataMonthStat> queryNeedRemindVideoMachine(@Param("carIds") Collection<Long> carIds, @Param("statMonth") String statMonth);

    List<VideoDataMonthStat> pageByMonth(@Param("statMonth") String statMonth, @Param("offset") Integer offset, @Param("pageSize") Integer pageSize);

    void insertIgnore(@Param("stats") List<VideoDataMonthStat> monthStatDtos);

}




