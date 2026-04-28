package com.swd.ljdw.general.service.handler;

import cn.hutool.core.util.StrUtil;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.general.constant.CarAlarmMessageConstant;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.entity.dto.mid.CarDto;
import com.swd.ljdw.general.entity.pojo.AlarmGroupByCar;
import com.swd.ljdw.general.entity.pojo.ExportTask;
import com.swd.ljdw.general.entity.pojo.ExportTaskCar;
import com.swd.ljdw.general.feign.CarService;
import com.swd.ljdw.general.feign.MachineAlarmService;
import com.swd.ljdw.general.service.ExcelHeaderBuilderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @description 导出处理类-报警总览统计
 * @author ch
 * @since 2023/7/8 14:17
 */
@Component
public class AlarmOverviewStaExportHandler implements ExportHandler {
    @Autowired
    private MachineAlarmService machineAlarmService;
    @Autowired
    private CarService carService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;


    @Override
    public int handleExportType() {
        return ExportTaskConstant.ExportType.ALARM_OVERVIEW;
    }

    @Override
    public ExportHandleResult handleExportTableHeadersAndData(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user, List<ExportTaskCar> exportTaskCarList) {

        ExportHandleResult exportHandleResult = new ExportHandleResult();
        // 解析额外参数
        Map<String, String> paramMap = ExportTaskConstant.parseParamValue(exportTask.getParameterValue());
        String alarmTypes = paramMap.get(ExportTaskConstant.ParameterValue.ALARM_TYPE);
        String alarmOverviewTableHeaders = excelHeaderBuilderService.getAlarmOverviewTableHeaders(user, alarmTypes, exportTask, exportTaskCarList.size());
        exportHandleResult.setTableHeaders(alarmOverviewTableHeaders);
        exportHandleResult.setDataList(handleExportData(exportTask, alarmTypes, exportTaskCarList));
        return exportHandleResult;
    }


    public List<List<String>> handleExportData(ExportTask exportTask, String alarmTypes, List<ExportTaskCar> exportTaskCarList) {

        List<CarDto> cars = new ArrayList<>();

        //循环查出需要导出的设备
        for (ExportTaskCar exportTaskCar : exportTaskCarList){
            CarDto car = carService.getByCarId(exportTaskCar.getCarId());
            cars.add(car);
        }

        // 处理筛选时间
        String startTime = DateTimeUtil.dateTimeToString(exportTask.getExportStartTime());
        String endTime = DateTimeUtil.dateTimeToString(exportTask.getExportEndTime());
        // 获取数据
        List<AlarmGroupByCar> alarmGroupByCars = machineAlarmService.queryGroupByCar(null, cars, null, startTime, endTime);

        List<List<String>> result = new ArrayList<>();
        String[] types = alarmTypes.split(",");
        int i = 1;
        if (StrUtil.isNotBlank(alarmTypes)) {
            for (AlarmGroupByCar alarmGroupByCar : alarmGroupByCars) {
                Map<Integer, String> alarmMap = CarAlarmMessageConstant.getAlarmMap(alarmGroupByCar);
                List<String> contentList = new ArrayList<>(types.length + 1);
                contentList.add(String.valueOf(i++));
                contentList.add(alarmGroupByCar.getMachineName());
                for (String type : types) {
                    String count = alarmMap.get(Integer.parseInt(type));
                    contentList.add(count == null ? "0" : count);
                }
                result.add(contentList);
            }
        } else {//保留旧接口兼容
            for (AlarmGroupByCar alarmGroupByCar : alarmGroupByCars) {
                Map<Integer, String> alarmMap = CarAlarmMessageConstant.getAlarmMap(alarmGroupByCar);
                List<String> contentList = new ArrayList<>();
                contentList.add(alarmGroupByCar.getMachineName());
                contentList.add(alarmMap.get(1) == null ? "0" : alarmMap.get(1));
                contentList.add(alarmMap.get(2) == null ? "0" : alarmMap.get(2));
                contentList.add(alarmMap.get(3) == null ? "0" : alarmMap.get(3));
                contentList.add(alarmMap.get(4) == null ? "0" : alarmMap.get(4));
                contentList.add(alarmMap.get(5) == null ? "0" : alarmMap.get(5));
                contentList.add(alarmMap.get(6) == null ? "0" : alarmMap.get(6));
                contentList.add(alarmMap.get(7) == null ? "0" : alarmMap.get(7));
                result.add(contentList);
            }
        }
        return result;
    }
}
