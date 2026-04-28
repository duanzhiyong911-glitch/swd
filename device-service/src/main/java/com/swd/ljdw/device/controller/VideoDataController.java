package com.swd.ljdw.device.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.feign.device.RemoteVideoDataService;
import com.swd.ljdw.api.pojo.device.RemoteVideoDataDetailDto;
import com.swd.ljdw.api.pojo.device.RemoteVideoDataStatReq;
import com.swd.ljdw.api.pojo.multimedia.RemoteVideoDataUsageQueryReq;
import com.swd.ljdw.api.pojo.multimedia.RemoteVideoDataUsageVo;
import com.swd.ljdw.base.core.annotation.GetSassTokenUser;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.VideoDataDetail;
import com.swd.ljdw.device.entity.dto.req.VideoDataMsgReq;
import com.swd.ljdw.device.entity.dto.res.VideoDataUsageVo;
import com.swd.ljdw.device.service.VideoDataDetailService;
import com.swd.ljdw.device.service.VideoDataService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * @author lrk
 * @date 2025/4/28
 */
@Api("视频流量")
@RestController
@RequestMapping(RemoteVideoDataService.PATH)
public class VideoDataController implements RemoteVideoDataService {

    @Autowired
    private VideoDataService videoDataService;
    @Autowired
    private VideoDataDetailService videoDataDetailService;

    @Override
    @ApiOperation("查询设备流量使用情况")
    @PostMapping("/queryMachineDataUsage")
    public JsonResult<List<RemoteVideoDataUsageVo>> queryMachineDataUsage(@RequestBody @NotNull RemoteVideoDataUsageQueryReq req) {
        return JsonResponseUtil.succ(videoDataService.queryMachineDataUsage(req));
    }

    @ApiOperation("消息中心-查询设备流量使用情况")
    @PostMapping("/msgPageList")
    public JsonResult<List<VideoDataUsageVo>> videoDataMsgPageList(@RequestBody @NotNull VideoDataMsgReq req,
                                                                   @GetSassTokenUser TokenUser user) {
        Page<VideoDataUsageVo> page = videoDataService.videoDataMsgPageList(user, req);
        return JsonResponseUtil.succ(page.getRecords(), (int) page.getTotal(), (int) page.getCurrent(), (int) page.getSize());
    }

    @Override
    @PostMapping("/saveDetail")
    public JsonResult<Void> saveDetail(@RequestBody @NotNull RemoteVideoDataDetailDto detailDto) {
        VideoDataDetail videoDataDetail = new VideoDataDetail();
        BeanUtils.copyProperties(detailDto, videoDataDetail);
        videoDataDetailService.save(videoDataDetail);
        return JsonResponseUtil.succ();
    }

    @Override
    @PostMapping("/statDayMonth")
    public JsonResult<Void> statDayMonth(@RequestBody @NotNull RemoteVideoDataStatReq statReq) {
        videoDataService.statDayAndMonth(Lists.newArrayList(statReq.getCarId()), statReq.getDetailTime());
        return JsonResponseUtil.succ();
    }
}
