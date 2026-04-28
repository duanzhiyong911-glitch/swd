package com.swd.ljdw.location.mapper.loc;

import com.swd.ljdw.location.entity.po.PositionTotalArchiveLog;

import java.util.List;
import java.util.Map;

/**
 * @Description 总里程修改日志
 * @Author ZCone
 * @Since 2022/10/22 14:19
 */
public interface PositionTotalArchiveLogDao {

    void insert(PositionTotalArchiveLog positionTotalArchiveLog);

    void update(PositionTotalArchiveLog positionTotalArchiveLog);

    PositionTotalArchiveLog getByImei(String imei);

    Integer getCount(String imei);

    List<PositionTotalArchiveLog> getList(Map<String, Object> params);
}
