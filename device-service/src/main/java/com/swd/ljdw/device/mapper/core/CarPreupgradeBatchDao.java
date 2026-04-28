package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.entity.po.CarPreupgradeBatch;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author LSY
 * @since 2024/4/9
 */
@Mapper
public interface CarPreupgradeBatchDao {
    int deleteByOwner(@Param("batchId") Long batchId, @Param("userId") Long userId);

    CarPreupgradeBatch get(Long batchId);

    void insert(CarPreupgradeBatch carPreupgradeBatch);

    int delete(Long batchId);
}
