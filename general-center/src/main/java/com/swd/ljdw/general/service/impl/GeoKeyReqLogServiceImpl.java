package com.swd.ljdw.general.service.impl;

import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.entity.po.GeoKeyReqLog;
import com.swd.ljdw.general.mapper.core.GeoKeyReqLogMapper;
import com.swd.ljdw.general.service.GeoKeyReqLogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * @author LSY
 * @since 2023/8/29
 */
@Slf4j
@Service
public class GeoKeyReqLogServiceImpl implements GeoKeyReqLogService {
    @Autowired
    private GeoKeyReqLogMapper geoKeyReqLogMapper;

    private static final int CLEAR_INVALID_LIMIT = 5000;
    private static final int CLEAR_INVALID_MONTHS = 6;

    @Override
    public void insert(GeoKeyReqLog geoKeyReqLog) {
        geoKeyReqLogMapper.insert(geoKeyReqLog);
    }

    @Override
    public void clearInvalid() {
        LocalDateTime invalidDateTime = LocalDateTime.now().minusMonths(CLEAR_INVALID_MONTHS);
        String invalidDateTimeStr = invalidDateTime.format(DateTimeUtil.GENERAL_FORMATTER);
        int count;
        do {
            count = geoKeyReqLogMapper.clearInvalidLimit(invalidDateTimeStr, CLEAR_INVALID_LIMIT);
            log.info("清除无效geoKeyReqLog {}条", count);
        } while (count > 0);
    }
}
