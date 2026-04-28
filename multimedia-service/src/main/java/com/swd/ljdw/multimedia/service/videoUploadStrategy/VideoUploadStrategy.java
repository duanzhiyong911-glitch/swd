package com.swd.ljdw.multimedia.service.videoUploadStrategy;


import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.multimedia.entity.dto.res.VideoList;
import com.swd.ljdw.multimedia.entity.dto.res.VideoResourceList;
import com.swd.ljdw.multimedia.entity.pojo.video.VideoStorage;

/**
 * @Description VideoUploadStrategy
 * @Author wangyi
 * @Date 2024-07-08
 */
public interface VideoUploadStrategy {
    VideoResourceList checkTime(Integer channelNumber, String startTime, String endTime, VideoList videoList);
    
    VideoList mergeVideo(VideoList videoList);
    
    String uploadControl(TokenUser user, String imei, VideoStorage videoStorage, VideoResourceList vr, String videoListSerNo);
}
