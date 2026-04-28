package com.swd.ljdw.multimedia.service.videoUploadStrategy;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.multimedia.constant.PackageConstant;
import com.swd.ljdw.multimedia.constant.VideoFormatConstant;
import com.swd.ljdw.multimedia.entity.dto.res.VideoResourceList;
import com.swd.ljdw.multimedia.entity.pojo.video.VideoStorage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class V6SUploadStrategy extends AbstractVideoUploadStrategy {

    @Override
    public String uploadControl(TokenUser user, String imei, VideoStorage videoStorage, VideoResourceList vr, String videoListSerNo) {
        String path = doUploadControl(user, imei, videoStorage, vr, PackageConstant.TASK_EXEC_CONDITION_ALL_DEFAULT);
        String[] split = path.split("/");
        String baseName = split[split.length - 1];
        String[] nameSplit = baseName.split("-");
        String firstTime = nameSplit[1].substring(2);
        String secondTime = nameSplit[2].substring(2);
        baseName = nameSplit[0] + "-" + firstTime + "-" + secondTime;
        // 格式为：imei号后11位-CH1-240627142815-240627143200.MP4
        path = path + imei.substring(4, 15) + "-" + baseName + "." + VideoFormatConstant.VIDEO_FORMAT_MP4;
        return path;
    }
}
