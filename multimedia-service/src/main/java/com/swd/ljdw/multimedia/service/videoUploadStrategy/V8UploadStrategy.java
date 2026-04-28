package com.swd.ljdw.multimedia.service.videoUploadStrategy;

import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.multimedia.constant.PackageConstant;
import com.swd.ljdw.multimedia.entity.dto.res.VideoResourceList;
import com.swd.ljdw.multimedia.entity.pojo.video.VideoStorage;
import com.swd.ljdw.multimedia.service.RedisService;
import com.swd.ljdw.multimedia.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * @Description V8UploadStrategy
 * @Author wangyi
 * @Date 2024-07-03
 */
@Component
public class V8UploadStrategy extends AbstractVideoUploadStrategy {
    @Autowired
    private RedisService redisService;
    
    @Override
    public String uploadControl(TokenUser user, String imei, VideoStorage videoStorage, VideoResourceList vr, String videoListSerNo) {
        String path = doUploadControl(user, imei, videoStorage, vr, PackageConstant.TASK_EXEC_CONDITION_ALL_DEFAULT);
        redisService.add(RedisConstant.VIDEO_UPLOAD_COUNT + videoStorage.getId(), "1", 60 * 60);
        LogUtil.info("设备：{}，视频个数：1 id:{}",imei, videoStorage.getId());
        return path;
    }
}
