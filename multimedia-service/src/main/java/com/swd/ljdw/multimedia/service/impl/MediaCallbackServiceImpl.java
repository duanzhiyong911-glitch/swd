package com.swd.ljdw.multimedia.service.impl;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.feign.device.RemoteVideoDataService;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.enums.PackVersionEnum;
import com.swd.ljdw.commons.enums.VideoDataDetailTypeEnum;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.VideoDataUtils;
import com.swd.ljdw.multimedia.constant.DevicePushConstant;
import com.swd.ljdw.multimedia.constant.DeviceTagConstant;
import com.swd.ljdw.multimedia.constant.FastForwardMultiplierConstant;
import com.swd.ljdw.multimedia.constant.PlaybackControlTypeConstant;
import com.swd.ljdw.multimedia.constant.VideoParamNameConstant;
import com.swd.ljdw.multimedia.entity.dto.*;
import com.swd.ljdw.multimedia.entity.dto.req.MediaCallbackReqDto;
import com.swd.ljdw.multimedia.entity.dto.res.MediaBaseResDto;
import com.swd.ljdw.multimedia.service.MediaCallbackService;
import com.swd.ljdw.multimedia.service.RedisService;
import com.swd.ljdw.multimedia.service.feign.CarService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Objects;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;


@Service
@Slf4j
public class MediaCallbackServiceImpl implements MediaCallbackService {

    private static final String IMEI_PREFIX = "863";

    @Autowired
    private RedisService redisService;
    @Autowired
    private CarService carService;

    @Autowired
    private RemoteCarService remoteCarService;
    @Autowired
    private RemoteVideoDataService remoteVideoDataService;

    @Autowired
    @Qualifier("videoDataReportThreadPoolExecutor")
    private ThreadPoolExecutor videoDataReportThreadPoolExecutor;

    @Override
    public MediaBaseResDto streamServerCallback(MediaCallbackReqDto mediaCallbackReqDto) {
        for (MediaCallBackDeviceListDto callBackDeviceListVO : mediaCallbackReqDto.getCallbackData()) {
            log.info("流媒体服务器回调, req: {}", JSON.toJSONString(mediaCallbackReqDto));
            if (isFlowDataReport(callBackDeviceListVO.getStatus())) {
                handleVideoData(callBackDeviceListVO);
            } else {
                handleNormal(mediaCallbackReqDto, callBackDeviceListVO);
            }
        }
        MediaBaseResDto mediaBaseResVO = new MediaBaseResDto();
        mediaBaseResVO.setResCode(200);
        mediaBaseResVO.setTraceId(mediaCallbackReqDto.getTraceId());
        return mediaBaseResVO;
    }

    private void handleVideoData(MediaCallBackDeviceListDto callBackDeviceListVO) {
        videoDataReportThreadPoolExecutor.execute(new VideoDataReportTask(callBackDeviceListVO));
    }

    private void handleNormal(MediaCallbackReqDto mediaCallbackReqDto, MediaCallBackDeviceListDto callBackDeviceListVO) {
        String imei = IMEI_PREFIX + callBackDeviceListVO.getDeviceId();
        HashMap<String, String> hashMap = new HashMap<>();
        String tag = "_tag_" + callBackDeviceListVO.getChannelId() + "_" + callBackDeviceListVO.getTag().toString();
        hashMap.put("status_" + callBackDeviceListVO.getChannelId(), callBackDeviceListVO.getStatus().toString());
        //30分钟过期
        redisService.setAll(RedisConstant.PULL_INFO + imei + tag, hashMap, 1800);
        //是否已下发回放控制
        String s = redisService.get(RedisConstant.PULL_INFO_CONTROL + imei,
                "status_" + callBackDeviceListVO.getChannelId() + "_" + callBackDeviceListVO.getTag().toString());
        redisService.del(RedisConstant.PULL_INFO_CONTROL + imei, "status_" + callBackDeviceListVO.getChannelId());
        CarDto car = carService.getByImei(imei);
        Assert.notNull(car, ErrorTranslateCode.CAR_NO_EXIST);
        // todo 可以添加缓存
//            Long carId = carService.getCarIdByImei(imei);
        String channelAndTag = callBackDeviceListVO.getChannelId() + "_" + callBackDeviceListVO.getTag().toString();
        //推流到了，记录正在播放的流通道+播放参数
        if (DevicePushConstant.DEVICE_PUSHING.equals(callBackDeviceListVO.getStatus().toString())
                && DeviceTagConstant.DEVICE_TAG_LIST.contains(callBackDeviceListVO.getTag().toString())) {
            redisService.sadd(RedisConstant.PUSH_ON_INFO + imei, channelAndTag);
            redisService.expire(RedisConstant.PUSH_ON_INFO + imei, 1800, TimeUnit.SECONDS);
        } else {
            redisService.srem(RedisConstant.PUSH_ON_INFO + imei, channelAndTag);
        }
        if (!DevicePushConstant.DEVICE_PUSHING.equals(callBackDeviceListVO.getStatus().toString())) {
            RemoteControl remoteControlDto = new RemoteControl();
            remoteControlDto.setControlType(6);
            VideoInfoDto videoInfoDto = new VideoInfoDto();
            videoInfoDto.setChannelNumber(callBackDeviceListVO.getChannelId());
            RemoteRemoteControlReqDto remoteRemoteControlReqDto = new RemoteRemoteControlReqDto();
            if (DeviceTagConstant.BACK_PUSH.equals(callBackDeviceListVO.getTag().toString()) && StringUtils.isBlank(s)) {
                //关闭回放流
                if (callBackDeviceListVO.getChannelId() == null) {
                    callBackDeviceListVO.setChannelId(1);
                }
                remoteControlDto.setCarId(car.getCarId());
                videoInfoDto.setControlType(PlaybackControlTypeConstant.PLAYBACK_CONTROL_TYPE_STOP);
                videoInfoDto.setFastForwardOrRewindMultiplier(FastForwardMultiplierConstant.FAST_FORWARD_MULTIPLIER_1);
                remoteControlDto.setParamValue(JSON.toJSONString(videoInfoDto));
                remoteControlDto.setParamName(VideoParamNameConstant.INSTRUCTIONS_VIDEO_PLAYbACK_LIST_CONTROLLER);
                BeanUtils.copyProperties(remoteControlDto, remoteRemoteControlReqDto);
                RemoteRemoteControlResDto remoteRemoteControlResDto = carService.remoteControlWithOutToken(remoteRemoteControlReqDto);
                log.info("关闭回放流{}-----{}", JSON.toJSONString(mediaCallbackReqDto), JSON.toJSONString(remoteRemoteControlResDto));
            } else if (DeviceTagConstant.TWO_WAY_PUSH.equals(callBackDeviceListVO.getTag().toString())
                    || DeviceTagConstant.REAL_PUSH.equals(callBackDeviceListVO.getTag().toString()) ||
                    DeviceTagConstant.ONE_WAY_PUSH.equals(callBackDeviceListVO.getTag().toString())) {
                //关闭双向对讲
                videoInfoDto.setTag(callBackDeviceListVO.getTag());
                remoteControlDto.setCarId(car.getCarId());
                remoteControlDto.setParamValue(JSON.toJSONString(videoInfoDto));
                remoteControlDto.setParamName(VideoParamNameConstant.VIDEO_REAL_CONTROLLER);
                BeanUtils.copyProperties(remoteControlDto, remoteRemoteControlReqDto);
                RemoteRemoteControlResDto remoteRemoteControlResDto = carService.remoteControlWithOutToken(remoteRemoteControlReqDto);
                log.info("关闭双向对讲或者实时视频流{}-----{}", JSON.toJSONString(callBackDeviceListVO), JSON.toJSONString(remoteRemoteControlResDto));
            }
        }
    }

