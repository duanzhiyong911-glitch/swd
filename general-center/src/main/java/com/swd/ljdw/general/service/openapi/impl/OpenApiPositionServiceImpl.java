package com.swd.ljdw.general.service.openapi.impl;

import cn.hutool.core.text.CharSequenceUtil;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.nacos.common.utils.Objects;
import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.feign.location.RemotePositionProxyService;
import com.swd.ljdw.api.feign.location.RemotePositionService;
import com.swd.ljdw.api.pojo.RemoteExportResListDto;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.general.ExportResult;
import com.swd.ljdw.api.pojo.location.api.Position;
import com.swd.ljdw.api.pojo.location.business.StopDetail;
import com.swd.ljdw.api.pojo.location.mileage.*;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.api.pojo.location.position.RemoteHistoryTraceReq;
import com.swd.ljdw.api.pojo.location.position.RemoteTaskDto;
import com.swd.ljdw.api.pojo.location.statistics.RemoteStopDetailDto;
import com.swd.ljdw.api.pojo.location.statistics.RemoteStopDetailVo;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.ResponseCode;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.convertor.openapi.OpenApiPositionConvertor;
import com.swd.ljdw.general.entity.openapi.dto.OpenApiPositionHistoryDto;
import com.swd.ljdw.general.entity.openapi.vo.OpenApiMileageDayStaVo;
import com.swd.ljdw.general.entity.openapi.vo.OpenApiPositionVo;
import com.swd.ljdw.general.feign.PositionService;
import com.swd.ljdw.general.service.openapi.OpenApiPositionService;
import feign.Response;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * @Description OpenApiPositionServiceImpl
 * @Author wangyi
 * @Date 2025-02-14
 */
@Service
@Slf4j
public class OpenApiPositionServiceImpl implements OpenApiPositionService {
    
    @Autowired
    private RemotePositionService remotePositionService;
    
    @Autowired
    private PositionService positionService;

    @Autowired
    private RemotePositionProxyService remotePositionProxyService;
    
    @Autowired
    private RemoteCarService carService;


    @Override
    public JsonResult<List<OpenApiPositionVo>> queryHistory(HttpServletRequest request, OpenApiPositionHistoryDto positionHistoryDto) {
        Integer mapType = positionHistoryDto.getMapType();
        String mapTypeStr = request.getParameter("mapType");
        if(mapType == null && CharSequenceUtil.isNotBlank(mapTypeStr)){
            mapType = Integer.valueOf(mapTypeStr);
        }
        positionHistoryDto.setMapType(mapType);
        JsonResult<List<PositionDto>> result = remotePositionService.queryHistoryFeign(OpenApiPositionConvertor.INSTANCE.openApiToPositionHistoryDto(positionHistoryDto));
        if (result.getRet().equals(ResponseCode.FAIL)) {
            throw new BaseException(result.getTransCode(), result.getCode(), result.getMsg(), result.getErrData());
        }
        return JsonResponseUtil.succ(OpenApiPositionConvertor.INSTANCE.positionToOpenApiVo(result.getData()), result.getTotal());
    }
    
    @Override
    public JsonResult<List<OpenApiMileageDayStaVo>> mileageStaByDay(Long carId, String imei, String startTime, String endTime, Integer timeZone) {
        JsonResult<List<MileageDaySta>> result = remotePositionService.mileageStaByDayFeign(new RemoteMileageStaByDayDto(carId, startTime, endTime, timeZone));
        if (result.getRet().equals(ResponseCode.FAIL)) {
            throw new BaseException(result.getTransCode(), result.getCode(), result.getMsg(), result.getErrData());
        }
        return JsonResponseUtil.succ(OpenApiPositionConvertor.INSTANCE.mileageToOpenApiVo(result.getData()), result.getTotal());
    }
    
    @Override
    public void queryHistoryExport(RemoteHistoryTraceReq historyTraceReq, HttpServletResponse response) {
        try {
            Response responseFeign = remotePositionProxyService.queryHistoryExportFeign(historyTraceReq);
            response.setContentType(responseFeign.headers().get("Content-Type").stream().findFirst().orElse("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            response.setHeader("Content-Disposition", responseFeign.headers().get("Content-Disposition").stream().findFirst().orElse("attachment;filename="
                    + new String(DateTimeUtil.getNowTimeYMD().getBytes(StandardCharsets.UTF_8), "ISO8859-1") + ".xlsx"));
            // response.setHeader("Content-Length", String.valueOf(responseFeign.body().length()));
            try (InputStream inputStream = responseFeign.body().asInputStream();
                 OutputStream outputStream = response.getOutputStream()) {
                
                // 将 Feign 返回的文件流写入 HttpServletResponse
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
                outputStream.flush();
                
            } catch (Exception e) {
                e.printStackTrace();
            }
        } catch (Exception e) {
            log.error("导出失败", e);
        }
    }
    
