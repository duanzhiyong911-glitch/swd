package com.swd.ljdw.device.service;


import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasOrderResDto;
import com.swd.ljdw.device.entity.dto.CarUpgradeListDto;
import com.swd.ljdw.device.entity.dto.CarUpgradeListVO;
import com.swd.ljdw.device.entity.po.CarUpgrade;

import java.util.List;

public interface CarUpgradeService {
    CarUpgrade insert(CarUpgrade carUpgrade);

    CarUpgradeListVO select(CarUpgradeListDto carUpgradeListDto);
    
    void saveUpgradeLog(List<RemoteCarResDto> carDtoList, RemoteSaasOrderResDto saasOrder);
}
