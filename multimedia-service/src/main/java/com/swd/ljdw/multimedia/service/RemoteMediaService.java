package com.swd.ljdw.multimedia.service;


import com.swd.ljdw.multimedia.entity.dto.req.MediaStartPushReqVO;
import com.swd.ljdw.multimedia.entity.dto.req.PushCheckReqVO;
import com.swd.ljdw.multimedia.entity.dto.res.MediaBaseResVO;
import com.swd.ljdw.multimedia.entity.dto.res.MediaStartPushResVO;

/**
 * 调用流媒体服务器相关接口
 */
public interface RemoteMediaService {


    /**
     * 实时/历史视频请求，获取推流地址和端口
     */
    MediaStartPushResVO startPushLiveStream(MediaStartPushReqVO mediaStartPushReqVO, Integer sourceFlag);


    /**
     * 播放器拿址流程
     */
//    MediaStartPullResVO startPullStream(MediaStartPullReqVO mediaStartPullReqVO);


    /**
     * 流媒体超时检测
     */
    MediaBaseResVO pushCheck(PushCheckReqVO pushCheckReqVO);

}
