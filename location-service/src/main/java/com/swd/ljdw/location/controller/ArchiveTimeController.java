package com.swd.ljdw.location.controller;

import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.location.entity.dto.mileage.ArchiveTimeDto;
import com.swd.ljdw.location.util.ArchiveTimeUtils;
import io.swagger.annotations.Api;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Objects;

@Api(tags = "获取归档实时边界")
@RestController
@RequestMapping("/archiveTime/")
public class ArchiveTimeController {

    @GetMapping("/getSegmentArchiveTime")
    public JsonResult<HashMap<String, String>> getSegmentArchiveTime(@RequestParam String startTime,
                                                                     @RequestParam String endTime,
                                                                     @RequestParam(required = false) Integer timeZoneOffsetSeconds) {
        ArchiveTimeDto segmentArchiveTime = new ArchiveTimeDto();
        if (Objects.nonNull(timeZoneOffsetSeconds) && timeZoneOffsetSeconds != 0) {
            segmentArchiveTime = ArchiveTimeUtils.getSegmentArchiveTime(startTime, endTime, timeZoneOffsetSeconds);
        } else {
            segmentArchiveTime = ArchiveTimeUtils.getSegmentArchiveTime(startTime, endTime);
        }

        HashMap<String, String> res = new HashMap<>();
        res.put("归档前开始时间（实时）", segmentArchiveTime.getBeforArchiveStart());
        res.put("归档前结束时间（实时）", segmentArchiveTime.getBeforArchiveEnd());
        res.put("归档开始时间", segmentArchiveTime.getArchiveStartTime());
        res.put("归档结束时间", segmentArchiveTime.getArchiveEndTime());
        res.put("归档后开始时间（实时）", segmentArchiveTime.getAfterArchiveStart());
        res.put("归档后结束时间（实时）", segmentArchiveTime.getAfterArchiveEnd());
        return JsonResponseUtil.succ(res);
    }
}
