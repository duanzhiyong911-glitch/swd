package com.swd.ljdw.general.controller.openapi;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.feign.alarm.RemoteMachineAlarmService;
import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.feign.device.RemoteRemoteControlService;
import com.swd.ljdw.api.feign.device.RemoteVideoDataService;
import com.swd.ljdw.api.feign.multimedia.RemoteOpenVideoService;
import com.swd.ljdw.api.feign.multimedia.RemoteVideoRemoteControlService;
import com.swd.ljdw.api.feign.user.RemoteUserService;
import com.swd.ljdw.api.pojo.alarm.GetEventListPageDto;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.api.pojo.multimedia.RemoteVideoDataUsageQueryReq;
import com.swd.ljdw.api.pojo.multimedia.RemoteVideoDataUsageVo;
import com.swd.ljdw.api.pojo.multimedia.openapi.RemoteMediaPlayBackStartPullReqVO;
import com.swd.ljdw.api.pojo.multimedia.openapi.RemotePullUrlVO;
import com.swd.ljdw.api.pojo.multimedia.openapi.RemoteVideoList;
import com.swd.ljdw.api.pojo.multimedia.openapi.RemoteVideoStartPullDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserResDto;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.ResponseCode;
import com.swd.ljdw.commons.constant.VersionConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.enums.VideoDataStatusEnum;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.RedisUtil;
import com.swd.ljdw.general.controller.AbstractController;
import com.swd.ljdw.general.entity.pojo.media.*;
import com.swd.ljdw.general.service.RedisService;
import com.swd.ljdw.general.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;

@Api(value = "开放api视频接口")
@RestController
@RequestMapping("openapi/video/api/video")
@Slf4j
public class OpenApiVideoController extends AbstractController {

    @Autowired
    private RemoteOpenVideoService remoteOpenVideoService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private RemoteCarService remoteCarService;
    @Autowired
    private RemoteUserService remoteUserService;
    @Autowired
    private RemoteRemoteControlService remoteRemoteControlService;
    @Autowired
    private RemoteVideoRemoteControlService remoteVideoRemoteControlService;
    @Autowired
    private RemoteMachineAlarmService remoteMachineAlarmService;
    @Autowired
    private RemoteVideoDataService remoteVideoDataService;

