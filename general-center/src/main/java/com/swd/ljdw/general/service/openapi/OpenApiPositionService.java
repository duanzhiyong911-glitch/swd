package com.swd.ljdw.general.service.openapi;

import com.swd.ljdw.api.pojo.location.api.Position;
import com.swd.ljdw.api.pojo.location.business.StopDetail;
import com.swd.ljdw.api.pojo.location.mileage.*;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.api.pojo.location.position.RemoteHistoryTraceReq;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.entity.openapi.dto.OpenApiPositionHistoryDto;
import com.swd.ljdw.general.entity.openapi.vo.OpenApiMileageDayStaVo;
import com.swd.ljdw.general.entity.openapi.vo.OpenApiPositionVo;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @Description OpenApiCarService
 * @Author wangyi
 * @Date 2025-02-14
 */
public interface OpenApiPositionService {
    
    JsonResult<List<OpenApiPositionVo>> queryHistory(HttpServletRequest request, OpenApiPositionHistoryDto positionHistoryDto);
    
    JsonResult<List<OpenApiMileageDayStaVo>> mileageStaByDay(Long carId, String imei, String startTime, String endTime, Integer timeZone);
    
    void queryHistoryExport(RemoteHistoryTraceReq historyTraceReq, HttpServletResponse response);
    
    JsonResult<List<DistanceStaResDto>> distanceSta(DistanceStaReqDto distanceStaDto);

    void queryHistoryExportV2(TokenUser user, RemoteHistoryTraceReq historyTraceReq, HttpServletResponse response);

    JsonResult<List<PositionDto>> getOverSpeedForApi(Long carId, String startTime, String endTime, Integer rowCount, Integer pageNO, Integer mapType);

    JsonResult<MileageData> mileageStaDataForApi(Long carId, String startTime, String endTime);
    
    JsonResult<List<StopDetail>> getStopDetail(Long carId, String startTime, String endTime, Boolean acc, Integer rowCount, Integer pageNO, Integer stopInterval, Integer mapType);
    
    void getStopDetailExport(Long carId, String startTime, String endTime, Boolean acc, HttpServletResponse response, Integer stopInterval, Integer mapType, TokenUser user);
    
    JsonResult<RemoteMileageStaDto> mileageSta(Long carId, String imei);
    
    JsonResult<List<StatusStaOverview>> getStaOverview(Long userId, String startTime, String endTime, Integer rowCount, Integer pageNO, Integer groupId);

    void getStaOverviewExport(String token, Long userId, Long groupId, String startTime, String endTime, HttpServletResponse response);

    void mileageStaByDayExport(String token, Long carId, String startTime, String endTime, HttpServletResponse response);

    JsonResult<List<Position>> getOverSpeedDetail(String token, Long carId, String startTime, String endTime, Integer rowCount, Integer pageNO, Integer mapType);

    void getOverSpeedDetailExport(String token, Long carId, String startTime, String endTime, Integer mapType, HttpServletResponse response);

    void distanceStaExport(String token, Long carId, String startTime, String endTime, Long intervalTime, Integer mileage, Integer driveTime, HttpServletResponse response);
}
