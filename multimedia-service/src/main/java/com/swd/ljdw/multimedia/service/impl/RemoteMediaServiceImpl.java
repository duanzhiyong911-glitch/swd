package com.swd.ljdw.multimedia.service.impl;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.multimedia.constant.MediaUrlConstant;
import com.swd.ljdw.multimedia.entity.dto.req.MediaStartPushReqVO;
import com.swd.ljdw.multimedia.entity.dto.req.PushCheckReqVO;
import com.swd.ljdw.multimedia.entity.dto.res.MediaBaseResVO;
import com.swd.ljdw.multimedia.entity.dto.res.MediaStartPullResVO;
import com.swd.ljdw.multimedia.entity.dto.res.MediaStartPushResVO;
import com.swd.ljdw.multimedia.service.RemoteMediaService;
import com.swd.ljdw.multimedia.util.OkHttpUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class RemoteMediaServiceImpl implements RemoteMediaService {

    private static final Logger logger = LoggerFactory.getLogger(RemoteMediaServiceImpl.class);

    @Value("${media.url}")
    private String mediaUrl;

    @Override
    public MediaStartPushResVO startPushLiveStream(MediaStartPushReqVO mediaStartPushReqVO, Integer sourceFlag) {
        String remoteMediaUrl = String.format("%s" + MediaUrlConstant.START_PUSH_STREAM, mediaUrl);
        logger.info("调用流媒体的地址：{}", remoteMediaUrl);
        String tokenJson = OkHttpUtils.builder()
                .url(remoteMediaUrl)
                .addHeader("signature","4TM2665DWTCBnzpg404")
                .addParam("traceId", mediaStartPushReqVO.getTraceId())
                .addParam("deviceId", mediaStartPushReqVO.getDeviceId())
                .addParam("longitude",mediaStartPushReqVO.getLongitude())
                .addParam("latitude",mediaStartPushReqVO.getLatitude())
                .addParam("channelId", mediaStartPushReqVO.getChannelId())
                .addParam("transMode",mediaStartPushReqVO.getTransMode())
                .addParam("tag",mediaStartPushReqVO.getTag())
                .addParam("timeout",mediaStartPushReqVO.getTimeout())
                .addParam("sourceFlag", sourceFlag)
                .post(true)
                .sync();
        logger.info("startPushLiveStream,tokenJson:{}", tokenJson);
        return JSON.parseObject(tokenJson,MediaStartPushResVO.class);
    }

//    @Override
//    public MediaStartPullResVO startPullStream(MediaStartPullReqVO mediaStartPullReqVO) {
//        String tokenJson = OkHttpUtils.builder()
//                .url(String.format("%s" + MediaUrlConstant.START_PULL_STREAM, mediaUrl))
//                .addHeader("signature","4TM2665DWTCBnzpg404")
//                .addParam("traceId", mediaStartPullReqVO.getTraceId())
//                .addParam("deviceId", mediaStartPullReqVO.getDeviceId())
//                .addParam("channelId", mediaStartPullReqVO.getChannelId())
//                .addParam("platform",mediaStartPullReqVO.getPlatform())
//                .addParam("tag",mediaStartPullReqVO.getTag())
//                .addParam("transProto",mediaStartPullReqVO.getTransProto())
//                .addParam("resolution",mediaStartPullReqVO.getResolution())
//                .post(true)
//                .sync();
//        logger.info(tokenJson);
//        return JSON.parseObject(tokenJson,MediaStartPullResVO.class);
//    }

    @Override
    public MediaBaseResVO pushCheck(PushCheckReqVO pushCheckReqVO) {

        String tokenJson = OkHttpUtils.builder()
                .url(String.format("%s" + MediaUrlConstant.START_PULL_STREAM_CHECK, mediaUrl))
                .addHeader("signature","4TM2665DWTCBnzpg404")
                .addParam("traceId", pushCheckReqVO.getTraceId())
                .addParam("deviceId", pushCheckReqVO.getDeviceId())
                .addParam("channelId", pushCheckReqVO.getChannelId())
                .addParam("tag",pushCheckReqVO.getTag())
                .addParam("enable",pushCheckReqVO.getEnable())
                .post(true)
                .sync();
        logger.info("暂停/恢复检测接口调用请求参数{}，返回值{}",JSON.toJSONString(pushCheckReqVO),tokenJson);
        return JSON.parseObject(tokenJson, MediaStartPullResVO.class);
    }


}
