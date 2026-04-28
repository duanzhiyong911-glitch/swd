package com.swd.ljdw.general.service.openapi;

import com.swd.ljdw.api.pojo.device.AccGroupByCarSta;
import com.swd.ljdw.api.pojo.device.AccHistoryDto;
import com.swd.ljdw.commons.result.JsonResult;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @Description OpenApiCarService
 * @Author wangyi
 * @Date 2025-02-14
 */
public interface OpenApiAccStaService {

    JsonResult<List<AccGroupByCarSta>> queryGroupByCar(String token, Long userId, String startTime, String endTime, Integer rowCount, Integer pageNO);

    void queryGroupByCarExport(String token, Long userId, String startTime, String endTime, HttpServletResponse response);

    JsonResult<List<AccHistoryDto>> queryDetail(String token, Long carId, String startTime, String endTime, Integer state, Integer rowCount, Integer pageNO, Integer mapType);

    void queryDetailExport(String token, Long carId, String startTime, String endTime, Integer state, HttpServletResponse response);
}
