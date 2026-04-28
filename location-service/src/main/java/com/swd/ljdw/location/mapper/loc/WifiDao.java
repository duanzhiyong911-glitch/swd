package com.swd.ljdw.location.mapper.loc;

import com.swd.ljdw.location.entity.dto.comsumer.Wifi;
import org.apache.ibatis.annotations.Param;

import java.util.Collection;
import java.util.List;

public interface WifiDao {

    List<Wifi> getByWifiIds(@Param("wifiIds") Collection<Long> wifiIds);

    int insertBatch(List<Wifi> wifiList);
}
