package com.swd.ljdw.general.service.handler;

import cn.hutool.core.collection.ListUtil;
import com.google.common.collect.Lists;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.device.RemoteCarsByDeptReqDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseDto;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.BatchLimitConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.entity.pojo.*;
import com.swd.ljdw.general.feign.CarService;
import com.swd.ljdw.general.feign.MachineAlarmService;
import com.swd.ljdw.general.service.ExcelHeaderBuilderService;
import com.swd.ljdw.general.service.UserService;
import com.swd.ljdw.general.util.BeanUtil;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @description 导出处理类-行业驾驶行为统计
 * @author ch
 * @since 2023/7/8 14:17
 */
@Component
public class IndustryDrivingBehaviorStaExportHandler implements ExportHandler {
    @Autowired
    private MachineAlarmService machineAlarmService;
    @Autowired
    private CarService carService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private UserService userService;
    @Autowired
    private RemoteEnterpriseService enterpriseService;

    @Override
    public int handleExportType() {
        return ExportTaskConstant.ExportType.DRIVE_STA;
    }

    @Override
    public ExportHandleResult handleExportTableHeadersAndData(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user, List<ExportTaskCar> exportTaskCarList) {
        List<Long> carIds = exportTaskCarList.stream().map(ExportTaskCar::getCarId).collect(Collectors.toList());
        ExportHandleResult exportHandleResult = new ExportHandleResult();
        // 处理筛选时间
        String startTime = DateTimeUtil.dateTimeToString(exportTask.getExportStartTime());
        String endTime = DateTimeUtil.dateTimeToString(exportTask.getExportEndTime());
        String tableHeads = excelHeaderBuilderService.getDriveStaExportTableHeaders(user, startTime, endTime, exportTask);
        exportHandleResult.setTableHeaders(tableHeads);
        exportHandleResult.setDataList(handleExportData(exportTask, carIds, user));
        return exportHandleResult;
    }

    private List<List<String>> handleExportData(ExportTask exportTask, List<Long> carIds, TokenUser user) {

        // 处理筛选时间
        String startTime = DateTimeUtil.dateTimeToString(exportTask.getExportStartTime());
        String endTime = DateTimeUtil.dateTimeToString(exportTask.getExportEndTime());
        List<AlarmDrivingSta> alarmDrivingStas = new ArrayList<>();

        Long entId = Optional.ofNullable(exportTask.getEntId()).orElse(user.getEntId());
        List<CarBaseVo> carBaseVos = this.queryAllCarBase(carIds, entId, Boolean.TRUE);
        if (CollectionUtils.isNotEmpty(carBaseVos)) {
            //分页获取所有车辆的驾驶行为
            List<List<CarBaseVo>> subList = ListUtil.partition(carBaseVos, BatchLimitConstant.MAX_COUNT_500);
            for (List<CarBaseVo> vos : subList) {
                alarmDrivingStas.addAll(getDriveGroupByCars(vos, startTime, endTime));
            }
        }

        // 结果集
        List<List<String>> result = new ArrayList<>();
        int i = 1;
        for (AlarmDrivingSta sta : alarmDrivingStas) {
            List<String> paramArray = Lists.newArrayList(String.valueOf(i), sta.getMachineName(), sta.getUserName(),
                    sta.getImei(), sta.getSharpturnCount().toString(),
                    sta.getAccelerationCount().toString(), sta.getSlowdownCount().toString());
            result.add(paramArray);
            i++;
        }
        return result;
    }

    private List<CarBaseVo> queryAllCarBase(List<Long> carIds,Long entId, Boolean active) {
        RemoteCarsByDeptReqDto reqDto = new RemoteCarsByDeptReqDto();
        reqDto.setEntId(entId);
        reqDto.setActive(active);
        List<RemoteCarResDto> remoteCarResDtoList = carService.getCarsByEnt(reqDto);
        if (CollectionUtils.isNotEmpty(remoteCarResDtoList)){
            remoteCarResDtoList = remoteCarResDtoList.stream().filter(item->carIds.contains(item.getCarId())).collect(Collectors.toList());
        }
        List<Long> entIds = remoteCarResDtoList.stream()
                .map(RemoteCarResDto::getEntId)
                .collect(Collectors.toList());
        List<RemoteEnterpriseDto> enterpriseDtos = enterpriseService.getEntListByEntIds(entIds).getData();
        Map<Long, String> entIdNameMap = enterpriseDtos.stream()
                .collect(Collectors.toMap(RemoteEnterpriseDto::getEntId, RemoteEnterpriseDto::getEntName, (oldValue, newValue) -> oldValue));
        return remoteCarResDtoList.stream()
                .map(val -> BeanUtil.copyToEntity(val, CarBaseVo.class))
                .peek(carBaseVo -> carBaseVo.setName(entIdNameMap.get(carBaseVo.getEntId())))
                .collect(Collectors.toList());
    }

    private List<AlarmDrivingSta> getDriveGroupByCars(List<CarBaseVo> carBaseVos, String startTime, String endTime) {
        List<Long> carIds = new ArrayList<>(carBaseVos.size());
        Map<Long, AlarmDrivingSta> drivingStaMap = new HashMap<>((int) (carIds.size() / 0.75) + 1);
        for (CarBaseVo carBaseVo : carBaseVos) {
            carIds.add(carBaseVo.getCarId());
            drivingStaMap.put(carBaseVo.getCarId(), new AlarmDrivingSta(carBaseVo.getCarId(), carBaseVo.getImei(), carBaseVo.getName(), carBaseVo.getMachineName(), 0, 0, 0));
        }

        List<Integer> alarmTypes = Lists.newArrayList(AlarmTypeConstant.ALARM_TYPE_ACCELERATION, AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN, AlarmTypeConstant.ALARM_TYPE_SHARP_TURN);
        List<AlarmCarSta> alarmCarStas = machineAlarmService.staGroupAlarmTypeByCar(alarmTypes, carIds, startTime, endTime);
        if (alarmCarStas.size() > 0) {
            for (AlarmCarSta alarmCarSta : alarmCarStas) {
                Long carId = alarmCarSta.getCarId();
                if (!drivingStaMap.containsKey(carId)) {
                    continue;
                }
                handleAlarmCount(drivingStaMap.get(carId), alarmCarSta);
            }
        }
        return drivingStaMap.values().stream().collect(Collectors.toList());
    }

    private void handleAlarmCount(AlarmDrivingSta sta, AlarmCarSta alarmCarSta) {
        if (AlarmTypeConstant.ALARM_TYPE_ACCELERATION == alarmCarSta.getAlarmType()) {
            sta.setAccelerationCount(sta.getAccelerationCount() + alarmCarSta.getAlarmCount());
        }else if (AlarmTypeConstant.ALARM_TYPE_SHARP_TURN == alarmCarSta.getAlarmType()) {
            sta.setSharpturnCount(sta.getSharpturnCount() + alarmCarSta.getAlarmCount());
        }else if (AlarmTypeConstant.ALARM_TYPE_SLOW_DOWN == alarmCarSta.getAlarmType()) {
            sta.setSlowdownCount(sta.getSlowdownCount() + alarmCarSta.getAlarmCount());
        }
    }
}
