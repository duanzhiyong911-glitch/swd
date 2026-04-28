package com.swd.ljdw.multimedia.util;

import cn.hutool.json.JSONUtil;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.multimedia.entity.dto.res.VideoList;
import com.swd.ljdw.multimedia.entity.dto.res.VideoResourceList;
import com.swd.ljdw.multimedia.entity.pojo.video.VideoStorage;
import com.swd.ljdw.multimedia.service.RedisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @Description VideoListUtil
 * @Author wangyi
 * @Date 2024-07-04
 */
@Component
public class VideoListUtil {
    
    private static RedisService redisService;
    
    /**
     * 转换videoResourceList时区
     * @param videoResourceLists
     * @param timeZoneSecond
     */
    public static void exchangeTimeZone(List<VideoResourceList> videoResourceLists, Integer timeZoneSecond) {
        if (videoResourceLists.isEmpty()) {
            return;
        }
        videoResourceLists.forEach(videoResourceList -> {
            String beginTime = videoResourceList.getBeginTime();
            String endTime = videoResourceList.getEndTime();
            if (beginTime != null) {
                // 先转回UTC时间
                beginTime = DateTimeUtil.convertLocalTimeToUTC0(beginTime, 28800);
                // 再转换为客户时间
                beginTime = DateTimeUtil.converUtC0ToLoaclTime(beginTime, timeZoneSecond);
                videoResourceList.setBeginTime(beginTime);
            }
            if (endTime != null) {
                // 先转回UTC时间
                endTime = DateTimeUtil.convertLocalTimeToUTC0(endTime, 28800);
                // 再转换为客户时间
                endTime = DateTimeUtil.converUtC0ToLoaclTime(endTime, timeZoneSecond);
                videoResourceList.setEndTime(endTime);
            }
        });
    }
    
    @Autowired
    public void setRedisService(RedisService redisService) {
        VideoListUtil.redisService = redisService;
    }
    
    /**
     * 分通道合并视频列表
     * @param videoResourceLists
     * @return
     */
    public static List<VideoResourceList> mergeResourceVideo(List<VideoResourceList> videoResourceLists) {
        // 创建返回集合s
        List<VideoResourceList> mergedVideoList = new ArrayList<>();
        Map<Integer, List<VideoResourceList>> map = new HashMap<>();
        for (VideoResourceList memberList : videoResourceLists) {
            Integer logicChannelId = memberList.getLogicChannelId();
            if (!map.containsKey(logicChannelId)) {
                map.put(logicChannelId, new ArrayList<>());
            }
            List<VideoResourceList> list = map.get(logicChannelId);
            processMerge(memberList, list);
        }
        map.forEach((k, v) -> mergedVideoList.addAll(v));
        return mergedVideoList;
    }
    
    /**
     * 按通道id合并视频列表
     * @param channelNumber 通道id
     * @param videoResourceLists 原始视频列表
     * @return 合并后的视频列表
     */
    public static List<VideoResourceList> mergeVideoList(Integer channelNumber,
                                                     List<VideoResourceList> videoResourceLists) {
        // 创建返回集合
        List<VideoResourceList> mergedVideoList = new ArrayList<>();
        for (VideoResourceList memberList : videoResourceLists) {
            // 非需要下载的通道，则直接过滤
            if (memberList.getLogicChannelId() != null && !channelNumber.equals(memberList.getLogicChannelId())) {
                continue;
            }
            // 如果集合为空，则直接添加
            processMerge(memberList, mergedVideoList);
        }
        return mergedVideoList;
    }
    
