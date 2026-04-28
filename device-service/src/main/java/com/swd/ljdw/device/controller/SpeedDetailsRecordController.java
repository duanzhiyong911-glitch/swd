package com.swd.ljdw.device.controller;

import com.swd.ljdw.api.feign.device.RemoteSpeedDetailsRecordService;
import com.swd.ljdw.api.pojo.device.RemoteSpeedDetailsExportDto;
import com.swd.ljdw.api.pojo.device.RemoteSpeedDetailsReqDto;
import com.swd.ljdw.api.pojo.device.SpeedingDetailsRecord;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.service.ISpeedingDetailsRecordService;
import com.swd.ljdw.device.service.dataclean.SpeedDetailsAreArchivedTask;
import com.swd.ljdw.device.service.dataclean.SpeedingDetailsRecordJobHandler;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

/**
 * @author 20438
 */
@Api(tags = "超速详单")
@Slf4j
@RestController
@RequestMapping(RemoteSpeedDetailsRecordService.PATH)
public class SpeedDetailsRecordController extends AbstractController implements RemoteSpeedDetailsRecordService {

    @Autowired
    private ISpeedingDetailsRecordService speedingDetailsRecordService;

    @Autowired
    private SpeedingDetailsRecordJobHandler speedingDetailsRecordJobHandler;

    @Override
    @PostMapping(value = "/getOverSpeed")
    public JsonResult<List<SpeedingDetailsRecord>> getOverSpeed(@RequestBody RemoteSpeedDetailsReqDto remoteSpeedDetailsReqDto) {
        return JsonResponseUtil.succ(speedingDetailsRecordService.getOverSpeed(remoteSpeedDetailsReqDto));
    }

    @Override
    @PostMapping(value = "/getOverSpeedCount")
    public JsonResult<Integer> getOverSpeedCount(@RequestBody RemoteSpeedDetailsReqDto remoteSpeedDetailsReqDto) {
        return JsonResponseUtil.succ(speedingDetailsRecordService.getOverSpeedCount(remoteSpeedDetailsReqDto));
    }

    @Override
    @PostMapping(value = "/getExportTaskOverSpeedList")
    public JsonResult<List<SpeedingDetailsRecord>> getExportTaskOverSpeedList(@RequestBody RemoteSpeedDetailsExportDto remoteSpeedDetailsExportDto) {
        return JsonResponseUtil.succ(speedingDetailsRecordService.getExportTaskOverSpeedList(remoteSpeedDetailsExportDto));
    }

    @PostMapping("speedDetailsAreArchived")
    public JsonResult<Void> speedDetailsAreArchived(@RequestBody SpeedDetailsAreArchivedTask detailsAreArchivedTask){
        if (Objects.nonNull(detailsAreArchivedTask)){
            speedingDetailsRecordJobHandler.createCustomizeSpeedDetailsAreArchiveTask(detailsAreArchivedTask);
        } else {
            speedingDetailsRecordJobHandler.createSpeedDetailsAreArchivedJob();
        }
        return JsonResponseUtil.succ();
    }

    @PostMapping("dataCleansing")
    public JsonResult<Void> dataCleansing(@RequestParam("startTime") String startTime,
                                @RequestParam("endTime") String endTime){
        speedingDetailsRecordJobHandler.dataCleansing(startTime, endTime);
        return JsonResponseUtil.succ();
    }

    @PostMapping("customDataCleansing")
    public JsonResult<Void> dataCleansing(@RequestBody SpeedDetailsAreArchivedTask detailsAreArchivedTask){
        speedingDetailsRecordJobHandler.doDataCleansing(detailsAreArchivedTask);
        return JsonResponseUtil.succ();
    }
}

