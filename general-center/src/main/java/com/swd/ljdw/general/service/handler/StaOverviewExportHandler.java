package com.swd.ljdw.general.service.handler;

import com.swd.ljdw.api.pojo.location.mileage.StatusStaOverview;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.MileageUtil;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.entity.dto.mid.CarDto;
import com.swd.ljdw.general.entity.pojo.ExportTask;
import com.swd.ljdw.general.entity.pojo.ExportTaskCar;
import com.swd.ljdw.general.entity.pojo.handler.StaOverviewHeaderDto;
import com.swd.ljdw.general.feign.CarService;
import com.swd.ljdw.general.feign.PositionService;
import com.swd.ljdw.general.service.ExcelHeaderBuilderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * @Description 导出处理类-运行总览
 * @Author ZCone
 * @Since 2023/7/7 20:56
 */
@Component
public class StaOverviewExportHandler implements ExportHandler {

    @Autowired
    private PositionService positionService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private CarService carService;

    @Override
    public int handleExportType() {
        return ExportTaskConstant.ExportType.STA_OVERVIEW;
    }

    @Override
    public ExportHandleResult handleExportTableHeadersAndData(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user, List<ExportTaskCar> exportTaskCarList) {
        String exportStartTime = DateTimeUtil.dateTimeToString(exportTask.getExportStartTime());
        String exportEndTime = DateTimeUtil.dateTimeToString(exportTask.getExportEndTime());
        long diffDays = DateTimeUtil.diffDays(exportEndTime, exportStartTime);

        List<List<String>> result = new ArrayList<>();

        int number = 1;
        double totalMileage = 0;
        int overSpeed = 0;
        int stopCount = 0;
        DecimalFormat df = new DecimalFormat("#.##");
        for (ExportTaskCar exportTaskCarDto : exportTaskCarList) {
            CarDto car = carService.getByCarId(exportTaskCarDto.getCarId());
            List<CarDto> cars = new ArrayList<>();
            cars.add(car);
            List<StatusStaOverview> statusStaOverviews = positionService.getStaOverviewData(user,cars, exportStartTime, exportEndTime, diffDays);
            List<String> items = new ArrayList<>();
            for (StatusStaOverview statusStaOverview : statusStaOverviews) {
                items.add(String.valueOf(number++));
                items.add(statusStaOverview.getMachineName());
                items.add(statusStaOverview.getBelongAccountName());
                double mileageKm = statusStaOverview.getMileage() / 1000D;
                items.add(MileageUtil.getMileageByPerfence(Double.toString(mileageKm), user.getMileageUnit()).getMileage2String());
                items.add(String.valueOf(statusStaOverview.getOverSpeedCount()));
                items.add(String.valueOf(statusStaOverview.getStopCount()));

                totalMileage = mileageKm + totalMileage;
                overSpeed = statusStaOverview.getOverSpeedCount() + overSpeed;
                stopCount = statusStaOverview.getStopCount() + stopCount;
                result.add(items);
            }
        }

        ExportHandleResult exportHandleResult = new ExportHandleResult();
        StaOverviewHeaderDto staOverviewHeaderDto = new StaOverviewHeaderDto();
        staOverviewHeaderDto.setDeviceCount(exportTaskCarList.size());
        staOverviewHeaderDto.setTotalMileage(df.format(totalMileage));

        staOverviewHeaderDto.setOverSpeed(overSpeed);
        staOverviewHeaderDto.setStopCount(stopCount);

        exportHandleResult.setTableHeaders(excelHeaderBuilderService.getStaOverviewTableHeaders(user, user.getMileageUnit(), exportTask, staOverviewHeaderDto));
        exportHandleResult.setDataList(result);
        return exportHandleResult;
    }

}