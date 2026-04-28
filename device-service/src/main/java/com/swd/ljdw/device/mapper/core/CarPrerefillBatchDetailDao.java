package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.entity.po.CarPrerefillBatchDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author LSY
 * @since 2024/4/9
 */
@Mapper
public interface CarPrerefillBatchDetailDao {
    void insertBatch(List<CarPrerefillBatchDetail> detailList);

    List<String> getExistsImei(List<String> imeiList);

    Boolean deleteBatch(Long batchId);

    void deleteImei(@Param("batchId") Long batchId, @Param("imei") String imei);

    List<CarPrerefillBatchDetail> getByBatchId(@Param("batchId") Long batchId);
}
