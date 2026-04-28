package com.swd.ljdw.user.service;


import com.swd.ljdw.api.pojo.alarm.ActivityUserMsgDigestVo;
import com.swd.ljdw.user.entity.pojo.ActivityRelation;

import java.util.List;
import java.util.Map;

/**
 * 活动公告
 *
 * @author saiuna
 * @date 2021-05-17 16:01:42
 */
public interface ActivityRelationService {

    /**
     * 获取 活动公告 列表
     * @author saiuna
     * @date 2021-05-17 16:01:42
     */
    List<ActivityRelation> getList(Map<String, Object> params);

    Integer getListCount(Map<String, Object> params);

    void updateTitle(ActivityRelation activityRelation);

    ActivityRelation selectById(Long activityId);

    void insertBatch(List<ActivityRelation> activityRelations);

    void addActivity(Long activityId, String title, List<Long> entIds);

    void updateReadAll(ActivityRelation activityRelation);

    void updateReadById(ActivityRelation relation);

   Integer getUnReadCount(Long userId, Integer userType);

   List<ActivityUserMsgDigestVo> getUnReadAct(Long userId, Integer userType);

    void deleteByActivityId(Long activityId, List<Long> removeUserIds);

    void deleteBatchByUser(Long userId, List<Long> activityIds);

    List<ActivityRelation> getByActivityId(Long activityId);

    List<ActivityRelation> getBaseByActivityId(Long activityId);

    void updateRead(Long userId, List<Long> activityIdList);
}

