package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.user.mapper.core.FeedbackLogDao;
import com.swd.ljdw.user.entity.pojo.FeedbackLog;
import com.swd.ljdw.user.service.FeedbackLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


/**
 * 意见反馈 操作记录
 *
 * @author: saiuna
 * @Date: 2020/12/14  12:08
 */
@Service("feedbackLogService")
public class FeedbackLogServiceImpl implements FeedbackLogService {

    @Autowired
    private FeedbackLogDao feedbackLogDao;

    @Override
    public void deleteById(Integer id) {
        feedbackLogDao.deleteById(id);
    }

    @Override
    public void insert(FeedbackLog feedbackLog) {
        feedbackLogDao.insert(feedbackLog);
    }

    @Override
    public FeedbackLog selectById(Integer id) {
        return feedbackLogDao.selectById(id);
    }

    @Override
    public List<FeedbackLog> selectByFeedbackId(Integer feedbackId) {
        return feedbackLogDao.selectByFeedbackId(feedbackId);
    }

    @Override
    public void removeByIds(List<Integer> array) {
        feedbackLogDao.removeByIds(array);
    }

    @Override
    public void deleteByFeedbackId(Integer feedbackId) {
        feedbackLogDao.deleteByFeedbackId(feedbackId);
    }

    @Override
    public void update(FeedbackLog feedbackLog) {
        feedbackLogDao.update(feedbackLog);
    }
}