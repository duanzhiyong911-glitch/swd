package com.swd.ljdw.general.service.impl;

import cn.hutool.core.date.DateUtil;
import com.swd.ljdw.api.pojo.device.SpeedingDetailsRecord;
import com.swd.ljdw.api.pojo.location.business.StopDetail;
import com.swd.ljdw.commons.constant.AlarmTypeEnum;
import com.swd.ljdw.commons.constant.MileageConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.pojo.MileageConvertDTO;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.translate.FuelOverviewTableHeaders;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.MileageUtil;
import com.swd.ljdw.general.constant.translate.*;
import com.swd.ljdw.general.entity.dto.mid.CarDto;
import com.swd.ljdw.general.entity.pojo.DistanceSta;
import com.swd.ljdw.general.entity.pojo.ExportTask;
import com.swd.ljdw.general.entity.pojo.MachineAlarm;
import com.swd.ljdw.general.entity.pojo.handler.StaOverviewHeaderDto;
import com.swd.ljdw.general.entity.pojo.*;
import com.swd.ljdw.general.service.ExcelHeaderBuilderService;
import com.swd.ljdw.general.service.LanguageTransService;
import com.swd.ljdw.general.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.swd.ljdw.commons.pojo.translate.DistanceStaTableHeaders;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 设置excel的表头
 */
@Service
public class ExcelHeaderBuilderServiceImpl implements ExcelHeaderBuilderService {

    @Autowired
    private LanguageTransService languageTransService;

    @Override
    public String getOverSpeedDetailTableHeaders(TokenUser user, CarDto car, String startTime, String endTime, List<SpeedingDetailsRecord> speedPositions, String speedUnit) {
        Integer timeZoneSecond = user.getTimeZone();
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        startTime = DateTimeUtil.convertUtc0ToLocalTime(format, startTime, timeZoneSecond, user.getTimeScale());
        endTime = DateTimeUtil.convertUtc0ToLocalTime(format, endTime, timeZoneSecond, user.getTimeScale());

        // 制表时间
        String tabulationTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, user.getTimeScale());
        // 距离单位
        String distanceUnit = "km";
        if (MileageConstant.MILE_PER_HOUR.equals(speedUnit)){
            distanceUnit = "mi";
        }

        Map<Integer, String> translate = languageTransService.translate(OverSpeedDetailTableHeaders.TRANS_TYPE, OverSpeedDetailTableHeaders.TRANS_CODE_LIST, lang);

