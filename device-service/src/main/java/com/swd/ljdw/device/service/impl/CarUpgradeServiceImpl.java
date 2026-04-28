package com.swd.ljdw.device.service.impl;


import cn.hutool.core.util.IdUtil;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.function.pack.RemoteSaasOrderResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.entity.dto.CarUpgradeListDto;
import com.swd.ljdw.device.entity.dto.CarUpgradeListVO;
import com.swd.ljdw.device.entity.po.Car;
import com.swd.ljdw.device.entity.po.CarUpgrade;
import com.swd.ljdw.device.entity.po.CarUpgradeDetail;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.mapper.core.CarUpgradeDao;
import com.swd.ljdw.device.service.CarUpgradeDetailService;
import com.swd.ljdw.device.service.CarUpgradeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

@Service
public class CarUpgradeServiceImpl implements CarUpgradeService {

    @Autowired
    private CarUpgradeDao carUpgradeDao;
    @Autowired
    private RemoteEnterpriseService enterpriseService;
    @Autowired
    private CarUpgradeDetailService carUpgradeDetailService;

    @Override
    public CarUpgrade insert(CarUpgrade carUpgrade) {
        this.carUpgradeDao.insert(carUpgrade);
        return carUpgrade;
    }

    @Override
    public CarUpgradeListVO select(CarUpgradeListDto carUpgradeListDto) {
        //包含下级
        if (carUpgradeListDto.getInclude() != null && carUpgradeListDto.getInclude() == 1) {
            RemoteEnterprise enterprise = enterpriseService.getEnterpriseByEntId(carUpgradeListDto.getOperateEntId()).getData();
            if (enterprise == null) {
                throw new BaseException(ErrorTranslateCode.CUSTOMER_NOT_EXIST_ERRROR);
            }
            carUpgradeListDto.setParentLink(enterprise.getParentLink());
        }
        Integer pageIndex = carUpgradeListDto.getPageIndex();
        Integer pageSize = carUpgradeListDto.getPageSize();
        carUpgradeListDto.setIndex((pageIndex - 1) * pageSize);
        carUpgradeListDto.setCount(pageSize);
        CarUpgradeListVO carUpgradeListVO = new CarUpgradeListVO();
        Integer total = carUpgradeDao.getTotal(carUpgradeListDto);
        if (total == null || total == 0){
            carUpgradeListVO.setTotal(0);
            carUpgradeListVO.setCarUpgradeVOList(new ArrayList<>());
            return carUpgradeListVO;
        }
        carUpgradeListVO.setTotal(total);
        carUpgradeListVO.setCarUpgradeVOList(carUpgradeDao.select(carUpgradeListDto));
        return carUpgradeListVO;
    }
    
    @Override
    public void saveUpgradeLog(List<RemoteCarResDto> carDtoList, RemoteSaasOrderResDto saasOrder) {
        String utcNowTime = DateTimeUtil.getUTCNowTime();
        
        // 创建记录对象
        CarUpgrade carUpgrade = new CarUpgrade();
        carUpgrade.setOperateEntId(saasOrder.getPayParentId());
        carUpgrade.setOperateEntName(saasOrder.getPayParentName());
        carUpgrade.setOperateUserId(saasOrder.getPayUserId());
        carUpgrade.setOperateUserName(saasOrder.getPayUserName());
        carUpgrade.setUpgradeCount(carDtoList.size());
        carUpgrade.setCreateTime(utcNowTime);
        carUpgrade.setUpdateTime(utcNowTime);
        CarUpgrade insert = this.insert(carUpgrade);
        
        // 创建详情
        for (RemoteCarResDto car : carDtoList) {
            CarUpgradeDetail carUpgradeDetail = new CarUpgradeDetail();
            carUpgradeDetail.setId(IdUtil.getSnowflakeNextId());
            carUpgradeDetail.setUpgradeId(insert.getId());
            carUpgradeDetail.setImei(car.getImei());
            carUpgradeDetail.setMachineTypeId(car.getMachineType());
            carUpgradeDetail.setMachineTypeName(car.getMachineName().split("-")[0]);
            carUpgradeDetail.setMachineName(car.getMachineName());
            carUpgradeDetail.setUpdateTime(utcNowTime);
            carUpgradeDetail.setCreateTime(utcNowTime);
            carUpgradeDetailService.insert(carUpgradeDetail);
        }
    }
}
