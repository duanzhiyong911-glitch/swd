package com.swd.ljdw.device.mapper.core;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.device.entity.po.Car;
import com.swd.ljdw.device.entity.po.CarPreimportBatchDetail;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author LSY
 * @since 2024/4/8
 */
@Mapper
public interface CarPreimportBatchDetailDao extends BaseMapper<CarPreimportBatchDetail> {

    List<String> getExistsImei(List<String> imeiList);

    void insertBatch(@Param("list") List<CarPreimportBatchDetail> detailList);

    Boolean deleteBatch(@Param("batchId") Long batchId, @Param("deleteBatchLimit") Integer deleteBatchLimit);

    void deleteImei(@Param("batchId") Long batchId, @Param("imei") String imei);

    int getBatchCount(Long batchId);

    List<CarPreimportBatchDetail> getBatchDetail(Long batchId);
}
