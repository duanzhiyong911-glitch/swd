package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.user.mapper.core.FeedbackReplyDao;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.user.entity.pojo.Feedback;
import com.swd.ljdw.user.entity.pojo.FeedbackLog;
import com.swd.ljdw.user.entity.pojo.FeedbackReply;
import com.swd.ljdw.user.service.FeedbackLogService;
import com.swd.ljdw.user.service.FeedbackReplyService;
import com.swd.ljdw.user.service.FeedbackService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

/**
 * 意见反馈回复
 * @author: saiuna
 * @Date: 2020/12/14  12:08
 */
@Service("feedbackReplyService")
public class FeedbackReplyServiceImpl implements FeedbackReplyService {

    @Autowired
    private FeedbackReplyDao feedbackReplyDao;

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private FeedbackLogService feedbackLogService;

    @Override
    public void deleteById(Integer replyId) {
        feedbackReplyDao.deleteById(replyId);
    }

    @Override
    public void insert(FeedbackReply record) {
        feedbackReplyDao.insert(record);
    }

    @Override
    public FeedbackReply selectById(Integer replyId) {
        return feedbackReplyDao.selectById(replyId);
    }

    @Override
    public void update(FeedbackReply feedbackReply) {
        feedbackReplyDao.update(feedbackReply);
    }

    @Override
    public List<FeedbackReply> getList(Map<String, Object> params) {

        return feedbackReplyDao.getList(params);
    }

    @Override
    public Integer getListCount(Map<String, Object> params) {
        return feedbackReplyDao.getListCount(params);
    }


    @Override
    @Transactional
    public void saveAndRecord(FeedbackReply feedbackreply, TokenUser user) {

        Feedback feedback = feedbackService.selectById(feedbackreply.getFeedbackId());
        if (feedback == null) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        feedbackreply.setReceiverUserId(feedback.getFkId());
        feedbackreply.setReceiverUserType(feedback.getFkIdType());

        feedbackreply.setTitle(feedback.getTitle());
        feedbackreply.setReadFlag(Boolean.FALSE);
        feedbackreply.setCreateTime(DateTimeUtil.getUTCNowTime());
		this.insert(feedbackreply);

        FeedbackLog feedbackLog = new FeedbackLog();
        BeanUtils.copyProperties(feedbackreply, feedbackLog);
        feedbackLog.setCreateTime(DateTimeUtil.getUTCNowTime());
        feedbackLog.setUserName(user.getUserName());
        feedbackLog.setFkId(user.getUserId());
        feedbackLog.setFkIdType(FkIdType.fromUserType(user.getUserType()));

        feedbackLogService.insert(feedbackLog);
    }

    @Override
    public void updateBatchRead(Map<String, Object> params) {
        feedbackReplyDao.updateBatchRead(params);
    }

    @Override
    public FeedbackReply getLastDataByUser(Map<String, Object> map) {
        return feedbackReplyDao.getLastDataByUser(map);
    }


}