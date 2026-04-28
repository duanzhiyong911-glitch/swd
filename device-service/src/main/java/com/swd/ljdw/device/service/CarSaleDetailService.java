package com.swd.ljdw.device.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.device.entity.dto.CarSaleDetailDto;
import com.swd.ljdw.device.entity.dto.CarSaleDetailReq;

import java.util.List;
import java.util.Map;

/**
 *
 *
 * @author saiuna
 * @date 2021-01-29 21:51:02
 */
public interface CarSaleDetailService {

    Integer getListCount(Map<String, Object> params);


    void update(CarSaleDetailDto carSaleDetailDto);

    CarSaleDetailDto selectById(Long saleId);

    void insert(CarSaleDetailDto carSaleDetailDto);

    /**
     * 批量删除
     * @author saiuna
     * @date 2021-01-29 21:51:02
     */
    void removeByIds(List<Long> saleIds);


    void insertBatch(List<CarSaleDetailDto> collect);

    IPage<CarSaleDetailDto> getList(TokenUser tokenUser, CarSaleDetailReq req);
}