    private boolean isFlowDataReport(Integer status) {
        return Objects.equals(5, status);
    }

    @AllArgsConstructor
    private class VideoDataReportTask implements Runnable {

        private MediaCallBackDeviceListDto callBackDeviceListVO;


        /**
         * 插入流量上报明细、重新统计日、月
         */
        @Override
        public void run() {
            try {
                String imei = IMEI_PREFIX + callBackDeviceListVO.getDeviceId();
                RemoteCarResDto car = remoteCarService.getByImeiFeign(imei).getData();
                RemoteVideoDataDetailDto videoDataDetail = buildVideoDataDetail(car);
                remoteVideoDataService.saveDetail(videoDataDetail);
                remoteVideoDataService.statDayMonth(new RemoteVideoDataStatReq(car.getCarId(), videoDataDetail.getDetailTime()));
            } catch (Exception e) {
                log.error("执行视频设备流量上报任务失败, callBackDeviceListVo: {}, caused by", callBackDeviceListVO, e);
            }
        }

        private RemoteVideoDataDetailDto buildVideoDataDetail(RemoteCarResDto car) {
            // 流媒体东八区
            String startTime = DateTimeUtil.convertLocalTimeToUTC0(
                    DateTimeUtil.timestampToStDate(DateTimeUtil.GENERAL_FORMAT, callBackDeviceListVO.getStartTime()),
                    28800);
            String endTime = DateTimeUtil.convertLocalTimeToUTC0(
                    DateTimeUtil.timestampToStDate(DateTimeUtil.GENERAL_FORMAT, callBackDeviceListVO.getEndTime()),
                    28800);
            RemoteVideoDataDetailDto videoDataDetail = new RemoteVideoDataDetailDto();
            videoDataDetail.setCarId(car.getCarId());
            videoDataDetail.setImei(car.getImei());
            videoDataDetail.setDetailType(VideoDataDetailTypeEnum.CONSUMPTION.getType());
            videoDataDetail.setChannelNumber(callBackDeviceListVO.getChannelId());
            videoDataDetail.setStartPlayTime(startTime);
            videoDataDetail.setEndPlayTime(endTime);
            videoDataDetail.setDetailTime(startTime);
            videoDataDetail.setDuration(callBackDeviceListVO.getEndTime() - callBackDeviceListVO.getStartTime());
            videoDataDetail.setDetailId(
                    VideoDataUtils.generateDetailId(car.getCarId(),
                            VideoDataDetailTypeEnum.CONSUMPTION.getType(),
                            callBackDeviceListVO.getChannelId(),
                            System.currentTimeMillis()));
            // 根据设备当前的版本类型来判断是普通版本流量还是视频Pro版本流量
            if (Objects.equals(PackVersionEnum.VIDEO.getId(), car.getPackVersion())) {
                videoDataDetail.setProDataSize(callBackDeviceListVO.getFlowDataSize());
            } else {
                videoDataDetail.setStandardDataSize(callBackDeviceListVO.getFlowDataSize());
            }
            return videoDataDetail;
        }
    }
}
