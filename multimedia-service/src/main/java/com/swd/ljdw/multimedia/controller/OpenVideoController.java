package com.swd.ljdw.multimedia.controller;

import cn.hutool.core.bean.BeanUtil;
import com.swd.ljdw.api.feign.multimedia.RemoteOpenVideoService;
import com.swd.ljdw.api.pojo.multimedia.openapi.RemotePullUrlVO;
import com.swd.ljdw.api.pojo.multimedia.openapi.RemoteVideoStartPullDto;
import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import com.swd.ljdw.base.core.annotation.GetSassTokenUser;
import com.swd.ljdw.base.core.constant.ColumnKeyType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.multimedia.entity.dto.PullStatusDto;
import com.swd.ljdw.multimedia.entity.dto.PullStatusToChannelDto;
import com.swd.ljdw.multimedia.entity.dto.req.MediaPlayBackStartPullBatchReq;
import com.swd.ljdw.multimedia.entity.dto.req.MediaPlayBackStartPullReqVO;
import com.swd.ljdw.multimedia.entity.dto.req.MediaPullStatusReqDto;
import com.swd.ljdw.multimedia.entity.dto.req.PushControlReqVO;
import com.swd.ljdw.multimedia.entity.dto.req.PushTagReqDto;
import com.swd.ljdw.multimedia.entity.dto.res.PullUrlBatchRes;
import com.swd.ljdw.multimedia.entity.dto.res.PullUrlVO;
import com.swd.ljdw.multimedia.entity.dto.res.PushTagResDto;
import com.swd.ljdw.multimedia.service.OpenVideoService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping(RemoteOpenVideoService.PATH)
@Api(tags = "流媒体服务")
@Slf4j
public class OpenVideoController extends AbstractController implements RemoteOpenVideoService {


    @Autowired
    private OpenVideoService openVideoService;

    /**
     * 下发实时、回放信令视频请求,返回播放地址
     */
    @ApiOperation("批量下发实时、回放信令视频请求")
    @PostMapping("/startPullBatch")
    @FunctionVersionCheck(functionId = 1020, columnKey = "deviceId", columnKeyType = ColumnKeyType.IMEI)
    public JsonResult<List<PullUrlBatchRes>> startPullBatch(@RequestBody MediaPlayBackStartPullBatchReq startPullBatchReq) {
        TokenUser user = getTokenUser();
        return openVideoService.startPullBatch(startPullBatchReq, user);
    }

    /**
     * 下发实时、回放信令视频请求,返回播放地址
     */
    @ApiOperation("下发实时、回放信令视频请求")
    @PostMapping("/startPull")
    @FunctionVersionCheck(urlMatch = false,functionId = 1020, columnKey = "deviceId", columnKeyType = ColumnKeyType.IMEI)
    public JsonResult<PullUrlVO> startPull(@RequestBody MediaPlayBackStartPullReqVO mediaPlayBackStartPullReqVO) {
        TokenUser user  = getTokenUser();
        return openVideoService.startPull(mediaPlayBackStartPullReqVO, user, 0);
    }

    @Override
    public JsonResult<RemotePullUrlVO> startPullApi(@RequestBody RemoteVideoStartPullDto dto) {
        MediaPlayBackStartPullReqVO mediaPlayBackStartPullReqVO = BeanUtil.copyProperties(dto.getMediaPlayBackStartPullReqVO(), MediaPlayBackStartPullReqVO.class);
        JsonResult<PullUrlVO> jsonResult = openVideoService.startPull(mediaPlayBackStartPullReqVO, dto.getUser(), dto.getSourceFlag());
        return JsonResponseUtil.succ(BeanUtil.copyProperties(jsonResult.getData(), RemotePullUrlVO.class));
    }


    /**
     * 定时循环--是否可以播放推流--1s/1次
     */
    @ApiOperation("定时循环--是否可以播放推流--1s/1次")
    @PostMapping("/startPullStatus")
    public JsonResult<PullStatusDto> startPullStatus(@RequestBody MediaPullStatusReqDto mediaPullStatusReqDto) {

        //status： 0 推流到了，1 超时 ，2 异常断流 , 100正在处理中
        PullStatusDto pullStatusDto = openVideoService.startPullStatus(mediaPullStatusReqDto);
        return JsonResponseUtil.succ(pullStatusDto);

    }


    /**
     * 定时循环--是否可以播放推流--1s/1次，多通道模式
     */
    @ApiOperation("定时循环推流状态，多通道模式")
    @PostMapping("/startPullStatusToList")
    @FunctionVersionCheck(urlMatch = false,functionId = 1020, columnKey = "deviceId", columnKeyType = ColumnKeyType.IMEI)
    public JsonResult<List<PullStatusToChannelDto>> startPullStatusList(@RequestBody MediaPullStatusReqDto mediaPullStatusReqDto,
                                                                        @GetSassTokenUser TokenUser tokenUser) {
        //status： 0 推流到了，1 超时 ，2 异常断流 , 100正在处理中
        List<PullStatusToChannelDto> pullStatusToChannelVOS = openVideoService.startPullStatusToList(mediaPullStatusReqDto, tokenUser);
        return JsonResponseUtil.succ(pullStatusToChannelVOS);

    }


    @ApiOperation("根据通道获取当前设备的正在播放的流")
    @PostMapping("/getPushTag")
    public JsonResult<PushTagResDto> getPushInfoByChannelNumber(@RequestBody PushTagReqDto pushTagReqDto) {
        //status： 0 推流到了，1 超时 ，2 异常断流 , 100正在处理中
        PushTagResDto pushTag = openVideoService.getPushTag(pushTagReqDto);
        return JsonResponseUtil.succ(pushTag);

    }


    @ApiOperation("暂停/恢复回放")
    @PostMapping("/pushControl")
    public JsonResult<String> pushControl(@RequestBody PushControlReqVO pushControlReqVO,
                                          @GetSassTokenUser TokenUser tokenUser) {
        return openVideoService.pushControl(pushControlReqVO, tokenUser);

    }




}


