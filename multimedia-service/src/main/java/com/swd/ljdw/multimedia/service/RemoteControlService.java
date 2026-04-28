package com.swd.ljdw.multimedia.service;

import com.swd.ljdw.api.pojo.device.RemoteControlVo;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.multimedia.entity.dto.CarDto;
import com.swd.ljdw.multimedia.entity.dto.RemoteControl;
import com.swd.ljdw.multimedia.entity.dto.UserCarVo;
import com.swd.ljdw.multimedia.entity.dto.VoiceCheckOnlineVo;
import com.swd.ljdw.multimedia.entity.dto.VoiceStatusVo;
import com.swd.ljdw.multimedia.entity.dto.res.VideoList;
import com.swd.ljdw.multimedia.entity.dto.res.VideoResourceList;

import java.util.List;

/**
 * @author admin
 */
public interface RemoteControlService {

    /**
     * 录音指令
     * @param remoteControl
     * @return
     */
    JsonResult<RemoteControlVo> voiceControl(TokenUser tokenUser, RemoteControl remoteControl);

    VoiceCheckOnlineVo checkOnLine(RemoteControl remoteControl, CarDto car, UserCarVo userCarVo);
    /**
     * 获取录音状态
     * @param carId 设备id
     * @param voiceQuality 录音品质：0.普通录音 1.高清录音
     * @param retryCount 重试次数
     * @return VoiceStatusVo
     */
    VoiceStatusVo getVoiceStatus(Long carId, Integer voiceQuality, Integer retryCount);


    /**]
     * 查询设备返回的音视频列表
     * @param serNO
     * @param startTime
     * @param endTime
     * @return
     */
    VideoList getVideoListRes(String serNO, String startTime, String endTime, Integer timeZoneSecond);

    List<VideoResourceList> getVideoResourceLists(String startTime, String endTimeReq, Integer timeZoneSecond,
                                                  VideoList videoList, Integer machineType);

    VideoList createExperienceVideoList(String serNO, String startTime, String endTime);

    List<VideoResourceList> createVideoResourceList(String startTime);
}
