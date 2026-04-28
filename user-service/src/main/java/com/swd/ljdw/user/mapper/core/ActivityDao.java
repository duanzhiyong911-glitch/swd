package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.pojo.Activity;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.vo.ActivityUserVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 活动
 *
 */
public interface ActivityDao {

    List<Activity> getList(Map<String, Object> params);

    List<Activity> getListSearch(Map<String, Object> params);

   Integer getListCount(Map<String, Object> params);

   Integer getListCountSearch(Map<String, Object> params);

    void update(Activity proclamat);

    Activity selectById(@Param("activityId") Long activityId);

    List<Activity> selectByGreaterThanId(@Param("activityId") Long activityId);

    void insert(Activity proclamat);

    void removeByIds(@Param("activityIds") List<Long> activityIds);

    List<ActivityUserVo> selectUserByActivityId(Map<String, Object> params);

    List<User> selectUserByActivityIdNoPage(Long activityId);

    Integer getUserCountByActivityId(Map<String, Object> params);



    /**
     * 获取总数
     */
    Integer getTotal();

    /**
     * 获取已读数量
     */
    Integer getReadCount(Map<String, Object> map);
}
