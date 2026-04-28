package com.swd.ljdw.location.consumer.service.locparse;

import cn.hutool.core.collection.CollUtil;
import com.swd.ljdw.location.entity.dto.comsumer.Wifi;
import com.swd.ljdw.location.mapper.loc.WifiDao;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * @author LSY
 * @since 2023/3/23
 */
@Service
public class WifiServiceImpl implements WifiService{
    @Autowired
    private WifiDao wifiDao;

    @Override
    public Wifi getByWifiIds(Collection<Long> wifiIds) {
        Wifi result =null;
        List<Wifi> byWifiIds = wifiDao.getByWifiIds(wifiIds);
        if(CollUtil.isEmpty(byWifiIds)){
            return result;
        }
        for (Wifi byWifiId : byWifiIds) {
            if(byWifiId.getCustomize()==1){
                return byWifiId;
            }
        }
        return byWifiIds.get(0);
    }

    @Async
    @Override
    public void insertBatch(List<Wifi> wifiList) {
        wifiDao.insertBatch(wifiList);
    }
}
