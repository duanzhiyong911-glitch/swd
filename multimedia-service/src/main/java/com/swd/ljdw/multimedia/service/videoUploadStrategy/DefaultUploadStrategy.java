package com.swd.ljdw.multimedia.service.videoUploadStrategy;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.multimedia.constant.PackageConstant;
import com.swd.ljdw.multimedia.entity.dto.res.VideoResourceList;
import com.swd.ljdw.multimedia.entity.pojo.video.VideoStorage;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component
@Primary
public class DefaultUploadStrategy extends AbstractVideoUploadStrategy {
    /**
     * 视频上传
     *
     * @param user
     * @param imei
     * @param videoStorage
     * @param vr
     * @param videoListSerNo
     * @return 下载路径
     */
    @Override
    public String uploadControl(TokenUser user, String imei, VideoStorage videoStorage, VideoResourceList vr, String videoListSerNo) {
        return doUploadControl(user, imei, videoStorage, vr, PackageConstant.TASK_EXEC_CONDITION_ALL_OTHER);
    }
}
