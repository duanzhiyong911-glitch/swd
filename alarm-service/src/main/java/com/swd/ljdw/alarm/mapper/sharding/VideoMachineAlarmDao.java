package com.swd.ljdw.alarm.mapper.sharding;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.alarm.entity.dto.req.EventCenterHandleReq;
import com.swd.ljdw.alarm.entity.dto.req.EventCenterParamDto;
import com.swd.ljdw.alarm.entity.dto.req.EventCenterQueryReq;
import com.swd.ljdw.alarm.entity.dto.req.EventStatQueryDto;
import com.swd.ljdw.alarm.entity.po.VideoMachineAlarm;
import com.swd.ljdw.api.pojo.alarm.RemoteAlarmCountStatDto;
import com.swd.ljdw.api.pojo.alarm.RemoteAlarmInfoDto;
import com.swd.ljdw.api.pojo.alarm.RemoteEventHandleStatDto;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author 20438
 * @description 针对表【t_video_machine_alarm(视频设备告警事件表)】的数据库操作Mapper
 * @createDate 2025-03-17 11:45:07
 */
public interface VideoMachineAlarmDao extends BaseMapper<VideoMachineAlarm> {

    void add(VideoMachineAlarm videoMachineAlarm);

    /**
     * 获取事件处理统计数据
     */
    RemoteEventHandleStatDto getHandleStat(@Param("statReq") EventCenterParamDto statReq);

    /**
     * 获取时间范围内各类型事件数量
     */
    List<RemoteAlarmInfoDto> getAlarmTypeCount(@Param("countReq") EventCenterParamDto countReq);

    /**
     * 获取未解决事件总数
     */
    Integer getUnsolvedAlarmCount(@Param("carIds") List<Long> carIds, @Param("queryDTO") EventStatQueryDto queryDTO);

    /**
     * 获取未解决事件分页列表
     */
    List<VideoMachineAlarm> getUnsolvedAlarmPageList(@Param("carIds") List<Long> carIds, @Param("queryDTO") EventStatQueryDto queryDTO);

    List<RemoteAlarmCountStatDto> countGroupByAlarmType(@Param("carIds") List<Long> carIds, @Param("startTime") String statTime, @Param("endTime") String endTime);

    Integer count(@Param("carIds") List<Long> carIds, @Param("req") EventCenterParamDto req);

    List<VideoMachineAlarm> pageList(@Param("req") EventCenterParamDto req);

    VideoMachineAlarm getByCarIdAndAlarmId(@Param("req") EventCenterQueryReq req);

    void updateHandleTime(@Param("alarmItems") List<EventCenterHandleReq.AlarmItem> req,
                          @Param("item") EventCenterHandleReq.AlarmItem item);

    void updateEvent(@Param("req") EventCenterHandleReq req);

    List<VideoMachineAlarm> getAlarms(@Param("req") EventCenterParamDto req);

    List<VideoMachineAlarm> getUnToastAlarms(@Param("req") EventCenterParamDto req);

    boolean isAnyResolved(@Param("req") EventCenterHandleReq req);

    void updateIsToast(@Param("alarmEntities") List<VideoMachineAlarm> alarmEntities);
}




