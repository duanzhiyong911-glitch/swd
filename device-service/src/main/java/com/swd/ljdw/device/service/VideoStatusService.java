package com.swd.ljdw.device.service;

import com.swd.ljdw.device.entity.dto.req.VideoStatusQueryReq;
import com.swd.ljdw.device.entity.dto.res.VideoStatusRes;

import java.util.List;

/**
 * @author lrk
 * @date 2025/12/22
 */
public interface VideoStatusService {

    List<VideoStatusRes> getVideoStatus(VideoStatusQueryReq req);

}
