package com.swd.ljdw.general.service.handler;

import com.swd.ljdw.commons.constant.FunctionBuzTypeConstant;
import com.swd.ljdw.commons.constant.PlatformConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.entity.pojo.CarSta;
import com.swd.ljdw.general.entity.pojo.ExportTask;
import com.swd.ljdw.general.entity.pojo.ExportTaskCar;
import com.swd.ljdw.general.entity.pojo.MachineType;
import com.swd.ljdw.general.feign.CarService;
import com.swd.ljdw.general.feign.MachineTypeService;
import com.swd.ljdw.general.service.ExcelHeaderBuilderService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @Description 导出处理类-离线统计
 * @Author ZCone
 * @Since 2023/7/8 23:50
 */
@Component
public class OfflineStaExportHandler implements ExportHandler {

    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private CarService carService;
    @Autowired
    private MachineTypeService machineTypeService;

    @Override
    public int handleExportType() {
        return ExportTaskConstant.ExportType.OFFLINE_STA;
    }

    @Override
    public ExportHandleResult handleExportTableHeadersAndData(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user, List<ExportTaskCar> exportTaskCarList) {
        ExportHandleResult exportHandleResult = new ExportHandleResult();
        exportHandleResult.setTableHeaders(excelHeaderBuilderService.getOfflineStaTableHeaders(user, exportTask));
        exportHandleResult.setDataList(handleExportData(exportTask, user, exportTaskCarList));
        return exportHandleResult;
    }

    private List<List<String>> handleExportData(ExportTask exportTask, TokenUser user, List<ExportTaskCar> exportTaskCarList) {
        // 解析额外参数
        Map<String, String> paramMap = ExportTaskConstant.parseParamValue(exportTask.getParameterValue());
        String offlineStartTimeString = paramMap.get(ExportTaskConstant.ParameterValue.OFFLINE_START_TIME);
        Integer startTime = parseTime(offlineStartTimeString);
        String offlineEndTimeString = paramMap.get(ExportTaskConstant.ParameterValue.OFFLINE_END_TIME);
        Integer endTime = parseTime(offlineEndTimeString);

        List<List<String>> result = new ArrayList<>();
        int i = 1;
        for (ExportTaskCar exportTaskCarDto : exportTaskCarList) {
            Long carId = exportTaskCarDto.getCarId();
            CarSta carSta = carService.queryOfflineCarSingle(carId, startTime, endTime);
            String lang = user.getLang().toUpperCase();

            Map<Integer, MachineType> machineTypeMap = new HashMap<>();
            List<MachineType> machineTypes = machineTypeService.getAllByBuzType(FunctionBuzTypeConstant.toB);
            for (MachineType machineType : machineTypes) {
                machineTypeMap.put(machineType.getMachineTypeId(), machineType);
            }

            if (Objects.nonNull(carSta)) {
                MachineType mc = machineTypeMap.get(carSta.getMachineType());
                List<String> items = new ArrayList<>();
                items.add(String.valueOf(i++));
                items.add(carSta.getMachineName());
                items.add(carSta.getName());
                items.add(carSta.getImei());
                items.add(carSta.getSimNO() == null ? "-" : carSta.getSimNO());
                items.add(mc == null ? "" : mc.getMachineTypeName());
//                items.add(carSta.getPlatformTime());
//                items.add(carSta.getServiceTime());
                items.add(DateTimeUtil.convertUtc0ToLocalTime(carSta.getPlatformTime(),user.getTimeZone(),user.getTimeScale()));
                items.add(DateTimeUtil.convertUtc0ToLocalTime(carSta.getServiceTime(),user.getTimeZone(),user.getTimeScale()));
                items.add(DateTimeUtil.convertUtc0ToLocalTime(carSta.getPointDt(),user.getTimeZone(),user.getTimeScale()));
                items.add(DateTimeUtil.convertUtc0ToLocalTime(carSta.getDataDt(),user.getTimeZone(),user.getTimeScale()));
                items.add(DateTimeUtil.getDistanceTimes(carSta.getDataDt(), DateTimeUtil.getUTCNowTime(), lang));
                String place= PlatformConstant.foreignURL+ carSta.getLat()+","+ carSta.getLon();
                if (lang.contains("CN")) { //国内
                    place = PlatformConstant.interiorURL+PlatformConstant.latStr+ carSta.getLat()+"&"+PlatformConstant.lngStr+ carSta.getLon();
                }
                items.add(place);
                result.add(items);
            }
        }

        return result;
    }

    /**
     * 去除小数
     */
    private Integer parseTime(String timeString) {
        if (StringUtils.isBlank(timeString)) {
            return null;
        }
        if (timeString.contains(".")) {
            timeString = timeString.substring(0, timeString.indexOf("."));
        }
        return Integer.parseInt(timeString);
    }

}