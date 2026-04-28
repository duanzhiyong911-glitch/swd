package com.swd.ljdw.alarm.mapper.core;

import com.swd.ljdw.alarm.entity.dto.mid.AlarmDetailExportTaskEntity;
import com.swd.ljdw.alarm.entity.dto.res.AlarmDetailExportTaskVo;
import com.swd.ljdw.commons.pojo.CommonBaseReq;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author lrk
 * @date 2025/3/20
 */
public interface AlarmDetailExportTaskDao {

    void insert(AlarmDetailExportTaskEntity entity);

    void updateSuccess(@Param("entity") AlarmDetailExportTaskEntity entity);

    void deleteById(@Param("id") Long id, @Param("userId") Long userId);

    List<AlarmDetailExportTaskVo> pageList(@Param("userId") Long userId, @Param("req") CommonBaseReq req);

    void updateFailed(@Param("entity") AlarmDetailExportTaskEntity taskEntity);

    int count(@Param("userId") Long userId);

    void updateExpired(@Param("exportTime") String sevenDayAgo);

}
