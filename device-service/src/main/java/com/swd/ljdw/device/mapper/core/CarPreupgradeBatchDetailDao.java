package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.entity.po.CarPreupgradeBatchDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author LSY
 * @since 2024/4/9
 */
@Mapper
public interface CarPreupgradeBatchDetailDao {
    Boolean deleteBatch(Long batchId);

    List<String> getExistsImei(List<String> existsImeiList);

    void insertBatch(List<CarPreupgradeBatchDetail> detailList);

    void deleteImei(@Param("batchId") Long batchId, @Param("imei") String imei);

    List<CarPreupgradeBatchDetail> getByBatchId(@Param("batchId") Long batchId);
}
