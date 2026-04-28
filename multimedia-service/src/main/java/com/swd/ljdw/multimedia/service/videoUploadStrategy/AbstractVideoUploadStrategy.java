package com.swd.ljdw.multimedia.service.videoUploadStrategy;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.multimedia.config.FtpConfig;
import com.swd.ljdw.multimedia.entity.dto.res.VideoList;
import com.swd.ljdw.multimedia.entity.dto.res.VideoResourceList;
import com.swd.ljdw.multimedia.entity.pojo.video.VideoStorage;
import com.swd.ljdw.multimedia.util.FtpUtil;
import com.swd.ljdw.multimedia.util.VideoListUtil;

import java.util.List;

/**
 * 视频存储策略
 */
public abstract class AbstractVideoUploadStrategy implements VideoUploadStrategy {
    
    /**
     * 视频上传
     *
     * @param user
     * @param imei
     * @param videoStorage
     * @param vr
     * @return 下载路径
     */
    public abstract String uploadControl(TokenUser user, String imei, VideoStorage videoStorage, VideoResourceList vr, String videoListSerNo);
    
    public String doUploadControl(TokenUser user, String imei, VideoStorage videoStorage, VideoResourceList vr, String condition) {
        Integer channelNumber = videoStorage.getChannelNumber();
        String startTime = videoStorage.getStartTime();
        String endTime = videoStorage.getEndTime();
        FtpUtil.uploadControl(user, videoStorage.getSerNo(), videoStorage.getDeviceId(), channelNumber, startTime, endTime, vr, condition);
        // 获取年月日
        String date = startTime.substring(0, 10);
        StringBuilder path = new StringBuilder();
        path.append(FtpConfig.getBaseUrl())
                .append(FtpConfig.getStoreUrl())
                .append(date)
                .append("/")
                .append(imei)
                // 在此之前是文件路径
                .append("/CH")
                .append(channelNumber)
                .append("-")
                .append(DateTimeUtil.toFtpName(startTime))
                .append("-")
                .append(DateTimeUtil.toFtpName(endTime))
                .append("/");
        return path.toString();
    }

    /**
     * 校验参数时间是否合规
     *
     * @param channelNumber 通道号
     * @param startTime     开始时间
     * @param endTime       结束时间
     * @param videoList     redis中的原始列表
     */
    @Override
    public VideoResourceList checkTime(Integer channelNumber, String startTime, String endTime, VideoList videoList) {
        // 整合视频时间
        List<VideoResourceList> mergedVideoList = VideoListUtil.mergeVideoList(channelNumber,
                videoList.getVideoResourceLists());
        // 验证开始时间和结束时间
        videoList.setVideoResourceLists(mergedVideoList);
        VideoResourceList videoResourceList = VideoListUtil.selectVideoList(channelNumber, startTime, endTime, videoList);
        if (videoResourceList == null) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        return videoResourceList;
    }
    
    /**
     * 合并视频列表
     * @param videoList
     * @return
     */
    @Override
    public VideoList mergeVideo(VideoList videoList) {
        if (videoList == null || videoList.getVideoResourceLists() == null) {
            return null;
        }
        List<VideoResourceList> videoResourceLists = videoList.getVideoResourceLists();
        List<VideoResourceList> mergedVideo = VideoListUtil.mergeResourceVideo(videoResourceLists);
        videoList.setVideoResourceLists(mergedVideo);
        videoList.setResourceTotal(mergedVideo.size());
        return videoList;
    }
}
