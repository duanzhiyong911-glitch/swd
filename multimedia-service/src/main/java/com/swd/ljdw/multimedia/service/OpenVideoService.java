package com.swd.ljdw.multimedia.service;


import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.multimedia.entity.dto.PullStatusDto;
import com.swd.ljdw.multimedia.entity.dto.PullStatusToChannelDto;
import com.swd.ljdw.multimedia.entity.dto.req.MediaPlayBackStartPullBatchReq;
import com.swd.ljdw.multimedia.entity.dto.req.MediaPlayBackStartPullReqVO;
import com.swd.ljdw.multimedia.entity.dto.req.MediaPullStatusReqDto;
import com.swd.ljdw.multimedia.entity.dto.req.PushControlReqVO;
import com.swd.ljdw.multimedia.entity.dto.req.PushTagReqDto;
import com.swd.ljdw.multimedia.entity.dto.res.PullUrlBatchRes;
import com.swd.ljdw.multimedia.entity.dto.res.PullUrlVO;
import com.swd.ljdw.multimedia.entity.dto.res.PushTagResDto;

import java.util.List;

public interface OpenVideoService {


    /**
     * 发起实时/回放视频流信息
     * @param mediaPlayBackStartPullReqVO 请求实体
     * @param lang 用户
     * @return JsonResult<PullUrlVO>
     */
    JsonResult<PullUrlVO> startPull(MediaPlayBackStartPullReqVO mediaPlayBackStartPullReqVO, TokenUser user, Integer sourceFlag);


    /**
     * 是否可以获取推流地址
     */
    PullStatusDto startPullStatus(MediaPullStatusReqDto mediaPullStatusReqDto);


    /**
     * 当前通道的流状态
     */
    List<PullStatusToChannelDto> startPullStatusToList(MediaPullStatusReqDto mediaPullStatusReqDto, TokenUser tokenUser);


    /**
     * 查看当前通道播放的流服务
     */
    PushTagResDto getPushTag(PushTagReqDto pushTagReqDto);

    /**
     * 暂停/恢复视频流
     */
    JsonResult<String> pushControl(PushControlReqVO pushControlReqVO, TokenUser tokenUser);

    /**
     * 批量下发实时、回放信令视频请求
     */
    JsonResult<List<PullUrlBatchRes>> startPullBatch(MediaPlayBackStartPullBatchReq startPullBatchReq, TokenUser user);
}
