package com.swd.ljdw.location.consumer.service.locparse;

import com.swd.ljdw.location.entity.dto.comsumer.Wifi;

import java.util.Collection;
import java.util.List;

/**
 * @author LSY
 * @since 2023/3/23
 */
public interface WifiService {
    Wifi getByWifiIds(Collection<Long> wifiIds);

    void insertBatch(List<Wifi> wifiList);
}
