package com.swd.ljdw.user.controller;

import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.entity.dto.FeedbackLogDelReqDto;
import com.swd.ljdw.user.entity.pojo.FeedbackLog;
import com.swd.ljdw.user.entity.pojo.FeedbackReply;
import com.swd.ljdw.user.service.FeedbackLogService;
import com.swd.ljdw.user.service.FeedbackReplyService;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * 反馈回复计里
 *
 * @author saiuna
 * @date 2020-12-11 18:15:50
 */
@Api(tags = "反馈回复计里")
@RestController
@RequestMapping("/feedbacklog")
public class FeedbacklogController extends AbstractController {
    @Autowired
    private FeedbackLogService feedbackLogService;

    @Autowired
    private FeedbackReplyService feedbackReplyService;

    /**
     * 列表,携带回复内容
     * @author: saiuna
     * @Date: 2020/12/14  14:35
     */
    @ApiOperation(value = "列表,携带回复内容")
    @ApiImplicitParam(name = "feedbackId", value = "反馈id", dataType = "Integer", dataTypeClass = Integer.class)
    @RequestMapping(value = "/feedback", method = {RequestMethod.GET, RequestMethod.POST})    // @RequiresPermissions("feedbacklog:list")
//    public JsonResult list(@RequestParam("feedbackId") Integer feedbackId){
    public JsonResult<List<FeedbackLog> > list(@RequestParam("feedbackId") Integer feedbackId){
        List<FeedbackLog> logs = feedbackLogService.selectByFeedbackId(feedbackId);
        for (FeedbackLog log : logs) {
            if (log.getReplyId() != null) {
                FeedbackReply reply = feedbackReplyService.selectById(log.getReplyId());
                log.setReply(reply == null ? new FeedbackReply() : reply);
            }
        }
        return JsonResponseUtil.succ(logs);
    }


    /**
     * 信息
     */
    @ApiOperation(value = "信息")
    @ApiImplicitParam(name = "id", value = "id", dataType = "Integer", dataTypeClass = Integer.class)
    @RequestMapping(value = "/info", method = {RequestMethod.GET, RequestMethod.POST})
    // @RequiresPermissions("feedbacklog:info")
    public JsonResult info(@RequestParam("id") Integer id){
		FeedbackLog feedbacklog = feedbackLogService.selectById(id);
        return JsonResponseUtil.succ(feedbacklog);
    }

//    /**
//     * 保存
//     */
//    @RequestMapping("/save")
//    // @RequiresPermissions("feedbacklog:save")
//    public JsonResult save(@RequestBody FeedbackLog feedbacklog){
//		feedbackLogService.insert(feedbacklog);
//        return JsonResponseUtil.succ();
//    }

//    /**
//     * 修改
//     */
//    @RequestMapping("/update")
//    // @RequiresPermissions("feedbacklog:update")
//    public JsonResult update(@RequestBody FeedbackLog feedbacklog){
//		feedbackLogService.update(feedbacklog);
//
//        return JsonResponseUtil.succ();
//    }

    /**
     * 删除
     */
    @ApiOperation(value = "删除")
    @ApiImplicitParam(name = "ids", value = "反馈id数组", dataType = "FeedbackLogDelReqDto", dataTypeClass = FeedbackLogDelReqDto.class)
    @RequestMapping(value = "/delete", method = {RequestMethod.GET, RequestMethod.POST})
    // @RequiresPermissions("feedbacklog:delete")
    public JsonResult delete(@RequestBody FeedbackLogDelReqDto dto){
		feedbackLogService.removeByIds(Arrays.asList(dto.getIds()));
        return JsonResponseUtil.succ();
    }

}
