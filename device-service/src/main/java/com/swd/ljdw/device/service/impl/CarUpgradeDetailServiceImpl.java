package com.swd.ljdw.device.service.impl;


import com.swd.ljdw.device.entity.dto.CarUpgradeDetailDto;
import com.swd.ljdw.device.entity.dto.CarUpgradeDetailListVO;
import com.swd.ljdw.device.entity.po.CarUpgradeDetail;
import com.swd.ljdw.device.mapper.core.CarUpgradeDetailDao;
import com.swd.ljdw.device.service.CarUpgradeDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Service
public class CarUpgradeDetailServiceImpl implements CarUpgradeDetailService {

    @Autowired
    private CarUpgradeDetailDao carUpgradeDetailDao;

    @Override
    public void insert(CarUpgradeDetail carUpgrade) {
        carUpgradeDetailDao.insert(carUpgrade);
    }

    @Override
    public CarUpgradeDetailListVO select(CarUpgradeDetailDto carUpgradeDetailDto) {
        Integer pageIndex = carUpgradeDetailDto.getPageIndex();
        Integer pageSize = carUpgradeDetailDto.getPageSize();
        carUpgradeDetailDto.setIndex((pageIndex - 1) * pageSize);
        carUpgradeDetailDto.setCount(pageSize);
        CarUpgradeDetailListVO carUpgradeDetailListVO = new CarUpgradeDetailListVO();
        Integer total = carUpgradeDetailDao.getTotal(carUpgradeDetailDto);
        if (total == null || total == 0){
            carUpgradeDetailListVO.setTotal(0);
            carUpgradeDetailListVO.setCarUpgradeDetailVOList(new ArrayList<>());
            return carUpgradeDetailListVO;
        }
        carUpgradeDetailListVO.setTotal(total);
        carUpgradeDetailListVO.setCarUpgradeDetailVOList(carUpgradeDetailDao.select(carUpgradeDetailDto));

        return carUpgradeDetailListVO;
    }
}