        tableHeaders.append(translate.get(OverSpeedDetailTableHeaders.OVER_SPEED_DETAIL.getTransCode())).append("|0,8;")
                .append(" ").append(translate.get(OverSpeedDetailTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,8;")
                .append(" ").append(translate.get(OverSpeedDetailTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,8;")
                .append(translate.get(OverSpeedDetailTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(OverSpeedDetailTableHeaders.DEVICE_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(OverSpeedDetailTableHeaders.START_TIME.getTransCode())).append("|2,0#")
                .append(translate.get(OverSpeedDetailTableHeaders.END_TIME.getTransCode())).append("|3,0#")
                .append(translate.get(OverSpeedDetailTableHeaders.SPEED.getTransCode())).append("(").append(speedUnit).append(")").append("|4,0#")
                .append(translate.get(OverSpeedDetailTableHeaders.SPEED_LIMIT.getTransCode())).append("(").append(speedUnit).append(")").append("|5,0#")
                .append(translate.get(OverSpeedDetailTableHeaders.DURATION.getTransCode())).append("|6,0#")
                .append(translate.get(OverSpeedDetailTableHeaders.DISTANCE.getTransCode())).append("(").append(distanceUnit).append(")").append("|7,0#")
                .append(translate.get(OverSpeedDetailTableHeaders.ADDRESS.getTransCode())).append("|8,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getStopDetailTableHeaders(TokenUser user, CarDto car, String startTime, String endTime, List<StopDetail> stopDetails) {
        Integer timeZoneSecond = user.getTimeZone();
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        startTime = DateTimeUtil.convertUtc0ToLocalTime(format, startTime, timeZoneSecond, user.getTimeScale());
        endTime = DateTimeUtil.convertUtc0ToLocalTime(format, endTime, timeZoneSecond, user.getTimeScale());

        // 制表时间
        String tabulationTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, user.getTimeScale());

        Map<Integer, String> translate = languageTransService.translate(StopDetailTableHeaders.TRANS_TYPE, StopDetailTableHeaders.TRANS_CODE_LIST, lang);

        tableHeaders.append(translate.get(StopDetailTableHeaders.PARKING_DETAILS.getTransCode())).append("|0,4;")
                .append(" ").append(translate.get(StopDetailTableHeaders.DEVICE_NAME.getTransCode())).append("：").append(car.getMachineName())
                .append("    ").append(translate.get(StopDetailTableHeaders.TOTAL_STOP_TIMES.getTransCode())).append("：").append(stopDetails.size()).append("|0,4;")
                .append(" ").append(translate.get(StopDetailTableHeaders.IMEI.getTransCode())).append("：").append(car.getImei())
                .append("    ").append(translate.get(StopDetailTableHeaders.PLATE_NO.getTransCode())).append("：").append(car.getCarNO()).append("|0,4;")
                .append(" ").append(translate.get(StopDetailTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,4;")
                .append(" ").append(translate.get(StopDetailTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,4;")
                .append(translate.get(StopDetailTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(StopDetailTableHeaders.START_TIME.getTransCode())).append("|1,0#")
                .append(translate.get(StopDetailTableHeaders.END_TIME.getTransCode())).append("|2,0#")
                .append(translate.get(StopDetailTableHeaders.STATIC_TIME.getTransCode())).append("|3,0#")
                .append(translate.get(StopDetailTableHeaders.ADDRESS.getTransCode())).append("|4,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getAccStaDetailTableHeaders(TokenUser user, Map<Integer, String> translate, Integer timeZone, CarDto car, String startTime, String endTime, ExportTask exportTask) {
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        startTime = DateTimeUtil.convertUtc0ToLocalTime(format, startTime, timeZone, user.getTimeScale());
        endTime = DateTimeUtil.convertUtc0ToLocalTime(format, endTime, timeZone, user.getTimeScale());

        // 制表时间
        String tabulationTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.getUTCNowTime(), timeZone, user.getTimeScale());

        tableHeaders.append(translate.get(AccStaDetailTableHeaders.ACC_STATISTICS.getTransCode())).append("(").append(exportTask.getTaskName()).append(")").append("|0,7;")
//                .append(" ").append(translate.get(AccStaDetailTableHeaders.DEVICE_NAME.getTransCode())).append("：").append(car.getMachineName()).append("|0,5;")
//                .append(" ").append(translate.get(AccStaDetailTableHeaders.IMEI.getTransCode())).append("：").append(car.getImei())
//                .append("    ").append(translate.get(AccStaDetailTableHeaders.CAR_NO.getTransCode())).append("：").append(car.getCarNO()).append("|0,5;")
                .append(" ").append(translate.get(AccStaDetailTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,7;")
                .append(" ").append(translate.get(AccStaDetailTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,7;")
                .append(translate.get(AccStaDetailTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(AccStaDetailTableHeaders.DEVICE_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(AccStaDetailTableHeaders.IMEI.getTransCode())).append("|2,0#")
                .append("ACC ").append(translate.get(AccStaDetailTableHeaders.STATUS.getTransCode())).append("|3,0#")
                .append(translate.get(AccStaDetailTableHeaders.START_TIME.getTransCode())).append("|4,0#")
                .append(translate.get(AccStaDetailTableHeaders.END_TIME.getTransCode())).append("|5,0#")
                .append(translate.get(AccStaDetailTableHeaders.RUNNING_TIME.getTransCode())).append("|6,0#")
                .append(translate.get(AccStaDetailTableHeaders.ADDRESS.getTransCode())).append("|7,0#");
        return tableHeaders.toString();
    }


    @Override
    public String getDistanceStaTableHeaders(TokenUser user, CarDto car, String startTime, String endTime, List<DistanceSta> distanceStas) {
        Integer timeZoneSecond = user.getTimeZone();
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        startTime = DateTimeUtil.convertUtc0ToLocalTime(format, startTime, timeZoneSecond, user.getTimeScale());
        endTime = DateTimeUtil.convertUtc0ToLocalTime(format, endTime, timeZoneSecond, user.getTimeScale());

        // 制表时间
        String tabulationTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, user.getTimeScale());

        Map<Integer, String> translate = languageTransService.translate(DistanceStaTableHeaders.TRANS_TYPE, DistanceStaTableHeaders.TRANS_CODE_LIST, lang);

        String mileagePerfence = MileageConstant.PREFENCE_KM.equals(user.getMileageUnit()) ? MileageConstant.KILOMETRE : MileageConstant.MILE;
        String mileagHePerfence = MileageConstant.PREFENCE_KM.equals(user.getMileageUnit()) ? MileageConstant.KILOMETER_PER_HOUR : MileageConstant.MILE_PER_HOUR;

        tableHeaders.append(translate.get(DistanceStaTableHeaders.DISTANCE_STATISTICS.getTransCode())).append("|0,10;")

                .append(" ").append(translate.get(DistanceStaTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,10;")
                .append(" ").append(translate.get(DistanceStaTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,10;")
                .append(translate.get(DistanceStaTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(DistanceStaTableHeaders.DEVICE_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(DistanceStaTableHeaders.STATUS.getTransCode())).append("|2,0#")
                .append(translate.get(DistanceStaTableHeaders.START_TIME.getTransCode())).append("|3,0#")
                .append(translate.get(DistanceStaTableHeaders.END_TIME.getTransCode())).append("|4,0#")
                .append(translate.get(DistanceStaTableHeaders.MILEAGE_REL.getTransCode())).append("(").append(mileagePerfence).append(")").append("|5,0#")
                .append(translate.get(DistanceStaTableHeaders.DURATION.getTransCode())).append("|6,0#")
                .append(translate.get(DistanceStaTableHeaders.AVERAGE_SPEED.getTransCode())).append("(").append(mileagHePerfence).append(")").append("|7,0#")
                .append(translate.get(DistanceStaTableHeaders.MAX_SPEED.getTransCode())).append("(").append(mileagHePerfence).append(")").append("|8,0#")
                .append(translate.get(DistanceStaTableHeaders.START_LOCATION.getTransCode())).append("|9,0#")
                .append(translate.get(DistanceStaTableHeaders.END_LOCATION.getTransCode())).append("|10,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getIdlingDetailTableHeaders(TokenUser user, CarDto car, String startTime, String endTime, List<StopDetail> stopDetails) {
        Integer timeZoneSecond = user.getTimeZone();
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        startTime = DateTimeUtil.convertUtc0ToLocalTime(format, startTime, timeZoneSecond, user.getTimeScale());
        endTime = DateTimeUtil.convertUtc0ToLocalTime(format, endTime, timeZoneSecond, user.getTimeScale());

        // 制表时间
        String tabulationTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond);

        Map<Integer, String> translate = languageTransService.translate(IdlingDetailTableHeaders.TRANS_TYPE, IdlingDetailTableHeaders.TRANS_CODE_LIST, lang);

        tableHeaders.append(translate.get(IdlingDetailTableHeaders.IDLE_SPEED_STATISTICS.getTransCode())).append("|0,4;")
                .append(" ").append(translate.get(IdlingDetailTableHeaders.DEVICE_NAME.getTransCode())).append("：").append(car.getMachineName())
                .append("    ").append(translate.get(IdlingDetailTableHeaders.IDLE_TIMES.getTransCode())).append("：").append(stopDetails.size()).append("|0,4;")
                .append(" ").append(translate.get(IdlingDetailTableHeaders.IMEI.getTransCode())).append("：").append(car.getImei())
                .append("    ").append(translate.get(IdlingDetailTableHeaders.PLATE_NO.getTransCode())).append("：").append(car.getCarNO()).append("|0,4;")
                .append(" ").append(translate.get(IdlingDetailTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,4;")
                .append(" ").append(translate.get(IdlingDetailTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,4;")
                .append(translate.get(IdlingDetailTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(IdlingDetailTableHeaders.START_TIME.getTransCode())).append("|1,0#")
                .append(translate.get(IdlingDetailTableHeaders.END_TIME.getTransCode())).append("|2,0#")
                .append(translate.get(IdlingDetailTableHeaders.STATIC_TIME.getTransCode())).append("|3,0#")
                .append(translate.get(IdlingDetailTableHeaders.ADDRESS.getTransCode())).append("|4,0#");
        return tableHeaders.toString();
    }
    
    @Override
    public String getIdlingDetailTableHeaders(TokenUser user, CarDto car, String startTime, String endTime, List<StopDetail> stopDetails, ExportTask exportTask) {
        Integer timeZoneSecond = user.getTimeZone();
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();
        
        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        startTime = DateTimeUtil.convertUtc0ToLocalTime(format, startTime, timeZoneSecond, user.getTimeScale());
        endTime = DateTimeUtil.convertUtc0ToLocalTime(format, endTime, timeZoneSecond, user.getTimeScale());
        
        // 制表时间
        String tabulationTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond);
        
        Map<Integer, String> translate = languageTransService.translate(IdlingDetailTableHeaders.TRANS_TYPE, IdlingDetailTableHeaders.TRANS_CODE_LIST, lang);
        
        tableHeaders.append(translate.get(IdlingDetailTableHeaders.IDLE_SPEED_STATISTICS.getTransCode())).append("(").append(exportTask.getTaskName()).append(")").append("|0,4;")
                .append(" ").append(translate.get(IdlingDetailTableHeaders.DEVICE_NAME.getTransCode())).append("：").append(car.getMachineName())
                .append("    ").append(translate.get(IdlingDetailTableHeaders.IDLE_TIMES.getTransCode())).append("：").append(stopDetails.size()).append("|0,4;")
                .append(" ").append(translate.get(IdlingDetailTableHeaders.IMEI.getTransCode())).append("：").append(car.getImei())
                .append("    ").append(translate.get(IdlingDetailTableHeaders.PLATE_NO.getTransCode())).append("：").append(car.getCarNO()).append("|0,4;")
                .append(" ").append(translate.get(IdlingDetailTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,4;")
                .append(" ").append(translate.get(IdlingDetailTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,4;")
                .append(translate.get(IdlingDetailTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(IdlingDetailTableHeaders.START_TIME.getTransCode())).append("|1,0#")
                .append(translate.get(IdlingDetailTableHeaders.END_TIME.getTransCode())).append("|2,0#")
                .append(translate.get(IdlingDetailTableHeaders.STATIC_TIME.getTransCode())).append("|3,0#")
                .append(translate.get(IdlingDetailTableHeaders.ADDRESS.getTransCode())).append("|4,0#");
        return tableHeaders.toString();
    }
    
    @Override
    public String getAlarmStaDetailTableHeaders(TokenUser user, CarDto car, String startTime, String endTime, List<MachineAlarm> machineAlarms, String speedUnit, ExportTask exportTask) {
        Integer timeZone = user.getTimeZone();
        String lang = user.getLang();
        String timeScale = user.getTimeScale();
        
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        startTime = DateTimeUtil.convertUtc0ToLocalTime(format, startTime, timeZone, timeScale);
        endTime = DateTimeUtil.convertUtc0ToLocalTime(format, endTime, timeZone, timeScale);

        // 制表时间
        String tabulationTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.getUTCNowTime(), timeZone, timeScale);

        Map<Integer, String> translate = languageTransService.translate(AlarmStaDetailTableHeaders.TRANS_TYPE, AlarmStaDetailTableHeaders.TRANS_CODE_LIST, lang);

        tableHeaders.append(translate.get(AlarmStaDetailTableHeaders.ALARM_DETAILS.getTransCode())).append("|0,5;")
                .append(" ").append(translate.get(AlarmStaDetailTableHeaders.DEVICE_NAME.getTransCode())).append("：").append(car.getMachineName())
                .append("    ").append(translate.get(AlarmStaDetailTableHeaders.ALARM_TIMES.getTransCode())).append("：").append(machineAlarms.size()).append("|0,5;")
                .append(" ").append(translate.get(AlarmStaDetailTableHeaders.IMEI.getTransCode())).append("：").append(car.getImei())
                .append("    ").append(translate.get(AlarmStaDetailTableHeaders.PLATE_NO.getTransCode())).append("：").append(car.getCarNO()).append("|0,4;")
                .append(" ").append(translate.get(AlarmStaDetailTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,4;")
                .append(" ").append(translate.get(AlarmStaDetailTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,4;")
                .append(translate.get(AlarmStaDetailTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(AlarmStaDetailTableHeaders.ALARM_TIME.getTransCode())).append("|1,0#")
                .append(translate.get(AlarmStaDetailTableHeaders.ALARM_TYPE.getTransCode())).append("|2,0#")
                .append(translate.get(AlarmStaDetailTableHeaders.GPS_TIME.getTransCode())).append("|3,0#")
                .append(translate.get(AlarmStaDetailTableHeaders.SPEED.getTransCode())).append("(").append(speedUnit).append(")").append("|4,0#")
                .append(translate.get(AlarmStaDetailTableHeaders.ADDRESS.getTransCode())).append("|5,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getStatisticTableHeaders(TokenUser user, String startTime, String endTime) {
        Integer timeZoneSecond = user.getTimeZone();
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        startTime = DateTimeUtil.convertUtc0ToLocalTime(format, startTime, timeZoneSecond, user.getTimeScale());
        endTime = DateTimeUtil.convertUtc0ToLocalTime(format, endTime, timeZoneSecond, user.getTimeScale());

        // 制表时间
        String tabulationTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond);

        Map<Integer, String> translate = languageTransService.translate(InOutFenceStatisticTableHeaders.TRANS_TYPE, InOutFenceStatisticTableHeaders.TRANS_CODE_LIST, lang);

        tableHeaders.append(translate.get(InOutFenceStatisticTableHeaders.ENTRY_AND_EXIT_FENCE_STATISTICS.getTransCode())).append("|0,6;")
                .append(" ").append(translate.get(InOutFenceStatisticTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,6;")
                .append(" ").append(translate.get(InOutFenceStatisticTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,6;")
                .append(translate.get(InOutFenceStatisticTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(InOutFenceStatisticTableHeaders.FENCE_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(InOutFenceStatisticTableHeaders.FENCE_TYPE.getTransCode())).append("|2,0#")
                .append(translate.get(InOutFenceStatisticTableHeaders.NUMBER_OF_VEHICLES_ENTERING_THE_FENCE.getTransCode())).append("|3,0#")
                .append(translate.get(InOutFenceStatisticTableHeaders.NUMBER_OF_VEHICLES_OUT_OF_THE_FENCE.getTransCode())).append("|4,0#")
                .append(translate.get(InOutFenceStatisticTableHeaders.NUMBER_OF_VEHICLES_ENTERING_AND_LEAVING_THE_FENCE.getTransCode())).append("|5,0#")
                .append(translate.get(InOutFenceStatisticTableHeaders.AVERAGE_LENGTH_OF_STAY.getTransCode())).append("|6,0#");

        return tableHeaders.toString();
    }

    @Override
    public String getInOutFenceDetailTableHeaders(TokenUser user, String startTime, String endTime) {
        Integer timeZoneSecond = user.getTimeZone();
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        startTime = DateTimeUtil.convertUtc0ToLocalTime(format, startTime, timeZoneSecond, user.getTimeScale());
        endTime = DateTimeUtil.convertUtc0ToLocalTime(format, endTime, timeZoneSecond, user.getTimeScale());

        // 制表时间
        String tabulationTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, user.getTimeScale());


        Map<Integer, String> translate = languageTransService.translate(InOutFenceDetailTableHeaders.TRANS_TYPE, InOutFenceDetailTableHeaders.TRANS_CODE_LIST, lang);

        tableHeaders.append(translate.get(InOutFenceDetailTableHeaders.DETAILED_LIST_OF_GEOFENCE_ALARM.getTransCode())).append("|0,7;")
                .append(" ").append(translate.get(InOutFenceDetailTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,7;")
                .append(" ").append(translate.get(InOutFenceDetailTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,7;")
                .append(translate.get(InOutFenceDetailTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(InOutFenceDetailTableHeaders.DEVICE_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(InOutFenceDetailTableHeaders.CUSTOMER.getTransCode())).append("|2,0#")
                .append(translate.get(InOutFenceDetailTableHeaders.FENCE_NAME.getTransCode())).append("|3,0#")
                .append(translate.get(InOutFenceDetailTableHeaders.FENCE_TYPE.getTransCode())).append("|4,0#")
                .append(translate.get(InOutFenceDetailTableHeaders.GEOFENCE_IN_ALARM_TIME.getTransCode())).append("|5,0#")
                .append(translate.get(InOutFenceDetailTableHeaders.GEOFENCE_OUT_ALARM_TIME.getTransCode())).append("|6,0#")
                .append(translate.get(InOutFenceDetailTableHeaders.STATIC_TIME.getTransCode())).append("|7,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getInOutFenceDetailTableHeaders(TokenUser user, String startTime, String endTime, ExportTask exportTask) {
        Integer timeZoneSecond = user.getTimeZone();
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        startTime = DateTimeUtil.converUtC0ToLoaclTime(format, startTime, timeZoneSecond, user.getTimeScale());
        endTime = DateTimeUtil.converUtC0ToLoaclTime(format, endTime, timeZoneSecond, user.getTimeScale());

        // 制表时间
        String tabulationTime = DateTimeUtil.converUtC0ToLoaclTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, user.getTimeScale());


        Map<Integer, String> translate = languageTransService.translate(InOutFenceDetailTableHeaders.TRANS_TYPE, InOutFenceDetailTableHeaders.TRANS_CODE_LIST, lang);

        tableHeaders.append(translate.get(InOutFenceDetailTableHeaders.DETAILED_LIST_OF_GEOFENCE_ALARM.getTransCode())).append("(").append(exportTask.getTaskName()).append(")").append("|0,7;")
                .append(" ").append(translate.get(InOutFenceDetailTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,7;")
                .append(" ").append(translate.get(InOutFenceDetailTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,7;")
                .append(translate.get(InOutFenceDetailTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(InOutFenceDetailTableHeaders.DEVICE_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(InOutFenceDetailTableHeaders.CUSTOMER.getTransCode())).append("|2,0#")
                .append(translate.get(InOutFenceDetailTableHeaders.FENCE_NAME.getTransCode())).append("|3,0#")
                .append(translate.get(InOutFenceDetailTableHeaders.FENCE_TYPE.getTransCode())).append("|4,0#")
                .append(translate.get(InOutFenceDetailTableHeaders.GEOFENCE_IN_ALARM_TIME.getTransCode())).append("|5,0#")
                .append(translate.get(InOutFenceDetailTableHeaders.GEOFENCE_OUT_ALARM_TIME.getTransCode())).append("|6,0#")
                .append(translate.get(InOutFenceDetailTableHeaders.STATIC_TIME.getTransCode())).append("|7,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getFenceAlarmDetailTableHeaders(TokenUser user, String startTime, String endTime,String speedUnit) {
        Integer timeZoneSecond = user.getTimeZone();
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        startTime = DateTimeUtil.convertUtc0ToLocalTime(format, startTime, timeZoneSecond, user.getTimeScale());
        endTime = DateTimeUtil.convertUtc0ToLocalTime(format, endTime, timeZoneSecond, user.getTimeScale());

        // 制表时间
        String tabulationTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond);

        Map<Integer, String> translate = languageTransService.translate(FenceAlarmDetailTableHeaders.TRANS_TYPE, FenceAlarmDetailTableHeaders.TRANS_CODE_LIST, lang);
        tableHeaders.append(translate.get(FenceAlarmDetailTableHeaders.FENCE_ALARM_DETAILS.getTransCode())).append("|0,8;")
                .append(" ").append(translate.get(FenceAlarmDetailTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,8;")
                .append(" ").append(translate.get(FenceAlarmDetailTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,8;")
                .append(translate.get(FenceAlarmDetailTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(FenceAlarmDetailTableHeaders.DEVICE_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(FenceAlarmDetailTableHeaders.CUSTOMER.getTransCode())).append("|2,0#")
                .append(translate.get(FenceAlarmDetailTableHeaders.FENCE_NAME.getTransCode())).append("|3,0#")
                .append(translate.get(FenceAlarmDetailTableHeaders.ALARM_TYPE.getTransCode())).append("|4,0#")
                    .append(translate.get(FenceAlarmDetailTableHeaders.ALARM_SPEED.getTransCode())).append(" (").append(speedUnit).append(")").append("|5,0#")
                    .append(translate.get(FenceAlarmDetailTableHeaders.SPEED_LIMIT.getTransCode())).append(" (").append(speedUnit).append(")").append("|6,0#")
                .append(translate.get(FenceAlarmDetailTableHeaders.GPS_TIME.getTransCode())).append("|7,0#")
                .append(translate.get(FenceAlarmDetailTableHeaders.ADDRESS.getTransCode())).append("|8,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getFenceSpeedingAlarmDetailTableHeaders (TokenUser user, String startTime, String endTime, String speedUnit) {
        Integer timeZoneSecond = user.getTimeZone();
        String lang = user.getLang();

        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        startTime = DateTimeUtil.convertUtc0ToLocalTime(format, startTime, timeZoneSecond, user.getTimeScale());
        endTime = DateTimeUtil.convertUtc0ToLocalTime(format, endTime, timeZoneSecond, user.getTimeScale());

        // 制表时间
        String tabulationTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond);
        Map<Integer, String> translate = languageTransService.translate(FenceSpeedingAlarmDetailTableHeaders.TRANS_TYPE, FenceSpeedingAlarmDetailTableHeaders.TRANS_CODE_LIST, lang);
        tableHeaders.append(translate.get(FenceSpeedingAlarmDetailTableHeaders.FENCE_SPEEDING_ALARM_DETAILS.getTransCode())).append("|0,8;")
                    .append(" ").append(translate.get(FenceSpeedingAlarmDetailTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,8;")
                    .append(" ").append(translate.get(FenceSpeedingAlarmDetailTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,8;")
                    .append(translate.get(FenceSpeedingAlarmDetailTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                    .append(translate.get(FenceSpeedingAlarmDetailTableHeaders.DEVICE_NAME.getTransCode())).append("|1,0#")
                    .append(translate.get(FenceSpeedingAlarmDetailTableHeaders.CUSTOMER.getTransCode())).append("|2,0#")
                    .append(translate.get(FenceSpeedingAlarmDetailTableHeaders.FENCE_NAME.getTransCode())).append("|3,0#")
                    .append(translate.get(FenceSpeedingAlarmDetailTableHeaders.ALARM_TYPE.getTransCode())).append("|4,0#")
                    .append(translate.get(FenceSpeedingAlarmDetailTableHeaders.ALARM_SPEED.getTransCode())).append(" (").append(speedUnit).append(")").append("|5,0#")
                    .append(translate.get(FenceSpeedingAlarmDetailTableHeaders.SPEED_LIMIT.getTransCode())).append(" (").append(speedUnit).append(")").append("|6,0#")
                    .append(translate.get(FenceSpeedingAlarmDetailTableHeaders.GPS_TIME.getTransCode())).append("|7,0#")
                    .append(translate.get(FenceSpeedingAlarmDetailTableHeaders.ADDRESS.getTransCode())).append("|8,0#");
        return tableHeaders.toString();
    }



    @Override
    public String routeDetailTableHeaders(TokenUser user, String startTime, String endTime) {
        Integer timeZoneSecond = user.getTimeZone();
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        startTime = DateTimeUtil.convertUtc0ToLocalTime(format, startTime, timeZoneSecond, user.getTimeScale());
        endTime = DateTimeUtil.convertUtc0ToLocalTime(format, endTime, timeZoneSecond, user.getTimeScale());
        
        String speedUnit = MileageConstant.PREFENCE_KM.equals(user.getMileageUnit()) ? MileageConstant.KILOMETER_PER_HOUR : MileageConstant.MILE_PER_HOUR;
        
        // 制表时间
        String tabulationTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond);

        Map<Integer, String> translate = languageTransService.translate(RouteDetailTableHeaders.TRANS_TYPE, RouteDetailTableHeaders.TRANS_CODE_LIST, lang);

        tableHeaders.append(translate.get(RouteDetailTableHeaders.PATH_STATISTIC.getTransCode())).append("|0,8;")
                .append(" ").append(translate.get(RouteDetailTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,8;")
                .append(" ").append(translate.get(RouteDetailTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,8;")
                .append(translate.get(RouteDetailTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(RouteDetailTableHeaders.DEVICE_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(RouteDetailTableHeaders.CUSTOMER.getTransCode())).append("|2,0#")
                .append(translate.get(RouteDetailTableHeaders.PATH_NAME.getTransCode())).append("|3,0#")
                .append(translate.get(RouteDetailTableHeaders.ALARM_TYPE.getTransCode())).append("|4,0#")
                .append(translate.get(RouteDetailTableHeaders.SPEED.getTransCode())).append("(").append(speedUnit).append(")").append("|5,0#")
                .append(translate.get(RouteDetailTableHeaders.GPS_TIME.getTransCode())).append("|6,0#")
                .append(translate.get(RouteDetailTableHeaders.ADDRESS.getTransCode())).append("|7,0#");
        return tableHeaders.toString();
    }

    @Override
    public String routeDetailTableHeaders(TokenUser user, String startTime, String endTime, String speedUnit, ExportTask exportTask) {
        Integer timeZoneSecond = user.getTimeZone();
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        startTime = DateTimeUtil.converUtC0ToLoaclTime(format, startTime, timeZoneSecond, user.getTimeScale());
        endTime = DateTimeUtil.converUtC0ToLoaclTime(format, endTime, timeZoneSecond, user.getTimeScale());

        // 制表时间
        String tabulationTime = DateTimeUtil.converUtC0ToLoaclTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, user.getTimeScale());


        Map<Integer, String> translate = languageTransService.translate(RouteDetailTableHeaders.TRANS_TYPE, RouteDetailTableHeaders.TRANS_CODE_LIST, lang);

        tableHeaders.append(translate.get(RouteDetailTableHeaders.PATH_STATISTIC.getTransCode())).append(exportTask.getTaskName()).append("|0,7;")
                .append(" ").append(translate.get(RouteDetailTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,7;")
                .append(" ").append(translate.get(RouteDetailTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,7;")
                .append(translate.get(RouteDetailTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(RouteDetailTableHeaders.DEVICE_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(RouteDetailTableHeaders.CUSTOMER.getTransCode())).append("|2,0#")
                .append(translate.get(RouteDetailTableHeaders.PATH_NAME.getTransCode())).append("|3,0#")
                .append(translate.get(RouteDetailTableHeaders.ALARM_TYPE.getTransCode())).append("|4,0#")
                .append(translate.get(RouteDetailTableHeaders.SPEED.getTransCode())).append(speedUnit).append("|5,0#")
                .append(translate.get(RouteDetailTableHeaders.GPS_TIME.getTransCode())).append("|6,0#")
                .append(translate.get(RouteDetailTableHeaders.ADDRESS.getTransCode())).append("|7,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getDriveStaExportTableHeaders(TokenUser user, String startTime, String endTime, ExportTask exportTask) {
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        Map<Integer, String> translate = languageTransService.translate(DriveStaExportTableHeaders.TRANS_TYPE, DriveStaExportTableHeaders.TRANS_CODE_LIST, lang);

        Integer timeZoneSecond = user.getTimeZone();
        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        startTime = DateTimeUtil.converUtC0ToLoaclTime(format, startTime, timeZoneSecond, user.getTimeScale());
        endTime = DateTimeUtil.converUtC0ToLoaclTime(format, endTime, timeZoneSecond, user.getTimeScale());
        // 制表时间
        String tabulationTime = DateTimeUtil.converUtC0ToLoaclTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, user.getTimeScale());

        // 报表任务表头
        tableHeaders.append(translate.get(DriveStaExportTableHeaders.DRIVING_BEHAVIOR.getTransCode())).append("(").append(exportTask.getTaskName()).append(")").append("|0,6;")
                .append(" ").append(translate.get(DriveStaExportTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,6;")
                .append(" ").append(translate.get(DriveStaExportTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,6;")

                .append(translate.get(DriveStaExportTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(DriveStaExportTableHeaders.DEVICE_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(DriveStaExportTableHeaders.CUSTOMER.getTransCode())).append("|2,0#")
                .append(translate.get(DriveStaExportTableHeaders.IMEI.getTransCode())).append("|3,0#")
                .append(translate.get(DriveStaExportTableHeaders.SHARP_TURN.getTransCode())).append("|4,0#")
                .append(translate.get(DriveStaExportTableHeaders.ACCELERATION.getTransCode())).append("|5,0#")
                .append(translate.get(DriveStaExportTableHeaders.SLOW_DOWN.getTransCode())).append("|6,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getCarChargingStaTableHeaders(TokenUser user) {
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        Map<Integer, String> translate = languageTransService.translate(CarChargingStaTableHeaders.TRANS_TYPE, CarChargingStaTableHeaders.TRANS_CODE_LIST, lang);

        tableHeaders.append(translate.get(CarChargingStaTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(CarChargingStaTableHeaders.DEVICE_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(CarChargingStaTableHeaders.IMEI.getTransCode())).append("|2,0#")
                .append(translate.get(CarChargingStaTableHeaders.START_TIME.getTransCode())).append("|3,0#")
                .append(translate.get(CarChargingStaTableHeaders.START_POWER_PERCENT.getTransCode())).append("|4,0#")
                .append(translate.get(CarChargingStaTableHeaders.END_TIME.getTransCode())).append("|5,0#")
                .append(translate.get(CarChargingStaTableHeaders.END_POWER_PERCENT.getTransCode())).append("|6,0#")
                .append(translate.get(CarChargingStaTableHeaders.ACCUMULATE_POWER_PERCENT.getTransCode())).append("|7,0#")
                .append(translate.get(CarChargingStaTableHeaders.ACCUMULATE_CHARGING_TIME.getTransCode())).append("|8,0#")
                .append(translate.get(CarChargingStaTableHeaders.ADDRESS.getTransCode())).append("|9,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getCarChargingStaTableHeaders(TokenUser user, String startTime, String endTime, ExportTask exportTask) {
        String lang = user.getLang();

        Map<Integer, String> translate = languageTransService.translate(CarChargingStaTableHeaders.TRANS_TYPE, CarChargingStaTableHeaders.TRANS_CODE_LIST, lang);

        Integer timeZoneSecond = user.getTimeZone();
        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        startTime = DateTimeUtil.converUtC0ToLoaclTime(format, startTime, timeZoneSecond, user.getTimeScale());
        endTime = DateTimeUtil.converUtC0ToLoaclTime(format, endTime, timeZoneSecond, user.getTimeScale());
        // 制表时间
        String tabulationTime = DateTimeUtil.converUtC0ToLoaclTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, user.getTimeScale());
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();
        // 报表任务表头
        tableHeaders.append(translate.get(CarChargingStaTableHeaders.CHARGING_STATISTICS.getTransCode())).append("(").append(exportTask.getTaskName()).append(")").append("|0,9;")
                .append(" ").append(translate.get(CarChargingStaTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,9;")
                .append(" ").append(translate.get(CarChargingStaTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,9;")
                .append(translate.get(CarChargingStaTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(CarChargingStaTableHeaders.DEVICE_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(CarChargingStaTableHeaders.IMEI.getTransCode())).append("|2,0#")
                .append(translate.get(CarChargingStaTableHeaders.START_TIME.getTransCode())).append("|3,0#")
                .append(translate.get(CarChargingStaTableHeaders.START_POWER_PERCENT.getTransCode())).append("|4,0#")
                .append(translate.get(CarChargingStaTableHeaders.END_TIME.getTransCode())).append("|5,0#")
                .append(translate.get(CarChargingStaTableHeaders.END_POWER_PERCENT.getTransCode())).append("|6,0#")
                .append(translate.get(CarChargingStaTableHeaders.ACCUMULATE_POWER_PERCENT.getTransCode())).append("|7,0#")
                .append(translate.get(CarChargingStaTableHeaders.ACCUMULATE_CHARGING_TIME.getTransCode())).append("|8,0#")
                .append(translate.get(CarChargingStaTableHeaders.ADDRESS.getTransCode())).append("|9,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getPunchDetailTableHeaders(TokenUser user) {
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        Map<Integer, String> translate = languageTransService.translate(PunchDetailTableHeaders.TRANS_TYPE, PunchDetailTableHeaders.TRANS_CODE_LIST, lang);

        tableHeaders.append(translate.get(PunchDetailTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(PunchDetailTableHeaders.DRIVER_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(PunchDetailTableHeaders.CARD_NUMBER.getTransCode())).append("|2,0#")
                .append(translate.get(PunchDetailTableHeaders.DEVICE_NAME.getTransCode())).append("|3,0#")
                .append(translate.get(PunchDetailTableHeaders.CUSTOMER.getTransCode())).append("|4,0#")
                .append(translate.get(PunchDetailTableHeaders.PUNCH_TIME.getTransCode())).append("|5,0#")
                .append(translate.get(PunchDetailTableHeaders.PUNCH_ADDRESS.getTransCode())).append("|6,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getPunchDetailTableHeaders(TokenUser user, ExportTask exportTask) {
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        Integer timeZoneSecond = user.getTimeZone();
        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String startTime = DateTimeUtil.converUtC0ToLoaclTime(format, DateUtil.formatDateTime(exportTask.getExportStartTime()), timeZoneSecond, user.getTimeScale());
        String endTime = DateTimeUtil.converUtC0ToLoaclTime(format, DateUtil.formatDateTime(exportTask.getExportEndTime()), timeZoneSecond, user.getTimeScale());
        // 制表时间
        String tabulationTime = DateTimeUtil.converUtC0ToLoaclTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, user.getTimeScale());

        Map<Integer, String> translate = languageTransService.translate(PunchDetailTableHeaders.TRANS_TYPE, PunchDetailTableHeaders.TRANS_CODE_LIST, lang);

        tableHeaders.append(translate.get(PunchDetailTableHeaders.DRIVER_PUNCH_DETAIL.getTransCode())).append("(").append(exportTask.getTaskName()).append(")").append("|0,6;")
                .append(" ").append(translate.get(PunchDetailTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,6;")
                .append(" ").append(translate.get(PunchDetailTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,6;")
                .append(translate.get(PunchDetailTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(PunchDetailTableHeaders.DRIVER_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(PunchDetailTableHeaders.CARD_NUMBER.getTransCode())).append("|2,0#")
                .append(translate.get(PunchDetailTableHeaders.DEVICE_NAME.getTransCode())).append("|3,0#")
                .append(translate.get(PunchDetailTableHeaders.CUSTOMER.getTransCode())).append("|4,0#")
                .append(translate.get(PunchDetailTableHeaders.PUNCH_TIME.getTransCode())).append("|5,0#")
                .append(translate.get(PunchDetailTableHeaders.PUNCH_ADDRESS.getTransCode())).append("|6,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getPunchStaTableHeaders(TokenUser user) {
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        Map<Integer, String> translate = languageTransService.translate(PunchStaTableHeaders.TRANS_TYPE, PunchStaTableHeaders.TRANS_CODE_LIST, lang);

        tableHeaders.append(translate.get(PunchStaTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(PunchStaTableHeaders.DRIVER_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(PunchStaTableHeaders.CARD_NUMBER.getTransCode())).append("|2,0#")
                .append(translate.get(PunchStaTableHeaders.DEVICE_NAME.getTransCode())).append("|3,0#")
                .append(translate.get(PunchStaTableHeaders.CUSTOMER.getTransCode())).append("|4,0#")
                .append(translate.get(PunchStaTableHeaders.PUNCH_METHOD.getTransCode())).append("|5,0#")
                .append(translate.get(PunchStaTableHeaders.PUNCH_STATUS.getTransCode())).append("|6,0#")
                .append(translate.get(PunchStaTableHeaders.PUNCH_TIME.getTransCode())).append("|7,0#")
                .append(translate.get(PunchStaTableHeaders.PUNCH_ADDRESS.getTransCode())).append("|8,0#")
                .append(translate.get(PunchStaTableHeaders.WITHDRAWAL_METHOD.getTransCode())).append("|9,0#")
                .append(translate.get(PunchStaTableHeaders.WITHDRAWAL_STATUS.getTransCode())).append("|10,0#")
                .append(translate.get(PunchStaTableHeaders.WITHDRAWAL_TIME.getTransCode())).append("|11,0#")
                .append(translate.get(PunchStaTableHeaders.WITHDRAWAL_ADDRESS.getTransCode())).append("|12,0#")
                .append(translate.get(PunchStaTableHeaders.DURATION.getTransCode())).append("|13,0#")
                .append(translate.get(PunchStaTableHeaders.MILEAGE.getTransCode())).append("|14,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getPunchStaTableHeaders(TokenUser user, ExportTask exportTask) {
        String lang = user.getLang();
        Integer timeZoneSecond = user.getTimeZone();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        Map<Integer, String> translate = languageTransService.translate(PunchStaTableHeaders.TRANS_TYPE, PunchStaTableHeaders.TRANS_CODE_LIST, lang);

        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String startTime = DateTimeUtil.converUtC0ToLoaclTime(format, DateUtil.formatDateTime(exportTask.getExportStartTime()), timeZoneSecond, user.getTimeScale());
        String endTime = DateTimeUtil.converUtC0ToLoaclTime(format, DateUtil.formatDateTime(exportTask.getExportEndTime()), timeZoneSecond, user.getTimeScale());
        // 制表时间
        String tabulationTime = DateTimeUtil.converUtC0ToLoaclTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, user.getTimeScale());
        tableHeaders.append(translate.get(PunchStaTableHeaders.DRIVER_PUNCH_STATISTICS.getTransCode())).append("(").append(exportTask.getTaskName()).append(")").append("|0,14;")
                .append(" ").append(translate.get(PunchStaTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,14;")
                .append(" ").append(translate.get(PunchDetailTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,14;")
                .append(translate.get(PunchStaTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(PunchStaTableHeaders.DRIVER_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(PunchStaTableHeaders.CARD_NUMBER.getTransCode())).append("|2,0#")
                .append(translate.get(PunchStaTableHeaders.DEVICE_NAME.getTransCode())).append("|3,0#")
                .append(translate.get(PunchStaTableHeaders.CUSTOMER.getTransCode())).append("|4,0#")
                .append(translate.get(PunchStaTableHeaders.PUNCH_METHOD.getTransCode())).append("|5,0#")
                .append(translate.get(PunchStaTableHeaders.PUNCH_STATUS.getTransCode())).append("|6,0#")
                .append(translate.get(PunchStaTableHeaders.PUNCH_TIME.getTransCode())).append("|7,0#")
                .append(translate.get(PunchStaTableHeaders.PUNCH_ADDRESS.getTransCode())).append("|8,0#")
                .append(translate.get(PunchStaTableHeaders.WITHDRAWAL_METHOD.getTransCode())).append("|9,0#")
                .append(translate.get(PunchStaTableHeaders.WITHDRAWAL_STATUS.getTransCode())).append("|10,0#")
                .append(translate.get(PunchStaTableHeaders.WITHDRAWAL_TIME.getTransCode())).append("|11,0#")
                .append(translate.get(PunchStaTableHeaders.WITHDRAWAL_ADDRESS.getTransCode())).append("|12,0#")
                .append(translate.get(PunchStaTableHeaders.DURATION.getTransCode())).append("|13,0#")
                .append(translate.get(PunchStaTableHeaders.MILEAGE.getTransCode())).append("|14,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getStaOverviewTableHeaders(TokenUser user) {
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        Map<Integer, String> translate = languageTransService.translate(StaOverviewTableHeaders.TRANS_TYPE, StaOverviewTableHeaders.TRANS_CODE_LIST, lang);

        tableHeaders.append(translate.get(StaOverviewTableHeaders.DEVICE_NAME.getTransCode())).append("|0,0#")
                .append(translate.get(StaOverviewTableHeaders.TOTAL_MILEAGE.getTransCode())).append("|1,0#")
                .append(translate.get(StaOverviewTableHeaders.TOTAL_OVER_SPEED_TIMES.getTransCode())).append("|2,0#")
                .append(translate.get(StaOverviewTableHeaders.TOTAL_STOP_TIMES.getTransCode())).append("|3,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getStaOverviewTableHeaders(TokenUser user, String mileageUnit, ExportTask exportTask, StaOverviewHeaderDto staOverviewHeaderDto) {
        Integer timeZoneSecond = user.getTimeZone();

        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String startTime = DateTimeUtil.converUtC0ToLoaclTime(format, DateTimeUtil.DateTimeToString(exportTask.getExportStartTime()), timeZoneSecond, user.getTimeScale());
        String endTime = DateTimeUtil.converUtC0ToLoaclTime(format, DateTimeUtil.DateTimeToString(exportTask.getExportEndTime()), timeZoneSecond, user.getTimeScale());
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        Map<Integer, String> translate = languageTransService.translate(StaOverviewTableHeaders.TRANS_TYPE, StaOverviewTableHeaders.TRANS_CODE_LIST, lang);

        // 制表时间
        String tabulationTime = DateTimeUtil.converUtC0ToLoaclTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, user.getTimeScale());
        String mileageUnitStr = user.getMileageUnit().equals(MileageConstant.PREFENCE_KM) ? MileageConstant.KILOMETRE : MileageConstant.MILE;

        MileageConvertDTO totalMileage = MileageUtil.getMileageByPerfence(staOverviewHeaderDto.getTotalMileage(), mileageUnit);

        tableHeaders.append(translate.get(StaOverviewTableHeaders.STATISTICS_OVERVIEW.getTransCode())).append("(").append(exportTask.getTaskName()).append(")").append("|0,5;")
                .append(" ").append(translate.get(StaOverviewTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,5;")
                .append(" ").append(translate.get(StaOverviewTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,5;")

                .append(" ").append(translate.get(StaOverviewTableHeaders.DEVICE_COUNT.getTransCode())).append("：").append(staOverviewHeaderDto.getDeviceCount())
                .append("  ").append(translate.get(StaOverviewTableHeaders.TOTAL_MILEAGE.getTransCode())).append("：").append(totalMileage.getMileageStr())
                .append("  ").append(translate.get(StaOverviewTableHeaders.TOTAL_OVER_SPEED_TIMES.getTransCode())).append("：").append(staOverviewHeaderDto.getOverSpeed())
                .append("  ").append(translate.get(StaOverviewTableHeaders.TOTAL_STOP_TIMES.getTransCode())).append("：").append(staOverviewHeaderDto.getStopCount()).append("|0,5;")

                .append(translate.get(StaOverviewTableHeaders.SERIAL_NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(StaOverviewTableHeaders.DEVICE_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(StaOverviewTableHeaders.ENT_NAME.getTransCode())).append("|2,0#")
                .append(translate.get(StaOverviewTableHeaders.MILEAGE.getTransCode())).append("(").append(mileageUnitStr).append(")").append("|3,0#")
                .append(translate.get(StaOverviewTableHeaders.OVER_SPEED_TIMES.getTransCode())).append("|4,0#")
                .append(translate.get(StaOverviewTableHeaders.STOP_TIMES.getTransCode())).append("|5,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getMileageStaTableHeaders(TokenUser user, String startTime, String endTime) {
        Integer timeZoneSecond = user.getTimeZone();
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String startLocalTime = DateTimeUtil.convertUtc0ToLocalTime(format, startTime, timeZoneSecond, user.getTimeScale());
        String endLocalTime = DateTimeUtil.convertUtc0ToLocalTime(format, endTime, timeZoneSecond, user.getTimeScale());
        // 制表时间
        String tabulationTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, user.getTimeScale());

        Map<Integer, String> translate = languageTransService.translate(MileageStaTableHeaders.TRANS_TYPE, MileageStaTableHeaders.TRANS_CODE_LIST, lang);

        String mileagePerfence = MileageConstant.PREFENCE_KM.equals(user.getMileageUnit()) ? MileageConstant.KILOMETRE : MileageConstant.MILE;
        String speedUnit = MileageConstant.PREFENCE_KM.equals(user.getMileageUnit()) ? MileageConstant.KILOMETER_PER_HOUR : MileageConstant.MILE_PER_HOUR;

        tableHeaders.append(translate.get(MileageStaTableHeaders.Mileage_Statistics.getTransCode())).append("|0,7;")
                .append(translate.get(MileageStaTableHeaders.STATISTICS_DATE.getTransCode())).append(": ").append(startLocalTime).append(" ~ ").append(endLocalTime).append("|0,7;")
                .append(translate.get(MileageStaTableHeaders.TABULATION_TIME.getTransCode())).append(": ").append(tabulationTime).append("|0,7;")
                .append(translate.get(MileageStaTableHeaders.DEVICE_NAME.getTransCode())).append("|0,0#")
                .append(translate.get(MileageStaTableHeaders.IMEI.getTransCode())).append("|1,0#")
                .append(translate.get(MileageStaTableHeaders.DATE.getTransCode())).append("|2,0#")
                .append(translate.get(MileageStaTableHeaders.MILEAGE.getTransCode())).append("(").append(mileagePerfence).append(")").append("|3,0#")
                .append(translate.get(MileageStaTableHeaders.OVER_SPEED_TIMES.getTransCode())).append("|4,0#")
                .append(translate.get(MileageStaTableHeaders.OVER_SPEED_VALUE.getTransCode())).append("(").append(speedUnit).append(")").append("|5,0#")
                .append(translate.get(MileageStaTableHeaders.STOP_TIMES.getTransCode())).append("|6,0#")
                .append(translate.get(MileageStaTableHeaders.OIL_CONSUME.getTransCode())).append("|7,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getAlarmOverviewTableHeaders(TokenUser user, String alarmTypes, ExportTask exportTask, Integer size) {
        Integer timeZoneSecond = user.getTimeZone();
        String lang = user.getLang();

        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String startTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.DateTimeToString(exportTask.getExportStartTime()), timeZoneSecond, user.getTimeScale());
        String endTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.DateTimeToString(exportTask.getExportEndTime()), timeZoneSecond, user.getTimeScale());

        // 制表时间
        String tabulationTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, user.getTimeScale());

        // 表头国际化
        Map<Integer, String> headersTransMap = languageTransService.translate(AlarmOverviewTableHeaders.TRANS_TYPE, AlarmOverviewTableHeaders.TRANS_CODE_LIST, lang);

        List<Integer> alarmTypeList = StringUtil.getIntegerList(alarmTypes);
        List<Integer> tranCodes;
        if (StringUtil.isNotBlank(alarmTypes)) {
            tranCodes = alarmTypeList.stream().map(AlarmTypeEnum.ALARM_TYPE_TRANS::get).collect(Collectors.toList());
        } else {
            tranCodes = new ArrayList<>();
            tranCodes.add(AlarmTypeEnum.ALARM_1.getTranCode());
            tranCodes.add(AlarmTypeEnum.ALARM_2.getTranCode());
            tranCodes.add(AlarmTypeEnum.ALARM_3.getTranCode());
            tranCodes.add(AlarmTypeEnum.ALARM_4.getTranCode());
            tranCodes.add(AlarmTypeEnum.ALARM_5.getTranCode());
            tranCodes.add(AlarmTypeEnum.ALARM_6.getTranCode());
            tranCodes.add(AlarmTypeEnum.ALARM_7.getTranCode());
        }
        Map<Integer, String> alarmTransMap = languageTransService.translate(AlarmTypeEnum.TRANS_TYPE, tranCodes, lang);

        int length = tranCodes.size();

        // 设置表头
        StringBuilder tableHeaders = new StringBuilder();
        tableHeaders.append(headersTransMap.get(AlarmOverviewTableHeaders.ALERT_OVERVIEW.getTransCode())).append("(").append(exportTask.getTaskName()).append(")").append(String.format("|0,%s;", length + 1))
                .append(" ").append(headersTransMap.get(AlarmOverviewTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append(String.format("|0,%s;", length + 1))
                .append(" ").append(headersTransMap.get(AlarmOverviewTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append(String.format("|0,%s;", length + 1))
                .append(" ").append(headersTransMap.get(AlarmOverviewTableHeaders.DEVICE_COUNT.getTransCode())).append("：").append(size).append(String.format("|0,%s;", length + 1));

        tableHeaders.append(headersTransMap.get(AlarmOverviewTableHeaders.NUMBER.getTransCode())).append("|0,0#");
        tableHeaders.append(headersTransMap.get(AlarmOverviewTableHeaders.DEVICE_NAME.getTransCode())).append("|1,0#");

        // 拼接表头
        for (int i = 2; i < tranCodes.size() + 2; i++) {
            tableHeaders.append(alarmTransMap.get(tranCodes.get(i - 2))).append("|" + i + "," + 0 + "#");
        }
        return tableHeaders.toString();
    }

    @Override
    public String getAlarmStaTableHeaders(TokenUser user, String alarmTypes, ExportTask exportTask, CarDto car, int count) {
        Integer timeZoneSecond = user.getTimeZone();
        String lang = user.getLang();

        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String startTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.DateTimeToString(exportTask.getExportStartTime()), timeZoneSecond, user.getTimeScale());
        String endTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.DateTimeToString(exportTask.getExportEndTime()), timeZoneSecond, user.getTimeScale());
        long durationDays = DateTimeUtil.diffDays(endTime.substring(0, 10), startTime.substring(0, 10)) + 1;
        String tabulationTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, user.getTimeScale());

        Map<Integer, String> translateMap = languageTransService.translate(AlarmStaTableHeaders.TRANS_TYPE, AlarmStaTableHeaders.TRANS_CODE_LIST, lang);

        List<Integer> alarmTypeList = StringUtil.getIntegerList(alarmTypes);
        List<Integer> tranCodes = alarmTypeList.stream().map(AlarmTypeEnum.ALARM_TYPE_TRANS::get).collect(Collectors.toList());
        // 告警翻译
        Map<Integer, String> alarmTypeTransMap = languageTransService.translate(AlarmTypeEnum.TRANS_TYPE, tranCodes, lang);

        int length = tranCodes.size() + 1;

        // 设置表头
        StringBuilder tableHeaders = new StringBuilder();
        tableHeaders.append(translateMap.get(AlarmStaTableHeaders.ALERT_STATISTICS.getTransCode())).append("(").append(exportTask.getTaskName()).append(")").append(String.format("|0,%s;", length))
                .append(" ").append(translateMap.get(AlarmStaTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append(String.format("|0,%s;", length))
                .append(" ").append(translateMap.get(AlarmStaTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append(String.format("|0,%s;", length))
                .append(translateMap.get(AlarmStaTableHeaders.DEVICE_NAME.getTransCode())).append(":").append(car.getMachineName())
                .append("    ").append(translateMap.get(AlarmStaTableHeaders.IMEI.getTransCode())).append(":").append(car.getImei())
                .append("    ").append(translateMap.get(AlarmStaTableHeaders.PLATE_NO.getTransCode())).append(":").append(car.getCarNO())
                .append("    ").append(translateMap.get(AlarmStaTableHeaders.ALARM_TIMES.getTransCode())).append(":").append(count)
                .append(String.format("|0,%s;", length))
                .append(translateMap.get(AlarmStaTableHeaders.TOTAL_NUMBER_OF_DAYS.getTransCode())).append(":").append(durationDays).append(String.format("|0,%s;", length));

        tableHeaders.append(translateMap.get(AlarmStaTableHeaders.SERIAL_NUMBER.getTransCode())).append("|0,0#");
        tableHeaders.append(translateMap.get(AlarmStaTableHeaders.DATE.getTransCode())).append("|1,0#");

        // 拼接表头
        for (int i = 2; i < tranCodes.size() + 2; i++) {
            tableHeaders.append(alarmTypeTransMap.get(tranCodes.get(i - 2))).append("|" + i + "," + 0 + "#");
        }

        return tableHeaders.toString();
    }

    @Override
    public String getTemperatureStaHeaders(TokenUser user, String startTime, String endTime, ExportTask exportTask, ExportTaskCar exportTaskCar, CarDto car) {
        String lang = user.getLang().toUpperCase();

        Map<Integer, String> translate = languageTransService.translate(TemperatureStaHeaders.TRANS_TYPE, TemperatureStaHeaders.TRANS_CODE_LIST, lang);
        Integer timeZoneSecond = user.getTimeZone();
        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        startTime = DateTimeUtil.converUtC0ToLoaclTime(format, startTime, timeZoneSecond, user.getTimeScale());
        endTime = DateTimeUtil.converUtC0ToLoaclTime(format, endTime, timeZoneSecond, user.getTimeScale());
        // 制表时间
        String tabulationTime = DateTimeUtil.converUtC0ToLoaclTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, user.getTimeScale());

        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        // 报表任务表头
        tableHeaders
                .append(translate.get(TemperatureStaHeaders.TEMPERATURE_STATISTICS.getTransCode())).append("(").append(exportTask.getTaskName()).append(")").append("|0,6;")
                .append(" ").append(translate.get(TemperatureStaHeaders.DEVICE_NAME.getTransCode())).append("：").append(exportTaskCar.getMachineName()).append("|0,6;")
                .append(" ").append(translate.get(TemperatureStaHeaders.IMEI.getTransCode())).append("：").append(exportTaskCar.getImei())
                .append(" ").append(translate.get(TemperatureStaHeaders.PLATE_NO.getTransCode())).append("：").append(car.getCarNO()).append("|0,6;")
                .append(" ").append(translate.get(TemperatureStaHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,6;")
                .append(" ").append(translate.get(TemperatureStaHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,6;");


        tableHeaders.append(translate.get(TemperatureStaHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(TemperatureStaHeaders.TIME.getTransCode())).append("|1,0#")
                .append(translate.get(TemperatureStaHeaders.TEMPERATURE.getTransCode())).append("(°C)").append("|2,0#")
                .append(translate.get(TemperatureStaHeaders.TEMPERATURE_1.getTransCode())).append("|3,0#")
                .append(translate.get(TemperatureStaHeaders.TEMPERATURE_2.getTransCode())).append("|4,0#")
                .append(translate.get(TemperatureStaHeaders.TEMPERATURE_3.getTransCode())).append("|5,0#")
                .append(translate.get(TemperatureStaHeaders.ADDRESS.getTransCode())).append("|6,0#");

        return tableHeaders.toString();
    }

    @Override
    public String getBarCodeStaHeaders(TokenUser user, String startTime, String endTime, ExportTask exportTask) {
        String lang = user.getLang().toUpperCase();

        Map<Integer, String> translate = languageTransService.translate(BarCodeStaHeaders.TRANS_TYPE, BarCodeStaHeaders.TRANS_CODE_LIST, lang);

        Integer timeZoneSecond = user.getTimeZone();
        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        startTime = DateTimeUtil.converUtC0ToLoaclTime(format, startTime, timeZoneSecond, user.getTimeScale());
        endTime = DateTimeUtil.converUtC0ToLoaclTime(format, endTime, timeZoneSecond, user.getTimeScale());
        // 制表时间
        String tabulationTime = DateTimeUtil.converUtC0ToLoaclTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, user.getTimeScale());
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        // 报表任务表头
        tableHeaders.append(translate.get(BarCodeStaHeaders.BARCODE_STATISTICS.getTransCode())).append("(").append(exportTask.getTaskName()).append(")").append("|0,7;")
                .append(" ").append(translate.get(BarCodeStaHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,7;")
                .append(" ").append(translate.get(BarCodeStaHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,7;");

        tableHeaders.append(translate.get(BarCodeStaHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(BarCodeStaHeaders.DEVICE_NAME.getTransCode())).append("|1,0#")

                .append(translate.get(BarCodeStaHeaders.BELONGS_TO_CUSTOMER.getTransCode())).append("|2,0#")

                .append(translate.get(BarCodeStaHeaders.CODE_SCAN_TIME.getTransCode())).append("|3,0#")
                .append(translate.get(BarCodeStaHeaders.BARCODE.getTransCode())).append("|4,0#")
                .append(translate.get(BarCodeStaHeaders.LONGITUDE.getTransCode())).append("|5,0#")
                .append(translate.get(BarCodeStaHeaders.LATITUDE.getTransCode())).append("|6,0#")
                .append(translate.get(BarCodeStaHeaders.ADDRESS.getTransCode())).append("|7,0#");
        return tableHeaders.toString();
    }


    @Override
    public String getOfflineStaTableHeaders(TokenUser user) {
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        Map<Integer, String> translate = languageTransService.translate(OfflineStaTableHeaders.TRANS_TYPE, OfflineStaTableHeaders.TRANS_CODE_LIST, lang);

        tableHeaders.append(translate.get(OfflineStaTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(OfflineStaTableHeaders.DEVICE_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(OfflineStaTableHeaders.CUSTOMER.getTransCode())).append("|2,0#")
                .append(translate.get(OfflineStaTableHeaders.IMEI.getTransCode())).append("|3,0#")
                .append(translate.get(OfflineStaTableHeaders.SIM_CARD.getTransCode())).append("|4,0#")
                .append(translate.get(OfflineStaTableHeaders.MACHINE_TYPE.getTransCode())).append("|5,0#")
                .append(translate.get(OfflineStaTableHeaders.PLATFORM_DUE.getTransCode())).append("|6,0#")
                .append(translate.get(OfflineStaTableHeaders.SERVICE_DUE.getTransCode())).append("|7,0#")
                .append(translate.get(OfflineStaTableHeaders.OFFLINE_DURATION.getTransCode())).append("|8,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getOfflineStaTableHeaders(TokenUser user, ExportTask exportTask) {

        Integer timeZoneSecond = user.getTimeZone();

        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String startTime = DateTimeUtil.converUtC0ToLoaclTime(format, DateTimeUtil.DateTimeToString(exportTask.getExportStartTime()), timeZoneSecond, user.getTimeScale());
        String endTime = DateTimeUtil.converUtC0ToLoaclTime(format, DateTimeUtil.DateTimeToString(exportTask.getExportEndTime()), timeZoneSecond, user.getTimeScale());
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();
        // 制表时间
        String tabulationTime = DateTimeUtil.converUtC0ToLoaclTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, user.getTimeScale());

        Map<Integer, String> translate = languageTransService.translate(OfflineStaTableHeaders.TRANS_TYPE, OfflineStaTableHeaders.TRANS_CODE_LIST, lang);

        tableHeaders.append(translate.get(OfflineStaTableHeaders.OFFLINE_STATISTICS.getTransCode())).append("(").append(exportTask.getTaskName()).append(")").append("|0,11;")
                .append(" ").append(translate.get(OfflineStaTableHeaders.STATISTIC_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,11;")
                .append(" ").append(translate.get(OfflineStaTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,11;")
                .append(translate.get(OfflineStaTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(OfflineStaTableHeaders.DEVICE_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(OfflineStaTableHeaders.CUSTOMER.getTransCode())).append("|2,0#")
                .append(translate.get(OfflineStaTableHeaders.IMEI.getTransCode())).append("|3,0#")
                .append(translate.get(OfflineStaTableHeaders.SIM_CARD.getTransCode())).append("|4,0#")
                .append(translate.get(OfflineStaTableHeaders.MACHINE_TYPE.getTransCode())).append("|5,0#")
                .append(translate.get(OfflineStaTableHeaders.PLATFORM_DUE.getTransCode())).append("|6,0#")
                .append(translate.get(OfflineStaTableHeaders.SERVICE_DUE.getTransCode())).append("|7,0#")
                .append(translate.get(OfflineStaTableHeaders.CUR_LONG_TIME.getTransCode())).append("|8,0#")
                .append(translate.get(OfflineStaTableHeaders.OFFLINE_START_TIME.getTransCode())).append("|9,0#")
                .append(translate.get(OfflineStaTableHeaders.OFFLINE_DURATION.getTransCode())).append("|10,0#")
                .append(translate.get(OfflineStaTableHeaders.PLACE.getTransCode())).append("|11,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getPeoplePunchTableHeaders(TokenUser user) {
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        Map<Integer, String> translate = languageTransService.translate(PeoplePunchTableHeaders.TRANS_TYPE, PeoplePunchTableHeaders.TRANS_CODE_LIST, lang);

        tableHeaders.append(translate.get(PeoplePunchTableHeaders.DEVICE_NAME.getTransCode())).append("|0,0#")
                .append(translate.get(PeoplePunchTableHeaders.CUSTOMER.getTransCode())).append("|1,0#")
                .append(translate.get(PeoplePunchTableHeaders.DATE.getTransCode())).append("|2,0#")
                .append(translate.get(PeoplePunchTableHeaders.PUNCH_TYPE.getTransCode())).append("|3,0#")
                .append(translate.get(PeoplePunchTableHeaders.PUNCH_TIME.getTransCode())).append("|4,0#")
                .append(translate.get(PeoplePunchTableHeaders.PUNCH_STATUS.getTransCode())).append("|5,0#")
                .append(translate.get(PeoplePunchTableHeaders.PUNCH_ADDRESS.getTransCode())).append("|6,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getPeoplePunchTableHeaders(TokenUser user, ExportTask exportTask) {
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        Map<Integer, String> translate = languageTransService.translate(PeoplePunchTableHeaders.TRANS_TYPE, PeoplePunchTableHeaders.TRANS_CODE_LIST, lang);
        Integer timeZoneSecond = user.getTimeZone();
        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String startTime = DateTimeUtil.converUtC0ToLoaclTime(format, DateUtil.formatDateTime(exportTask.getExportStartTime()), timeZoneSecond, user.getTimeScale());
        String endTime = DateTimeUtil.converUtC0ToLoaclTime(format, DateUtil.formatDateTime(exportTask.getExportEndTime()), timeZoneSecond, user.getTimeScale());
        // 制表时间
        String tabulationTime = DateTimeUtil.converUtC0ToLoaclTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, user.getTimeScale());

        tableHeaders.append(translate.get(PeoplePunchTableHeaders.PEOPLE_PUNCH.getTransCode())).append("(").append(exportTask.getTaskName()).append(")").append("|0,6;")
                .append(" ").append(translate.get(PeoplePunchTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,6;")
                .append(" ").append(translate.get(PeoplePunchTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,6;")
                .append(translate.get(PeoplePunchTableHeaders.DEVICE_NAME.getTransCode())).append("|0,0#")
                .append(translate.get(PeoplePunchTableHeaders.CUSTOMER.getTransCode())).append("|1,0#")
                .append(translate.get(PeoplePunchTableHeaders.DATE.getTransCode())).append("|2,0#")
                .append(translate.get(PeoplePunchTableHeaders.PUNCH_TYPE.getTransCode())).append("|3,0#")
                .append(translate.get(PeoplePunchTableHeaders.PUNCH_TIME.getTransCode())).append("|4,0#")
                .append(translate.get(PeoplePunchTableHeaders.PUNCH_STATUS.getTransCode())).append("|5,0#")
                .append(translate.get(PeoplePunchTableHeaders.PUNCH_ADDRESS.getTransCode())).append("|6,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getLoadReportHeaders(String lang,String speedUnit) {
        // 表头顺序固定
        String[] titles = new String[]{
                "Serial number",
                "Load",
                "Speed",
                "Time",
                "Address"
        };
        Map<String, String> translate = languageTransService.translate(Arrays.asList(titles), lang);
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        tableHeaders.append(translate.get(titles[0])).append("|0,0#")
                .append(translate.get(titles[1])).append("(t)").append("|1,0#")
                .append(translate.get(titles[2])).append("("+speedUnit+")").append("|2,0#")
                .append(translate.get(titles[3])).append("|3,0#")
                .append(translate.get(titles[4])).append("|4,0#");

        return tableHeaders.toString();
    }

    /**
     * 温湿度报警明细导出任务
     * @param user
     * @param startTime
     * @param endTime
     * @param machineName
     * @return
     */
    @Override
    public String getTempHumidAlarmTaskHeaders(TokenUser user, String startTime, String endTime, String machineName){
        Integer timeZoneSecond = user.getTimeZone();
        String lang = user.getLang();
        String timeScale = user.getTimeScale();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();


        Map<Integer, String> translate = languageTransService.translate(TempHumidAlarmTaskHeaders.TRANS_TYPE, TempHumidAlarmTaskHeaders.TRANS_CODE_LIST, lang);

        startTime = DateTimeUtil.converUtC0ToLoaclTime(startTime, timeZoneSecond, timeScale);
        endTime = DateTimeUtil.converUtC0ToLoaclTime(endTime, timeZoneSecond, timeScale);

        tableHeaders.append(translate.get(TempHumidAlarmTaskHeaders.Temperature_and_Humidity_Alert_Details.getTransCode())).append("|0,8;");
        tableHeaders.append(translate.get(TempHumidAlarmTaskHeaders.STATISTICS_DATE.getTransCode())).append(": ").append(startTime).append("~").append(endTime).append("|0,8;");
        tableHeaders.append(translate.get(TempHumidAlarmTaskHeaders.TABULATION_TIME.getTransCode())).append(": ").append(DateTimeUtil.converUtC0ToLoaclTime(DateTimeUtil.getUTCNowTime(), timeZoneSecond, timeScale)).append("|0,8;");
        tableHeaders.append(translate.get(TempHumidAlarmTaskHeaders.DEVICE_NAME.getTransCode())).append(": ").append(machineName).append("|0,8;");

        tableHeaders.append(translate.get(TempHumidAlarmTaskHeaders.NUMBER.getTransCode())).append("|0,0#");
        tableHeaders.append(translate.get(TempHumidAlarmTaskHeaders.Group.getTransCode())).append("|1,0#");
        tableHeaders.append(translate.get(TempHumidAlarmTaskHeaders.Subtag_id.getTransCode())).append("|2,0#");
        tableHeaders.append(translate.get(TempHumidAlarmTaskHeaders.Average_Temperature.getTransCode())).append(" (℃)").append("|3,0#");
        tableHeaders.append(translate.get(TempHumidAlarmTaskHeaders.Over_Temperature_Type.getTransCode())).append("|4,0#");
        tableHeaders.append(translate.get(TempHumidAlarmTaskHeaders.Over_Temperature_Duration.getTransCode())).append(" (min)").append("|5,0#");
        tableHeaders.append(translate.get(TempHumidAlarmTaskHeaders.Over_Temperature_Start_Time.getTransCode())).append("|6,0#");
        tableHeaders.append(translate.get(TempHumidAlarmTaskHeaders.Over_Temperature_End_Time.getTransCode())).append("|7,0#");
        tableHeaders.append(translate.get(TempHumidAlarmTaskHeaders.ADDRESS.getTransCode())).append("|8,0#");

        return tableHeaders.toString();
    }

    @Override
    public String getOilOverViewHeader(TokenUser user, String startTime, String endTime) {
        Integer timeZoneSecond = user.getTimeZone();
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String startUtc0Time = DateTimeUtil.convertUtc0ToLocalTime(format, startTime, timeZoneSecond, user.getTimeScale());
        String endUtc0Time = DateTimeUtil.convertUtc0ToLocalTime(format, endTime, timeZoneSecond, user.getTimeScale());

        String speedUnit = MileageConstant.PREFENCE_KM.equals(user.getMileageUnit()) ? MileageConstant.KILOMETER_PER_HOUR : MileageConstant.MILE_PER_HOUR;
        String mileageUnit = MileageConstant.PREFENCE_KM.equals(user.getMileageUnit()) ? MileageConstant.KILOMETRE : MileageConstant.MILE;

        // 制表时间
        String tabulationTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, user.getTimeScale());
        Map<Integer, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT, FuelOverviewTableHeaders.TRANS_CODE_LIST, lang);

        tableHeaders.append(translate.get(FuelOverviewTableHeaders.OIL_VOLUME_OVERVIEW.getTransCode())).append("|0,10;")
                .append(translate.get(FuelOverviewTableHeaders.STATISTICS_DATE.getTransCode())).append(": ").append(startUtc0Time).append(" ~ ").append(endUtc0Time).append("|0,10;")
                .append(translate.get(FuelOverviewTableHeaders.TABULATION_TIME.getTransCode())).append(": ").append(tabulationTime).append("|0,10;")
                .append(translate.get(FuelOverviewTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(FuelOverviewTableHeaders.DEVICE_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(FuelOverviewTableHeaders.CUSTOMER.getTransCode())).append("|2,0#")
                .append(translate.get(FuelOverviewTableHeaders.FUEL_CONSUMPTION.getTransCode())).append("(L)").append("|3,0#")
                .append(translate.get(FuelOverviewTableHeaders.DRIVING_MILEAGE.getTransCode())).append("(").append(mileageUnit).append(")").append("|4,0#")
                .append(translate.get(FuelOverviewTableHeaders.AVERAGE_SPEED.getTransCode())).append("(").append(speedUnit).append(")").append("|5,0#")
                .append(translate.get(FuelOverviewTableHeaders.AVERAGE_FUEL_CONSUMPTION.getTransCode())).append("(L/100").append(mileageUnit).append(")").append("|6,0#")
                .append(translate.get(FuelOverviewTableHeaders.FUEL_TIMES.getTransCode())).append("|7,0#")
                .append(translate.get(FuelOverviewTableHeaders.TOTAL_REFUELING_AMOUNT.getTransCode())).append("(L)").append("|8,0#")
                .append(translate.get(FuelOverviewTableHeaders.FUEL_THEFT_TIMES.getTransCode())).append("|9,0#")
                .append(translate.get(FuelOverviewTableHeaders.TOTAL_STOLEN_FUEL.getTransCode())).append("(L)").append("|10,0#");
        return tableHeaders.toString();
    }
}
