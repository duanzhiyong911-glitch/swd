package com.swd.ljdw.alarm.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.alarm.entity.dto.req.EventCenterParamDto;
import com.swd.ljdw.alarm.entity.po.VideoAlarmToast;
import com.swd.ljdw.alarm.mapper.core.VideoAlarmToastMapper;
import com.swd.ljdw.alarm.service.VideoAlarmToastService;
import com.swd.ljdw.commons.util.DateTimeUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
* @author 20438
* @description 针对表【t_video_alarm_toast(视频设备告警弹窗表)】的数据库操作Service实现
* @createDate 2025-09-22 11:15:05
*/
@Slf4j
@Service
public class VideoAlarmToastServiceImpl extends ServiceImpl<VideoAlarmToastMapper, VideoAlarmToast>
    implements VideoAlarmToastService{

    /**
     * 批量删除的批次大小
     */
    private static final int DELETE_BATCH_SIZE = 1000;

    @Autowired
    private VideoAlarmToastMapper videoAlarmToastMapper;

    @Override
    public List<VideoAlarmToast> getUnToastAlarms(EventCenterParamDto req) {
        return videoAlarmToastMapper.getUnToastAlarms(req);
    }

    @Override
    public void updateIsToast(List<VideoAlarmToast> unToastAlarms) {
        videoAlarmToastMapper.updateIsToast(unToastAlarms);
    }

    @Override
    public void delByAlarmTime() {
        String alarmTime = DateTimeUtil.addMinutes(DateTimeUtil.getUTCNowTime(), -5);
        int totalDeleted = 0;

        while (true) {
            int deletedRows = videoAlarmToastMapper.delByAlarmTimeWithLimit(alarmTime, DELETE_BATCH_SIZE);
            totalDeleted += deletedRows;

            // 如果本次删除的记录数少于批次大小，说明已经删除完
            if (deletedRows < DELETE_BATCH_SIZE) {
                break;
            }
        }

        if (totalDeleted > 0) {
            log.info("删除告警弹窗数据完成，删除时间阈值: {}, 总删除记录数: {}", alarmTime, totalDeleted);
        }
    }
}