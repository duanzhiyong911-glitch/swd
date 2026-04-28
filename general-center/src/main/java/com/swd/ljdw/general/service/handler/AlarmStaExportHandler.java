package com.swd.ljdw.general.service.handler;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ExportTaskTimeHandleUtil;
import com.swd.ljdw.general.constant.CarAlarmMessageConstant;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.entity.dto.mid.CarDto;
import com.swd.ljdw.general.entity.pojo.*;
import com.swd.ljdw.general.entity.pojo.handler.AlarmStaExportDto;
import com.swd.ljdw.general.feign.CarService;
import com.swd.ljdw.general.feign.MachineAlarmService;
import com.swd.ljdw.general.service.ExcelHeaderBuilderService;
import com.swd.ljdw.general.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @Description 导出处理类-报警统计
 * @Author ch
 * @Since 2023/7/8 14:17
 */
@Component
public class AlarmStaExportHandler implements ExportHandler {

    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;

    @Autowired
    private MachineAlarmService machineAlarmService;

    @Autowired
    private CarService carService;

    @Override
    public int handleExportType() {
        return ExportTaskConstant.ExportType.ALARM_STA;
    }

    @Override
    public ExportHandleResult handleExportTableHeadersAndData(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user, List<ExportTaskCar> exportTaskCarList) {
        ExportHandleResult exportHandleResult = new ExportHandleResult();
        // 解析额外参数
        Map<String, String> paramMap = ExportTaskConstant.parseParamValue(exportTask.getParameterValue());
        String alarmTypes = paramMap.get(ExportTaskConstant.ParameterValue.ALARM_TYPE);
        CarDto car = carService.getByCarId(exportTaskCar.getCarId());
        AlarmStaExportDto alarmStaExportDto = handleExportDataV2(exportTask, alarmTypes, user, car);
        exportHandleResult.setTableHeaders(excelHeaderBuilderService.getAlarmStaTableHeaders(user, alarmTypes,exportTask,car,alarmStaExportDto.getCount()));
        exportHandleResult.setDataList(alarmStaExportDto.getResult());
        return exportHandleResult;
    }

    private AlarmStaExportDto handleExportDataV2(ExportTask exportTask, String alarmTypes, TokenUser user, CarDto car) {

        AlarmStaExportDto alarmStaExportDto = new AlarmStaExportDto();
        int i = 0;
        List<CarDto> cars = new ArrayList<>();
        cars.add(car);

        String startHour = DateTimeUtil.formatDate2String(exportTask.getExportStartTime(), DateTimeUtil.HMS_FORMAT);

        // 处理筛选时间
        ExportTaskTimeHandleUtil.TimeRangeResult timeRangeResult = null;
        if (exportTask.getExportMethod() == 1) {
            timeRangeResult = ExportTaskTimeHandleUtil.utcDateToLocalTime(exportTask.getExportStartTime(), exportTask.getExportEndTime(), user.getTimeZone());
        } else {
            try {
                timeRangeResult = ExportTaskTimeHandleUtil.utcConfigToLocalTime(exportTask.getExportTimeSpan(), user.getTimeZone());
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }

        List<String> betweenDates = DateTimeUtil.getBetweenDates(timeRangeResult.getClientLocalStart(), timeRangeResult.getClientLocalEnd());

        List<List<String>> result = new ArrayList<>();
        int number  = 1;
        String newStartDate = timeRangeResult.getUtcStart();
        for (String localDate : betweenDates){
            String newEndDate = DateTimeUtil.addDays(newStartDate,1);
            // 获取数据
            List<AlarmGroupByCar> alarmGroupByCars = machineAlarmService.queryGroupByCar(null, cars, car.getCarId(), newStartDate, newEndDate);
            //startDate只有年月日，加上时分秒转换
            newStartDate = newEndDate;

            // 获取数据
            //数据使用UTC进行查询
//            List<AlarmGroupByCar> alarmGroupByCars = machineAlarmService.queryGroupByCar(null, cars, car.getCarId(), );
            String[] types = alarmTypes.split(",");
            if (StringUtil.isNotBlank(alarmTypes)) {
                for (AlarmGroupByCar alarmGroupByCar : alarmGroupByCars) {
                    Map<Integer, String> alarmMap = CarAlarmMessageConstant.getAlarmMap(alarmGroupByCar);
                    List<String> contentList = new ArrayList<>(types.length + 1);
                    contentList.add(String.valueOf(number));
                    contentList.add(localDate);
                    for (String type : types) {
                        String count = alarmMap.get(Integer.parseInt(type));
                        contentList.add(count == null ? "0" : count);
                        if (StringUtil.isNotBlank(count)){
                            i = i + Integer.valueOf(count);
                        }
                    }
                    result.add(contentList);
                }
            }
            number++;
        }

        alarmStaExportDto.setResult(result);
        alarmStaExportDto.setCount(i);

        return alarmStaExportDto;
    }

    private List<List<String>> handleExportData(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user) {

        Long carId = exportTaskCar.getCarId();
        // 处理筛选时间
        String exportStartTimeStr = DateTimeUtil.dateTimeToString(exportTask.getExportStartTime());
        String exportEndTimeStr = DateTimeUtil.dateTimeToString(exportTask.getExportEndTime());

        // 查询数据
        List<AlarmGroupByDay> alarmGroupByDays = machineAlarmService.queryGroupByDay(carId, exportStartTimeStr, exportEndTimeStr, user.getTimeZone());

        // 处理结果
        List<List<String>> result = new ArrayList<>();
        for (AlarmGroupByDay alarmGroupByDay : alarmGroupByDays) {
            List<String> list = new ArrayList<>();
            Map<Integer, String> alarmMap = CarAlarmMessageConstant.getAlarmMap(alarmGroupByDay);
            list.add(alarmGroupByDay.getDay());
            list.add(alarmMap.get(1) == null ? "0" : alarmMap.get(1));
            list.add(alarmMap.get(2) == null ? "0" : alarmMap.get(2));
            list.add(alarmMap.get(3) == null ? "0" : alarmMap.get(3));
            list.add(alarmMap.get(4) == null ? "0" : alarmMap.get(4));
            list.add(alarmMap.get(5) == null ? "0" : alarmMap.get(5));
            list.add(alarmMap.get(27) == null ? "0" : alarmMap.get(27));
            list.add(alarmMap.get(7) == null ? "0" : alarmMap.get(7));
            result.add(list);
        }

        return result;
    }

}
