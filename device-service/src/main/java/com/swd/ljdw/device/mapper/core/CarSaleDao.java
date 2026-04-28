package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.device.entity.po.CarImport;
import com.swd.ljdw.device.entity.po.CarSale;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 *
 * @author saiuna
 * @date 2021-01-29 21:51:02
 */
@Mapper
public interface CarSaleDao {


    /**
     * 获取列表
     *
     * @author saiuna
     * @date 2021-01-29 21:51:02
     */
    List<CarSale> getList(Map<String, Object> params);

    Integer getListCount(Map<String, Object> params);

    void update(CarSale carSale);

    CarSale selectById(@Param("saleId") Long saleId);

    void insert(CarSale carSale);

    void removeByIds(@Param("array") List<Long> saleIds);

    CarSale get(Long saleId);

    IPage<CarSale> getPage(@Param("page") Page<CarImport> page, @Param("operateEntId") Long operateEntId, @Param("targetEntId") Long targetEntId, @Param("startTime") String startTime, @Param("endTime") String endTime, @Param("subFlag") Boolean subFlag);

    Long getSaleCount(@Param("operateEntId") Long operateEntId, @Param("targetEntId") Long targetEntId, @Param("startTime") String startTime, @Param("endTime") String endTime, @Param("subFlag") Boolean subFlag);
}
