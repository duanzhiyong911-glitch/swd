package com.swd.ljdw.multimedia.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Range;
import com.swd.ljdw.api.feign.device.RemoteCarFunctionService;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionReqDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.MachineTypeConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.SaasFunctionIdConstant;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.multimedia.entity.dto.CarDto;
import com.swd.ljdw.multimedia.entity.dto.req.VideoCalendarReq;
import com.swd.ljdw.multimedia.entity.dto.req.VideoListReq;
import com.swd.ljdw.multimedia.entity.dto.res.VideoList;
import com.swd.ljdw.multimedia.entity.dto.res.VideoResourceList;
import com.swd.ljdw.multimedia.service.RedisService;
import com.swd.ljdw.multimedia.service.RemoteControlService;
import com.swd.ljdw.multimedia.service.VideoCalendarService;
import com.swd.ljdw.multimedia.service.feign.CarService;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 视频回放日历功能
 *
 * @author lrk
 * @date 2025/9/10
 */
@Service
public class VideoCalendarServiceImpl implements VideoCalendarService {

    @Value("${calendar.replay.cacheSeconds:120}")
    private Integer replayCacheSeconds;

    @Autowired
    private CarService carService;
    @Autowired
    private RemoteCarFunctionService remoteCarFunctionService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private RemoteControlService remoteControlService;

    @Override
    public List<String> getVideoCalendarRes(VideoCalendarReq calendarReq, TokenUser user) {
        if (UserUtils.isExperienceAccount(user.getRoleId())) {
            // 体验账号所有天都有回放
            return DateTimeUtil.getAllDaysInMonth(DateTimeUtil.getLocalNowTime(calendarReq.getTimeZoneSecond()));
        }

        VideoList videoList = carService.getVideoListRes(calendarReq.getSerNO());
        if (Objects.isNull(videoList)) {
            // null表示设备还没有回复数据
            return null;
        }

        cacheWithImeiAndMonth(videoList, calendarReq);
        if (CollectionUtils.isEmpty(videoList.getVideoResourceLists())) {
            return Collections.emptyList();
        }

        CarDto carDto = carService.getByImei(videoList.getImei());
        videoReplayControl(carDto);
        return getDateList(videoList.getVideoResourceLists());
    }

    @Override
    public VideoList getVideoListCache(VideoListReq listReq, TokenUser user) {
        CarDto carDto = carService.getCarDtoByCarId(listReq.getCarId());
        if (UserUtils.isExperienceAccount(user.getRoleId())) {
            return createExperienceVideoList(listReq.getStartTime(), listReq.getEndTime(), carDto);
        }

        VideoList videoListCache = getCacheWithImeiAndMonth(listReq, carDto);
        if (Objects.isNull(videoListCache)) {
            return null;
        }

        videoReplayControl(carDto);
        filterVideoResourceListByTime(listReq, videoListCache, carDto);
        List<VideoResourceList> videoResourceLists = remoteControlService.getVideoResourceLists(listReq.getStartTime(),
                listReq.getEndTime(), listReq.getTimeZoneSecond(), videoListCache, carDto.getMachineType());
        videoListCache.setVideoResourceLists(videoResourceLists);
        return videoListCache;
    }

    private void filterVideoResourceListByTime(VideoListReq listReq, VideoList videoListCache, CarDto carDto) {
        // 只针对V6型号，协议固定是UTC+8，前端startTime和endTime传的是当地时区时间，故转成UTC+8
        String filterStartTime = listReq.getStartTime();
        String filterEndTime = listReq.getEndTime();
        if (Objects.equals(MachineTypeConstant.V6, carDto.getMachineType())) {
            filterStartTime = DateTimeUtil.convertLocalTimeToUTC0(filterStartTime, listReq.getTimeZoneSecond());
            filterEndTime = DateTimeUtil.convertLocalTimeToUTC0(filterEndTime, listReq.getTimeZoneSecond());
            filterStartTime = DateTimeUtil.convertUtc0ToLocalTime(filterStartTime, 28800);
            filterEndTime = DateTimeUtil.convertUtc0ToLocalTime(filterEndTime, 28800);
        }
        Range<String> timeRange = Range.closed(filterStartTime, filterEndTime);
        videoListCache.getVideoResourceLists().removeIf(v -> !timeRange.containsAll(Lists.newArrayList(v.getBeginTime(), v.getEndTime())));
    }

    private VideoList getCacheWithImeiAndMonth(VideoListReq listReq, CarDto carDto) {
        String utcTime = DateTimeUtil.convertLocalTimeToUTC0(listReq.getStartTime(), listReq.getTimeZoneSecond());
        String utcMonth = utcTime.substring(0, 7);
        String key = RedisConstant.getCalendarCarMonthReplayListKey(carDto.getImei(), utcMonth);
        String cacheStr = redisService.get(key);
        if (StringUtils.isBlank(cacheStr)) {
            return null;
        }
        return JSONObject.parseObject(cacheStr, VideoList.class);
    }

    private VideoList createExperienceVideoList(String startTime, String endTime, CarDto carDto) {
        VideoList videoList = new VideoList();
        videoList.setImei(carDto.getImei());
        videoList.setMachineSerialNo(carDto.getMachineType() + 6000);// 随便定的流水号
        videoList.setResourceTotal(48);
        videoList.setSerialNum(2);
        videoList.setTotalPackage(2);
        videoList.setVideoResourceLists(remoteControlService.createVideoResourceList(startTime));
        return videoList;
    }

    private void cacheWithImeiAndMonth(VideoList videoList, VideoCalendarReq calendarReq) {
        String key = RedisConstant.getCalendarCarMonthReplayListKey(videoList.getImei(), calendarReq.getMonth());
        redisService.add(key, JSONObject.toJSONString(videoList), replayCacheSeconds);
    }

    private List<String> getDateList(List<VideoResourceList> videoResourceLists) {
        List<String> timeList = videoResourceLists.stream()
                .flatMap(v -> Lists.newArrayList(v.getBeginTime(), v.getEndTime()).stream())
                .collect(Collectors.toList());
        // 转成当地时间，再截取日期
        return timeList.stream()
                .map(v -> StringUtils.substring(v, 0, 10))
                .distinct()
                .collect(Collectors.toList());
    }

    /**
     * 回放功能管控
     */
    private void videoReplayControl(CarDto carDto) {
        RemoteValidCarVersionReqDto remoteValidCarVersionReqDto = new RemoteValidCarVersionReqDto(
                Lists.newArrayList(carDto.getCarId()), SaasFunctionIdConstant.SAAS_FUNCTION_VIDEO_REPLAY
        );
        JsonResult<List<Long>> jsonResult = remoteCarFunctionService.filterCarVersion(remoteValidCarVersionReqDto);
        List<Long> carIdList = Optional.ofNullable(jsonResult).map(JsonResult::getData).orElse(Collections.emptyList());
        if (CollectionUtils.isEmpty(carIdList)) {
            throw new BaseException(ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC);
        }
    }
}
