package com.swd.ljdw.multimedia.service;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.multimedia.entity.dto.req.VideoCalendarReq;
import com.swd.ljdw.multimedia.entity.dto.req.VideoListReq;
import com.swd.ljdw.multimedia.entity.dto.res.VideoList;

import java.util.List;

/**
 * @author lrk
 * @date 2025/9/10
 */
public interface VideoCalendarService {
    List<String> getVideoCalendarRes(VideoCalendarReq calendarReq, TokenUser user);

    VideoList getVideoListCache(VideoListReq listReq, TokenUser user);
}
