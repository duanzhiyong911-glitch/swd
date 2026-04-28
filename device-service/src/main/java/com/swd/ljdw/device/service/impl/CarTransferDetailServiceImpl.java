package com.swd.ljdw.device.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.PageUtils;
import com.swd.ljdw.device.entity.dto.CarImportDetailResDto;
import com.swd.ljdw.device.entity.dto.CarTransferDetailReqDto;
import com.swd.ljdw.device.entity.po.CarTransfer;
import com.swd.ljdw.device.entity.po.CarTransferDetail;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.mapper.core.CarTransferDetailDao;
import com.swd.ljdw.device.service.CarTransferDetailService;
import com.swd.ljdw.device.service.CarTransferService;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;


/**
 *
 *
 * @author saiuna
 * @date 2021-01-22 20:33:20
 */
@Service("carTransferDetailService")
public class CarTransferDetailServiceImpl implements CarTransferDetailService {

    @Autowired
    private CarTransferDetailDao carTransferDetailDao;
    @Autowired
    private CarTransferService carTransferService;
    @Autowired
    private UserService userService;

    @Override
    public Integer getListCount(Map<String, Object> params){
        return  carTransferDetailDao.getListCount(params);
    }

    @Override
    public void update(CarTransferDetail carTransferDetail){
        carTransferDetailDao.update(carTransferDetail);
    }

    @Override
    public CarTransferDetail selectById(Long tranferId){
        return carTransferDetailDao.selectById(tranferId);
    }

    @Override
    public void insert(CarTransferDetail carTransferDetail){
         carTransferDetailDao.insert(carTransferDetail);
    }

    @Override
    public void removeByIds(List<Long> tranferIds){
         carTransferDetailDao.removeByIds(tranferIds);
    }

    @Override
    public void insertBatch(List<CarTransferDetail> collect) {
        if (CollectionUtils.isEmpty(collect)) {
            return;
        }
        carTransferDetailDao.insertBatch(collect);
    }

    @Override
    public IPage<CarTransferDetail> getList(TokenUser tokenUser, CarTransferDetailReqDto req) {
        CarTransfer carTransfer = carTransferService.get(req.getTransferId());
        List<Long> entIdList = userService.getEntIdListByEmployee(tokenUser, tokenUser.getEntId());
        if (!entIdList.contains(carTransfer.getOperateEntId())) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        if (!entIdList.contains(carTransfer.getTargetEntId())) {
            throw new BaseException(DetailedErrorType.NO_DATA_PERMISSION);
        }
        IPage<CarImportDetailResDto> page = Page.of(req.getPageIndex(), req.getPageSize());
        return carTransferDetailDao.getList(page, req);
    }


}