package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.api.pojo.alarm.ActivityUserMsgDigestVo;
import com.swd.ljdw.user.entity.pojo.ActivityRelation;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 活动公告
 * 
 * @author saiuna
 * @date 2021-05-17 16:01:42
 */
public interface ActivityRelationDao {


    /**
     * 获取列表
     *
     * @author saiuna
     * @date 2021-05-17 16:01:42
     */
    List<ActivityRelation> getList(Map<String, Object> params);

    Integer getListCount(Map<String, Object> params);

    List<ActivityUserMsgDigestVo> getUnReadAct(Map<String, Object> params);

    void updateTitle(@Param("activityRelation") ActivityRelation activityRelation);

    ActivityRelation selectById(@Param("activityId") Long activityId);


    void insertBatch(List<ActivityRelation> activityRelations);

    /**
     * acitivityId 为null时， 更新全部为已读
     */
    void updateReadByUser(ActivityRelation activityRelation);

    void deleteByActivityId(Map<String, Object> map);

    List<ActivityRelation> getByActivityId(@Param("activityId") Long activityId);

    List<ActivityRelation> getBaseByActivityId(@Param("activityId") Long activityId);

    void deleteBatchByUser(Map<String, Object> map);

    void updateRead(Map<String, Object> map);
}
