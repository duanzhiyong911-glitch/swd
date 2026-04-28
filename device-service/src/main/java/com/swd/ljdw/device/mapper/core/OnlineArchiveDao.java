package com.swd.ljdw.device.mapper.core;

import com.swd.ljdw.device.entity.po.OnlineArchive;
import com.swd.ljdw.device.entity.po.OnlineArchiveNoSub;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 在线归档
 * @author saiuna
 * @date 2021-01-20 18:41:26
 */
@Mapper
public interface OnlineArchiveDao {

    /**
     * 获取列表
     *
     * @author saiuna
     * @date 2021-01-20 18:41:26
     * @param params 请求参数
     * @return List<OnlineArchive>
     */
    List<OnlineArchive> getList(Map<String, Object> params);

    /**
     * 查询在线归档数据列表
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param objectIdList 对象列表
     * @param type 对象类型
     * @return List<OnlineArchive>
     */
    List<OnlineArchive> onLineListObject(@Param("startTime") String startTime,
                                         @Param("endTime") String endTime,
                                         @Param("parentLink") String parentLink,
                                         @Param("entId") Long entId,
                                         @Param("subFlag") Boolean subFlag);

    /**
     * 查询在线归档数据列表
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param objectIdList 对象列表
     * @param type 对象类型
     * @return List<OnlineArchive>
     */
    List<OnlineArchive> onLineListObjectV2(@Param("startTime") String startTime,
                                         @Param("endTime") String endTime,
                                         @Param("entId") Long entId);

    /**
     * 查询在线归档数据列表
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @param objectIdList 对象列表
     * @param type 对象类型
     * @return List<OnlineArchive>
     */
    List<OnlineArchiveNoSub> onLineListObjectNoSub(@Param("startTime") String startTime,
                                           @Param("endTime") String endTime,
                                           @Param("entId") Long entId);

    Integer getListCount(Map<String, Object> params);

    void update(OnlineArchive onlineArchive);

    OnlineArchive selectById(@Param("onlineId") Long onlineId);

//    void insert(OnlineArchive onlineArchive);

    void removeByIds(@Param("array") List<Long> onlineIds);

    void insertBatch(List<OnlineArchive> onlineArchives);

    void insertBatchNoSub(List<OnlineArchiveNoSub> onlineArchives);

    void deleteByTime(@Param("entTime") String entTime);

    void deleteByTimeNoSub(@Param("entTime") String entTime);
}
