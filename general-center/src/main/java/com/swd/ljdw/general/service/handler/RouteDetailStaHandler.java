package com.swd.ljdw.general.service.handler;

import cn.hutool.core.collection.CollUtil;
import com.swd.ljdw.api.pojo.alarm.CarBusinessPathPlanVo;
import com.swd.ljdw.api.pojo.alarm.CarPathPlanAlarmVo;
import com.swd.ljdw.commons.constant.AlarmTypeEnum;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.MileageUtil;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.entity.pojo.*;
import com.swd.ljdw.general.feign.CarPathPlanAlarmSwitchService;
import com.swd.ljdw.general.feign.MachineAlarmService;
import com.swd.ljdw.general.service.CalibrateService;
import com.swd.ljdw.general.service.ExcelHeaderBuilderService;
import com.swd.ljdw.general.service.LanguageTransService;
import com.swd.ljdw.general.util.BeanUtil;
import com.swd.ljdw.general.util.PositionUtil;
import com.swd.ljdw.general.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description 导出处理类-线路统计
 * @Author ch
 * @Since 2023/7/8 14:17
 */
@Component
public class RouteDetailStaHandler implements ExportHandler {
    @Autowired
    private MachineAlarmService machineAlarmService;
    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private CarPathPlanAlarmSwitchService carPathPlanAlarmSwitchService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private LanguageTransService languageTransService;

    @Override
    public int handleExportType() {
        return ExportTaskConstant.ExportType.ALARM_PATH_PLAN_DETAIL;
    }

    @Override
    public ExportHandleResult handleExportTableHeadersAndData(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user, List<ExportTaskCar> exportTaskCarList) {
        // 处理筛选时间
        String startTime = DateTimeUtil.dateTimeToString(exportTask.getExportStartTime());
        String endTime = DateTimeUtil.dateTimeToString(exportTask.getExportEndTime());
        /*导出标题,国际化*/
        String tableHeaders = excelHeaderBuilderService.routeDetailTableHeaders(user, startTime, endTime, user.getSpeedUnit(), exportTask);
        ExportHandleResult exportHandleResult = new ExportHandleResult();
        exportHandleResult.setTableHeaders(tableHeaders);
        exportHandleResult.setDataList(handleExportData(exportTask, exportTaskCarList, user, user.getSpeedUnit()));
        return exportHandleResult;
    }

    private List<List<String>> handleExportData(ExportTask exportTask, List<ExportTaskCar> exportTaskCarList, TokenUser user, String speedUnit) {

        List<CarRouteAlarmVo> carRouteAlarmVos = routeDetail(exportTask, exportTaskCarList, user);

        List<Integer> fenceTypeEnLists = Arrays.asList(AlarmTypeEnum.ALARM_73.getTranCode(), AlarmTypeEnum.ALARM_74.getTranCode());
        Map<Integer, String> translate = languageTransService.translate(AlarmTypeEnum.TRANS_TYPE, fenceTypeEnLists, user.getLang());

        List<List<String>> result = new ArrayList<>();
        List<String> items;
        String alarmTypeTrans;
        boolean isLocal = user.getLang().toUpperCase().contains("CN");
        int xh = 1;
        for (CarRouteAlarmVo carRouteAlarmVo : carRouteAlarmVos) {
            items = new ArrayList<>();
            items.add(String.valueOf(xh++));
            items.add(carRouteAlarmVo.getMachineName());
            items.add(carRouteAlarmVo.getUserName());
            items.add(carRouteAlarmVo.getPathPlanName());

            alarmTypeTrans = translate.get(carRouteAlarmVo.getAlarmType());
            items.add(alarmTypeTrans);
            items.add(MileageUtil.getSpeedByPerfence(carRouteAlarmVo.getSpeed().toString(), user.getMileageUnit()).getSpeed2String());
            String pointDt = DateTimeUtil.convertUtc0ToLocalTime(carRouteAlarmVo.getPointTime(), user.getTimeZone(), user.getTimeScale());
            items.add(pointDt);

            String location = isLocal ? PositionUtil.getLocalPositionUrl(carRouteAlarmVo.getLat(), carRouteAlarmVo.getLon()) : PositionUtil.getForeignPositionUrl(carRouteAlarmVo.getLat(), carRouteAlarmVo.getLon());
            items.add(location);
            result.add(items);
        }
        return result;
    }

