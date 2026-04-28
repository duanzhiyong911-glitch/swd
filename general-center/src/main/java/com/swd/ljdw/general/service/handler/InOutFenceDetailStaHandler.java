package com.swd.ljdw.general.service.handler;

import com.swd.ljdw.api.pojo.alarm.InOutFenceAlarmListDto;
import com.swd.ljdw.commons.constant.FkIdType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.constant.GeoConstant;
import com.swd.ljdw.general.entity.pojo.*;
import com.swd.ljdw.general.feign.CarFenceAlarmService;
import com.swd.ljdw.general.feign.CarFenceService;
import com.swd.ljdw.general.feign.CarService;
import com.swd.ljdw.general.service.ExcelHeaderBuilderService;
import com.swd.ljdw.general.service.LanguageTransService;
import com.swd.ljdw.general.util.BeanUtil;
import com.swd.ljdw.general.util.StringUtil;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description 导出处理类-出入围栏详单导出
 * @Author ch
 * @Since 2023/7/8 14:17
 */
@Component
public class InOutFenceDetailStaHandler implements ExportHandler {

    private final static Integer EXPORT_MAX = 1000;
    @Autowired
    private CarFenceService carFenceService;
    @Autowired
    private CarService carService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private CarFenceAlarmService carFenceAlarmService;

    @Override
    public int handleExportType() {
        return ExportTaskConstant.ExportType.INOUT_FENCE_DETAIL;
    }

    @Override
    public ExportHandleResult handleExportTableHeadersAndData(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user, List<ExportTaskCar> exportTaskCarList) {

        ExportHandleResult exportHandleResult = new ExportHandleResult();
        // 处理筛选时间
        String startTime = DateTimeUtil.dateTimeToString(exportTask.getExportStartTime());
        String endTime = DateTimeUtil.dateTimeToString(exportTask.getExportEndTime());
        /*导出标题,国际化*/
        String tableHeaders = excelHeaderBuilderService.getInOutFenceDetailTableHeaders(user, startTime, endTime, exportTask);
        exportHandleResult.setTableHeaders(tableHeaders);
        exportHandleResult.setDataList(handleExportData(exportTask, exportTaskCarList, user));
        return exportHandleResult;
    }

    public List<List<String>> handleExportData(ExportTask exportTask, List<ExportTaskCar> exportTaskCarList, TokenUser user) {

        List<CarInOutFenceAlarmVo> carInOutFenceAlarmList = inOutFenceDetail(exportTask, exportTaskCarList, user);

        String lang = user.getLang();
        Map<Integer, String> translate = languageTransService.translate(GeoConstant.TRANS_TYPE, GeoConstant.TRANS_CODE_LIST, lang);

        List<List<String>> result = new ArrayList<>();
        List<String> items;
        String fenceTypeTrans;
        for (CarInOutFenceAlarmVo fenceAlarmVo : carInOutFenceAlarmList) {
            items = new ArrayList<>();
            items.add(String.valueOf(fenceAlarmVo.getXh()));
            items.add(fenceAlarmVo.getMachineName());
            items.add(fenceAlarmVo.getUserName());
            items.add(fenceAlarmVo.getFenceName());

            fenceTypeTrans = translate.get(GeoConstant.getTransCodeByType(fenceAlarmVo.getFenceType()));
            items.add(fenceTypeTrans);
            String inTime = StringUtil.isBlank(fenceAlarmVo.getInTime()) ? null : DateTimeUtil.convertUtc0ToLocalTime(fenceAlarmVo.getInTime(), user.getTimeZone(), user.getTimeScale());
            String outTime = StringUtil.isBlank(fenceAlarmVo.getOutTime()) ? null : DateTimeUtil.convertUtc0ToLocalTime(fenceAlarmVo.getOutTime(), user.getTimeZone(), user.getTimeScale());
            items.add(inTime);
            items.add(outTime);
            String dateTimeString = languageTransService.getDateTimeString(fenceAlarmVo.getDuration() * 60, lang);
            items.add(dateTimeString);
            result.add(items);
        }
        return result;
    }