    /**
     * 合并视频操作
     * @param memberList
     * @param list
     */
    public static void processMerge(VideoResourceList memberList, List<VideoResourceList> list) {
        // 如果集合为空，则直接添加
        if (list.isEmpty()) {
            list.add(memberList);
            return;
        }
        VideoResourceList lastList = list.get(list.size() - 1);
        // 如果时间连续，则合并
        if (lastList.getBeginTime().equals(memberList.getEndTime()) &&
                Objects.equals(lastList.getMemorizerType(), memberList.getMemorizerType()) &&
                lastList.getStreamType().equals(memberList.getStreamType()) &&
                lastList.getResourceType().equals(memberList.getResourceType())) {
            lastList.setBeginTime(memberList.getBeginTime());
            lastList.setFileSize(lastList.getFileSize() + memberList.getFileSize());
            return;
        }
        // 否则直接添加
        list.add(memberList);
    }
    
    /**
     * 筛选出符合时间范围的视频列表
     * @param channelNumber
     * @param startTime
     * @param endTime
     * @param videoList
     * @return
     */
    public static VideoResourceList selectVideoList(Integer channelNumber, String startTime, String endTime,
                                             VideoList videoList) {
        if (videoList == null) {
            return null;
        }
        List<VideoResourceList> videoResourceList = videoList.getVideoResourceLists();
        return videoResourceList.stream().filter(
                videoResource -> {
                    boolean channelBool = videoResource.getLogicChannelId().equals(channelNumber);
                    boolean timeBool = DateTimeUtil.isBetweenDoubleTime(startTime, endTime, videoResource.getBeginTime(), videoResource.getEndTime());
                    return channelBool && timeBool;
                }
        ).findFirst().orElse(null);
    }
    
    /**
     * V6、V7Pro、V8、V8Pro需要获取改时间段内的视频数量，储存到Redis中
     *
     * @param videoStorage 数据库对象
     * @param serNo        指令流水号
     */
    public static void getVideoCount(VideoStorage videoStorage, String serNo, String imei) {
        // 获取用户选择的开始和结束时间
        Integer channelNumber = videoStorage.getChannelNumber();
        
        // 获取redis中储存的原始时间列表
        VideoList videoList = JSONUtil.toBean(redisService.get(RedisConstant.GATEWAY_VIDEO_LIST_CACHE + serNo),
                VideoList.class);
        if (videoList == null || videoList.getVideoResourceLists() == null) {
            LogUtil.info("原始视频列表已过期 imei：{}，id:{}",imei,videoStorage.getId());
            return;
        }
        List<VideoResourceList> videoResourceLists = videoList.getVideoResourceLists();
        // 查询时间范围内的视频段数量
        int startIndex = selectVideoList(channelNumber, videoStorage.getStartTime(), videoResourceLists);
        int endIndex = selectVideoList(channelNumber, videoStorage.getEndTime(), videoResourceLists);
        LogUtil.info("imei:{},id:{},时间索引：{} - {}", imei, videoStorage.getId(), startIndex, endIndex);
        if (startIndex == -1 || endIndex == -1) {
            LogUtil.info("时间范围超出视频列表范围 imei：{}，id:{}",imei,videoStorage.getId());
            return;
        }
        Integer count = startIndex - endIndex + 1;
        // redis储存1个小时，因前序已合并视频，开始时间和结束时间一定在连续视频段内，故 startIndex - endIndex + 1 为跨越时间段
        redisService.add(RedisConstant.VIDEO_UPLOAD_COUNT + videoStorage.getId(), String.valueOf(count), 60 * 60);
        LogUtil.info("设备：{}，视频数量：{} id:{}",imei, count, videoStorage.getId());
    }
    
    /**
     * 查询时间所在视频段下标
     * @param channelNumber
     * @param time
     * @param videoResourceLists
     * @return
     */
    public static int selectVideoList(Integer channelNumber, String time, List<VideoResourceList> videoResourceLists) {
        int index = 0;
        for (VideoResourceList videoResourceList : videoResourceLists) {
            if (!Objects.equals(videoResourceList.getLogicChannelId(), channelNumber)) {
                continue;
            }
            if (DateTimeUtil.isBetweenTime(time, videoResourceList.getBeginTime(), videoResourceList.getEndTime())) {
                return index;
            }
            index++;
        }
        return -1;
    }
}
