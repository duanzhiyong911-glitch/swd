package com.swd.ljdw.general.service.handler;


import com.swd.ljdw.api.pojo.location.business.StopDetail;
import com.swd.ljdw.commons.constant.PlatformConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.config.IdlingFilterBuffer;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.entity.dto.mid.CarDto;
import com.swd.ljdw.general.entity.pojo.ExportTask;
import com.swd.ljdw.general.entity.pojo.ExportTaskCar;
import com.swd.ljdw.general.entity.pojo.Position;
import com.swd.ljdw.general.feign.CarService;
import com.swd.ljdw.general.feign.PositionService;
import com.swd.ljdw.general.service.ExcelHeaderBuilderService;
import com.swd.ljdw.general.service.LanguageTransService;
import com.swd.ljdw.general.util.DistanceStaUtil;
import com.swd.ljdw.general.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 *  导出处理类-低压报警
 */
@Component
public class LowVoltageAlarmExportHandler implements ExportHandler {

    @Autowired
    private PositionService positionService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private CarService carService;

    @Override
    public int handleExportType() {
        return ExportTaskConstant.ExportType.ALARM_LOW_VOLTAGE;
    }

    @Override
    public ExportHandleResult handleExportTableHeadersAndData(ExportTask exportTask, ExportTaskCar exportTaskCar,
                                                              TokenUser user, List<ExportTaskCar> exportTaskCarList) {
        String startTime = DateTimeUtil.DateTimeToString(exportTask.getExportStartTime());
        String endTime = DateTimeUtil.DateTimeToString(exportTask.getExportEndTime());
        Long carId = exportTaskCar.getCarId();
        // 解析额外参数
        Map<String, String> paramMap = ExportTaskConstant.parseParamValue(exportTask.getParameterValue());
        String intervalTimeString = paramMap.get(ExportTaskConstant.ParameterValue.TIME_INTERVAL);
        Integer stopTime = StringUtil.isNotBlank(intervalTimeString) ? Integer.parseInt(intervalTimeString) : 180;

        List<StopDetail> stopDetails = new ArrayList<>();
        
        CarDto car = carService.getByCarId(carId);
        String imei = car.getImei();
        List<Position> positions = positionService.getByImeiAndTime(imei, startTime, endTime, null);

        boolean isFilter = IdlingFilterBuffer.getInstance().containsKey(car.getUserId().toString());
        if (isFilter) {
            DistanceStaUtil.getIdlingDetailByPageFilter(positions, carId, stopTime, 1, 1000, stopDetails);
        } else {
            DistanceStaUtil.getIdlingDetailByPage(positions, carId, stopTime, 1, 1000, stopDetails);
        }
        // 导出标题,国际化
        String tableHeaders = excelHeaderBuilderService.getIdlingDetailTableHeaders(user, car, startTime, endTime, stopDetails,exportTask);
        List<List<String>> result = new ArrayList<>();
        String lang = user.getLang().toUpperCase();

        Integer timeZoneSecond = user.getTimeZone();
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        List<String> items;
        int xh = 1;
        for (StopDetail stopDetail : stopDetails) {
            items = new ArrayList<>();
            items.add(String.valueOf(xh++));
            items.add(DateTimeUtil.converUtC0ToLoaclTime(format, stopDetail.getStartTime(), timeZoneSecond));
            items.add(DateTimeUtil.converUtC0ToLoaclTime(format, stopDetail.getEndTime(), timeZoneSecond));
            items.add(languageTransService.getDateTimeString(stopDetail.getStopTime(), lang));
            //地理位置
            String address = "";
            if (Objects.nonNull(stopDetail.getLonc()) && Objects.nonNull(stopDetail.getLatc())) {
                address = PlatformConstant.foreignURL + stopDetail.getLatc() + "," + stopDetail.getLonc();
                if (lang.contains("CN")) {
                    address = PlatformConstant.interiorURL + PlatformConstant.latStr + stopDetail.getLatc() + "&" + PlatformConstant.lngStr + stopDetail.getLonc();
                }
            }
            items.add(address);
            result.add(items);
        }
        ExportHandleResult exportHandleResult = new ExportHandleResult();
        exportHandleResult.setTableHeaders(tableHeaders);
        exportHandleResult.setDataList(result);
        return exportHandleResult;
    }
}
