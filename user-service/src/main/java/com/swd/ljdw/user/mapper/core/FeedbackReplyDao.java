package com.swd.ljdw.user.mapper.core;

import com.swd.ljdw.user.entity.pojo.FeedbackReply;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 反馈回复消息
 * @author: saiuna
 * @Date: 2020/12/14  11:24
 */
public interface FeedbackReplyDao {
    void deleteById(@Param("replyId") Integer replyId);

    void insert(FeedbackReply record);

    FeedbackReply selectById(@Param("replyId") Integer replyId);

    void update(FeedbackReply feedbackReply);

    List<FeedbackReply> getList(Map<String, Object> params);


    Integer getListCount(Map<String, Object> params);

    /**
     * 批量已读
     * @author: saiuna
     * @Date: 2020/12/18  19:27
     */
    void updateBatchRead(Map<String, Object> params);

    FeedbackReply getLastDataByUser(Map<String, Object> map);
}