    @Override
    public JsonResult<List<DistanceStaResDto>> distanceSta(DistanceStaReqDto distanceStaDto) {
        JsonResult<List<DistanceStaResDto>> result = remotePositionService.distanceStaFeign(distanceStaDto);
        if (result.getRet().equals(ResponseCode.FAIL)) {
            throw new BaseException(result.getTransCode(), result.getCode(), result.getMsg(), result.getErrData());
        }
        return result;
    }

    @Override
    public void queryHistoryExportV2(TokenUser userDtoToken, RemoteHistoryTraceReq historyTraceReq, HttpServletResponse response) {
        //校验
        Assert.notNull(historyTraceReq.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(historyTraceReq.getStartTime(), DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(historyTraceReq.getEndTime(), DetailedErrorType.PARAM_IS_NULL);
        RemoteCarResDto car = carService.getByCarIdFeign(historyTraceReq.getCarId()).getData();
        if (car == null) {
            throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST);
        }
        historyTraceReq.setImei(car.getImei());
        historyTraceReq.setMachineName(car.getMachineName());
        Long diffDays = DateTimeUtil.diffDays(historyTraceReq.getEndTime(), historyTraceReq.getStartTime());
        if (diffDays < 0 || diffDays > 7) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        RemoteTaskDto taskDto = new RemoteTaskDto();
        taskDto.setBusinessType(3);
        taskDto.setExportType(1);
        taskDto.setTargetUserId(userDtoToken.getUserId());
        taskDto.setUserId(userDtoToken.getUserId());
        taskDto.setUserName(userDtoToken.getUserName());
        taskDto.setSubflag(Boolean.TRUE);

        Map<String, Object> baseParams = JSON.parseObject(JSONUtil.toJsonStr(historyTraceReq), Map.class);
        baseParams.remove("user");
        baseParams.remove("token");
        taskDto.setBaseParams(JSONUtil.toJsonStr(baseParams));
        taskDto.setUserToken(userDtoToken);
        //国内定制用户采用异步下载方式
        JsonResult<Boolean> booleanJsonResult = remotePositionService.exportNeedAddress(userDtoToken);
        if (booleanJsonResult != null && Boolean.TRUE.equals(booleanJsonResult.getData())) {
            remotePositionService.handleTask(taskDto);
        } else {
            positionService.queryHistoryExport(historyTraceReq, userDtoToken, response);
        }
    }

    @Override
    public JsonResult<List<PositionDto>> getOverSpeedForApi(Long carId, String startTime, String endTime, Integer rowCount, Integer pageNO, Integer mapType) {
        return remotePositionService.getOverSpeedForApi(carId, startTime, endTime, rowCount, pageNO, mapType);
    }

    @Override
    public JsonResult<MileageData> mileageStaDataForApi(Long carId, String startTime, String endTime) {
        return remotePositionService.mileageStaDataForApi(carId, startTime, endTime);
    }
    
    @Override
    public JsonResult<List<StopDetail>> getStopDetail(Long carId, String startTime, String endTime, Boolean acc, Integer rowCount, Integer pageNO, Integer stopInterval, Integer mapType) {
        JsonResult<List<RemoteStopDetailVo>> result = remotePositionService.getStopDetailFeign(new RemoteStopDetailDto(carId, startTime, endTime, acc, rowCount, pageNO, stopInterval, mapType));
        if (result == null) {
            return JsonResponseUtil.succ(Collections.emptyList(), 0);
        }
        if (result.getRet().equals(ResponseCode.FAIL)) {
            throw new BaseException(result.getTransCode(), result.getCode(), result.getMsg(), result.getErrData());
        }
        List<StopDetail> stopDetails = Optional.ofNullable(result.getData())
                .map(OpenApiPositionConvertor.INSTANCE::remoteStopDetailToOpenApiVo)
                .orElse(Collections.emptyList());
        return JsonResponseUtil.succ(stopDetails, result.getTotal());
    }
    
    @Override
    public void getStopDetailExport(Long carId, String startTime, String endTime, Boolean acc, HttpServletResponse response, Integer stopInterval, Integer mapType, TokenUser user) {
        JsonResult<ExportResult> result = remotePositionService.getStopDetailExportFeign(carId, startTime, endTime, acc, stopInterval, mapType, user);
        ExportResult openApiExportResult = Optional.ofNullable(result)
                .map(JsonResult::getData)
                .orElse(null);
        Assert.notNull(openApiExportResult, ErrorTranslateCode.EXPORT_FAIL);
        ExportExcelUtils.exportExcelByList(response, openApiExportResult.getTableHeaders(), DateTimeUtil.getNowTimeyyyyMMdd(), openApiExportResult.getResult());
    }
    
    @Override
    public JsonResult<RemoteMileageStaDto> mileageSta(Long carId, String imei) {
        if (Objects.isNull(carId) && StringUtils.isBlank(imei)){
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        if (Objects.nonNull(carId)){
            RemoteCarResDto data = carService.getByCarIdFeign(carId).getData();
            if (Objects.isNull(data)){
                throw new BaseException(ErrorTranslateCode.CAR_NO_EXIST);
            }
            imei = data.getImei();
        }
        return remotePositionService.mileageStaFeign(carId, imei);
    }
    
    @Override
    public JsonResult<List<StatusStaOverview>> getStaOverview(Long userId, String startTime, String endTime, Integer rowCount, Integer pageNO, Integer groupId) {
        JsonResult<List<StatusStaOverview>> result = remotePositionService.getStaOverviewFeign(userId, startTime, endTime, rowCount, pageNO, groupId);
        if (result == null) {
            return JsonResponseUtil.succ(Collections.emptyList(), 0);
        }
        if (result.getRet().equals(ResponseCode.FAIL)) {
            throw new BaseException(result.getTransCode(), result.getCode(), result.getMsg(), result.getErrData());
        }
        List<StatusStaOverview> statusStaOverview = Optional.ofNullable(result.getData())
                .orElse(Collections.emptyList());
        return JsonResponseUtil.succ(statusStaOverview, result.getTotal());
    }

    @Override
    public void getStaOverviewExport(String token, Long userId, Long groupId, String startTime, String endTime, HttpServletResponse response) {
        JsonResult<RemoteExportResListDto> result = remotePositionService.getStaOverviewExportFeign(userId, groupId, startTime, endTime);
        if (Objects.isNull(result) || JsonResponseUtil.isFail(result.getRet()) || Objects.isNull(result.getData())){
            return;
        }
        ExportExcelUtils.exportExcelByList(response,result.getData().getTableHeads(), DateTimeUtil.getNowTimeyyyyMMdd(), result.getData().getResult());
    }

    @Override
    public void mileageStaByDayExport(String token, Long carId, String startTime, String endTime, HttpServletResponse response) {
        JsonResult<RemoteExportResListDto> result = remotePositionService.mileageStaByDayExportFeign(token, carId, startTime, endTime);
        if (Objects.isNull(result) || JsonResponseUtil.isFail(result.getRet()) || Objects.isNull(result.getData())){
            return;
        }
        ExportExcelUtils.exportExcelByList(response,result.getData().getTableHeads(), DateTimeUtil.getNowTimeyyyyMMdd(), result.getData().getResult());
    }

    @Override
    public JsonResult<List<Position>> getOverSpeedDetail(String token, Long carId, String startTime, String endTime, Integer rowCount, Integer pageNO, Integer mapType) {
        return remotePositionService.getOverSpeedDetailFeign(token, carId, startTime, endTime, rowCount, pageNO, mapType);
    }

    @Override
    public void getOverSpeedDetailExport(String token, Long carId, String startTime, String endTime, Integer mapType, HttpServletResponse response) {
        JsonResult<RemoteExportResListDto> result = remotePositionService.getOverSpeedDetailExportFeign(token, carId, startTime, endTime, mapType);
        if (Objects.isNull(result) || JsonResponseUtil.isFail(result.getRet()) || Objects.isNull(result.getData())){
            return;
        }
        ExportExcelUtils.exportExcelByList(response,result.getData().getTableHeads(), DateTimeUtil.getNowTimeyyyyMMdd(), result.getData().getResult());
    }

    @Override
    public void distanceStaExport(String token, Long carId, String startTime, String endTime, Long intervalTime, Integer mileage, Integer driveTime, HttpServletResponse response) {
        JsonResult<RemoteExportResListDto> result = remotePositionService.distanceStaExportFeign(carId, startTime, endTime, intervalTime, mileage, driveTime);
        if (Objects.isNull(result) || JsonResponseUtil.isFail(result.getRet()) || Objects.isNull(result.getData())){
            return;
        }
        ExportExcelUtils.exportExcelByList(response,result.getData().getTableHeads(), DateTimeUtil.getNowTimeyyyyMMdd(), result.getData().getResult());
    }
}
