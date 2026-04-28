package com.swd.ljdw.multimedia.service.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.pojo.device.RemoteControlVo;
import com.swd.ljdw.api.pojo.device.RemoteRemoteControlReqDto;
import com.swd.ljdw.api.pojo.device.RemoteRemoteControlResDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.YesOrNoConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.enums.SourceErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.CarUtils;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.multimedia.constant.DevicePushConstant;
import com.swd.ljdw.multimedia.constant.DeviceTagConstant;
import com.swd.ljdw.multimedia.constant.FastForwardMultiplierConstant;
import com.swd.ljdw.multimedia.constant.MachineTypeNameConstant;
import com.swd.ljdw.multimedia.constant.PlaybackControlTypeConstant;
import com.swd.ljdw.multimedia.constant.PlaybackWayConstant;
import com.swd.ljdw.multimedia.constant.VideoParamNameConstant;
import com.swd.ljdw.multimedia.constant.VideoResponseCode;
import com.swd.ljdw.multimedia.entity.dto.CarDto;
import com.swd.ljdw.multimedia.entity.dto.PullStatusDto;
import com.swd.ljdw.multimedia.entity.dto.PullStatusToChannelDto;
import com.swd.ljdw.multimedia.entity.dto.RemoteControl;
import com.swd.ljdw.multimedia.entity.dto.req.MediaPlayBackStartPullBatchReq;
import com.swd.ljdw.multimedia.entity.dto.req.MediaPlayBackStartPullReqVO;
import com.swd.ljdw.multimedia.entity.dto.req.MediaPullStatusReqDto;
import com.swd.ljdw.multimedia.entity.dto.req.MediaStartPushReqVO;
import com.swd.ljdw.multimedia.entity.dto.req.PushCheckReqVO;
import com.swd.ljdw.multimedia.entity.dto.req.PushControlReqVO;
import com.swd.ljdw.multimedia.entity.dto.req.PushTagReqDto;
import com.swd.ljdw.multimedia.entity.dto.req.VideoInfo;
import com.swd.ljdw.multimedia.entity.dto.res.MediaBaseResVO;
import com.swd.ljdw.multimedia.entity.dto.res.MediaStartPushResVO;
import com.swd.ljdw.multimedia.entity.dto.res.PullUrlBatchRes;
import com.swd.ljdw.multimedia.entity.dto.res.PullUrlVO;
import com.swd.ljdw.multimedia.entity.dto.res.PushTagResDto;
import com.swd.ljdw.multimedia.service.OpenVideoService;
import com.swd.ljdw.multimedia.service.RedisService;
import com.swd.ljdw.multimedia.service.RemoteMediaService;
import com.swd.ljdw.multimedia.service.feign.CarService;
import com.swd.ljdw.multimedia.util.OkHttpUtils;
import com.swd.ljdw.multimedia.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static com.swd.ljdw.multimedia.constant.VideoParamNameConstant.INSTRUCTIONS_VIDEO_PLAYbACK_LIST_CONTROLLER;


/**
 * @author admin
 */
@Service
@Slf4j
public class OpenVideoServiceImpl implements OpenVideoService {

    @Autowired
    private RemoteMediaService remoteMediaService;

    @Autowired
    private RedisService redisService;

    @Autowired
    private CarService carService;

    /**
     * 播放地址
     */
    @Value("${media.app.url}")
    private String rtmpUrl;
    @Value("${media.web.url}")
    private String wssUrl;
    @Value("${media.realm.name}")
    private String realmName;
    @Value("${media.webrtc.url}")
    private String webrtcUrl;
    @Value("${media.webrtc-intercom.url}")
    private String webrtcIntercomUrl;
    @Value("${media.flv.url}")
    private String webFlvUrl;
    @Value("${media.app.webrtc}")
    private String appPushWebRtc;
    @Value("${media.demo-stream.url}")
    private String demoStreamUrl;
    @Value("${demo.video-url}")
    private String demoVideoUrl;


    /**
     * 能同时存在的流map
     */
    private static final Map<Integer, List<String>> CONTROL_FLAG_MAP;

    static {
        CONTROL_FLAG_MAP = new HashMap<>();
        CONTROL_FLAG_MAP.put(Integer.valueOf(DeviceTagConstant.REAL_PUSH), Arrays.asList(DeviceTagConstant.REAL_PUSH, DeviceTagConstant.TWO_WAY_PUSH));
        CONTROL_FLAG_MAP.put(Integer.valueOf(DeviceTagConstant.BACK_PUSH), Arrays.asList(DeviceTagConstant.ONE_WAY_PUSH, DeviceTagConstant.TWO_WAY_PUSH));
        CONTROL_FLAG_MAP.put(Integer.valueOf(DeviceTagConstant.TWO_WAY_PUSH), Arrays.asList(DeviceTagConstant.REAL_PUSH, DeviceTagConstant.BACK_PUSH));
        CONTROL_FLAG_MAP.put(Integer.valueOf(DeviceTagConstant.ONE_WAY_PUSH), Collections.singletonList(DeviceTagConstant.BACK_PUSH));
    }

    private static final Integer RETRYCNT  = 6;

