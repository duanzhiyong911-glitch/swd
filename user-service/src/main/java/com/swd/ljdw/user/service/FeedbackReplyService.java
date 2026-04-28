package com.swd.ljdw.user.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.user.entity.pojo.FeedbackReply;
import com.swd.ljdw.user.entity.pojo.User;

import java.util.List;
import java.util.Map;

/**
 * 意见反馈回复
 * @author: saiuna
 * @Date: 2020/12/14  12:08
 */
public interface FeedbackReplyService {
    void deleteById(Integer replyId);

    void insert(FeedbackReply record);

    FeedbackReply selectById(Integer replyId);

    void update(FeedbackReply feedbackReply);

    List<FeedbackReply> getList(Map<String, Object> params);

    Integer getListCount(Map<String, Object> params);


    /**
     * 添加并记录反馈操作日志
     * @author: saiuna
     * @Date: 2020/12/14  15:55
     */
    void saveAndRecord(FeedbackReply feedbackreply, TokenUser user);
    

    /**
     * 批量已读
     * @author: saiuna
     * @Date: 2020/12/18  19:24
     */
    void updateBatchRead(Map<String, Object> params);

    /**
     * 获取最新一条回复信息
     * @author: saiuna
     * @Date: 2020/12/23  15:39
     */
    FeedbackReply getLastDataByUser(Map<String, Object> map);
}

