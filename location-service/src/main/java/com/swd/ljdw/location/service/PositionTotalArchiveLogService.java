package com.swd.ljdw.location.service;

import com.swd.ljdw.location.entity.po.PositionTotalArchiveLog;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2022/10/22 14:52
 */
public interface PositionTotalArchiveLogService {

    void insert(PositionTotalArchiveLog positionTotalArchiveLog);

    void update(PositionTotalArchiveLog positionTotalArchiveLog);

    PositionTotalArchiveLog getByImei(String imei);

    Integer getCount(String imei);

    List<PositionTotalArchiveLog> getList(String imei, Integer pageIndex, Integer pageSize);
}
