package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.device.entity.VideoDataRechargeBatch;
import com.swd.ljdw.device.entity.dto.res.BandwidthBatchDto;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @author 20438
 * @description 针对表【t_video_data_recharge_batch(流量充值批次表)】的数据库操作Mapper
 * @createDate 2025-05-06 20:12:45
 * @Entity com.video.project.entity.VideoDataRechargeBatch
 */
@Mapper
public interface VideoDataRechargeBatchMapper extends BaseMapper<VideoDataRechargeBatch> {

    /**
     * 获取带宽流量批次总数
     *
     * @param req 查询条件
     * @return 总数
     */
    Integer getBandwidthBatchCount(BandwidthBatchDto req);

    /**
     * 获取带宽流量批次列表
     *
     * @param req 查询条件
     * @return 批次列表
     */
    List<VideoDataRechargeBatch> getBandwidthBatchList(BandwidthBatchDto req);
}




