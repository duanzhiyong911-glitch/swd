package com.swd.ljdw.device.service.impl;

import com.swd.ljdw.commons.enums.VideoDataStatusEnum;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.entity.VideoDataMonthStat;
import com.swd.ljdw.device.mapper.core.VideoDataMonthStatMapper;
import com.swd.ljdw.device.service.VideoDataPaidRolloverService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author lrk
 * @date 2025/6/3
 */
@Slf4j
@Service
public class VideoDataPaidRolloverServiceImpl implements VideoDataPaidRolloverService {

    private static final int BATCH_SIZE = 1000;

    @Autowired
    private VideoDataMonthStatMapper videoDataMonthStatMapper;

    @Override
    public void generate() {
        try {
            String utcNowTime = DateTimeUtil.getUTCNowTime();
            String curMonth = utcNowTime.substring(0, 7) + "-01 00:00:00";
            String lastMonth = DateTimeUtil.addDays(curMonth, -1).substring(0, 7) + "-01 00:00:00";
            int pageIndex = 1;
            for (; ; pageIndex++) {
                List<VideoDataMonthStat> lastMonthStats = videoDataMonthStatMapper.pageByMonth(lastMonth, (pageIndex - 1) * BATCH_SIZE, BATCH_SIZE);
                if (CollectionUtils.isEmpty(lastMonthStats)) {
                    break;
                }

                List<VideoDataMonthStat> curMonthStats = buildCurMonthStats(lastMonthStats, curMonth);
                // insert ignore，因为 video 模块有流量统计动作时也会计算上月剩余可用付费流量
                videoDataMonthStatMapper.insertIgnore(curMonthStats);
            }
        } catch (Exception e) {
            log.error("流转用户上月剩余可用付费流量时发生异常, caused by ", e);
        }
    }

    private List<VideoDataMonthStat> buildCurMonthStats(List<VideoDataMonthStat> lastMonthStats, String curMonth) {
        return lastMonthStats.stream()
                .map(lastMonthStat -> {
                    VideoDataMonthStat curMonthStat = new VideoDataMonthStat();
                    curMonthStat.setCarId(lastMonthStat.getCarId());
                    curMonthStat.setCreateTime(DateTimeUtil.getUTCDate());
                    curMonthStat.setUpdateTime(DateTimeUtil.getUTCDate());
                    curMonthStat.setStatMonth(curMonth);
                    curMonthStat.setStandardFreeUsedSize(0L);
                    curMonthStat.setProFreeUsedSize(0L);
                    curMonthStat.setPaidUsedSize(0L);
                    curMonthStat.setPaidTotalSize(0L);
                    curMonthStat.setProOveruseSize(0L);
                    // 上月有用超，说明结余为0；否则计算出结余
                    if (lastMonthStat.getProOveruseSize() > 0) {
                        curMonthStat.setPaidRolloverSize(0L);
                    } else {
                        long tmpCurMonthStatPaidRolloverSize = lastMonthStat.getPaidRolloverSize() + lastMonthStat.getPaidTotalSize() - lastMonthStat.getPaidUsedSize();
                        curMonthStat.setPaidRolloverSize(tmpCurMonthStatPaidRolloverSize > 0 ? tmpCurMonthStatPaidRolloverSize : 0L);
                    }
                    curMonthStat.setDataStatus(VideoDataStatusEnum.NORMAL.getType());
                    return curMonthStat;
                }).collect(Collectors.toList());
    }
}
