package com.swd.ljdw.alarm.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.alarm.entity.dto.req.EventCenterHandleReq;
import com.swd.ljdw.alarm.entity.dto.req.EventCenterQueryReq;
import com.swd.ljdw.alarm.entity.dto.req.EventCenterToastReq;
import com.swd.ljdw.alarm.entity.dto.req.EventStatQueryDto;
import com.swd.ljdw.alarm.entity.dto.res.*;
import com.swd.ljdw.api.pojo.alarm.RemoteEventHandleStatDto;
import com.swd.ljdw.api.pojo.multimedia.RemoteEventCenterToastConfigReq;
import com.swd.ljdw.commons.pojo.CommonBaseReq;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 事件中心
 * @author admin
 */
public interface EventCenterService {

    /**
     * 获取事件处理统计数据
     * @return 统计数据
     */
    RemoteEventHandleStatDto getHandleStat(TokenUser user, EventStatQueryDto queryDTO);

    /**
     * 获取时间范围内事件统计数据
     * @return 统计数据
     */
    AlarmStatVo getAlarmStat(TokenUser user, EventStatQueryDto queryDTO);

    /**
     * 获取未解决事件分页列表
     * @return 未解决事件列表
     */
    Page<UnsolvedAlarmVo> getUnsolvedAlarmPageList(TokenUser userId, EventStatQueryDto queryDTO);

    /**
     * 事件中心设备数量、风险事件数量统计
     */
    EventCenterStatVo stat(Boolean includeSub, TokenUser user);

    /**
     * 事件中心分页
     *
     * @since 视频需求V1
     */
    JsonResult<List<EventCenterListVo>> pageListJsonResult(TokenUser user, EventCenterQueryReq eventCenterQueryReq, boolean needImage);

    EventCenterDetailVo detail(TokenUser user, EventCenterQueryReq req);

    void handle(TokenUser user, EventCenterHandleReq req);

    EventCenterToastConfigVo queryToastConfig(TokenUser user);

    void updateToastConfig(TokenUser user, RemoteEventCenterToastConfigReq req);

    List<EventCenterListVo> queryAlarm(TokenUser user, EventCenterToastReq req);

    void exportPageList(HttpServletResponse response, String lang, TokenUser user, EventCenterQueryReq req);

    void exportDetail(String lang, TokenUser user, EventCenterQueryReq req);

    void deleteExportDetailTask(Long id, TokenUser user);

    JsonResult<List<AlarmDetailExportTaskVo>> pageListExportTask(TokenUser user, CommonBaseReq req);

    List<AlarmTypeVo> getAlarmType(String lang);

    void delByAlarmTime();
}
