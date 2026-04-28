package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.VideoDataDetail;
import com.swd.ljdw.device.entity.dto.res.BandwidthBatchDetailDto;
import com.swd.ljdw.device.entity.dto.res.BandwidthBatchDetailVO;
import com.swd.ljdw.device.entity.dto.res.BandwidthRechargeDto;

import java.util.List;

/**
 * @author lrk
 * @date 2025/4/28
 */
public interface VideoDataDetailService extends IService<VideoDataDetail> {

    /**
     * 获取带宽流量批次详情列表
     *
     * @param req    查询条件
     * @param carIds 车辆ID列表，用于分表查询
     * @return 批次详情列表
     */
    Page<BandwidthBatchDetailVO> getBandwidthBatchDetailList(BandwidthBatchDetailDto req, List<Long> carIds);

    /**
     * 插入流量明细记录
     *
     * @param req 充值请求参数
     * @param user 当前操作用户
     * @param batchId 批次ID
     */
    void insert(BandwidthRechargeDto req, TokenUser user, Long batchId);
}
