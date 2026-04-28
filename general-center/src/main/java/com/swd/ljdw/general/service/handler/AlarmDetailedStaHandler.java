package com.swd.ljdw.general.service.handler;

import com.swd.ljdw.commons.constant.MileageConstant;
import com.swd.ljdw.commons.constant.PlatformConstant;
import com.swd.ljdw.commons.pojo.SpeedConvertDTO;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.MileageUtil;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.entity.dto.mid.CarDto;
import com.swd.ljdw.general.entity.pojo.ExportTask;
import com.swd.ljdw.general.entity.pojo.ExportTaskCar;
import com.swd.ljdw.general.entity.pojo.MachineAlarm;
import com.swd.ljdw.general.feign.CarService;
import com.swd.ljdw.general.feign.MachineAlarmService;
import com.swd.ljdw.general.service.ExcelHeaderBuilderService;
import com.swd.ljdw.general.service.LanguageTransService;
import com.swd.ljdw.general.service.MileageConvertService;
import com.swd.ljdw.general.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

/**
 * @Description 导出处理类-报警详单
 * @Author ch
 * @Since 2023/7/8 14:17
 */
@Component
public class AlarmDetailedStaHandler implements ExportHandler {
    @Autowired
    private CarService carService;
    @Autowired
    private MachineAlarmService machineAlarmService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private MileageConvertService mileageConvertService;

    @Override
    public int handleExportType() {
        return ExportTaskConstant.ExportType.ALARM_DETAIL;
    }

    @Override
    public ExportHandleResult handleExportTableHeadersAndData(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user, List<ExportTaskCar> exportTaskCarList) {
        String lang = user.getLang();
        Integer timeZone = user.getTimeZone();
        // 处理筛选时间
        String exportStartTimeStr = DateTimeUtil.dateTimeToString(exportTask.getExportStartTime());
        String exportEndTimeStr = DateTimeUtil.dateTimeToString(exportTask.getExportEndTime());

        ExportHandleResult exportHandleResult = new ExportHandleResult();

        Long carId = exportTaskCar.getCarId();
        CarDto car = carService.getByCarId(carId);

        List<Integer> alarmTypesArray = null;

        // 解析额外参数
        Map<String, String> paramMap = ExportTaskConstant.parseParamValue(exportTask.getParameterValue());
        String alarmTypes = paramMap.get(ExportTaskConstant.ParameterValue.ALARM_TYPE);


        if (alarmTypes != null) {
            alarmTypesArray = StringUtil.getIntegerList(alarmTypes);
        }

        List<MachineAlarm> machineAlarms = machineAlarmService.queryDetail(Collections.singletonList(carId), alarmTypesArray, exportStartTimeStr, exportEndTimeStr);

        // 根据用户里程设置获取速度单位 公里每小时km/h 或 英里每小时mph
        String speedUnit = mileageConvertService.getSpeedUnit(user.getUserId());

        // 处理表头
        String alarmStaTableHeaders = excelHeaderBuilderService.getAlarmStaDetailTableHeaders(user, car, exportStartTimeStr, exportEndTimeStr, machineAlarms, speedUnit, exportTask);
        exportHandleResult.setTableHeaders(alarmStaTableHeaders);
        // 处理数据
        List<List<String>> resList = handleExportData(user, machineAlarms, speedUnit);
        exportHandleResult.setDataList(resList);

        return exportHandleResult;
    }

    private List<List<String>> handleExportData(TokenUser user, List<MachineAlarm> machineAlarms, String speedUnit) {
        Integer timeZone = user.getTimeZone();
        String lang = user.getLang().toUpperCase();
        String timeScale = user.getTimeScale();
        String mileageUnit = user.getMileageUnit();
        List<List<String>> result = new ArrayList<>();
        
        int xh = 1;
        for (MachineAlarm machineAlarm : machineAlarms) {
            List<String> list = new ArrayList<>();
            list.add(String.valueOf(xh++));
            list.add(DateTimeUtil.convertUtc0ToLocalTime(machineAlarm.getAlarmTime(), timeZone, timeScale));
            list.add(languageTransService.transAlarmType(machineAlarm.getAlarmType(), lang));
            list.add(DateTimeUtil.convertUtc0ToLocalTime(machineAlarm.getPointTime(), timeZone, timeScale));

            String speed = machineAlarm.getSpeed().toString();
            if (!speedUnit.equals(MileageConstant.KILOMETER_PER_HOUR)) {
                SpeedConvertDTO speedConvertDTO = mileageConvertService.kmh2Mph(new BigDecimal(machineAlarm.getSpeed()));
                speed = speedConvertDTO.getSpeed().toString();
            }
            list.add(speed);

            String location = PlatformConstant.foreignURL + machineAlarm.getLat() + "," + machineAlarm.getLon();
            // 国内
            if (lang.contains("CN")) {
                location = PlatformConstant.interiorURL + PlatformConstant.latStr + machineAlarm.getLat() + "&" + PlatformConstant.lngStr + machineAlarm.getLon();
            }
            list.add(location);

            result.add(list);
        }
        return result;
    }


}
