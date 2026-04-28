package com.swd.ljdw.device.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.PageUtils;
import com.swd.ljdw.device.entity.dto.CarImportDetailReqDto;
import com.swd.ljdw.device.entity.dto.CarImportDetailResDto;
import com.swd.ljdw.device.entity.po.CarImport;
import com.swd.ljdw.device.entity.po.CarImportDetail;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.mapper.core.CarImportDetailDao;
import com.swd.ljdw.device.service.CarImportDetailService;
import com.swd.ljdw.device.service.CarImportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 *
 *
 * @author saiuna
 * @date 2021-01-29 21:51:02
 */
@Service("carImportDetailService")
public class CarImportDetailServiceImpl implements CarImportDetailService {
    @Autowired
    private CarImportService carImportService;
    @Autowired
    private UserService userService;
    @Autowired
    private CarImportDetailDao carImportDetailDao;

    @Override
    public Integer getListCount(Map<String, Object> params){
        return  carImportDetailDao.getListCount(params);
    }

    @Override
    public void update(CarImportDetail carImportDetail){
        carImportDetailDao.update(carImportDetail);
    }

    @Override
    public CarImportDetail selectById(Long importId){
        return carImportDetailDao.selectById(importId);
    }

    @Override
    public void insert(CarImportDetail carImportDetail){
         carImportDetailDao.insert(carImportDetail);
    }

    @Override
    public void removeByIds(List<Long> importIds){
         carImportDetailDao.removeByIds(importIds);
    }

    @Override
    public void insertBatch(List<CarImportDetail> collect) {
        carImportDetailDao.insertBatch(collect);
    }

    @Override
    public IPage<CarImportDetailResDto> getList(TokenUser tokenUser, CarImportDetailReqDto req) {
        CarImport carImport = carImportService.get(req.getImportId());
        List<Long> entIdList = userService.getEntIdListByEmployee(tokenUser, tokenUser.getEntId());
        if (!entIdList.contains(carImport.getOperateEntId())) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        if (!entIdList.contains(carImport.getTargetEntId())) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        IPage<CarImportDetailResDto> page = Page.of(req.getPageIndex(), req.getPageSize());
        return carImportDetailDao.getList(page, req);
    }
}