package com.swd.ljdw.user.controller;


import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.entity.dto.FeedbackLogDelReqDto;
import com.swd.ljdw.user.entity.dto.FeedbackReplyUpdateReqDto;
import com.swd.ljdw.user.entity.pojo.Feedback;
import com.swd.ljdw.user.entity.pojo.FeedbackReply;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.service.FeedbackReplyService;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.util.QueryUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


/**
 * 意见反馈-用户-消息
 *
 * @author saiuna
 * @date 2020-12-11 18:15:51
 */
@Api(tags = "意见反馈-用户-消息")
@RestController
@RequestMapping("/feedbackreply")
public class FeedbackReplyController extends AbstractController {
    @Autowired
    private FeedbackReplyService feedbackReplyService;

    /**
     * 回复列表
     */
    @ApiOperation(value = "回复列表")
    @ApiImplicitParam(name = "params", value = "请求参数", dataType = "Map", dataTypeClass = Map.class)
    @GetMapping("/list")
    // @RequiresPermissions("feedbackreply:list")
    public JsonResult list(@RequestParam Map<String, Object> params){
        TokenUser user = getTokenUser();
        params.put("receiverUserId", user.getUserId());
        params.put("receiverUserType", FkIdType.fromUserType(user.getUserType()));
        QueryUtil.getPage(params);

        Integer count = feedbackReplyService.getListCount(params);

        List<FeedbackReply> replyList;
        if (count == 0) {
            replyList = Collections.emptyList();
        } else {
            replyList = feedbackReplyService.getList(params);
        }

        return  JsonResponseUtil.succ(replyList, count);
    }


    /**
     * 批量已读
     * @author: saiuna
     * @Date: 2020/12/14  15:32
     */
    @ApiOperation(value = "批量已读")
    @ApiImplicitParam(name = "replyIds", value = "回复id数组", dataType = "FeedbackReplyUpdateReqDto", dataTypeClass = FeedbackReplyUpdateReqDto.class)
    @PutMapping("/update/batch_read")
    // @RequiresPermissions("feedbackreply:delete")
    public JsonResult batchRead(@RequestBody FeedbackReplyUpdateReqDto dto){
        TokenUser user = getTokenUser();
        Integer[] replyIds = dto.getReplyIds();
        if (replyIds == null || replyIds.length < 1) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        Map<String, Object> params = new HashMap<>();
        params.put("receiverUserId", user.getUserId());
        params.put("receiverUserType", FkIdType.fromUserType(user.getUserType()));
        params.put("replyIds",replyIds);

        feedbackReplyService.updateBatchRead(params);
        return JsonResponseUtil.succ();
    }


    /**
     *
     * @author: saiuna
     * @Date: 2020/12/21  10:51
     */
    @ApiOperation("未读数量")
    @GetMapping("/unReadCount")
    // @RequiresPermissions("feedbackreply:delete")
    public JsonResult unReadCount(){
        TokenUser user = getTokenUser();
        Map<String, Object> params = new HashMap<>();
        params.put("receiverUserId", user.getUserId());
        params.put("receiverUserType", FkIdType.fromUserType(user.getUserType()));
        //0： 未读
        params.put("readFlag", 0);
        Integer count = feedbackReplyService.getListCount(params);
        return JsonResponseUtil.succ(count);
    }


    /**
     * 信息
     */
    @ApiOperation(value = "信息")
    @ApiImplicitParam(name = "replyId", value = "回复id", dataType = "String", dataTypeClass = String.class)
    @GetMapping("/info")
    // @RequiresPermissions("feedbackreply:info")
    public JsonResult info(@RequestParam("replyId") String replyId){
        //消息改造而做的兼容
        if (replyId.contains("-")) {
            replyId = replyId.split("-")[1];
        }
        Integer id = Integer.valueOf(replyId);
        if (id <= 0) {
            return JsonResponseUtil.succ();
        }

        FeedbackReply feedbackReply = feedbackReplyService.selectById(id);
        return JsonResponseUtil.succ(feedbackReply);
    }


    /**
     * 回复消息 概览
     */
    @ApiOperation("回复消息 概览")
    @GetMapping("/overview")
    // @RequiresPermissions("feedbackreply:info")
    public JsonResult overView(){
        TokenUser user = getTokenUser();
        Map<String, Object> map = new HashMap<>();
        map.put("receiverUserId", user.getUserId());
        map.put("receiverUserType", FkIdType.fromUserType(user.getUserType()));
        FeedbackReply overView = feedbackReplyService.getLastDataByUser(map);
        return JsonResponseUtil.succ(overView);
    }


//    /**
//     * 修改
//     */
//    @PostMapping("/update/read")
//    // @RequiresPermissions("feedbackreply:update:read")
//    public JsonResult updateBatchRead(RequestBody Integer[] replyIds){
//        feedbackReplyService.updateBatchRead(feedbackreply);
//        return JsonResponseUtil.succ();
//    }

//    /**
//     * 删除
//     * @author: saiuna
//     * @Date: 2020/12/14  15:32
//     */
//    @DeleteMapping("/delete")
//    // @RequiresPermissions("feedbackreply:delete")
//    public JsonResult delete(@RequestBody Integer[] replyIds){
//        User user = getUser();
//        if (replyIds == null || replyIds.length < 1) {
//            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
//        }
//        Map<String, Object> params = new HashMap<>();
//        params.put("receiverUserId", user.getUserId());
//        params.put("receiverUserType", user.getUserType());
//        params.put("replyIds",replyIds);
//
//		feedbackReplyService.removeByIds(params);
//        return JsonResponseUtil.succ();
//    }

}