    @Override
    public JsonResult<List<PullUrlBatchRes>> startPullBatch(MediaPlayBackStartPullBatchReq startPullBatchReq, TokenUser user) {
        validateStartPullBatchReq(startPullBatchReq);
        List<PullUrlBatchRes> dataList = startPullBatchReq.getDevices().stream()
                .map(singletonReq -> {
                    JsonResult<PullUrlVO> singletonResult = startPull(singletonReq, user, 0);
                    if (Objects.isNull(singletonResult) || Objects.isNull(singletonResult.getData())) {
                        return null;
                    }
                    return buildPullUrlBatchRes(singletonReq, singletonResult);
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        return JsonResponseUtil.succ(dataList);
    }

    @Override
    public JsonResult<PullUrlVO> startPull(MediaPlayBackStartPullReqVO mediaPlayBackStartPullReqVO, TokenUser user, Integer sourceFlag) {
        String lang = user.getLang();
        initParam(mediaPlayBackStartPullReqVO);
        if (Objects.isNull(mediaPlayBackStartPullReqVO.getTag())){
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        long startTime = System.currentTimeMillis();
        String imei = mediaPlayBackStartPullReqVO.getDeviceId();
        if (StringUtils.isBlank(imei)){
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
        }
        //设备正在推流过程中的信息
        Set<String> pushOnInfoSet = redisService.smber(RedisConstant.PUSH_ON_INFO + imei);
        JsonResult<PullUrlVO> failedControl = getPullUrlVoJsonResult(mediaPlayBackStartPullReqVO, pushOnInfoSet, lang);
        if (failedControl != null){
            return failedControl;
        }
        PullUrlVO pullUrlVO = new PullUrlVO();
        pullUrlVO.setRtmpUrl("");
        pullUrlVO.setWebUrl("");
        String carIdStr = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_TER_ID);
        String typeStr = redisService.get(RedisConstant.TERMINAL_IMEI_HEAD + imei, RedisConstant.REDIS_TER_TYPE);

        Long carId;
        Integer machineType;
        if (CharSequenceUtil.isNotEmpty(carIdStr) && CharSequenceUtil.isNotEmpty(typeStr)) {
            carId = Long.parseLong(carIdStr);
            machineType = CarUtils.getMachineType(typeStr);
        } else {
            CarDto car = carService.getByImei(imei);
            carId = car.getCarId();
            machineType = car.getMachineType();
        }
        //特殊处理设备信息，V5写死通道和码流，V6可配置
        getPullUrlVO(mediaPlayBackStartPullReqVO, machineType);
        //V6 or V6-S or V7不传通道号则参数异常
        if (mediaPlayBackStartPullReqVO.getChannelNumber() == null && MachineTypeNameConstant.MULTI_CHANNEL_DEVICE.contains(machineType)){
            return JsonResponseUtil.fail(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        // 体验账号返回特定的视频播放地址，目前支持的是实时和回放
        if (UserUtils.isExperienceAccount(user.getRoleId())) {
            String machineTypeName = MachineTypeNameConstant.MACHINE_TYPE.get(machineType);
            if (StrUtil.isBlank(machineTypeName)) {
                return JsonResponseUtil.fail(ErrorTranslateCode.DEMO_IS_NOT_SUPPORT_MACHINE_TYPE);
            }
            Integer tag = mediaPlayBackStartPullReqVO.getTag();
            if (Objects.isNull(tag) || !DeviceTagConstant.DEMO_SUPPORT_LIST.contains(String.valueOf(tag))) {
                return JsonResponseUtil.fail(ErrorTranslateCode.DEMO_IS_NOT_SUPPORT_VIDEO_FUNCTION);
            }
            PullUrlVO demoPullUrlVo = demoVideo(mediaPlayBackStartPullReqVO, machineTypeName, machineType, tag);
            return JsonResponseUtil.succ(demoPullUrlVo);
        }

        String tag = "_tag_" + mediaPlayBackStartPullReqVO.getChannelNumber() + "_" + mediaPlayBackStartPullReqVO.getTag().toString();
        //调用流媒体实时信令流程接口，获取需要推流的IP和端口
        MediaStartPushReqVO mediaStartPushReqVO = MediaStartPushReqVO.builder()
                .traceId(UUID.randomUUID().toString())
                .deviceId(imei.substring(3))
                .longitude(mediaPlayBackStartPullReqVO.getLongitude())
                .latitude(mediaPlayBackStartPullReqVO.getLatitude())
                .channelId(mediaPlayBackStartPullReqVO.getChannelNumber())
                .transMode(mediaPlayBackStartPullReqVO.getTransMode())
                .timeout(10)
                .build();
        mediaStartPushReqVO.setTag(mediaPlayBackStartPullReqVO.getTag());
        // 判断用户是否属于实时流，并且正在播放中,直接返回播放地址
        // web端判断是切换播放器操作的，并且正在播放中，则不需要关闭回放流，直接返回播放地址
        PullUrlVO pullUrlVO2 = getPullUrlVO(mediaPlayBackStartPullReqVO, pullUrlVO,tag);
        if (pullUrlVO2 != null) return JsonResponseUtil.succ(pullUrlVO2);

        //调用远程控制命令接口
        RemoteControl remoteControl = new RemoteControl();

        log.info("startPull machineType----{}", machineType);
        // 20241126  增加重试
        if(Objects.equals(MachineTypeNameConstant.CVA1, machineType) || Objects.equals(MachineTypeNameConstant.CVA2, machineType)
                || Objects.equals(MachineTypeNameConstant.V5Pro_MACHINE_TYPE, machineType)){
            remoteControl.setReissueInstructions(true);
            remoteControl.setReTryCnt(RETRYCNT);
        }
        //目前只有一种设备，863固定开头，后续按型号分imei前缀
        remoteControl.setImei(imei);
        remoteControl.setCarId(carId);
        //音视频指令
        remoteControl.setControlType(6);
        VideoInfo videoInfo = new VideoInfo();
        videoInfo.setSteamType(mediaPlayBackStartPullReqVO.getSteamType());
        videoInfo.setChannelNumber(mediaPlayBackStartPullReqVO.getChannelNumber());
        videoInfo.setTag(mediaPlayBackStartPullReqVO.getTag());
        //下发关闭回放控制
        if (CollectionUtils.isNotEmpty(pushOnInfoSet)) {
            PullUrlVO pullUrlVO1 = getPullUrlVO(mediaPlayBackStartPullReqVO, pullUrlVO, remoteControl, videoInfo, tag, pushOnInfoSet);
            if (Boolean.FALSE.equals(pullUrlVO1.getControlFlag())) {
                log.info("imei={}, tag={}, pushOnInfoSet={},不需要下发关闭回放控制", mediaPlayBackStartPullReqVO.getDeviceId(), mediaPlayBackStartPullReqVO.getTag(), JSON.toJSONString(pushOnInfoSet));
            } else if (Boolean.TRUE.equals(pullUrlVO1.getControlFlag())){
                //等待回调，最长等待2s
                try {
                    for (int i = 1; i < 4; i++) {
                        String currentStatus = redisService.get(RedisConstant.PULL_INFO + imei + tag,
                                "status_" + mediaPlayBackStartPullReqVO.getChannelNumber());
                        //不是0即可。0推流中
                        if (!DevicePushConstant.DEVICE_PUSH_AND_TIMEOUT.contains(currentStatus) && CollectionUtils.isEmpty(pushOnInfoSet)) {
                            break;
                        }
                        Thread.sleep(1000);
                        //重新赋值
                        pushOnInfoSet =  redisService.smber(RedisConstant.PUSH_ON_INFO + imei);
                        log.info("等待关闭流信息{}", currentStatus);
                    }
                } catch (Exception e) {
                    log.info("线程睡异常", e);
                }
            } else {
                //关闭失败
                return JsonResponseUtil.fail(DetailedErrorType.NOT_MEETING_OPERATING_CONDITIONS);
            }
        }
        log.info("startPull comsume：{}", System.currentTimeMillis()-startTime);
        MediaStartPushResVO mediaStartPushResVO = remoteMediaService.startPushLiveStream(mediaStartPushReqVO, sourceFlag);
        log.info("调用流媒体实时流媒体服务{}----{}", JSON.toJSONString(mediaPlayBackStartPullReqVO), JSON.toJSONString(mediaStartPushResVO));
        //发送实时视频信令
        if (VideoResponseCode.SERVER_OK == mediaStartPushResVO.getResCode()) {
            if (mediaPlayBackStartPullReqVO.getTag() == 1) {
                if (StringUtils.isBlank(mediaPlayBackStartPullReqVO.getStartTime()) || StringUtils.isBlank(mediaPlayBackStartPullReqVO.getEndTime())) {
                    return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
                }
            }

            //下发播放请求指令
            RemoteControlVo remoteControlVo = getRemoteControlVo(mediaPlayBackStartPullReqVO, mediaStartPushResVO, remoteControl, videoInfo, machineType);
            //正常下发指令
            if ( Objects.nonNull(remoteControlVo) && Objects.nonNull(remoteControlVo.getOnline()) && remoteControlVo.getOnline()) {
                String serverIp = mediaStartPushResVO.getServerIp();
                Integer pullWssPort = mediaStartPushResVO.getPull_wssport();
                String deviceId = mediaStartPushReqVO.getDeviceId();
                Integer channelId = mediaStartPushReqVO.getChannelId();
                Integer tagNum = mediaStartPushReqVO.getTag();
                //web端播放地址
                String mediaDomain = Optional.ofNullable(mediaStartPushResVO.getDomain()).orElse(realmName);
                Integer mediaDomainPort = Optional.ofNullable(mediaStartPushResVO.getDomainPort()).orElse(1443);
                String webPushUrl = String.format(wssUrl, mediaDomain, mediaDomainPort, serverIp, pullWssPort, deviceId, channelId, tagNum);
                String rtmpPushUrl = String.format(rtmpUrl, serverIp, mediaStartPushResVO.getPull_rtmpport(), deviceId, channelId, tagNum);
                String webrtcPushUrl = String.format(webrtcUrl, mediaDomain, mediaDomainPort, serverIp, pullWssPort, deviceId, channelId, tagNum);
                if (mediaPlayBackStartPullReqVO.getTag() == Integer.parseInt(DeviceTagConstant.TWO_WAY_PUSH)) {
                    //双向对讲
                    webrtcPushUrl = String.format(webrtcIntercomUrl, mediaDomain, mediaDomainPort, serverIp, pullWssPort, deviceId);
                }
                String flvPushUrl = String.format(webFlvUrl, mediaDomain, mediaDomainPort, serverIp, pullWssPort, deviceId, channelId, tagNum);
                String appPushWebRtcUrl = String.format(appPushWebRtc, mediaDomain, mediaDomainPort, serverIp, pullWssPort, deviceId, channelId, tagNum);
                if (mediaPlayBackStartPullReqVO.getPlatform() == 0) {
                    pullUrlVO.setWebUrl(webPushUrl);
                    pullUrlVO.setWebrtcUrl(webrtcPushUrl);
                    pullUrlVO.setWebFlvUrl(flvPushUrl);
                } else {
                    pullUrlVO.setAppPushWebRtc(appPushWebRtcUrl);
                    pullUrlVO.setRtmpUrl(rtmpPushUrl);
                    pullUrlVO.setWebrtcUrl(webrtcPushUrl);
                }
                Map<String, String> hashMap = new HashMap<>();
                //100是默认值
                hashMap.put("status_" + channelId, "100");
                hashMap.put("pushUrl_" + channelId, rtmpPushUrl);
                hashMap.put("webPushUrl_" + channelId, webPushUrl);
                hashMap.put("webrtcUrl_" + channelId, webrtcPushUrl);
                hashMap.put("webFlvUrl_" + channelId, flvPushUrl);
                hashMap.put("appPushWebRtcUrl_" + channelId, appPushWebRtcUrl);
                //存入redis相关指令 30分钟过期
                redisService.setAll(RedisConstant.PULL_INFO + remoteControl.getImei() + tag, hashMap, 1800);
                log.info("耗时：{}", System.currentTimeMillis()-startTime);
                return JsonResponseUtil.succ(pullUrlVO);
            } else {
                return JsonResponseUtil.fail(ErrorTranslateCode.VIDEO_ONLINE_ERROR);
            }
        }
        return JsonResponseUtil.fail(SourceErrorType.SERVICE);
    }

    private void validateStartPullBatchReq(MediaPlayBackStartPullBatchReq req) {
        if (CollectionUtils.isEmpty(req.getDevices())) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        if (req.getDevices().stream().anyMatch(v -> Objects.isNull(v.getTag()))) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        if (req.getDevices().stream().anyMatch(v -> StringUtils.isBlank(v.getDeviceId()))) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
    }

    private PullUrlVO demoVideo(MediaPlayBackStartPullReqVO mediaPlayBackStartPullReqVO, String machineTypeName, Integer machineType, Integer tag) {
        Integer channelNumber = mediaPlayBackStartPullReqVO.getChannelNumber();
        PullUrlVO pullUrlVO = new PullUrlVO();
        pullUrlVO.setRtmpUrl("");
        pullUrlVO.setWebUrl("");
        String demoVideo = demoVideoUrl + "/" + machineTypeName + "_" + channelNumber + ".mp4";
        // web端要用flv格式的视频播放
        if (mediaPlayBackStartPullReqVO.getPlatform() == 0) {
            demoVideo = demoVideoUrl + "/" + machineTypeName + "_" + channelNumber + ".flv";
            pullUrlVO.setWebUrl(demoVideo);
            pullUrlVO.setWebrtcUrl(demoVideo);
            pullUrlVO.setWebFlvUrl(demoVideo);
        } else {
            pullUrlVO.setAppPushWebRtc(demoVideo);
            pullUrlVO.setRtmpUrl(demoVideo);
            pullUrlVO.setWebrtcUrl(demoVideo);
        }
        return pullUrlVO;
    }

    private String getAndroidDemoStream(String machineTypeName, Integer channelNumber) {
        String videoAddress = "";
        try {
            String resJson = OkHttpUtils.builder()
                    .url(demoStreamUrl)
                    .addParam("model", machineTypeName)
                    .addParam("streamId", "015610004152")
                    .addParam("channelId", channelNumber)
                    .post(true)
                    .sync();
            JSONObject jsonObject = JSONObject.parseObject(resJson);
            if (Objects.nonNull(jsonObject) && jsonObject.getString("code").equals("0")) {
                videoAddress = jsonObject.getString("address");
            }
        } catch (Exception e) {
            log.error("获取安卓体验账号视频流异常，错误：" + e);
        }
        return videoAddress;
    }

    private void initParam(MediaPlayBackStartPullReqVO mediaPlayBackStartPullReqVO) {
        // 20240918 2.1.1 版本修改 , 复制 OpenApiController startPull
        if(mediaPlayBackStartPullReqVO.getSteamType() == null){
            if (mediaPlayBackStartPullReqVO.getTag() == 0) {
                mediaPlayBackStartPullReqVO.setSteamType(1);
            } else if (mediaPlayBackStartPullReqVO.getTag() == 1) {
                mediaPlayBackStartPullReqVO.setSteamType(0);
            } else if (mediaPlayBackStartPullReqVO.getTag() == 2) {
                mediaPlayBackStartPullReqVO.setSteamType(1);
            } else if (mediaPlayBackStartPullReqVO.getTag() == 3) {
                mediaPlayBackStartPullReqVO.setSteamType(1);
            }
        }
    }

    /**
     * 判断视频流操作说明，占用中的情况
     * @return
     */
    private JsonResult<PullUrlVO> getPullUrlVoJsonResult(MediaPlayBackStartPullReqVO mediaPlayBackStartPullReqVO, Set<String> pushOnInfoSet, String lang) {
        for (String pushInfo : pushOnInfoSet) {
            String[] split = pushInfo.split("_");
            //当前正在推流的通道和类型
            String currentTag = split[1];
            if (DeviceTagConstant.REAL_PUSH.equals(currentTag)) {
                if (DeviceTagConstant.ONE_WAY_PUSH.equals(mediaPlayBackStartPullReqVO.getTag().toString())) {
                    return JsonResponseUtil.fail(ErrorTranslateCode.FAILED_CONTROL);
                }
            } else if (DeviceTagConstant.ONE_WAY_PUSH.equals(currentTag)) {
                if (!DeviceTagConstant.BACK_PUSH.equals(mediaPlayBackStartPullReqVO.getTag().toString())) {
                    return JsonResponseUtil.fail(ErrorTranslateCode.FAILED_CONTROL);
                }
            } else if (DeviceTagConstant.TWO_WAY_PUSH.equals(currentTag)) {
                if (DeviceTagConstant.TWO_WAY_PUSH.equals(mediaPlayBackStartPullReqVO.getTag().toString())
                        || DeviceTagConstant.ONE_WAY_PUSH.equals(mediaPlayBackStartPullReqVO.getTag().toString())) {
                    return JsonResponseUtil.fail(ErrorTranslateCode.FAILED_CONTROL);
                }
            }
        }
        return null;
    }

    /**
     * 特殊处理设备
     */
    private void getPullUrlVO(MediaPlayBackStartPullReqVO mediaPlayBackStartPullReqVO, Integer machineType) {
        //V5设备写死通道
        if (MachineTypeNameConstant.V5_MACHINE_TYPE.equals(machineType)) {
            if (mediaPlayBackStartPullReqVO.getTag() == 0) {
                //实时
                mediaPlayBackStartPullReqVO.setSteamType(1);
                mediaPlayBackStartPullReqVO.setChannelNumber(1);
            } else {
                mediaPlayBackStartPullReqVO.setSteamType(2);
                mediaPlayBackStartPullReqVO.setChannelNumber(1);
            }
        }else if (MachineTypeNameConstant.V6_MACHINE_TYPE.equals(machineType)
                || MachineTypeNameConstant.V6S_MACHINE_TYPE.equals(machineType)
                || MachineTypeNameConstant.V7_MACHINE_TYPE.equals(machineType)
        ){
            if (mediaPlayBackStartPullReqVO.getSteamType() == null){
                if (mediaPlayBackStartPullReqVO.getTag() == 0) {
                    //实时
                    mediaPlayBackStartPullReqVO.setSteamType(1);
                } else {
                    //回放
                    mediaPlayBackStartPullReqVO.setSteamType(1);
                }
            }
        }
        if (MachineTypeNameConstant.V5Pro_MACHINE_TYPE.equals(machineType)) {
            if (mediaPlayBackStartPullReqVO.getTag() == 3) {
                //v5pro 听音,如果传2通道特殊处理
                if (mediaPlayBackStartPullReqVO.getChannelNumber()==2){
                    mediaPlayBackStartPullReqVO.setChannelNumber(1);
                }
            }
        }
    }

    /**
     * 实时播放，直接返回流地址
     * 视频回放，当web端切换播放器时，无须踢掉回放流，直接返回流地址
     */
    private PullUrlVO getPullUrlVO(MediaPlayBackStartPullReqVO mediaPlayBackStartPullReqVO, PullUrlVO pullUrlVO,String tag) {
        Map<String, String> pushInfo = redisService.getAll(RedisConstant.PULL_INFO + mediaPlayBackStartPullReqVO.getDeviceId() + tag);
        String streamStatus = pushInfo.get("status_" + mediaPlayBackStartPullReqVO.getChannelNumber());
        if (DeviceTagConstant.LIVE_STREAMING.contains(mediaPlayBackStartPullReqVO.getTag().toString()) && DevicePushConstant.DEVICE_PUSHING.equals(streamStatus)) {
            String pushUrl = "";
            Integer channelNumber = mediaPlayBackStartPullReqVO.getChannelNumber();
            if (mediaPlayBackStartPullReqVO.getPlatform() == 0) {
                pushUrl = pushInfo.get("webPushUrl_" + channelNumber);
                String webrtcUrl = pushInfo.get("webrtcUrl_" + channelNumber);
                String webFlvUrl = pushInfo.get("webFlvUrl_" + channelNumber);
                pullUrlVO.setWebrtcUrl(webrtcUrl);
                pullUrlVO.setWebUrl(pushUrl);
                pullUrlVO.setWebFlvUrl(webFlvUrl);
            } else {
                pushUrl = pushInfo.get("pushUrl_" + channelNumber);
                String webrtcUrl = pushInfo.get("webrtcUrl_" + channelNumber);
                pullUrlVO.setAppPushWebRtc(pushInfo.get("appPushWebRtcUrl_" + channelNumber));
                pullUrlVO.setRtmpUrl(pushUrl);
                pullUrlVO.setWebrtcUrl(webrtcUrl);
            }
            return pullUrlVO;
        }
        Integer switchPlayer = Objects.isNull(mediaPlayBackStartPullReqVO.getSwitchPlayer()) ? YesOrNoConstant.NO : mediaPlayBackStartPullReqVO.getSwitchPlayer();
        if (DeviceTagConstant.BACK_PUSH.contains(mediaPlayBackStartPullReqVO.getTag().toString())
                && DevicePushConstant.DEVICE_PUSHING.equals(streamStatus)
                && YesOrNoConstant.YES.equals(switchPlayer)) {
            String pushUrl = "";
            Integer channelNumber = mediaPlayBackStartPullReqVO.getChannelNumber();
            if (mediaPlayBackStartPullReqVO.getPlatform() == 0) {
                pushUrl = pushInfo.get("webPushUrl_" + channelNumber);
                String webrtcUrl = pushInfo.get("webrtcUrl_" + channelNumber);
                String webFlvUrl = pushInfo.get("webFlvUrl_" + channelNumber);
                pullUrlVO.setWebrtcUrl(webrtcUrl);
                pullUrlVO.setWebUrl(pushUrl);
                pullUrlVO.setWebFlvUrl(webFlvUrl);
            }
            return pullUrlVO;
        }
        return null;
    }

    /**
     * 下发播放请求指令
     *
     * @return
     */
    private RemoteControlVo getRemoteControlVo(MediaPlayBackStartPullReqVO mediaPlayBackStartPullReqVO,
                                               MediaStartPushResVO mediaStartPushResVO, RemoteControl remoteControl,
                                               VideoInfo videoInfo, Integer machineType) {
        if (mediaPlayBackStartPullReqVO.getTag() == 1) {
            //回放播放请求
            remoteControl.setParamName(VideoParamNameConstant.V5_PLAY_BACK_VIDEO);
            remoteControl.setStartTime(DateTimeUtil.StringToDateTime(mediaPlayBackStartPullReqVO.getStartTime()));
            remoteControl.setEndTime(DateTimeUtil.StringToDateTime(mediaPlayBackStartPullReqVO.getEndTime()));
            remoteControl.setMemorizerType((short) 1);
            Integer controlType = Optional.ofNullable(mediaPlayBackStartPullReqVO.getControlType()).orElse(0);
            remoteControl.setPlayBackWay(PlaybackWayConstant.playbackRequestAndControlRelationMap.get(controlType).shortValue());
            remoteControl.setFastForwardOrRewindMultiplier(Optional.ofNullable(mediaPlayBackStartPullReqVO.getFastForwardOrRewindMultiplier()).orElse(0).shortValue());
            //V6S特殊处理，与上游平台保持一致
            if(MachineTypeNameConstant.V6S_MACHINE_TYPE.equals(machineType)){
                remoteControl.setMemorizerType((short) 0);
            }
        } else {
            //实时播放请求
            remoteControl.setParamName(VideoParamNameConstant.V5_REAL_VIDEO);
        }
        //重新赋值，上述下发关闭回放控制会影响该对象
        videoInfo.setChannelNumber(mediaPlayBackStartPullReqVO.getChannelNumber());
        videoInfo.setTag(mediaPlayBackStartPullReqVO.getTag());

        videoInfo.setVideoIp(mediaStartPushResVO.getServerIp());
        videoInfo.setVideoPort(mediaStartPushResVO.getTcpPort().toString());
        remoteControl.setParamValue(JSON.toJSONString(videoInfo));

        RemoteRemoteControlReqDto remoteRemoteControlReqDto = new RemoteRemoteControlReqDto();
        BeanUtils.copyProperties(remoteControl,remoteRemoteControlReqDto);
        log.info("getRemoteControlVo remoteRemoteControlReqDto:{}", JSON.toJSONString(remoteRemoteControlReqDto));
        //发送指令
        RemoteRemoteControlResDto resDto = carService.remoteControlWithOutToken(remoteRemoteControlReqDto);
        RemoteControlVo remoteControlVo = new RemoteControlVo();
        if (Objects.nonNull(resDto)){
            BeanUtils.copyProperties(resDto,remoteControlVo);
        }
        log.info("下发相关播放指令{}-----返回值{}", JSON.toJSONString(remoteControl), JSON.toJSONString(remoteControlVo));
        return remoteControlVo;
    }

    /**
     * 设备正在推回放流处理方式，回放流需要关闭推流
     *
     * @return
     */
    private PullUrlVO getPullUrlVO(MediaPlayBackStartPullReqVO mediaPlayBackStartPullReqVO, PullUrlVO
            pullUrlVO, RemoteControl remoteControl, VideoInfo videoInfo, String tag, Set<String> pushOnInfoSet) {
        //判断redis里面的设备是否正在播放回放推流，推流则下发控制关闭
        String status = redisService.get(RedisConstant.PULL_INFO + mediaPlayBackStartPullReqVO.getDeviceId() + tag, "status_" + mediaPlayBackStartPullReqVO.getChannelNumber());

        //设备在当前通道回放通道是否正在推流。实时的话前面已经返回播放地址了(回放互踢)
        if (DevicePushConstant.DEVICE_PUSHING.equals(status)) {
            //先下发控制指令，关闭设备的推流
            if (DeviceTagConstant.BACK_PUSH.equals(mediaPlayBackStartPullReqVO.getTag().toString())) {
                //回放
                videoInfo.setControlType(PlaybackControlTypeConstant.PLAYBACK_CONTROL_TYPE_STOP);
                videoInfo.setFastForwardOrRewindMultiplier(FastForwardMultiplierConstant.FAST_FORWARD_MULTIPLIER_1);
                remoteControl.setParamName(INSTRUCTIONS_VIDEO_PLAYbACK_LIST_CONTROLLER);
            }
            remoteControl.setParamValue(JSON.toJSONString(videoInfo));
            if (closePush(mediaPlayBackStartPullReqVO, remoteControl, status, pullUrlVO)) return pullUrlVO;
        } else {
            //实时/回放互踢
            log.info("{}设备是否存在别的流{}",mediaPlayBackStartPullReqVO.getDeviceId(),JSON.toJSONString(pushOnInfoSet));

            HashSet<String> currentTagSet = new HashSet<>();
            for (String pushInfo : pushOnInfoSet){
                String[] split = pushInfo.split("_");
                String currentTag = split[1];
                currentTagSet.add(currentTag);
            }
            // 对于每个请求标签，检查当前标签集是否包含不下发回放控制指令的标签
            List<String> values = CONTROL_FLAG_MAP.get(mediaPlayBackStartPullReqVO.getTag());
            if (values != null && values.stream().anyMatch(currentTagSet::contains)) {
                pullUrlVO.setControlFlag(false);
                return pullUrlVO;
            }
            for (String pushInfo : pushOnInfoSet){
                String[] split = pushInfo.split("_");
                //当前正在推流的通道和类型
                String channelNumber = split[0];
                String currentTag = split[1];
                //回放视频 不同通道之前不互踢
                if(Integer.valueOf(DeviceTagConstant.BACK_PUSH).equals(mediaPlayBackStartPullReqVO.getTag()) &&
                        DeviceTagConstant.BACK_PUSH.equals(currentTag) &&
                        !Integer.valueOf(channelNumber).equals(mediaPlayBackStartPullReqVO.getChannelId())){
                    pullUrlVO.setControlFlag(false);
                    return pullUrlVO;
                }
                videoInfo.setChannelNumber(Integer.valueOf(channelNumber));
                videoInfo.setTag(Integer.valueOf(currentTag));

                //先下发控制指令，关闭设备的推流
                if (DeviceTagConstant.BACK_PUSH.equals(currentTag)) {
                    //回放
                    videoInfo.setControlType(PlaybackControlTypeConstant.PLAYBACK_CONTROL_TYPE_STOP);
                    videoInfo.setFastForwardOrRewindMultiplier(FastForwardMultiplierConstant.FAST_FORWARD_MULTIPLIER_1);
                    remoteControl.setParamName(INSTRUCTIONS_VIDEO_PLAYbACK_LIST_CONTROLLER);
                } else if (DeviceTagConstant.REAL_PUSH.equals(currentTag)) {
                    remoteControl.setParamName(VideoParamNameConstant.VIDEO_REAL_CONTROLLER);
                }
                remoteControl.setParamValue(JSON.toJSONString(videoInfo));

                if (closePush(mediaPlayBackStartPullReqVO, remoteControl, status, pullUrlVO)) return pullUrlVO;
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        return pullUrlVO;
    }

    private boolean closePush(MediaPlayBackStartPullReqVO mediaPlayBackStartPullReqVO, RemoteControl remoteControl, String status, PullUrlVO pullUrlVO) {
        RemoteRemoteControlReqDto remoteRemoteControlReqDto = new RemoteRemoteControlReqDto();
        BeanUtils.copyProperties(remoteControl,remoteRemoteControlReqDto);
        RemoteRemoteControlResDto remoteRemoteControlResDto = carService.remoteControlWithOutToken(remoteRemoteControlReqDto);
        RemoteControlVo closeController = new RemoteControlVo();
        BeanUtils.copyProperties(remoteRemoteControlResDto,closeController);
        if (!closeController.getOnline()) {
            //不在线，返回空字符串
            return true;
        }
        pullUrlVO.setControlFlag(Boolean.TRUE);
        //已关闭成功，添加当前通道信息。供回调查询，回调不重复下发
        HashMap<String, String> channelStatus = new HashMap<>(1);
        channelStatus.put("status_" + mediaPlayBackStartPullReqVO.getChannelNumber() + "_" + mediaPlayBackStartPullReqVO.getTag().toString(),
                mediaPlayBackStartPullReqVO.getTag().toString());
        redisService.setAll(RedisConstant.PULL_INFO_CONTROL + mediaPlayBackStartPullReqVO.getDeviceId(),
                channelStatus, 15);
        return false;
    }

    @Override
    public PullStatusDto startPullStatus(MediaPullStatusReqDto mediaPullStatusReqDto) {
        if (Objects.isNull(mediaPullStatusReqDto.getChannelNumber())) {
            //兼容V5和视频APP，默认是通道1
            mediaPullStatusReqDto.setChannelNumber(1);
        }
        String imei = mediaPullStatusReqDto.getDeviceId();
        if (StrUtil.isNotBlank(imei)){
            CarDto carDto = carService.getByImei(imei);
            Integer machineType = carDto.getMachineType();
            if (machineType.equals(MachineTypeNameConstant.V5Pro_MACHINE_TYPE)){
                //v5pro 听音,特殊处理，2->1
                mediaPullStatusReqDto.setChannelNumber(1);
            }
        }
        String tag = "_tag_" + mediaPullStatusReqDto.getChannelNumber() + "_" + mediaPullStatusReqDto.getTag().toString();
        PullStatusDto pullStatusDto = new PullStatusDto();
        String status = redisService.get(RedisConstant.PULL_INFO + imei + tag, "status_" + mediaPullStatusReqDto.getChannelNumber());
        pullStatusDto.setStatus(status);
        if (DevicePushConstant.DEVICE_TIMEOUT.equals(status)){
            pullStatusDto.setStatus(DevicePushConstant.DEVICE_PUSHING);
        }
        return pullStatusDto;
    }

    @Override
    public List<PullStatusToChannelDto> startPullStatusToList(MediaPullStatusReqDto mediaPullStatusReqDto, TokenUser tokenUser) {
        List<Integer> channelNumberList = mediaPullStatusReqDto.getChannelNumberList();
        ArrayList<PullStatusToChannelDto> pullStatusToChannelVOS = new ArrayList<>();
        for (Integer channelNumber : channelNumberList) {
            String imei = mediaPullStatusReqDto.getDeviceId();
            String tag = "_tag_" + channelNumber + "_" + mediaPullStatusReqDto.getTag().toString();
            PullStatusToChannelDto pullStatusVO = new PullStatusToChannelDto();
            pullStatusVO.setChannelNumber(channelNumber);
            if (UserUtils.isExperienceAccount(tokenUser.getRoleId())) {
                pullStatusVO.setStatus("0");
            } else {
                pullStatusVO.setStatus(redisService.get(RedisConstant.PULL_INFO + imei + tag, "status_" + channelNumber));
            }
            pullStatusToChannelVOS.add(pullStatusVO);
        }
        return pullStatusToChannelVOS;
    }

    @Override
    public PushTagResDto getPushTag(PushTagReqDto pushTagReqDto) {
        PushTagResDto pushTagResDto = new PushTagResDto();
        String realTag = "_tag_" + pushTagReqDto.getChannelNumber() + "_" + DeviceTagConstant.REAL_PUSH;
        String realStatus = redisService.get(RedisConstant.PULL_INFO + pushTagReqDto.getImei() + realTag, "status_" + pushTagReqDto.getChannelNumber());
        if (StringUtil.isNotBlank(realStatus) && DevicePushConstant.DEVICE_PUSHING.equals(realStatus)) {
            pushTagResDto.setPushTag(realTag);
        } else {
            pushTagResDto.setPushTag("");
        }
        return pushTagResDto;
    }

    @Override
    public JsonResult<String> pushControl(PushControlReqVO pushControlReqVO, TokenUser tokenUser) {
        CarDto car = carService.getByImei(pushControlReqVO.getDeviceId());
        if (car == null) {
            return JsonResponseUtil.fail(ErrorTranslateCode.DEVICE_NOT_EXIST);
        }
        //调用远程控制命令接口
        RemoteRemoteControlReqDto remoteControl = new RemoteRemoteControlReqDto();
        //目前只有一种设备，863固定开头，后续按型号分imei前缀
        remoteControl.setImei(pushControlReqVO.getDeviceId());
        remoteControl.setCarId(car.getCarId());
        remoteControl.setControlType(6);
        VideoInfo videoInfo = new VideoInfo();
        videoInfo.setChannelNumber(pushControlReqVO.getChannelNumber());
        videoInfo.setControlType(pushControlReqVO.getControlType());
        videoInfo.setFastForwardOrRewindMultiplier(Optional.ofNullable(pushControlReqVO.getFastForwardOrRewindMultiplier()).orElse(FastForwardMultiplierConstant.FAST_FORWARD_MULTIPLIER_1));
        remoteControl.setParamValue(JSON.toJSONString(videoInfo));
        remoteControl.setParamName(INSTRUCTIONS_VIDEO_PLAYbACK_LIST_CONTROLLER);
        PushCheckReqVO pushCheckReqVO = new PushCheckReqVO();
        pushCheckReqVO.setTraceId(UUID.randomUUID().toString());
        pushCheckReqVO.setDeviceId(pushControlReqVO.getDeviceId().substring(3));
        pushCheckReqVO.setChannelId(pushControlReqVO.getChannelNumber());
        pushCheckReqVO.setTag(1);
        RemoteRemoteControlResDto closeController = carService.remoteControlWithOutToken(remoteControl);
        if (closeController != null && closeController.getOnline()) {
            if (pushControlReqVO.getControlType() == 0) {
                //1恢复超时检测
                pushCheckReqVO.setEnable(1);
            } else if (pushControlReqVO.getControlType() == 1) {
                //暂停
                pushCheckReqVO.setEnable(0);
            }
            MediaBaseResVO mediaBaseResVO = remoteMediaService.pushCheck(pushCheckReqVO);
            if (mediaBaseResVO.getResCode() == 400) {
                return JsonResponseUtil.fail(ErrorTranslateCode.DEVICE_NOT_STREAM);
            }
            if (mediaBaseResVO.getResCode() != 200) {
                log.info("调用流媒体服务异常{}", JSON.toJSONString(mediaBaseResVO));
                return JsonResponseUtil.fail(ErrorTranslateCode.MEDIA_FAILED, tokenUser.getLang());
            }
            return JsonResponseUtil.succ("成功");
        }
        return JsonResponseUtil.fail(ErrorTranslateCode.DEVICE_NOT_ONLINE);
    }

    private PullUrlBatchRes buildPullUrlBatchRes(MediaPlayBackStartPullReqVO singletonReq, JsonResult<PullUrlVO> singletonResult) {
        PullUrlVO singletonData = singletonResult.getData();
        PullUrlBatchRes ret = new PullUrlBatchRes();
        BeanUtils.copyProperties(singletonData, ret);
        ret.setCode(singletonResult.getCode());
        ret.setMsg(singletonResult.getMsg());
        ret.setImei(singletonReq.getDeviceId());
        ret.setChannelNumber(singletonReq.getChannelNumber());
        return ret;
    }

}
