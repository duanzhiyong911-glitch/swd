package com.swd.ljdw.device.service;

import java.util.List;

/**
 * @author LSY
 * @since 2024/11/11
 */
public interface AlarmService {
    List<Long> getAisimApiEntIdList();

    Integer getPowerOffAndDismantleCount(Long entId, Long carId);
}
