package com.swd.ljdw.user.feign;

import com.swd.ljdw.api.feign.user.RemoteFeedBackReplyService;
import com.swd.ljdw.api.pojo.user.feedbackreplydto.FeedbackReplyResDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.convertor.UserConvertor;
import com.swd.ljdw.user.entity.pojo.FeedbackReply;
import com.swd.ljdw.user.service.FeedbackReplyService;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * @author yanzu
 * @description 用户反馈回复
 * @create 2023-08-17 11:54
 **/
@RestController
@RequestMapping("/user-service/feedbackReply")
public class RemoteFeedBackReplyServiceImpl implements RemoteFeedBackReplyService {

    @Autowired
    private FeedbackReplyService feedbackReplyService;
    @Override
    @ApiOperation("根据用户获取最新一条反馈回复")
    @ApiImplicitParam(name = "userId", value = "用户id")
    @GetMapping("/getLastDataByUser")
    public JsonResult<FeedbackReplyResDto> getLastDataByUser(@RequestParam Long userId, Integer userType){
        Map<String, Object> map = new HashMap<>();
        map.put("receiverUserId", userId);
        map.put("receiverUserType", userType);
        FeedbackReply feedbackReply = feedbackReplyService.getLastDataByUser(map);
        FeedbackReplyResDto feedbackReplyResDto = UserConvertor.INSTANCE.feedBackReplyToDto(feedbackReply);
        return JsonResponseUtil.succ(feedbackReplyResDto);
    }

}