    public List<CarRouteAlarmVo> routeDetail(ExportTask exportTask, List<ExportTaskCar> exportTaskCarList, TokenUser user) {
        List<Integer> alarmTypesArray = new ArrayList<>();
        alarmTypesArray.add(AlarmTypeEnum.ALARM_73.getAlarmType());
        alarmTypesArray.add(AlarmTypeEnum.ALARM_74.getAlarmType());
        Integer mapType = MapConstant.MAP_BAIDU;

        List<Long> carIdListByExport = new ArrayList<>();
        for (ExportTaskCar exportTaskCar : exportTaskCarList){
            carIdListByExport.add(exportTaskCar.getCarId());
        }

        List<CarRouteAlarmVo> result = new ArrayList<>();
        for (Long carId : carIdListByExport) {
            // 根据carId和pathPlanId确定告警路线的carId
            CarPathPlanAlarmSwitchQueryDto queryDto = new CarPathPlanAlarmSwitchQueryDto();
            queryDto.setCarId(carId);
            queryDto.setUserId(exportTask.getDeptId());
            List<CarPathPlanAlarmVo> carPathPlanAlarmVos = carPathPlanAlarmSwitchService.queryList(queryDto);
            if (CollUtil.isEmpty(carPathPlanAlarmVos)) {
                return result;
            }

            Map<Long, CarBusinessPathPlanVo> carIdMap = new HashMap<>();
            for (CarPathPlanAlarmVo item : carPathPlanAlarmVos) {
                for (CarBusinessPathPlanVo car : item.getCars()) {
                    if (!carIdMap.containsKey(car.getCarId())) {
                        carIdMap.put(car.getCarId(), car);
                    }
                }
            }
            List<Long> carIdList = new ArrayList<>(carIdMap.keySet());

            String startTime = DateTimeUtil.dateTimeToString(exportTask.getExportStartTime());
            String endTime = DateTimeUtil.dateTimeToString(exportTask.getExportEndTime());

            List<MachineAlarm> machineAlarms = machineAlarmService.queryDetail(carIdList, alarmTypesArray, startTime, endTime);
            if (CollUtil.isEmpty(machineAlarms)) {
                return result;
            }

            /**校验经纬度*/
            for (MachineAlarm machineAlarm : machineAlarms) {
                if (machineAlarm.getLat() != null && machineAlarm.getLon() != null) {
                    Coordinate coor = calibrateService.calCoordinate(machineAlarm.getLat(), machineAlarm.getLon(), mapType);
                    machineAlarm.setLatc(coor.getLatc());
                    machineAlarm.setLonc(coor.getLonc());
                }
            }
            result = convert(machineAlarms, carIdMap, carPathPlanAlarmVos);
        }
        return result;
    }


    private List<CarRouteAlarmVo> convert(List<MachineAlarm> machineAlarms, Map<Long, CarBusinessPathPlanVo> carIdMap, List<CarPathPlanAlarmVo> carPathPlanAlarmVos) {
        List<CarRouteAlarmVo> data = new ArrayList<>();

        Map<Long, CarPathPlanAlarmVo> pathPlanIdNameMap = carPathPlanAlarmVos.stream().collect(Collectors.toMap(CarPathPlanAlarmVo::getId, v -> v));

        CarRouteAlarmVo alarmVo;
        CarBusinessPathPlanVo car;
        long carPathPlanAlarmId;
        for (MachineAlarm machineAlarm : machineAlarms) {
            if (StringUtil.isBlank(machineAlarm.getRemark())) {
                continue;
            }
            carPathPlanAlarmId = Long.parseLong(machineAlarm.getRemark());
            alarmVo = BeanUtil.copyToEntity(machineAlarm, CarRouteAlarmVo.class);

            // 过滤remark里switchId为null的线路告警
            if (Objects.isNull(pathPlanIdNameMap.get(carPathPlanAlarmId))) {
                continue;
            }
            alarmVo.setPathPlanName(pathPlanIdNameMap.get(carPathPlanAlarmId).getName());

            car = carIdMap.get(machineAlarm.getCarId());
            if (car != null) {
                alarmVo.setMachineName(car.getMachineName());
                alarmVo.setUserName(car.getUserName());
            }
            data.add(alarmVo);
        }
        return data;
    }
}
