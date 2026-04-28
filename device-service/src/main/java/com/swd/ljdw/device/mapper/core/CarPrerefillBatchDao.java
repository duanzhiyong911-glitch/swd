package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.entity.po.CarPrerefillBatch;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * @author LSY
 * @since 2024/4/9
 */
@Mapper
public interface CarPrerefillBatchDao {
    CarPrerefillBatch get(Long batchId);

    void insert(CarPrerefillBatch carPrerefillBatch);

    int deleteByOwner(@Param("batchId") Long batchId, @Param("userId") Long userId);

    int delete(Long batchId);
}
