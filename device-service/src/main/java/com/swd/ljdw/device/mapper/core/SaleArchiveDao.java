package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.entity.pojo.SaleArchive;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 销售归档（设备量统计）
 * 
 * @author saiuna
 * @date 2021-01-20 18:41:26
 */
@Mapper
public interface SaleArchiveDao {


//    /**
//     * 获取列表
//     *
//     * @author saiuna
//     * @date 2021-01-20 18:41:26
//     */
//    List<SaleArchive> getList(Map<String, Object> params);
//
//    Integer getListCount(Map<String, Object> params);
//
//    void update(SaleArchive saleArchive);
//
//    SaleArchive selectById(@Param("saleId") Long saleId);
//
//    void insert(SaleArchive saleArchive);
//
//    void removeByIds(@Param("array") List<Long> saleIds);

    List<SaleArchive> getRankByUserIds(Map<String, Object> params);

    /**
     * 获取指定时间范围内指定组织列表的设备导入量
     * @param entIdList 组织列表
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return
     */
    Integer getGroupByEntListAndTime(@Param("entId") Long entId,@Param("startTime") String startTime,@Param("endTime") String endTime);

    List<SaleArchive> getRank(Map<String, Object> map);

    /**
     * 获取每月 月底的数据（当月则取当前天数）
     * @param objectIdList 对象列表
     * @param objectType 对象类型：1.组织 2.部门
     * @param startTme 开始时间
     * @param endTime 结束时间
     * @return List<SaleArchive>
     */
    List<SaleArchive> getOverViewByMoth(
                                        @Param("startTime") String startTme,
                                        @Param("endTime") String endTime,
                                        @Param("subFlag") Integer subFlag,
                                        @Param("parentLink") String parentLink,
                                        @Param("entId")Long entId);

    
    List<SaleArchive> showCustomerStatisticsView(Map<String, Object> map);


    /**
     * 批量插入
     * @param saleArchives 销售归档表
     */
    void insertBatch(@Param("saleArchives") List<SaleArchive> saleArchives);


    void deleteByTime(@Param("beforeDate")String beforeDate);

    void deleteNotLatestByTime(@Param("startTime")String startTime, @Param("endTime")String endTime);
}
