package com.swd.ljdw.device.service.impl;

import com.swd.ljdw.api.feign.user.RemoteFeedBackReplyService;
import com.swd.ljdw.api.pojo.user.feedbackreplydto.FeedbackReplyResDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.convertor.FeedbackReplyConvertor;
import com.swd.ljdw.device.entity.dto.mid.FeedbackReplyDto;
import com.swd.ljdw.device.service.FeedbackReplyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 意见反馈回复
 * @author: saiuna
 * @Date: 2020/12/14  12:08
 */
@Service("feedbackReplyService")
public class FeedbackReplyServiceImpl implements FeedbackReplyService {

    @Autowired
    private RemoteFeedBackReplyService remoteFeedBackReplyService;

    @Override
    public FeedbackReplyDto getLastDataByUser(Long userId, Integer userType) {
        JsonResult<FeedbackReplyResDto> jsonResult = remoteFeedBackReplyService.getLastDataByUser(userId, userType);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(FeedbackReplyConvertor.INSTANCE::remoteDtoToDto)
                .orElse(null);
    }

}