    @ApiOperation("下发实时、回放信令视频请求")
    @ApiImplicitParam(name = "starPullReq", value = "下发实时视频、视频回放请求入参", dataTypeClass = StarPullReq.class)
    @PostMapping("/startPull")
    public JsonResult<PullUrlVO> startPull(@RequestBody StarPullReq starPullReq) {
        TokenUser user = getTokenUser();
        //鉴权
        Map<String, String> all = redisService.getAll(RedisConstant.VIDEO_OPEN_KEY);
        if (!all.containsKey(starPullReq.getKey())) {
            return JsonResponseUtil.fail(DetailedErrorType.NO_OPERATING_PERMISSION);
        }
        //限制同一台设备单个通道每天只允许50次调用
        try {
            String redisKey = RedisConstant.VIDEO_AS_SAME_TIME + starPullReq.getDeviceId() + ":" + starPullReq.getChannelNumber();
            String numStr = redisService.get(redisKey);
            if (numStr != null && Integer.parseInt(numStr) >= 50) {
                return JsonResponseUtil.fail(ErrorTranslateCode.RATE_LIMIT_EXCEEDED);
            }
            // 如果是第一次调用，设置过期时间为一天
            if (numStr == null) {
                redisService.add(redisKey, "1", 24 * 60 * 60);
            } else {
                redisService.increOne(redisKey);
            }

            // 查询设备流量使用情况
            String carId = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + starPullReq.getDeviceId(), RedisConstant.REDIS_TER_ID);
            RemoteVideoDataUsageQueryReq queryReq = new RemoteVideoDataUsageQueryReq();
            queryReq.setCarIds(Lists.newArrayList(Long.valueOf(carId)));
            Optional<RemoteVideoDataUsageVo> dataUsageVoOpt = remoteVideoDataService.queryMachineDataUsage(queryReq).getData().stream().findFirst();
            if (dataUsageVoOpt.isPresent() && Objects.equals(dataUsageVoOpt.get().getDataStatus(), VideoDataStatusEnum.EXHAUSTED.getType())) {
                return JsonResponseUtil.fail(ErrorTranslateCode.DEVICE_BANDWIDTH_LIMIT);
            }

            MediaPlayBackStartPullReqVO mediaPlayBackStartPullReqVO = BeanUtil.copyProperties(starPullReq, MediaPlayBackStartPullReqVO.class);
            mediaPlayBackStartPullReqVO.setTransMode(1);
            //码流类型：实时/监听/对讲：0主码流，1子码流 回放：1 主码流 2 子码流。实时需要传子码流，回放需要传主码流，监听和双向对讲传子码流
            if (starPullReq.getTag() == 0) {
                mediaPlayBackStartPullReqVO.setSteamType(1);
            } else if (starPullReq.getTag() == 1) {
                mediaPlayBackStartPullReqVO.setSteamType(0);
            } else if (starPullReq.getTag() == 2) {
                mediaPlayBackStartPullReqVO.setSteamType(1);
            } else if (starPullReq.getTag() == 3) {
                mediaPlayBackStartPullReqVO.setSteamType(1);
            } else {
                return JsonResponseUtil.fail(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
            }

            RemoteVideoStartPullDto reqDtp = new RemoteVideoStartPullDto(BeanUtil.copyProperties(mediaPlayBackStartPullReqVO, RemoteMediaPlayBackStartPullReqVO.class), user, 1);
            JsonResult<RemotePullUrlVO> remoteJsonResult = remoteOpenVideoService.startPullApi(reqDtp);
            if (remoteJsonResult.getRet().equals(ResponseCode.SUCC) && starPullReq.getTag() == 0) {
                String versionId = redisService.get(RedisUtil.getDeviceVersionKey(Long.valueOf(carId)));
                int durationLimitMinutes = 0;
                if (VersionConstant.STANDAR_VERSION_ID.equals(Long.valueOf(versionId))) {
                    //标准版5分钟带宽限制
                    durationLimitMinutes = 5;
                } else if (VersionConstant.VIDEO_VERSION_ID.equals(Long.valueOf(versionId))) {
                    //视频Pro版30分钟带宽限制
                    durationLimitMinutes = 30;
                }

                RemotePullUrlVO pullUrlVO = remoteJsonResult.getData();
                if (pullUrlVO != null) {
                    String playTimeKey = RedisConstant.VIDEO_OPEN_API_PLAYING + starPullReq.getDeviceId() + ":" + starPullReq.getChannelNumber();
                    Map<String, String> sessionData = new HashMap<>();
                    sessionData.put("channelNumber", String.valueOf(starPullReq.getChannelNumber()));
                    sessionData.put("tag", String.valueOf(starPullReq.getTag()));
                    sessionData.put("carId", carId);
                    sessionData.put("deviceId", starPullReq.getDeviceId());
                    sessionData.put("startTime", String.valueOf(System.currentTimeMillis()));
                    sessionData.put("durationLimit", String.valueOf(durationLimitMinutes * 60 * 1000));
                    redisService.setAll(playTimeKey, sessionData, (durationLimitMinutes + 30) * 60);
                    redisService.sadd(RedisConstant.VIDEO_OPEN_API_PLAYING_SETS, playTimeKey);
                }
            }
            return JsonResponseUtil.succ(BeanUtil.copyProperties(remoteJsonResult.getData(), PullUrlVO.class));
        } catch (Exception e) {
            redisService.decreOne(RedisConstant.VIDEO_AS_SAME_TIME + starPullReq.getDeviceId() + ":" + starPullReq.getChannelNumber());
            log.error("/startPull请求失败,参数:{}, 错误:{}", starPullReq, e.getMessage(), e);
        }
        return JsonResponseUtil.fail(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
    }

    @ApiOperation("获取视频回放资源列表")
    @ApiImplicitParam(name = "videoListReq", value = "视频回放资源列表入参", dataTypeClass = VideoListReq.class)
    @PostMapping("/getVideoList")
    public JsonResult<RemoteControlVo> getVideoList(@RequestBody VideoListReq videoListReq) {
        //鉴权
        Map<String, String> all = redisService.getAll(RedisConstant.VIDEO_OPEN_KEY);
        if (!all.containsKey(videoListReq.getKey())) {
            return JsonResponseUtil.fail(DetailedErrorType.NO_OPERATING_PERMISSION);
        }
        Long userId = Long.parseLong(all.get(videoListReq.getKey()));
        String userStr = redisService.get(RedisConstant.REDIS_TOKEN_USER + userId);
        RemoteUserResDto user;
        if (CharSequenceUtil.isNotEmpty(userStr)) {
            user = JSON.parseObject(userStr, RemoteUserResDto.class);
        } else {
            JsonResult<RemoteUserResDto> jsonResult = remoteUserService.getByUserId(userId);
            //登录
            user = jsonResult.getData();
        }

        RemoteControl remoteControl = new RemoteControl();
        Long carId;
        String imei = videoListReq.getDeviceId();
        String carIdStr = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_TER_ID);
        if (CharSequenceUtil.isNotEmpty(carIdStr)) {
            carId = Long.parseLong(carIdStr);
        } else {
            JsonResult<RemoteCarResDto> result = remoteCarService.getByImeiFeign(imei);
            carId = result.getData().getCarId();
        }
        remoteControl.setCarId(carId);
        remoteControl.setParamName("VIDEO*LIST#");
        remoteControl.setControlType(6);
        remoteControl.setStartTime(videoListReq.getStartTime());
        remoteControl.setEndTime(videoListReq.getEndTime());
        RemoteRemoteControlReqDto remoteRemoteControlReqDto = BeanUtil.copyProperties(remoteControl, RemoteRemoteControlReqDto.class);
        remoteRemoteControlReqDto.setFkId(user.getUserId());
        remoteRemoteControlReqDto.setFkIdType(FkIdType.fromUserType(user.getUserType()));
        JsonResult<RemoteRemoteControlResDto> jsonResult = remoteRemoteControlService.controlResFeign(remoteRemoteControlReqDto);
        RemoteControlVo controls = BeanUtil.copyProperties(jsonResult.getData(), RemoteControlVo.class);
        if (controls == null) {
            return JsonResponseUtil.fail(DetailedErrorType.BUSINESS_DATA_NOT_EXISTS);
        }
        return JsonResponseUtil.succ(controls);
    }


