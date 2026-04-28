package com.swd.ljdw.user.service;

import com.swd.ljdw.api.pojo.user.assets.AssetsDailyRecordCountResDto;
import com.swd.ljdw.api.pojo.user.assets.AssetsDailyRecordInsertReqDto;
import com.swd.ljdw.api.pojo.user.assets.AssetsDailyRecordReqDto;
import com.swd.ljdw.api.pojo.user.assets.AssetsDailyRecordResDto;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @Description 金域医学-资产每日调拨记录
 * @Author ZCone
 * @Since 2022/8/5 14:50
 */
public interface AssetsDailyRecordService {

    /**
     * 获取资产每日记录信息
     * @param imei imei号
     * @param today 日期
     * @return AssetsDailyRecordResDto
     */
    AssetsDailyRecordResDto getRecord(String imei, String today);

    /**
     * 更新资产每日记录信息
     * @param assetsDailyRecordReqDto 资产每日记录信息入参
     */
    void update(@RequestBody AssetsDailyRecordReqDto assetsDailyRecordReqDto);

    /**
     * 获取未分配数量
     * @param imei imei号
     * @param startDate 开始日期
     * @param endDate 结束日期
     * @return AssetsDailyRecordCountResDto
     */
    AssetsDailyRecordCountResDto getNotAllocatedCount(String imei, String startDate, String endDate);

    /**
     * 批量插入资产每日记录信息
     * @param assetsDailyRecordInsertReqDto 资产每日记录信息新增入参
     */
    void insertBatch(AssetsDailyRecordInsertReqDto assetsDailyRecordInsertReqDto);

}
