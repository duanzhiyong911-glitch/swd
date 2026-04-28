package com.swd.ljdw.general.service.handler;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.api.feign.alarm.RemoteCarAlarmService;
import com.swd.ljdw.api.pojo.alarm.RemoteFenceAlarmDetailDto;
import com.swd.ljdw.api.pojo.alarm.api.RemoteCarAlarmVo;
import com.swd.ljdw.commons.constant.AlarmTypeEnum;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.constant.MileageConstant;
import com.swd.ljdw.commons.pojo.SpeedConvertDTO;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.entity.pojo.*;
import com.swd.ljdw.general.feign.CarFenceAlarmService;
import com.swd.ljdw.general.feign.CarFenceService;
import com.swd.ljdw.general.feign.CarService;
import com.swd.ljdw.general.service.ExcelHeaderBuilderService;
import com.swd.ljdw.general.service.LanguageTransService;
import com.swd.ljdw.general.service.MileageConvertService;
import com.swd.ljdw.general.util.BeanUtil;
import com.swd.ljdw.general.util.PositionUtil;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description 导出处理类-围栏报警详单
 * @Author ch
 * @Since 2023/7/8 14:17
 */
@Component
public class FenceAlarmDetailStaHandler implements ExportHandler {
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private CarFenceService carFenceService;
    @Autowired
    private CarFenceAlarmService carFenceAlarmService;
    @Autowired
    private CarService carService;
    @Resource
    private MileageConvertService mileageConvertService;
    @Resource
    private RemoteCarAlarmService remoteCarAlarmService;

    @Override
    public int handleExportType() {
        return ExportTaskConstant.ExportType.ALARM_FENCE_DETAIL;
    }

    @Override
    public ExportHandleResult handleExportTableHeadersAndData(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user, List<ExportTaskCar> exportTaskCarList) {

        // 处理筛选时间
        String startTime = DateTimeUtil.dateTimeToString(exportTask.getExportStartTime());
        String endTime = DateTimeUtil.dateTimeToString(exportTask.getExportEndTime());
        // 根据用户里程设置获取速度单位 公里每小时km/h 或 英里每小时mph
        String speedUnit = mileageConvertService.getSpeedUnit(user.getUserId());
        /*导出标题,国际化*/
        String tableHeaders = excelHeaderBuilderService.getFenceAlarmDetailTableHeaders(user, startTime, endTime,speedUnit);
        ExportHandleResult exportHandleResult = new ExportHandleResult();
        exportHandleResult.setTableHeaders(tableHeaders);
        exportHandleResult.setDataList(handleExportData(exportTask, exportTaskCar, user,speedUnit));
        return exportHandleResult;
    }


    private List<List<String>> handleExportData (ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user, String speedUnit) {
        List<Integer> fenceTypeEnLists = Arrays.asList(AlarmTypeEnum.ALARM_26.getTranCode(), AlarmTypeEnum.ALARM_27.getTranCode(),AlarmTypeEnum.ALARM_114.getTranCode());
        Map<Integer, String> translate = languageTransService.translate(AlarmTypeEnum.TRANS_TYPE, fenceTypeEnLists, user.getLang());
        List<CarFenceAlarmVo> carFenceAlarmVos = fenceDetail(exportTask, exportTaskCar, user, speedUnit);
        List<String> items;
        boolean isLocal = user.getLang().toUpperCase().contains("CN");
        List<List<String>> result = new ArrayList<>();
        for (CarFenceAlarmVo fenceAlarmVo : carFenceAlarmVos) {
            items = new ArrayList<>();
            items.add(String.valueOf(fenceAlarmVo.getXh()));
            items.add(fenceAlarmVo.getMachineName());
            items.add(fenceAlarmVo.getUserName());
            items.add(fenceAlarmVo.getFenceName());
            Integer tranCode = AlarmTypeEnum.convert(fenceAlarmVo.getAlarmType()).getTranCode();
            items.add(translate.getOrDefault(tranCode,""));

            String speed      = Objects.nonNull(fenceAlarmVo.getSpeed())&&!BigDecimal.ZERO.equals(fenceAlarmVo.getSpeed()) ? fenceAlarmVo.getSpeed().toPlainString() : "-";
            String speedLimit = Objects.nonNull(fenceAlarmVo.getSpeedLimit())&&!BigDecimal.ZERO.equals(fenceAlarmVo.getSpeedLimit()) ? fenceAlarmVo.getSpeedLimit().toPlainString() : "-";
            items.add(speed);
            items.add(speedLimit);

            String pointDt = DateTimeUtil.convertUtc0ToLocalTime(fenceAlarmVo.getPointDt(), user.getTimeZone(), user.getTimeScale());
            items.add(pointDt);

            String location = isLocal ? PositionUtil.getLocalPositionUrl(fenceAlarmVo.getLat(), fenceAlarmVo.getLon()) : PositionUtil.getForeignPositionUrl(fenceAlarmVo.getLat(), fenceAlarmVo.getLon());
            items.add(location);
            result.add(items);
        }
        return result;
    }