    public List<CarInOutFenceAlarmVo> inOutFenceDetail(ExportTask exportTask, List<ExportTaskCar> exportTaskCarList, TokenUser user) {
        Long userId = user.getUserId();
        // 处理筛选时间
        String startTime = DateTimeUtil.dateTimeToString(exportTask.getExportStartTime());
        String endTime = DateTimeUtil.dateTimeToString(exportTask.getExportEndTime());

        List<String> imeiList = new ArrayList<>();

        for (ExportTaskCar exportTaskCar : exportTaskCarList){
            imeiList.add(exportTaskCar.getImei());
        }

        // 1.根据前端条件过滤围栏
        List<CarFence> carFences = new ArrayList<>();
        Map<String, String> paramMap = ExportTaskConstant.parseParamValue(exportTask.getParameterValue());
        String timeInterval = paramMap.get(ExportTaskConstant.ParameterValue.TIME_INTERVAL);

        InOutFenceAlarmListDto dto = new InOutFenceAlarmListDto();
        dto.setFkId(userId);
        dto.setFkIdType(FkIdType.fromUserType(user.getUserType()));
        dto.setStartTime(startTime);
        dto.setEndTime(endTime);
//        dto.setImei(exportTaskCar.getImei());
        if (CollectionUtils.isNotEmpty(imeiList)) {
            dto.setImeiList(String.join(",", imeiList));
        }
        if (CollectionUtils.isNotEmpty(carFences)) {
            String carFenceIds = carFences.stream().map(v -> String.valueOf(v.getCarFenceId())).collect(Collectors.joining(","));
            dto.setCarFenceIds(carFenceIds);
        }
        if (StringUtil.isNotEmpty(timeInterval)) {
            dto.setDuration(Integer.valueOf(timeInterval));
        }

        List<CarInOutFenceAlarmVo> result = new ArrayList<>();
//        Long total = carInOutFenceAlarmService.countInOutFenceAlarms(queryParams);
//        if (total == 0) {
//            return result;
//        }
        List<CarInOutFenceAlarm> inOutFenceAlarms = carFenceAlarmService.findInOutFenceByPageAndImeiList(dto);
        result = convert(inOutFenceAlarms, Collections.emptyList(), startTime);
        return result;
    }


    private List<CarInOutFenceAlarmVo> convert(List<CarInOutFenceAlarm> inOutFenceAlarms, List<CarFence> carFences, String startTime) {
        if (CollectionUtils.isEmpty(carFences)) {
            List<Long> carFenceIds = inOutFenceAlarms.stream().map(CarInOutFenceAlarm::getCarFenceId).distinct().collect(Collectors.toList());
            carFences = carFenceService.getByIds(carFenceIds);
        }
        List<String> imeis = inOutFenceAlarms.stream().map(CarInOutFenceAlarm::getImei).distinct().collect(Collectors.toList());
        List<CarUserDTO> carUsers = carService.listCarUserBatchByImei(imeis);

        Map<Long, CarFence> carFenceMap = carFences.stream().collect(Collectors.toMap(CarFence::getCarFenceId, v -> v));
        Map<String, CarUserDTO> carUserDTOMap = carUsers.stream().collect(Collectors.toMap(CarUserDTO::getImei, v -> v));

        List<CarInOutFenceAlarmVo> result = new ArrayList<>();
        int xh = 1;
        CarUserDTO carUserDTO;
        CarFence carFence;
        for (CarInOutFenceAlarm inOutFenceAlarm : inOutFenceAlarms) {
            carUserDTO = carUserDTOMap.get(inOutFenceAlarm.getImei());
            carFence = carFenceMap.get(inOutFenceAlarm.getCarFenceId());
            if (carFence == null) {
                continue;
            }
            CarInOutFenceAlarmVo vo = new CarInOutFenceAlarmVo();
            BeanUtil.copyPropertiesIgnoreNull(inOutFenceAlarm, vo);
            vo.setXh(xh++);
            vo.setMachineName(carUserDTO.getMachineName());
            vo.setCarId(carUserDTO.getCarId());
            vo.setImei(carUserDTO.getImei());
            vo.setUserName(carUserDTO.getUserName());
            vo.setFenceName(carFence.getName());
            vo.setFenceType(carFence.getType());
            vo.setDuration(calcDurationTime(inOutFenceAlarm, startTime) / 60);
            result.add(vo);
        }
        return result;
    }


    /**
     * 临界值计算停留时间
     */
    private int calcDurationTime(CarInOutFenceAlarm carInOutFenceAlarm, String startTime) {
        if (carInOutFenceAlarm.getDuration() != -1) {
            return carInOutFenceAlarm.getDuration();
        } else if (StringUtil.isEmpty(carInOutFenceAlarm.getOutTime())) {
            // 只有进入时间，无离开时间，默认离开时间=当前时间
            return DateTimeUtil.getTime(carInOutFenceAlarm.getInTime(), DateTimeUtil.getUTCNowTime());
        } else if (StringUtil.isEmpty(carInOutFenceAlarm.getInTime())) {
            // 只有离开时间，无进入时间，默认进入时间=startTime
            return DateTimeUtil.getTime(startTime, carInOutFenceAlarm.getOutTime());
        }
        return 0;
    }
}
