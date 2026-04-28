package com.swd.ljdw.user.service;

import com.swd.ljdw.user.entity.pojo.Activity;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.vo.ActivityUserVo;

import java.util.List;
import java.util.Map;

/**
 * 活动
 */
public interface ActivityService {

    /**
     * 获取列表
     */
    List<Activity> getList(Map<String, Object> params);

    List<Activity> getListSearch(Map<String, Object> params);

    void update(Activity activity, List<Long> userIds);

    void publish(Long activityId);

    Activity selectById(Long activityId);

    List<Activity> selectByGreaterThanId(Long activityId);

    void insert(Activity activity);

    Integer getListCount(Map<String, Object> params);

    Integer getListCountSearch(Map<String, Object> params);


    void removeByIds(List<Long> activityIds);

    List<ActivityUserVo> selectUserByActivityId(Map<String, Object> params);

    List<User> selectUserByActivityIdNoPage(Long activityId);

    Integer getUserCountByActivityId(Map<String, Object> params);

    void push(Activity activity);
}

