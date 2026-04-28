package com.swd.ljdw.device.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.PageUtils;
import com.swd.ljdw.device.entity.dto.CarImportDetailResDto;
import com.swd.ljdw.device.entity.dto.CarSaleDetailDto;
import com.swd.ljdw.device.entity.dto.CarSaleDetailReq;
import com.swd.ljdw.device.entity.po.CarSale;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.mapper.core.CarSaleDao;
import com.swd.ljdw.device.mapper.core.CarSaleDetailDao;
import com.swd.ljdw.device.service.CarSaleDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;


/**
 *
 * @author saiuna
 * @date 2021-01-29 21:51:02
 */
@Service("carSaleDetailService")
public class CarSaleDetailServiceImpl implements CarSaleDetailService {

    @Autowired
    private CarSaleDetailDao carSaleDetailDao;
    @Autowired
    private CarSaleDao carSaleDao;
    @Autowired
    private UserService userService;

    @Override
    public Integer getListCount(Map<String, Object> params){
        return  carSaleDetailDao.getListCount(params);
    }

    @Override
    public void update(CarSaleDetailDto carSaleDetailDto){
        carSaleDetailDao.update(carSaleDetailDto);
    }

    @Override
    public CarSaleDetailDto selectById(Long saleId){
        return carSaleDetailDao.selectById(saleId);
    }

    @Override
    public void insert(CarSaleDetailDto carSaleDetailDto){
         carSaleDetailDao.insert(carSaleDetailDto);
    }

    @Override
    public void removeByIds(List<Long> saleIds){
         carSaleDetailDao.removeByIds(saleIds);
    }

    @Override
    public void insertBatch(List<CarSaleDetailDto> collect) {
        carSaleDetailDao.insertBatch(collect);
    }

    @Override
    public IPage<CarSaleDetailDto> getList(TokenUser tokenUser, CarSaleDetailReq req) {
        CarSale carSale = carSaleDao.get(req.getSaleId());
        List<Long> entIdList = userService.getEntIdListByEmployee(tokenUser, tokenUser.getEntId());
        if (!entIdList.contains(carSale.getOperateEntId())) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        if (!entIdList.contains(carSale.getTargetEntId())) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        IPage<CarImportDetailResDto> page = Page.of(req.getPageIndex(), req.getPageSize());
        return carSaleDetailDao.getList(page, req);
    }
}