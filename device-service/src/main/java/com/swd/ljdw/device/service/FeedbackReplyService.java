package com.swd.ljdw.device.service;

import com.swd.ljdw.device.entity.dto.mid.FeedbackReplyDto;

/**
 * 意见反馈回复
 * @author: saiuna
 * @Date: 2020/12/14  12:08
 */
public interface FeedbackReplyService {

    /**
     * 获取最新一条回复信息
     * @author: saiuna
     * @Date: 2020/12/23  15:39
     */
    FeedbackReplyDto getLastDataByUser(Long userId, Integer userType);

}

