package com.swd.ljdw.alarm.service.impl;

import com.swd.ljdw.alarm.constant.traslate.*;
import com.swd.ljdw.alarm.entity.dto.req.DrivingBehaviorDto;
import com.swd.ljdw.api.pojo.alarm.AlarmDrivingStaVo;
import com.swd.ljdw.alarm.entity.dto.res.CarVo;
import com.swd.ljdw.alarm.entity.po.MachineAlarm;
import com.swd.ljdw.alarm.service.ExcelHeaderBuilderService;
import com.swd.ljdw.alarm.service.LanguageTransService;
import com.swd.ljdw.commons.pojo.translate.DrivingAnalysisHeaders;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.constant.MileageConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.pojo.TokenUser;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Map;

/**
 * 设置excel的表头
 */
@Service
public class ExcelHeaderBuilderServiceImpl implements ExcelHeaderBuilderService {

    @Autowired
    private LanguageTransService languageTransService;

    @Override
    public String getDriveDataTableHeaders(TokenUser user, CarVo car, AlarmDrivingStaVo sta, DrivingBehaviorDto req) {
        Integer timeZoneSecond = user.getTimeZone();
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        Map<Integer, String> translate = languageTransService.translate(DriveDataTableHeaders.TRANS_TYPE, DriveDataTableHeaders.TRANS_CODE_LIST, lang);

        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String startTime = DateTimeUtil.convertUtc0ToLocalTime(format, req.getStartTime(), timeZoneSecond, user.getTimeScale());
        String endTime = DateTimeUtil.convertUtc0ToLocalTime(format, req.getEndTime(), timeZoneSecond, user.getTimeScale());
        // 制表时间
        String tabulationTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, user.getTimeScale());
        tableHeaders.append(translate.get(DriveDataTableHeaders.DRIVING_BEHAVIOR_STATISTICS.getTransCode())).append("|0,4;")
                .append(" ").append(translate.get(DriveDataTableHeaders.DEVICE_NAME.getTransCode())).append("：").append(car.getMachineName())
                .append("  ").append(translate.get(DriveDataTableHeaders.SHARP_TURN.getTransCode())).append("：").append(sta.getSharpturnCount())
                .append("  ").append(translate.get(DriveDataTableHeaders.ACCELERATION.getTransCode())).append("：").append(sta.getAccelerationCount())
                .append("  ").append(translate.get(DriveDataTableHeaders.SLOW_DOWN.getTransCode())).append("：").append(sta.getSlowdownCount()).append("|0,4;")
                .append(" IMEI：").append(car.getImei())
                .append("        ").append(translate.get(DriveDataTableHeaders.PLATE_NO.getTransCode())).append("：").append(car.getCarNO()).append("|0,4;")
                .append(" ").append(translate.get(DriveDataTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append("~").append(endTime).append("|0,4;")
                .append(" ").append(translate.get(DriveDataTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,4;")
                .append(translate.get(DriveDataTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(DriveDataTableHeaders.DRIVING_BEHAVIOR.getTransCode())).append("|1,0#")
                .append(translate.get(DriveDataTableHeaders.POSITIONING_TIME.getTransCode())).append("|2,0#")
                .append(translate.get(DriveDataTableHeaders.SPEED.getTransCode())).append("|3,0#")
                .append(translate.get(DriveDataTableHeaders.ADDRESS.getTransCode())).append("|4,0#");
        return tableHeaders.toString();

    }

    @Override
    public String getAlarmStaTableHeaders(TokenUser user, CarVo car, String startTime, String endTime, List<MachineAlarm> machineAlarms) {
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
        Map<Integer, String> translate = languageTransService.translate(AlarmStaTableHeaders.TRANS_TYPE, AlarmStaTableHeaders.TRANS_CODE_LIST, lang);
        String speedUnit = MileageConstant.PREFENCE_KM.equals(user.getMileageUnit()) ? MileageConstant.KILOMETER_PER_HOUR : MileageConstant.MILE_PER_HOUR;
        tableHeaders.append(translate.get(AlarmStaTableHeaders.ALARM_DETAILS.getTransCode())).append("|0,5;")
                .append(" ").append(translate.get(AlarmStaTableHeaders.DEVICE_NAME.getTransCode())).append("：").append(car.getMachineName())
                .append("    ").append(translate.get(AlarmStaTableHeaders.ALARM_TIMES.getTransCode())).append("：").append(machineAlarms.size()).append("|0,5;")
                .append(" ").append(translate.get(AlarmStaTableHeaders.IMEI.getTransCode())).append("：").append(car.getImei())
                .append("    ").append(translate.get(AlarmStaTableHeaders.PLATE_NO.getTransCode())).append("：").append(car.getCarNO()).append("|0,5;")
                .append(" ").append(translate.get(AlarmStaTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,5;")
                .append(" ").append(translate.get(AlarmStaTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,5;")
                .append(translate.get(AlarmStaTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(AlarmStaTableHeaders.ALARM_TIME.getTransCode())).append("|1,0#")
                .append(translate.get(AlarmStaTableHeaders.ALARM_TYPE.getTransCode())).append("|2,0#")
                .append(translate.get(AlarmStaTableHeaders.GPS_TIME.getTransCode())).append("|3,0#")
                .append(translate.get(AlarmStaTableHeaders.SPEED.getTransCode())).append("("+speedUnit+")").append("|4,0#")
                .append(translate.get(AlarmStaTableHeaders.ADDRESS.getTransCode())).append("|5,0#");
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
        String tabulationTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, user.getTimeScale());

        Map<Integer, String> translate = languageTransService.translate(StatisticTableHeaders.TRANS_TYPE, StatisticTableHeaders.TRANS_CODE_LIST, lang);

        tableHeaders.append(translate.get(StatisticTableHeaders.ENTRY_AND_EXIT_FENCE_STATISTICS.getTransCode())).append("|0,6;")
                .append(" ").append(translate.get(StatisticTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,6;")
                .append(" ").append(translate.get(StatisticTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,6;")
                .append(translate.get(StatisticTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(StatisticTableHeaders.FENCE_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(StatisticTableHeaders.FENCE_TYPE.getTransCode())).append("|2,0#")
                .append(translate.get(StatisticTableHeaders.NUMBER_OF_VEHICLES_ENTERING_THE_FENCE.getTransCode())).append("|3,0#")
                .append(translate.get(StatisticTableHeaders.NUMBER_OF_VEHICLES_OUT_OF_THE_FENCE.getTransCode())).append("|4,0#")
                .append(translate.get(StatisticTableHeaders.NUMBER_OF_VEHICLES_ENTERING_AND_LEAVING_THE_FENCE.getTransCode())).append("|5,0#")
                .append(translate.get(StatisticTableHeaders.AVERAGE_LENGTH_OF_STAY.getTransCode())).append("|6,0#");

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
        String tabulationTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, user.getTimeScale());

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
    public String routeDetailTableHeaders(TokenUser user, String startTime, String endTime, String speedUnit) {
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
        Map<Integer, String> translate = languageTransService.translate(RouteDetailTableHeaders.TRANS_TYPE, RouteDetailTableHeaders.TRANS_CODE_LIST, lang);
        tableHeaders.append(translate.get(RouteDetailTableHeaders.PATH_STATISTIC.getTransCode())).append("|0,7;")
                .append(" ").append(translate.get(RouteDetailTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,7;")
                .append(" ").append(translate.get(RouteDetailTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,7;")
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
    public String getDriveStaExportTableHeaders(TokenUser user, String startTime, String endTime) {
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        // 表头顺序固定
        Map<Integer, String> translate = languageTransService.translate(DriveStaExportTableHeaders.TRANS_TYPE, DriveStaExportTableHeaders.TRANS_CODE_LIST, lang);
        String times = translate.get(DriveStaExportTableHeaders.TIMES.getTransCode());

        tableHeaders.append(translate.get(DriveStaExportTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(DriveStaExportTableHeaders.DEVICE_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(DriveStaExportTableHeaders.IMEI.getTransCode())).append("|2,0#")
                .append(translate.get(DriveStaExportTableHeaders.SHARP_TURN.getTransCode())).append("(").append(times).append(")").append("|3,0#")
                .append(translate.get(DriveStaExportTableHeaders.ACCELERATION.getTransCode())).append("(").append(times).append(")").append("|4,0#")
                .append(translate.get(DriveStaExportTableHeaders.SLOW_DOWN.getTransCode())).append("(").append(times).append(")").append("|5,0#");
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
    public String getTempHumidAlarmHeaders(TokenUser user, String startTime, String endTime) {
        Integer timeZoneSecond = user.getTimeZone();
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();
        
        Map<Integer, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT, TempHumidAlarmTableHeaders.TRANS_CODE_LIST, lang);
        
        startTime = DateTimeUtil.convertUtc0ToLocalTime(startTime, timeZoneSecond, user.getTimeScale());
        endTime = DateTimeUtil.convertUtc0ToLocalTime(endTime, timeZoneSecond, user.getTimeScale());
        
        tableHeaders.append(translate.get(TempHumidAlarmTableHeaders.TEMP_AND_HUMIDITY_ALARM_SUMMARY.getTransCode())).append("|0,5;");
        tableHeaders.append(translate.get(TempHumidAlarmTableHeaders.STATISTICS_DATE.getTransCode())).append(": ").append(startTime).append("~").append(endTime).append("|0,5;");
        tableHeaders.append(translate.get(TempHumidAlarmTableHeaders.TABULATION_TIME.getTransCode())).append(": ").append(DateTimeUtil.convertUtc0ToLocalTime(DateTimeUtil.getUTCNowTime(), timeZoneSecond, user.getTimeScale())).append("|0,5;");
        tableHeaders.append(translate.get(TempHumidAlarmTableHeaders.NUMBER.getTransCode())).append("|0,0#");
        tableHeaders.append(translate.get(TempHumidAlarmTableHeaders.DEVICE_NAME.getTransCode())).append("|1,0#");
        tableHeaders.append(translate.get(TempHumidAlarmTableHeaders.ULTRA_HIGH_TEMPERATURE_COUNT.getTransCode())).append("|2,0#");
        tableHeaders.append(translate.get(TempHumidAlarmTableHeaders.ULTRA_HIGH_TEMPERATURE_TOTAL_DURATION.getTransCode())).append(" (min)").append("|3,0#");
        tableHeaders.append(translate.get(TempHumidAlarmTableHeaders.ULTRA_LOW_TEMPERATURE_COUNT.getTransCode())).append("|4,0#");
        tableHeaders.append(translate.get(TempHumidAlarmTableHeaders.ULTRA_LOW_TEMPERATURE_TOTAL_DURATION.getTransCode())).append(" (min)").append("|5,0#");
        
        return tableHeaders.toString();
    }
    
    @Override
    public String getTempHumidAlarmDetailHeaders(TokenUser user, String startTime, String endTime, String machineName) {
        Integer timeZoneSecond = user.getTimeZone();
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();
        
        Map<Integer, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT, TempHumidAlarmDetailTableHeaders.TRANS_CODE_LIST, lang);
        
        startTime = DateTimeUtil.convertUtc0ToLocalTime(startTime, timeZoneSecond, user.getTimeScale());
        endTime = DateTimeUtil.convertUtc0ToLocalTime(endTime, timeZoneSecond, user.getTimeScale());
        
        tableHeaders.append(translate.get(TempHumidAlarmDetailTableHeaders.TEMP_AND_HUMIDITY_ALARM_DETAIL.getTransCode())).append("|0,6;");
        tableHeaders.append(translate.get(TempHumidAlarmDetailTableHeaders.STATISTICS_DATE.getTransCode())).append(": ").append(startTime).append("~").append(endTime).append("|0,6;");
        tableHeaders.append(translate.get(TempHumidAlarmDetailTableHeaders.TABULATION_TIME.getTransCode())).append(": ").append(DateTimeUtil.convertUtc0ToLocalTime(DateTimeUtil.getUTCNowTime(), timeZoneSecond, user.getTimeScale())).append("|0,6;");
        tableHeaders.append(translate.get(TempHumidAlarmDetailTableHeaders.DEVICE_NAME.getTransCode())).append(": ").append(machineName).append("|0,6;");
        tableHeaders.append(translate.get(TempHumidAlarmDetailTableHeaders.NUMBER.getTransCode())).append("|0,0#");
        tableHeaders.append(translate.get(TempHumidAlarmDetailTableHeaders.AVERAGE_TEMPERATURE.getTransCode())).append(" (℃)").append("|1,0#");
        tableHeaders.append(translate.get(TempHumidAlarmDetailTableHeaders.OVERTEMPERATURE_TYPE.getTransCode())).append("|2,0#");
        tableHeaders.append(translate.get(TempHumidAlarmDetailTableHeaders.OVERTEMPERATURE_DURATION.getTransCode())).append(" (min)").append("|3,0#");
        tableHeaders.append(translate.get(TempHumidAlarmDetailTableHeaders.OVERTEMPERATURE_START_TIME.getTransCode())).append("|4,0#");
        tableHeaders.append(translate.get(TempHumidAlarmDetailTableHeaders.OVERTEMPERATURE_END_TIME.getTransCode())).append("|5,0#");
        tableHeaders.append(translate.get(TempHumidAlarmDetailTableHeaders.ADDRESS.getTransCode())).append("|6,0#");
        
        return tableHeaders.toString();
    }
    
}
