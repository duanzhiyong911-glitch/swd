package com.swd.ljdw.general.service.handler;

import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.PlatformConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.entity.pojo.CarPowerStatisticsVo;
import com.swd.ljdw.general.entity.pojo.ExportTask;
import com.swd.ljdw.general.entity.pojo.ExportTaskCar;
import com.swd.ljdw.general.feign.CarPowerStatisticsService;
import com.swd.ljdw.general.service.ExcelHeaderBuilderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * @Description 导出处理类-充电统计
 * @Author ZCone
 * @Since 2023/7/10 11:10
 */
@Component
public class ChargingStaExportHandler implements ExportHandler {

    @Autowired
    private CarPowerStatisticsService carPowerStatisticsService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;

    @Override
    public int handleExportType() {
        return ExportTaskConstant.ExportType.CHARGING_STA;
    }

    @Override
    public ExportHandleResult handleExportTableHeadersAndData(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user, List<ExportTaskCar> exportTaskCarList) {
        ExportHandleResult exportHandleResult = new ExportHandleResult();
        // 处理筛选时间
        String startTime = DateTimeUtil.DateTimeToString(exportTask.getExportStartTime());
        String endTime = DateTimeUtil.DateTimeToString(exportTask.getExportEndTime());
        exportHandleResult.setTableHeaders(excelHeaderBuilderService.getCarChargingStaTableHeaders(user, startTime, endTime, exportTask));
        exportHandleResult.setDataList(handleExportData(exportTask, user, exportTaskCarList));
        return exportHandleResult;
    }

    private List<List<String>> handleExportData(ExportTask exportTask, TokenUser user, List<ExportTaskCar> exportTaskCarList) {
        String startTime = DateTimeUtil.dateTimeToString(exportTask.getExportStartTime());
        String endTime = DateTimeUtil.dateTimeToString(exportTask.getExportEndTime());
        List<CarPowerStatisticsVo> carPowerStatisticsVos = new ArrayList<>();
        exportTaskCarList.forEach(item -> {
            Long carId = item.getCarId();
            List<CarPowerStatisticsVo> carPower = carPowerStatisticsService.getCarPowerStatisticsByImei(carId, startTime, endTime, MapConstant.MAP_BAIDU);
            carPowerStatisticsVos.addAll(carPower);
        });

        List<List<String>> result = new ArrayList<>();
        String lang = user.getLang().toUpperCase();
        List<String> items;
        int xh = 1;
        for (CarPowerStatisticsVo vo : carPowerStatisticsVos) {
            String imei = vo.getImei();
            items = new ArrayList<>();
            items.add(String.valueOf(xh++));
            items.add(vo.getMachineName());
            items.add(imei);
            items.add(DateTimeUtil.convertUtc0ToLocalTime(DateTimeUtil.dateTimeToString(vo.getChargingStartTime()), user.getTimeZone(), user.getTimeScale()));
            items.add(String.valueOf(vo.getStartPowerPercent()));
            items.add(DateTimeUtil.convertUtc0ToLocalTime(DateTimeUtil.dateTimeToString(vo.getChargingEndTime()), user.getTimeZone(), user.getTimeScale()));
            items.add(String.valueOf(vo.getEndPowerPercent()));
            items.add(String.valueOf(vo.getAccumPowerPercent()));
            items.add(String.valueOf(vo.getAccumChargingTime()));
            String lonLat = PlatformConstant.foreignURL + vo.getLat() + "," + vo.getLon();
            //国内
            if (lang.contains("CN")) {
                lonLat = PlatformConstant.interiorURL + PlatformConstant.latStr + vo.getLat() + "&" + PlatformConstant.lngStr + vo.getLon();
            }
            items.add(lonLat);
            result.add(items);
        }
        return result;
    }

}
