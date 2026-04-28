package com.swd.ljdw.multimedia.controller;

import com.swd.ljdw.base.core.annotation.GetSassTokenUser;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.multimedia.entity.dto.req.VideoCalendarReq;
import com.swd.ljdw.multimedia.entity.dto.req.VideoListReq;
import com.swd.ljdw.multimedia.entity.dto.res.VideoList;
import com.swd.ljdw.multimedia.service.VideoCalendarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 视频回放日历功能
 *
 * @author lrk
 * @date 2025/9/10
 */
@RestController
@RequestMapping("calendar")
public class CalendarController {

    @Autowired
    private VideoCalendarService videoCalendarService;

    @PostMapping("/getVideoCalendarRes")
    public JsonResult<List<String>> getVideoCalendarRes(@RequestBody @NotNull VideoCalendarReq calendarReq, @GetSassTokenUser TokenUser user) {
        return JsonResponseUtil.succ(videoCalendarService.getVideoCalendarRes(calendarReq, user));
    }

    @PostMapping("/getVideoListCache")
    public JsonResult<VideoList> getVideoListCache(@RequestBody @NotNull VideoListReq listReq, @GetSassTokenUser TokenUser user) {
        return JsonResponseUtil.succ(videoCalendarService.getVideoListCache(listReq, user));
    }

}
