package com.swd.ljdw.device.feign;

import com.swd.ljdw.device.entity.pojo.PositionTotalArchiveLog;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2022/10/22 14:52
 */
public interface PositionTotalArchiveLogService {

    void insert(PositionTotalArchiveLog positionTotalArchiveLog);

    Integer getCount(String imei);

    List<PositionTotalArchiveLog> getList(String imei, Integer pageIndex, Integer pageSize);
}
