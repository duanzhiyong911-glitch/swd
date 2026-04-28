package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.po.CarSale;
import com.swd.ljdw.device.entity.pojo.query.CarSaleReq;

import java.util.List;
import java.util.Map;

/**
 *
 *
 * @author saiuna
 * @date 2021-01-29 21:51:02
 */
public interface CarSaleService {


    /**
     * 获取 列表
     *
     * @author saiuna
     * @date 2021-01-29 21:51:02
     */
    List<CarSale> getList(Map<String, Object> params);

    Integer getListCount(Map<String, Object> params);


    void update(CarSale carSale);

    CarSale selectById(Long saleId);

    void insert(CarSale carSale);

    /**
     * 批量删除
     * @author saiuna
     * @date 2021-01-29 21:51:02
     */
    void removeByIds(List<Long> saleIds);

    void handleAndSave(CarSale carSale);

    void asyncHandleAndSave(CarSale carSale);

    IPage<CarSale> getList(TokenUser tokenUser, CarSaleReq req);

    Long getSaleCount(TokenUser tokenUser, CarSaleReq req);
}

