package com.swd.ljdw.device.controller;

import com.swd.ljdw.api.feign.general.RemoteApiService;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.dto.mid.FeedbackReplyDto;
import com.swd.ljdw.device.entity.dto.req.OverviewReqDto;
import com.swd.ljdw.device.entity.dto.res.ExpireOverViewResDto;
import com.swd.ljdw.device.entity.dto.res.OverviewResDto;
import com.swd.ljdw.device.entity.dto.res.PlatformNoticeResDto;
import com.swd.ljdw.device.entity.dto.res.RenewReadOverViewResDto;
import com.swd.ljdw.device.entity.po.Expire;
import com.swd.ljdw.device.service.CarRenewService;
import com.swd.ljdw.device.service.ExpireService;
import com.swd.ljdw.device.service.FeedbackReplyService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.Objects;


/**
 * 车辆设备过期统计
 *
 * @author: saiuna
 * @Date: 2020/11/13  12:49
 */
@Api(tags = "车辆设备过期统计")
@RestController
@RequestMapping("/car/expire")
public class ExpireController extends AbstractController {

    @Autowired
    private ExpireService expireService;
    @Autowired
    private CarRenewService carRenewService;
    @Autowired
    private FeedbackReplyService feedbackReplyService;
    @Autowired
    private RemoteApiService apiService;
    
    @GetMapping("/push")
    public void pushTaobaoApi() throws IOException {
        apiService.pushTaoBaoPositionMsg();
    }
    
    /**
     * 车辆到期列表
     */
    @ApiOperation("获取平台通知概览信息")
    @GetMapping("/platform/notice")
    public JsonResult<PlatformNoticeResDto> platformNotice(){
        TokenUser user = getTokenUser();

        // 1. 获取设备到期信息是否已读
        ExpireOverViewResDto expireOverView = expireService.getExpireOverView(user);

        //2. 获取未读的充值记录
        RenewReadOverViewResDto renewOverView = carRenewService.getRenewReadOverView(user);

        FeedbackReplyDto feedbackReply = feedbackReplyService.getLastDataByUser(user.getUserId(), FkIdType.fromUserType(user.getUserType()));

        return JsonResponseUtil.succ(new PlatformNoticeResDto(expireOverView, feedbackReply, renewOverView));
    }

    /**
     * 车辆到期列表
     */
    @ApiOperation("获取设备到期统计（默认不包含下级）")
    @GetMapping("/overview")
    public JsonResult<OverviewResDto> overview(OverviewReqDto params) {
        TokenUser tokenUser = getTokenUser();
        OverviewReqDto.compatibleWithExpired(params);
        if (Objects.isNull(params.getTargetEntId())) {
            params.setTargetEntId(tokenUser.getEntId());
        }
        if (Objects.isNull(params.getSubFlag())) {
            params.setSubFlag(false);
        }
        return JsonResponseUtil.succ(expireService.overview(tokenUser, params));
    }

    @ApiOperation("过期提醒详情（默认包含下级）")
    @GetMapping("/overviewSub")
    public JsonResult<OverviewResDto> overviewSub(OverviewReqDto params) {
        TokenUser tokenUser = getTokenUser();
        OverviewReqDto.compatibleWithExpired(params);
        if (Objects.isNull(params.getTargetEntId())) {
            params.setTargetEntId(tokenUser.getEntId());
        }
        if (Objects.isNull(params.getSubFlag())) {
            params.setSubFlag(true);
        }
        return JsonResponseUtil.succ(expireService.overview(tokenUser, params));
    }

    /**
     * 个人统计信息
     */
    @ApiOperation(value = "个人统计信息")
    @RequestMapping(value = "/info", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Expire> info() {
        return JsonResponseUtil.succ(expireService.getByTokenUser(getTokenUser()));
    }

    /**
     * 保存
     */
    @ApiOperation(value = "保存")
    @RequestMapping(value = "/save", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Integer> save(Expire expire) {
        expireService.save(expire);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("车辆到期统计修改")
    @PostMapping("/update")
    public JsonResult<Integer> update(@RequestBody Expire expire) {
        if (expire == null || expire.getExpireId() == null) {
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        expireService.updateById(expire);
        return JsonResponseUtil.succ();
    }

}