    @ApiOperation("获取音视频资源列表结果接口")
    @ApiImplicitParam(name = "videoListResultReq", value = "音视频资源列表结果入参", dataTypeClass = VideoListResultReq.class)
    @PostMapping("/getVideoListRes")
    public JsonResult<VideoList> getVideoListRes(@RequestBody VideoListResultReq videoListResultReq) {
        //鉴权
        Map<String, String> all = redisService.getAll(RedisConstant.VIDEO_OPEN_KEY);
        if (!all.containsKey(videoListResultReq.getKey())) {
            return JsonResponseUtil.fail(DetailedErrorType.NO_OPERATING_PERMISSION);
        }
        JsonResult<RemoteVideoList> jsonResult = remoteVideoRemoteControlService.getVideoListResApi(videoListResultReq.getSerNO(), videoListResultReq.getStartTime(), videoListResultReq.getEndTime(), 28800);
        return JsonResponseUtil.succ(BeanUtil.copyProperties(jsonResult.getData(), VideoList.class));
    }

    @ApiOperation("事件中心列表")
    @ApiImplicitParam(name = "eventCenterReqDTO", value = "事件中心列表查询入参", dataTypeClass = EventCenterReqDTO.class)
    @PostMapping("/eventCenter/list")
    public JsonResult<EventCenterRespVO> list(@RequestBody EventCenterReqDTO eventCenterReqDTO) {
        //鉴权
        Map<String, String> all = redisService.getAll(RedisConstant.VIDEO_OPEN_KEY);
        if (!all.containsKey(eventCenterReqDTO.getKey())) {
            return JsonResponseUtil.fail(DetailedErrorType.NO_OPERATING_PERMISSION);
        }
        Long userId = Long.parseLong(all.get(eventCenterReqDTO.getKey()));

        GetEventListPageDto pageDto = new GetEventListPageDto();
        pageDto.setEntId(userId);
        pageDto.setAlarmType(eventCenterReqDTO.getAlarmType());
        pageDto.setStartTime(eventCenterReqDTO.getStartTime());
        pageDto.setEndTime(eventCenterReqDTO.getEndTime());
        pageDto.setOffset(eventCenterReqDTO.getPageSize() * (eventCenterReqDTO.getPageNo() - 1));
        pageDto.setPageSize(eventCenterReqDTO.getPageSize());
        JsonResult<Integer> totalResult = remoteMachineAlarmService.getEventListTotal(pageDto);
        JsonResult<List<com.swd.ljdw.api.pojo.alarm.MachineAlarmVo>> listResult = remoteMachineAlarmService.getEventListPage(pageDto);
        EventCenterRespVO eventCenterRespVO = new EventCenterRespVO();
        if (CollUtil.isEmpty(listResult.getData())) {
            return JsonResponseUtil.succ(eventCenterRespVO, 0, eventCenterReqDTO.getPageNo(), eventCenterReqDTO.getPageSize());
        }
        List<MachineAlarmVo> list = BeanUtil.copyToList(listResult.getData(), MachineAlarmVo.class);
        List<Long> carIds = new ArrayList<>();
        // 过滤bin文件
        for (MachineAlarmVo machineAlarmVo : list) {
            carIds.add(machineAlarmVo.getCarId());
            AttachmentBatchVo attachmentBatch = machineAlarmVo.getAttachmentBatch();
            if(ObjectUtils.isEmpty(attachmentBatch)){
                continue;
            }
            for (int i = 0; i < attachmentBatch.getAttachmentList().size(); i++) {
                AttachmentPo attachmentPo = attachmentBatch.getAttachmentList().get(i);
                if(StringUtil.isNotEmpty(attachmentPo.getUrl()) && attachmentPo.getUrl().toLowerCase().endsWith("bin")){
                    attachmentBatch.getAttachmentList().remove(i);
                    i--;
                }
            }
        }
        Map<Long, String> machineNameMap = new HashMap<>();
        JsonResult<List<RemoteCarResDto>> carListResult = remoteCarService.getByCarIds(new RemoteCarIdReqDto(carIds));
        if (CollUtil.isNotEmpty(carListResult.getData())) {
            carListResult.getData().forEach(car -> {
                machineNameMap.put(car.getCarId(),car.getMachineName());
            });
            for (MachineAlarmVo machineAlarmVo : list) {
                machineAlarmVo.setMachineName(machineNameMap.get(machineAlarmVo.getCarId()));
            }
        }
        eventCenterRespVO.setMachineAlarmList(list);
        return JsonResponseUtil.succ(eventCenterRespVO, totalResult.getData(), eventCenterReqDTO.getPageNo(), eventCenterReqDTO.getPageSize());
    }

}
