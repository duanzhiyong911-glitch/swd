package com.swd.ljdw.api.feign.user;

import com.swd.ljdw.api.pojo.user.feedbackreplydto.FeedbackReplyResDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @author yanzu
 * @description 用户反馈
 * @create 2023-08-17 11:29
 **/
@FeignClient(name = "user-service", path = "/user-service/feedbackReply")
public interface RemoteFeedBackReplyService {

    /**
     * 根据用户获取最新一条反馈回复
     * @param userId
     * @return RemoteChildIdResDto
     */
    @GetMapping("/getLastDataByUser")
    JsonResult<FeedbackReplyResDto> getLastDataByUser(@RequestParam("userId") Long userId,@RequestParam("userType") Integer userType);
}
