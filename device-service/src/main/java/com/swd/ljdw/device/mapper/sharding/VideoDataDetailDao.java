package com.swd.ljdw.device.mapper.sharding;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.device.entity.VideoDataDayStat;
import com.swd.ljdw.device.entity.VideoDataDetail;
import com.swd.ljdw.device.entity.dto.res.BandwidthBatchDetailDto;
import com.swd.ljdw.device.entity.dto.res.BandwidthBatchDetailVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

/**
 * @author lrk
 * @date 2025/4/28
 */
@Mapper
@Component
public interface VideoDataDetailDao extends BaseMapper<VideoDataDetail> {

    List<VideoDataDayStat> statOneDay(@Param("carIds") Collection<Long> carIds,
                                      @Param("startTime") String startTime,
                                      @Param("endTime") String endTime);

    /**
     * 获取带宽流量批次详情总数
     *
     * @param req    查询条件
     * @param carIds 车辆ID列表
     * @return 总数
     */
    Integer getBandwidthBatchDetailCount(@Param("req") BandwidthBatchDetailDto req, @Param("carIds") List<Long> carIds);

    /**
     * 获取带宽流量批次详情列表
     *
     * @param req    查询条件
     * @param carIds 车辆ID列表
     * @return BandwidthBatchDetailVO
     */
    List<BandwidthBatchDetailVO> getBandwidthBatchDetailList(@Param("req") BandwidthBatchDetailDto req, @Param("carIds") List<Long> carIds);
}
