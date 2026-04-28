package com.swd.ljdw.general.service;

import com.swd.ljdw.general.entity.po.GeoKeyClientLog;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/29
 */
public interface GeoKeyClientLogService {
    void clearInvalid();

    void insertBatch(List<GeoKeyClientLog> geoKeyClientLogs);
}
