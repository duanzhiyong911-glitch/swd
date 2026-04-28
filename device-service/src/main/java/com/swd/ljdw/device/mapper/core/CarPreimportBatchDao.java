package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.entity.po.CarPreimportBatch;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author LSY
 * @since 2024/4/8
 */
@Mapper
public interface CarPreimportBatchDao {
    void insert(CarPreimportBatch carPreimportBatch);

    CarPreimportBatch get(Long batchId);

    int deleteByOwner(@Param("batchId") Long batchId, @Param("userId") Long userId);

    int delete(Long batchId);
}
