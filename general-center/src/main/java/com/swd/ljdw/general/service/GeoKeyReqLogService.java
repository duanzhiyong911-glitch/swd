package com.swd.ljdw.general.service;

import com.swd.ljdw.general.entity.po.GeoKeyReqLog;

/**
 * @author LSY
 * @since 2023/8/29
 */
public interface GeoKeyReqLogService {
    void clearInvalid();

    void insert(GeoKeyReqLog geoKeyReqLog);
}
