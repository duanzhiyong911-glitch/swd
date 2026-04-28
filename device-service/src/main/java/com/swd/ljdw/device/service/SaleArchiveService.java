package com.swd.ljdw.device.service;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import com.swd.ljdw.device.entity.pojo.SaleArchive;
import com.swd.ljdw.device.entity.pojo.SaleArchiveVo;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;

/**
 * @author saiuna
 * @date 2021-01-20 18:41:26
 */
public interface SaleArchiveService {

    /**
     * 获取排行
     * @author: saiuna
     * @Date: 2021/1/21  15:34
     */
    List<SaleArchive> getRank(Integer rank, String startTime, String endTime);

    /**
     * 获取设备排行
     *
     * @param entIdList 组织id列表
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @param rank      排行数
     * @return List<SaleArchive>
     */
    List<SaleArchiveVo> getRankByUserIds(List<Long> entIdList, String startTime, String endTime, Integer rank) throws ExecutionException, InterruptedException;

    /**
     * 获取每月 月底的数据（当月则取当前天数）
     * @param objectIdList 对象列表
     * @param objectType 对象类型：1.组织 2.部门
     * @param startTme 开始时间
     * @param endTime 结束时间
     * @return List<SaleArchive>
     */
//    List<SaleArchive> getOverViewByMoth(List<Long> objectIdList, Integer objectType, String startTme, String endTime);

    /**
     * 客户统计
     * @Date: 2021/2/19  17:34
     */
    List<SaleArchive> showCustomerStatisticsView(CommonBaseReq req);

    void deleteByTime(String beforeDate);

    void insertBatch(List<SaleArchive> saleArchives);

    /**
     * 查询首页设备统计信息
     * @param startTime
     * @param endTime
     * @param includeSubFlag
     * @return
     */
    List<SaleArchive> list(String startTime, String endTime, Boolean includeSubFlag);
}

