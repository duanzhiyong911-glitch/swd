package com.swd.ljdw.general.service.handler;

import cn.hutool.core.util.StrUtil;
import com.swd.ljdw.api.pojo.location.business.StopDetail;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.PlatformConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.entity.dto.mid.CarDto;
import com.swd.ljdw.general.entity.pojo.ExportTask;
import com.swd.ljdw.general.entity.pojo.ExportTaskCar;
import com.swd.ljdw.general.feign.CarService;
import com.swd.ljdw.general.feign.PositionService;
import com.swd.ljdw.general.service.ExcelHeaderBuilderService;
import com.swd.ljdw.general.service.LanguageTransService;
import com.swd.ljdw.general.util.PositionUtil;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @Description 导出处理类-停留详单
 * @Author ZCone
 * @Since 2023/7/8 15:32
 */
@Component
public class StopDetailExportHandler implements ExportHandler {

    @Autowired
    private PositionService positionService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private CarService carService;
    @Autowired
    private LanguageTransService languageTransService;

    @Override
    public int handleExportType() {
        return ExportTaskConstant.ExportType.STOP_DETAIL;
    }

    @Override
    public ExportHandleResult handleExportTableHeadersAndData(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user, List<ExportTaskCar> exportTaskCarList) {
        String startTime = DateTimeUtil.dateTimeToString(exportTask.getExportStartTime());
        String endTime = DateTimeUtil.dateTimeToString(exportTask.getExportEndTime());
        Long carId = exportTaskCar.getCarId();
        CarDto car = carService.getByCarId(carId);
        // 解析额外参数
        Map<String, String> paramMap = ExportTaskConstant.parseParamValue(exportTask.getParameterValue());
        String timeIntervalString = paramMap.get(ExportTaskConstant.ParameterValue.TIME_INTERVAL);
        Integer stopInterval = StrUtil.isNotBlank(timeIntervalString) ? Integer.parseInt(timeIntervalString) : null;
        String accString = paramMap.get(ExportTaskConstant.ParameterValue.ACC);
        Boolean acc = StrUtil.isNotBlank(accString) ?
                (Objects.equals(accString, "1") ? Boolean.TRUE : Boolean.FALSE)
                : null;

        ExportHandleResult exportHandleResult = new ExportHandleResult();
        List<List<String>> result = new ArrayList<>();

        List<StopDetail> stopDetails = positionService.getStopDetail(carId, startTime, endTime, acc, 1000, -1, stopInterval, MapConstant.MAP_BAIDU);
        if (CollectionUtils.isEmpty(stopDetails)) {
            exportHandleResult.setTableHeaders(excelHeaderBuilderService.getStopDetailTableHeaders(user, car, startTime, endTime, Collections.emptyList()));
            exportHandleResult.setDataList(result);
            return exportHandleResult;
        }
        // 导出标题,国际化
        String tableHeaders = excelHeaderBuilderService.getStopDetailTableHeaders(user, car, startTime, endTime, stopDetails);
        String lang = user.getLang().toUpperCase();

        List<String> items;
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        int xh = 1;
        for (StopDetail stopDetail : stopDetails) {
            items = new ArrayList<>();
            items.add(String.valueOf(xh++));
            items.add(DateTimeUtil.convertUtc0ToLocalTime(format, stopDetail.getStartTime(), user.getTimeZone()));
            items.add(DateTimeUtil.convertUtc0ToLocalTime(format, stopDetail.getEndTime(), user.getTimeZone()));
            items.add(languageTransService.getDateTimeString(stopDetail.getStopTime(), lang));
            if (lang.contains("CN")) {
                items.add(PlatformConstant.interiorURL + PlatformConstant.latStr + stopDetail.getLat() + "&" + PlatformConstant.lngStr + stopDetail.getLon());
            } else {
                items.add(PlatformConstant.foreignURL + stopDetail.getLat() + "," + stopDetail.getLon());
            }
            result.add(items);
        }
        exportHandleResult.setTableHeaders(tableHeaders);
        exportHandleResult.setDataList(result);
        return exportHandleResult;
    }

}
