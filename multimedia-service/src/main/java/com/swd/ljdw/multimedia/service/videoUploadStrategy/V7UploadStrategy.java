package com.swd.ljdw.multimedia.service.videoUploadStrategy;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.multimedia.constant.PackageConstant;
import com.swd.ljdw.multimedia.entity.dto.res.VideoList;
import com.swd.ljdw.multimedia.entity.dto.res.VideoResourceList;
import com.swd.ljdw.multimedia.entity.pojo.video.VideoStorage;
import com.swd.ljdw.multimedia.util.VideoListUtil;
import org.springframework.stereotype.Component;

@Component
public class V7UploadStrategy extends AbstractVideoUploadStrategy {

    @Override
    public String uploadControl(TokenUser user, String imei, VideoStorage videoStorage, VideoResourceList vr, String videoListSerNo) {
        return doUploadControl(user, imei, videoStorage, vr, PackageConstant.TASK_EXEC_CONDITION_ALL_OTHER);
    }
    
    /**
     * 校验参数时间是否合规
     *
     * @param channelNumber 通道号
     * @param startTime     开始时间
     * @param endTime       结束时间
     * @param videoList     redis中的原始列表
     * @return
     */
    @Override
    public VideoResourceList checkTime(Integer channelNumber, String startTime, String endTime, VideoList videoList) {
        // V7无需整合视频，直接原始视频列表筛选即可
        VideoResourceList targetVideoResource = VideoListUtil.selectVideoList(channelNumber, startTime, endTime, videoList);
        if (targetVideoResource == null) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        if (startTime.equals(targetVideoResource.getBeginTime()) && endTime.equals(targetVideoResource.getEndTime())) {
            return targetVideoResource;
        }
        throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
    }

    @Override
    public VideoList mergeVideo(VideoList videoList) {
        return videoList;
    }
}
