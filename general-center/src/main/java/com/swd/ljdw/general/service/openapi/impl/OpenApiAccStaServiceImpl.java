package com.swd.ljdw.general.service.openapi.impl;

import com.alibaba.nacos.common.utils.Objects;
import com.swd.ljdw.api.feign.device.RemoteAccStaService;
import com.swd.ljdw.api.pojo.RemoteExportResDto;
import com.swd.ljdw.api.pojo.RemoteExportResListDto;
import com.swd.ljdw.api.pojo.device.AccGroupByCarSta;
import com.swd.ljdw.api.pojo.device.AccHistoryDto;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.service.openapi.OpenApiAccStaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletResponse;
import java.util.List;


@Service
@Slf4j
@RequiredArgsConstructor
public class OpenApiAccStaServiceImpl implements OpenApiAccStaService {

    private final RemoteAccStaService remoteAccStaService;


    @Override
    public JsonResult<List<AccGroupByCarSta>> queryGroupByCar(String token, Long userId, String startTime, String endTime, Integer rowCount, Integer pageNO) {
        return remoteAccStaService.queryGroupByCarFeign(userId, startTime, endTime, rowCount, pageNO);
    }

    @Override
    public void queryGroupByCarExport(String token, Long userId, String startTime, String endTime, HttpServletResponse response) {
        JsonResult<RemoteExportResDto> result = remoteAccStaService.queryGroupByCarExportFeign(userId, startTime, endTime);
        if (Objects.isNull(result) || JsonResponseUtil.isFail(result.getRet()) || Objects.isNull(result.getData())){
            return;
        }
        ExportExcelUtils.exportExcel(response, DateTimeUtil.getNowTimeyyyyMMdd(), result.getData().getResult());
    }

    @Override
    public JsonResult<List<AccHistoryDto>> queryDetail(String token, Long carId, String startTime, String endTime, Integer state, Integer rowCount, Integer pageNO, Integer mapType) {
        return remoteAccStaService.queryDetailFeign(carId, startTime, endTime, state, rowCount, pageNO, mapType);
    }

    @Override
    public void queryDetailExport(String token, Long carId, String startTime, String endTime, Integer state, HttpServletResponse response) {
        JsonResult<RemoteExportResListDto> result = remoteAccStaService.queryDetailExportFeign(carId, startTime, endTime, state);
        if (Objects.isNull(result) || JsonResponseUtil.isFail(result.getRet()) || Objects.isNull(result.getData())){
            return;
        }
        ExportExcelUtils.exportExcelByList(response,result.getData().getTableHeads(), DateTimeUtil.getNowTimeyyyyMMdd(), result.getData().getResult());
    }
}
