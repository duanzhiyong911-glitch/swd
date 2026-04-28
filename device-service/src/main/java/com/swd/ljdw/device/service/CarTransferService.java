package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.po.CarTransfer;
import com.swd.ljdw.device.entity.pojo.query.CarTransferReq;

import java.util.List;
import java.util.Map;

/**
 *
 *
 * @author saiuna
 * @date 2021-01-22 20:33:20
 */
public interface CarTransferService {


    /**
     * 获取 列表
     *
     * @author saiuna
     * @date 2021-01-22 20:33:20
     */
    List<CarTransfer> getList(Map<String, Object> params);

    Integer getListCount(Map<String, Object> params);


    void update(CarTransfer carTransfer);

    CarTransfer selectById(Long tranferId);

    void insert(CarTransfer carTransfer);

    /**
     * 批量删除
     * @author saiuna
     * @date 2021-01-22 20:33:20
     */
    void removeByIds(List<Long> tranferIds);

    void asyncHandleAndSave(CarTransfer carTransfer);

    void handleAndSave(CarTransfer carTransfer);

    IPage<CarTransfer> getList(TokenUser tokenUser, CarTransferReq req);

    CarTransfer get(Long transferId);
}

