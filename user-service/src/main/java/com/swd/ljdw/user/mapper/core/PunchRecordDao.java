package com.swd.ljdw.user.mapper.core;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.swd.ljdw.user.entity.pojo.PunchRecord;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 *
 * 
 * @author saiuna
 * @date 2021-04-01 14:51:46
 */
public interface PunchRecordDao {

    /**
     * 获取列表
     *
     * @author saiuna
     * @date 2021-04-01 14:51:46
     */
    List<PunchRecord> getList(Map<String, Object> params);

    Integer getListCount(Map<String, Object> params);

    void update(PunchRecord punchRecord);

    PunchRecord selectById(@Param("recordId") Long recordId);

    void insert(PunchRecord punchRecord);

    void removeByIds(@Param("array") List<Long> recordIds);

    /**
     * 根据Imei及日期范围获取全量打卡统计
     * @author saiuna
     * @Date: 2021/4/2  13:51
     */
    List<PunchRecord> getListByImei(Map<String, Object> map);

    List<PunchRecord> getListByImeiList(Map<String, Object> map);

    List<PunchRecord> getByImeiList (@Param("imeiList") List<String> imeiList);

    IPage<PunchRecord> getListByParams (@Param("page") Page<Object> page,@Param("map") Map<String, Object> map);


    List<PunchRecord> getByTop(@Param("topSize") Integer topSize);

    List<PunchRecord> getTaskByPage(Map<String, Object> params);

    PunchRecord getLatestRecord(@Param("imei") String imei);

    void updateExperienceAccountPunchRecord(@Param("time") String time, @Param("startId") Long startId, @Param("endId") Long endId);

    void updateExperienceAccountDriverPunchTime(@Param("time") String time, @Param("startId") Long startId, @Param("endId") Long endId);
}