    public List<CarFenceAlarmVo> fenceDetail(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user,String speedUnit) {
        Long userId = user.getUserId();
        // 处理筛选时间
        String startTime = DateTimeUtil.dateTimeToString(exportTask.getExportStartTime());
        String endTime = DateTimeUtil.dateTimeToString(exportTask.getExportEndTime());


//        // 1.根据前端条件过滤围栏
//        List<CarFence> carFences = new ArrayList<>();

        RemoteFenceAlarmDetailDto dto = new RemoteFenceAlarmDetailDto();
        dto.setFkId(userId);
        dto.setFkIdType(FkIdType.fromUserType(user.getUserType()));
        dto.setStartTime(startTime);
        dto.setEndTime(endTime);
        dto.setImei(exportTaskCar.getImei());
        List<Integer> alarmTypes = Arrays.asList(AlarmTypeEnum.ALARM_26.getAlarmType(), AlarmTypeEnum.ALARM_27.getAlarmType(),AlarmTypeEnum.ALARM_114.getAlarmType());
        dto.setAlarmTypes(alarmTypes);
//        if (CollectionUtils.isNotEmpty(carFences)) {
//            String carFenceIds = carFences.stream().map(v -> String.valueOf(v.getCarFenceId())).collect(Collectors.joining(","));
//            dto.setCarFenceIds(carFenceIds);
//        }
        List<CarFenceAlarmVo> result = new ArrayList<>();
        // 出入围栏报警类型：解析额外参数
//        Map<String, String> paramMap = ExportTaskConstant.parseParamValue(exportTask.getParameterValue());
//        String alarmTypes = paramMap.get(ExportTaskConstant.ParameterValue.ALARM_TYPE);
//        queryParams.put("alarmType", alarmTypes);
//
//        Long total = carFenceAlarmDao.countFenceAlarms(queryParams);
//        if (total == 0) {
//            return result;
//        }

        List<CarFenceAlarm> carFenceAlarms = carFenceAlarmService.findFenceAlarmsByPage(dto);
        result = convert(carFenceAlarms, Collections.emptyList(),speedUnit);
        return result;
    }

    private List<CarFenceAlarmVo> convert(List<CarFenceAlarm> carFenceAlarms, List<CarFence> carFences,String speedUnit) {
        if (CollectionUtils.isEmpty(carFences)) {
            List<Long> carFenceIds = carFenceAlarms.stream().map(CarFenceAlarm::getCarFenceId).distinct().collect(Collectors.toList());
            carFences = carFenceService.getByIds(carFenceIds);
        }
        List<String> imeis = carFenceAlarms.stream().map(CarFenceAlarm::getImei).distinct().collect(Collectors.toList());
        List<CarUserDTO> carUsers = carService.listCarUserBatchByImei(imeis);

        Map<Long, CarFence> carFenceMap = Collections.emptyMap();
        if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(carFences)) {
            carFenceMap = carFences.stream().collect(Collectors.toMap(CarFence::getCarFenceId, v -> v));
        }

        Map<String, CarUserDTO> carUserDTOMap = carUsers.stream().collect(Collectors.toMap(CarUserDTO::getImei, v -> v));

        List<CarFenceAlarmVo> result = new ArrayList<>();
        int xh = 1;
        CarUserDTO carUserDTO;
        CarFence carFence;
        for (CarFenceAlarm carFenceAlarm : carFenceAlarms) {
            carUserDTO = carUserDTOMap.get(carFenceAlarm.getImei());
            carFence = carFenceMap.get(carFenceAlarm.getCarFenceId());
            BigDecimal speed         = null;
            BigDecimal speedLimitInt = null;
            BigDecimal speedLimit = Optional.ofNullable(carFence).map(CarFence::getSpeedLimit).orElse(BigDecimal.ZERO);
            speedLimitInt = convertSpeedByUnit(speedLimit, speedUnit);

            String alarmId = new StringJoiner("#")
                    .add(carFenceAlarm.getFkId().toString())
                    .add(carFenceAlarm.getAlarmTime())
                    .add(carFenceAlarm.getAlarmType().toString())
                    .add(carFenceAlarm.getImei())
                    .toString();
            List<RemoteCarAlarmVo> remoteCarAlarmVos      = remoteCarAlarmService
                    .getCarAlarmByAlarmIds(JSON.toJSONString(Collections.singletonList(alarmId)))
                    .getData();
            if (org.apache.commons.collections4.CollectionUtils.isNotEmpty(remoteCarAlarmVos)) {
                BigDecimal bigDecimal = Optional.ofNullable(remoteCarAlarmVos.get(0)).map(s -> new BigDecimal(s.getSpeed())).orElse(BigDecimal.ZERO);
                speed = convertSpeedByUnit(bigDecimal, speedUnit);
            }

            String  name       = Optional.ofNullable(carFence).map(CarFence::getName).orElse(null);
            CarFenceAlarmVo vo = new CarFenceAlarmVo();
            BeanUtil.copyPropertiesIgnoreNull(carFenceAlarm, vo);
            vo.setXh(xh++);
            vo.setAlarmType(carFenceAlarm.getAlarmType());
            vo.setMachineName(carUserDTO.getMachineName());
            vo.setUserName(carUserDTO.getUserName());
            vo.setSpeed(speed);
            vo.setSpeedLimit(speedLimitInt);
            vo.setFenceName(name);
            result.add(vo);
        }
        return result;
    }

    private BigDecimal convertSpeedByUnit (BigDecimal speed, String unit) {

        BigDecimal convertResult;
        //长度单位为英里时 km/h转 英里
        if (! StringUtils.equals(unit, MileageConstant.KILOMETER_PER_HOUR)) {
            SpeedConvertDTO speedConvertDTO = mileageConvertService.kmh2Mph(speed);
            convertResult = speedConvertDTO.getSpeed().setScale(2, RoundingMode.FLOOR);
        } else {
            convertResult = speed.setScale(2, RoundingMode.FLOOR);
        }
        if (convertResult.stripTrailingZeros().scale() <= 0) {
            return convertResult.stripTrailingZeros();
        }
        return convertResult;
    }
}
