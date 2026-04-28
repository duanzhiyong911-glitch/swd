package com.swd.ljdw.multimedia.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.multimedia.entity.dto.res.VideoList;
import com.swd.ljdw.multimedia.entity.pojo.video.VideoFormatCallBackDto;
import com.swd.ljdw.multimedia.entity.pojo.video.VideoStorage;
import com.swd.ljdw.multimedia.entity.pojo.video.VideoStorageListReq;
import com.swd.ljdw.multimedia.entity.pojo.video.VideoStorageVO;

import java.util.List;
import java.util.Set;

public interface VideoStorageService extends IService<VideoStorage> {
    /**
     * 新增上传任务
     *
     * @param videoResourceLists
     * @param user               用户
     * @param deviceId           设备id
     * @param startTime          开始时间
     * @param endTime            结束时间
     * @param channelNumber      通道号
     * @param uploadCloud        是否上传云端
     * @param videoList
     */
    void createTask(TokenUser user, Long deviceId, String startTime, String endTime, Integer channelNumber,
                    Integer uploadCloud, VideoList videoList, String videoListSerNo, Integer timeZoneSecond);

    /**
     * 流媒体转换格式成功回调
     * @param videoFormatCallBackDto 回调参数
     */
    void callback(VideoFormatCallBackDto videoFormatCallBackDto);

    /**
     * 获取视频列表
     *
     * @param user
     * @param req
     */
    JsonResult<List<VideoStorageVO>> getByMutiParam(TokenUser user, VideoStorageListReq req);

    /**
     * 删除上传任务
     *
     * @param user
     * @param id   视频存储记录id
     */
    void removeTask(TokenUser user, VideoStorage id);

    /**
     * 取消上传任务
     * @param user
     * @param vs
     */
    void cancelTask(TokenUser user, VideoStorage vs);

    /**
     * 获取原始列表
     * @param serNO
     * @return
     */
    VideoList getOriginalList(String serNO);

    /**
     * 获得下载地址
     * @param user
     * @param id
     * @return
     */
    String getDownloadUrl(TokenUser user, String id);
    
    List<Long> getExitCarIds(VideoStorageListReq req);
}
