package com.swd.ljdw.alarm.mapper.core;

import com.swd.ljdw.alarm.entity.po.GenVideoAlarm;

import java.util.List;

/**
 * @author lrk
 * @date 2025/4/17
 */
public interface GenVideoAlarmMapper {

    List<GenVideoAlarm> queryAll();

    /**
     * 获取新事件中心数据源
     */
    List<GenVideoAlarm> queryAllV2();

}
