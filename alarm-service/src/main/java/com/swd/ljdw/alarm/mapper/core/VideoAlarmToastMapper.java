package com.swd.ljdw.alarm.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.alarm.entity.dto.req.EventCenterParamDto;
import com.swd.ljdw.alarm.entity.po.VideoAlarmToast;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
* @author 20438
* @description 针对表【t_video_alarm_toast(视频设备告警弹窗表)】的数据库操作Mapper
* @createDate 2025-09-22 11:15:05
* @Entity com.swd.ljdw.alarm.entity.po.VideoAlarmToast
*/
public interface VideoAlarmToastMapper extends BaseMapper<VideoAlarmToast> {

    List<VideoAlarmToast> getUnToastAlarms(@Param("req") EventCenterParamDto req);

    void updateIsToast(@Param("unToastAlarms") List<VideoAlarmToast> unToastAlarms);

    int delByAlarmTimeWithLimit(@Param("alarmTime") String alarmTime, @Param("limit") int limit);
}




