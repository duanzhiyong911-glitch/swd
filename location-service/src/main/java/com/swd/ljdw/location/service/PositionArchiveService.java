package com.swd.ljdw.location.service;

import com.swd.ljdw.api.pojo.location.business.OverViewMileageReqDto;
import com.swd.ljdw.api.pojo.location.mileage.DataStatisticDto;
import com.swd.ljdw.api.pojo.location.mileage.MileageDaySta;
import com.swd.ljdw.api.pojo.location.position.PositionArchiveStatisticalDto;
import com.swd.ljdw.location.entity.dto.third.CommonBaseReq;
import com.swd.ljdw.location.entity.po.PositionArchive;

import java.util.List;
import java.util.Map;


/**
 *  轨迹归档
 *
 * @author saiuna
 * @date 2021-01-11 11:08:09
 */
public interface PositionArchiveService {


    /**
     * 获取  轨迹归档 列表
     *
     * @author saiuna
     * @date 2021-01-11 11:08:09
     */
    List<PositionArchive> getList(Map<String, Object> params);


    void update(PositionArchive positionarchive);

    PositionArchive selectById(String imei);

    /**
     * 单个删除
     */
    void deleteByImei(String imei);

    /**
     * 批量删除
     * @author saiuna
     * @date 2021-01-11 11:08:09
     */
    void removeByIds(List<String> imeis);


    /**
     * 按时间获取总里程-by user, 只算归档
     * @author: saiuna
     * @Date: 2021/1/25  13:57
     */
    DataStatisticDto getOverViewMieageByUser(CommonBaseReq baseReq, List<String> imeis);


    /**
     * 数据库计算总和
     *
     * @author saiuna
     * @Date: 2021/3/1  16:54
     */
    PositionArchive getSumByImeis(String startTime, String endTime, List<String> imeis);


//    /**
//     * 按天统计
//     * @author saiuna
//     * @Date: 2021/3/2  14:10
//     */
//    List<MileageDaySta> getSumByDayAndTimeZone(Map<String, Object> map);


    List<PositionArchive> getByCarIds(String startTime, String endTime, List<Long> carIds);

    List<PositionArchive> getByImeis(String startTime, String endTime, List<String> imeis);

    /**
     * 按天统计
     *
     * @return
     * @author saiuna
     * @Date: 2021/3/2  14:10
     */
    List<MileageDaySta> getSumByDayAndTimeZone(List<String> imeis, String startTime, String endTime);

    List<PositionArchive> getByImeiAndTime(String imei, String startTime, String endTime);

    void insertBatch(List<PositionArchive> positionArchives);
    /**
     * 查询位置归档统计信息
     * @return 位置归档统计信息列表
     */
	List<PositionArchiveStatisticalDto> queryStatisticalPositionArchive (OverViewMileageReqDto reqDto);


    List<String> getByImeisAndTime(String startTime, List<String> imeis);
}

