package com.swd.ljdw.general.service.impl;

import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.entity.po.GeoKeyClientLog;
import com.swd.ljdw.general.mapper.core.GeoKeyClientLogMapper;
import com.swd.ljdw.general.service.GeoKeyClientLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author LSY
 * @since 2023/8/29
 */
@Slf4j
@Service
public class GeoKeyClientLogServiceImpl implements GeoKeyClientLogService {
    @Autowired
    private GeoKeyClientLogMapper geoKeyClientLogMapper;

    private static final int CLEAR_INVALID_LIMIT = 5000;
    private static final int CLEAR_INVALID_MONTHS = 6;

    @Override
    public void insertBatch(List<GeoKeyClientLog> geoKeyClientLogs) {
        geoKeyClientLogMapper.insertBatch(geoKeyClientLogs);
    }

    @Override
    public void clearInvalid() {
        LocalDateTime invalidDateTime = LocalDateTime.now().minusMonths(CLEAR_INVALID_MONTHS);
        String invalidDateTimeStr = invalidDateTime.format(DateTimeUtil.GENERAL_FORMATTER);
        int count;
        do {
            count = geoKeyClientLogMapper.clearInvalidLimit(invalidDateTimeStr, CLEAR_INVALID_LIMIT);
            log.info("清除无效geoKeyClientLog {}条", count);
        } while (count > 0);
    }
}
