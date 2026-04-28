package com.swd.ljdw.alarm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.alarm.entity.dto.req.EventCenterParamDto;
import com.swd.ljdw.alarm.entity.po.VideoAlarmToast;

import java.util.List;

/**
* @author 20438
* @description 针对表【t_video_alarm_toast(视频设备告警弹窗表)】的数据库操作Service
* @createDate 2025-09-22 11:15:05
*/
public interface VideoAlarmToastService extends IService<VideoAlarmToast> {

    List<VideoAlarmToast> getUnToastAlarms(EventCenterParamDto req);

    void updateIsToast(List<VideoAlarmToast> unToastAlarms);

    void delByAlarmTime();
}
