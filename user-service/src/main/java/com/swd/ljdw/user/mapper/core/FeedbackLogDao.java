package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.pojo.FeedbackLog;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 反馈回复操作记录
 * @author: saiuna
 * @Date: 2020/12/14  11:24
 */
public interface FeedbackLogDao {
    void deleteById(@Param("id") Integer id);

    void insert(FeedbackLog record);

    FeedbackLog selectById(@Param("id") Integer id);

    void update(FeedbackLog record);

    List<FeedbackLog> selectByFeedbackId(@Param("feedbackId") Integer feedbackId);

    void removeByIds(@Param("array") List<Integer> array);

    void deleteByFeedbackId(@Param("feedbackId") Integer feedbackId);
}