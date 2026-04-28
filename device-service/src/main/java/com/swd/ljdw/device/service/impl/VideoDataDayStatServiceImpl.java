package com.swd.ljdw.device.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.commons.enums.VideoDataDetailTypeEnum;
import com.swd.ljdw.commons.util.VideoDataUtils;
import com.swd.ljdw.device.entity.VideoDataDayStat;
import com.swd.ljdw.device.entity.dto.res.BandwidthDetailDto;
import com.swd.ljdw.device.entity.dto.res.BandwidthDetailVO;
import com.swd.ljdw.device.mapper.core.VideoDataDayStatMapper;
import com.swd.ljdw.device.service.VideoDataDayStatService;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;


/**
* @author 20438
* @description 针对表【t_video_data_day_stat(视频设备流量日统计表)】的数据库操作Service实现
* @createDate 2025-04-28 17:41:19
*/
@Service
public class VideoDataDayStatServiceImpl extends ServiceImpl<VideoDataDayStatMapper, VideoDataDayStat>
    implements VideoDataDayStatService {

    @Autowired
    private VideoDataDayStatMapper videoDataDayStatMapper;

    @Override
    @Transactional(value = "coreTransactionManager", rollbackFor = Exception.class)
    public void insertOrUpdate(List<VideoDataDayStat> videoDataDayStats) {
        if (CollectionUtils.isEmpty(videoDataDayStats)) {
            return;
        }
        videoDataDayStatMapper.insertOrUpdate(videoDataDayStats);
    }

    @Override
    public List<BandwidthDetailVO> queryByCarId(BandwidthDetailDto req) {
        String startDate = req.getStatMonth() + "-01";
        String endDate = req.getStatMonth() + "-31";

        QueryWrapper<VideoDataDayStat> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda()
                .eq(VideoDataDayStat::getCarId, req.getCarId())
                .ge(VideoDataDayStat::getStatDate, startDate)
                .le(VideoDataDayStat::getStatDate, endDate)
                .orderByDesc(VideoDataDayStat::getStatDate);

        List<VideoDataDayStat> list = this.list(queryWrapper);

        return list.stream()
                .filter(Objects::nonNull)
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    /**
     * 将实体对象转换为BandwidthDetailVO对象
     *
     * @param stat 实体对象
     * @return VO对象
     */
    private BandwidthDetailVO convertToVO(VideoDataDayStat stat) {
        if (stat == null) {
            return null;
        }

        BandwidthDetailVO vo = new BandwidthDetailVO();
        vo.setStatDate(stat.getStatDate());
        vo.setDetailType(stat.getDetailType());

        // 根据明细类型计算流量大小
        long totalSize = 0L;
        if (stat.getDetailType().equals(VideoDataDetailTypeEnum.RECHARGE.getType())) {
            // 充值只计算Pro版流量
            if (stat.getProDataSize() != null) {
                totalSize = stat.getProDataSize();
            }
            vo.setDataSize("+" + VideoDataUtils.formatDataSize(totalSize));
        } else if (stat.getDetailType().equals(VideoDataDetailTypeEnum.RECYCLE.getType())) {
            // 回收只计算Pro版流量
            if (stat.getProDataSize() != null) {
                totalSize = stat.getProDataSize();
            }
            vo.setDataSize("-" + VideoDataUtils.formatDataSize(totalSize));
        } else if (stat.getDetailType().equals(VideoDataDetailTypeEnum.CONSUMPTION.getType())) {
            // 消耗计算标准版和Pro版流量总和
            if (stat.getStandardDataSize() != null) {
                totalSize += stat.getStandardDataSize();
            }
            if (stat.getProDataSize() != null) {
                totalSize += stat.getProDataSize();
            }
            vo.setDataSize("-" + VideoDataUtils.formatDataSize(totalSize));
        }

        return vo;
    }

}




