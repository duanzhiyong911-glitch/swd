package com.swd.ljdw.multimedia.service.videoUploadStrategy;

import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.translate.VideoUploadResultTranslation;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.multimedia.constant.PackageConstant;
import com.swd.ljdw.multimedia.constant.VideoFormatConstant;
import com.swd.ljdw.multimedia.entity.dto.res.VideoResourceList;
import com.swd.ljdw.multimedia.entity.pojo.video.VideoStorage;
import com.swd.ljdw.multimedia.mapper.core.VideoStorageMapper;
import com.swd.ljdw.multimedia.util.FtpUtil;
import com.swd.ljdw.multimedia.util.LogUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class V5UploadStrategy extends AbstractVideoUploadStrategy {
    
    @Autowired
    private VideoStorageMapper videoStorageMapper;
    
    @Override
    public String uploadControl(TokenUser user, String imei, VideoStorage videoStorage, VideoResourceList vr, String videoListSerNo) {
        // V5设备需要先创建文件夹
        String response = FtpUtil.createDir(imei, videoStorage.getStartTime());
        JSONObject jsonObject = JSONObject.parseObject(response);
        if (!jsonObject.get("code").equals(0)) {
            LogUtil.error("创建文件夹失败");
            videoStorage.setMessage(VideoUploadResultTranslation.CREATE_DIR_FAILED.getMsg());
            videoStorage.setDownloadStatus(2);
            videoStorage.setUpdateTime(DateTimeUtil.getUTCNowTime());
            videoStorage.setDownFlowId(-1);
            videoStorageMapper.updateById(videoStorage);
            return null;
        }
        
        String path = doUploadControl(user, imei, videoStorage, vr, PackageConstant.TASK_EXEC_CONDITION_ALL_DEFAULT);
        String[] split = path.split("/");
        String baseName = split[split.length - 1];
        baseName = baseName.replace("CH1", "CH0");
        // 路径拼接文件名
        path = path + baseName + "." + VideoFormatConstant.VIDEO_FORMAT_MP4.toUpperCase();
        return path;
    }
}
