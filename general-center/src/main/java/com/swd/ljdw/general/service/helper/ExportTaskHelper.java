package com.swd.ljdw.general.service.helper;

import com.google.common.util.concurrent.RateLimiter;
import com.swd.ljdw.api.feign.device.RemoteLastPositionService;
import com.swd.ljdw.api.pojo.device.RemoteLastPosReqDto;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.entity.pojo.ExportTask;
import com.swd.ljdw.general.entity.pojo.ExportTaskCar;
import com.swd.ljdw.general.entity.pojo.Position;
import com.swd.ljdw.general.feign.PositionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @author xJh
 * @date 2025/11/4
 **/
@Component
@RequiredArgsConstructor
public class ExportTaskHelper {

    private final PositionService positionService;

    private final RemoteLastPositionService remoteLastPositionService;

    private final RateLimiter rateLimiter = RateLimiter.create(1.0);


    public List<Position> getByImeiAndTimeWithRateLimit(String imei, String startTime, String endTime, Integer mapType) {
        rateLimiter.acquire();
        return positionService.getByImeiAndTime(imei, startTime, endTime, mapType);
//        System.out.println(DateTimeUtil.getNowTime());
//        return null;
    }

    /**
     * 获取有效的任务列表
     * @param exportTaskCarList
     * @param exportTask
     * @return
     */
    public List<ExportTaskCar> getValidTaskList(List<ExportTaskCar> exportTaskCarList, ExportTask exportTask){
        String startTime = DateTimeUtil.dateTimeToString(exportTask.getExportStartTime());
        String endTime = DateTimeUtil.dateTimeToString(exportTask.getExportEndTime());
        //获取imei号
        List<String> imeiList = exportTaskCarList.stream().map(ExportTaskCar::getImei).collect(Collectors.toList());
        //获取有效的imei号
        RemoteLastPosReqDto reqDto = new RemoteLastPosReqDto();
        reqDto.setImeiList(imeiList);
        reqDto.setStartTime(startTime);
        reqDto.setEndTime(endTime);
        List<String> vaildImeiList = remoteLastPositionService.getHasLastPositionImeiList(reqDto).getData();
        //过滤ExportTask
        return exportTaskCarList.stream().filter(exportTaskCar -> vaildImeiList.contains(exportTaskCar.getImei())).collect(Collectors.toList());
    }


}
