package com.swd.ljdw.general.service.handler;

import com.swd.ljdw.api.pojo.location.mileage.MileageDaySta;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.MileageUtil;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.entity.pojo.ExportTask;
import com.swd.ljdw.general.entity.pojo.ExportTaskCar;
import com.swd.ljdw.general.feign.PositionService;
import com.swd.ljdw.general.service.ExcelHeaderBuilderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * @Description 导出处理类-里程统计
 * @Author ZCone
 * @Since 2023/7/4 15:12
 */
@Component
public class MileageStaExportHandler implements ExportHandler {

    @Autowired
    private PositionService positionService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;

    @Override
    public int handleExportType() {
        return ExportTaskConstant.ExportType.MILEAGE_STA;
    }

    @Override
    public ExportHandleResult handleExportTableHeadersAndData(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user, List<ExportTaskCar> exportTaskCarList) {
        String exportStartTime = DateTimeUtil.dateTimeToString(exportTask.getExportStartTime());
        String exportEndTime = DateTimeUtil.dateTimeToString(exportTask.getExportEndTime());
        List<MileageDaySta> mileageDayStaList = positionService.mileageStaByDay(exportTaskCar.getCarId(), exportStartTime, exportEndTime, user.getTimeZone());
        List<List<String>> result = new ArrayList<>();
        DecimalFormat df = new DecimalFormat("#.##");
        DecimalFormat fuelDf = new DecimalFormat("#.##");
        for (MileageDaySta mileageDaySta : mileageDayStaList) {
            List<String> items = new ArrayList<>();
            items.add(mileageDaySta.getMachineName());
            items.add(mileageDaySta.getImei());
            items.add(mileageDaySta.getDay());
            double mileageKM = mileageDaySta.getMileage() / 1000D;
            items.add(MileageUtil.getMileageByPerfence(Double.toString(mileageKM), user.getMileageUnit()).getMileage2String());
            items.add(mileageDaySta.getOverSpeedCount() + "");
            items.add(mileageDaySta.getOverSpeedValue() + "");
            items.add(mileageDaySta.getStopCount() + "");
            String fuelConsume = "-";
            if (mileageDaySta.getFuelConsumptionSum() != null && mileageDaySta.getFuelConsumptionSum() >= 0) {
                fuelConsume = fuelDf.format(mileageDaySta.getFuelConsumptionSum());
            }
            items.add(fuelConsume);
            result.add(items);
        }
        ExportHandleResult exportHandleResult = new ExportHandleResult();
        exportHandleResult.setTableHeaders(excelHeaderBuilderService.getMileageStaTableHeaders(user, exportStartTime, exportEndTime));
        exportHandleResult.setDataList(result);
        return exportHandleResult;
    }

}
