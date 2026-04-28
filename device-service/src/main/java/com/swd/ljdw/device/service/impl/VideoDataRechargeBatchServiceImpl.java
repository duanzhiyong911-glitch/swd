package com.swd.ljdw.device.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.entity.VideoDataRechargeBatch;
import com.swd.ljdw.device.entity.dto.res.BandwidthBatchDto;
import com.swd.ljdw.device.entity.dto.res.BandwidthRechargeDto;
import com.swd.ljdw.device.mapper.core.VideoDataRechargeBatchMapper;
import com.swd.ljdw.device.service.VideoDataRechargeBatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.stream.Collectors;

/**
 * @author 20438
 * @description 针对表【t_video_data_recharge_batch(流量充值批次表)】的数据库操作Service实现
 * @createDate 2025-05-06 20:12:45
 */
@Service
public class VideoDataRechargeBatchServiceImpl extends ServiceImpl<VideoDataRechargeBatchMapper, VideoDataRechargeBatch>
        implements VideoDataRechargeBatchService {

    @Autowired
    private VideoDataRechargeBatchMapper videoDataRechargeBatchMapper;

    @Override
    public Page<VideoDataRechargeBatch> getBandwidthBatchList(BandwidthBatchDto req) {
        // 设置分页参数
        req.setOffset((req.getPageIndex() - 1) * req.getPageSize());

        Integer total = videoDataRechargeBatchMapper.getBandwidthBatchCount(req);
        if (total <= 0) {
            return new Page<>(req.getPageIndex(), req.getPageSize());
        }

        Page<VideoDataRechargeBatch> page = new Page<>(req.getPageIndex(), req.getPageSize(), total);
        page.setRecords(videoDataRechargeBatchMapper.getBandwidthBatchList(req));
        return page;
    }

    @Override
    public Long insert(BandwidthRechargeDto req, TokenUser user) {
        VideoDataRechargeBatch batch = new VideoDataRechargeBatch();
        // 设置充值类型
        batch.setRechargeType(req.getRechargeType());
        // 设置设备数量
        batch.setCarSize(req.getBandwidthRecharge().size());
        // 设置车辆ID列表
        String carIds = req.getBandwidthRecharge().stream()
                .map(item -> String.valueOf(item.getCarId()))
                .collect(Collectors.joining(","));
        batch.setCarIds(carIds);
        // 设置操作人信息
        batch.setOperator(user.getNickName());
        batch.setUserName(user.getUserName());
        // 设置操作时间
        Date utcDate = DateTimeUtil.getUTCDate();
        batch.setOperatorDate(utcDate);
        batch.setCreateTime(utcDate);

        // 保存批次记录并返回ID
        save(batch);
        return batch.getId();
    }
}




