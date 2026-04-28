package com.swd.ljdw.multimedia.service.videoUploadStrategy;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.multimedia.constant.PackageConstant;
import com.swd.ljdw.multimedia.entity.dto.res.VideoResourceList;
import com.swd.ljdw.multimedia.entity.pojo.video.VideoStorage;
import com.swd.ljdw.multimedia.util.VideoListUtil;
import org.springframework.stereotype.Component;

/**
 * @Description V6UploadStrategy
 * @Author wangyi
 * @Date 2024-07-03
 */
@Component
public class V6UploadStrategy extends AbstractVideoUploadStrategy {
    @Override
    public String uploadControl(TokenUser user, String imei, VideoStorage videoStorage, VideoResourceList vr, String videoListSerNo) {
        String path = doUploadControl(user, imei, videoStorage, vr, PackageConstant.TASK_EXEC_CONDITION_ALL_DEFAULT);
        VideoListUtil.getVideoCount(videoStorage, videoListSerNo,imei);
        return path;
    }
}
