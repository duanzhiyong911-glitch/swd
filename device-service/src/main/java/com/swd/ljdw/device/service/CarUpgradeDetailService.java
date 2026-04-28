package com.swd.ljdw.device.service;


import com.swd.ljdw.device.entity.dto.CarUpgradeDetailDto;
import com.swd.ljdw.device.entity.dto.CarUpgradeDetailListVO;
import com.swd.ljdw.device.entity.po.CarUpgradeDetail;

public interface CarUpgradeDetailService {

    void insert(CarUpgradeDetail carUpgrade);

    CarUpgradeDetailListVO select(CarUpgradeDetailDto carUpgradeDetailDto);

}
