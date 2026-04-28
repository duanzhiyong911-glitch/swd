package com.swd.ljdw.user.service;

import com.swd.ljdw.user.entity.pojo.FeedbackLog;

import java.util.List;

/**
 * 意见反馈 操作记录
 * @author: saiuna
 * @Date: 2020/12/14  12:08
 */
public interface FeedbackLogService {

    void deleteById(Integer id);

    void insert(FeedbackLog feedbackLog);

    FeedbackLog selectById(Integer id);

    void update(FeedbackLog feedbackLog);

    List<FeedbackLog> selectByFeedbackId(Integer feedbackId);

    void removeByIds(List<Integer> asList);

    /**
     * 根据意见反馈id 删除日志
     * @author: saiuna
     * @Date: 2020/12/14  14:47
     */
    void deleteByFeedbackId(Integer feedbackId);

}

