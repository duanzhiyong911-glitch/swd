package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.device.entity.po.CarTransfer;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 *
 * 
 * @author saiuna
 * @date 2021-01-22 20:33:20
 */
@Mapper
public interface CarTransferDao {


    /**
     * 获取列表
     *
     * @author saiuna
     * @date 2021-01-22 20:33:20
     */
    List<CarTransfer> getList(Map<String, Object> params);

    Integer getListCount(Map<String, Object> params);

    void update(CarTransfer carTransfer);

    CarTransfer selectById(@Param("transferId") Long transferId);

    void insert(CarTransfer carTransfer);

    void removeByIds(@Param("array") List<Long> transferIds);

    CarTransfer get(Long transferId);

    IPage<CarTransfer> getPage(@Param("page") Page<CarTransfer> page, @Param("operateEntId") Long operateEntId, @Param("targetEntId") Long targetEntId, @Param("startTime") String startTime, @Param("endTime") String endTime, @Param("subFlag") Boolean subFlag);
}
