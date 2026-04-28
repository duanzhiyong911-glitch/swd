package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.pojo.AssetsDailyRecord;
import com.swd.ljdw.user.entity.pojo.kingmed.AssetsDailyRecordDto;
import com.swd.ljdw.user.entity.pojo.kingmed.AssetsDailyRecordVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Description 金域医学-资产每日调拨记录
 * @Author ZCone
 * @Since 2022/8/8 10:04
 */
public interface AssetsDailyRecordMapper {

    List<AssetsDailyRecordVo> queryDailyRecord(AssetsDailyRecordDto dto);

    List<AssetsDailyRecord> getRecordList(@Param("recordDate") String recordDate);

    void insertBatch(List<AssetsDailyRecord> recordList);

    void update(AssetsDailyRecord assetsDailyRecord);

    AssetsDailyRecord getRecord(@Param("imei") String imei, @Param("recordDate") String recordDate);

    Integer getNotAllocatedCount(@Param("imei") String imei, @Param("startDate") String startDate, @Param("endDate") String endDate);

    void insert(AssetsDailyRecord record);
}
