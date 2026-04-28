package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.VideoDataRechargeBatch;
import com.swd.ljdw.device.entity.dto.res.BandwidthBatchDto;
import com.swd.ljdw.device.entity.dto.res.BandwidthRechargeDto;

/**
* @author 20438
* @description 针对表【t_video_data_recharge_batch(流量充值批次表)】的数据库操作Service
* @createDate 2025-05-06 20:12:45
*/
public interface VideoDataRechargeBatchService extends IService<VideoDataRechargeBatch> {

    /**
     * 获取带宽流量批次列表
     *
     * @param req 查询条件
     * @return 批次列表
     */
    Page<VideoDataRechargeBatch> getBandwidthBatchList(BandwidthBatchDto req);

    /**
     * 插入流量充值批次记录
     *
     * @param req 充值请求参数
     * @param user 当前操作用户
     * @return 批次ID
     */
    Long insert(BandwidthRechargeDto req, TokenUser user);
}
