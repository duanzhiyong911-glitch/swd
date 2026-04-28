package com.swd.ljdw.location.service.impl;

import com.swd.ljdw.api.pojo.device.SpeedingDetailsRecord;
import com.swd.ljdw.api.pojo.location.business.StopDetail;
import com.swd.ljdw.api.pojo.location.mileage.DistanceStaResDto;
import com.swd.ljdw.api.pojo.location.mileage.DistanceStaResV2Dto;
import com.swd.ljdw.api.pojo.location.mileage.DistanceStaStatisticsV2Vo;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.commons.constant.MileageConstant;
import com.swd.ljdw.commons.constant.TabelHeadersTranscodeConstant;
import com.swd.ljdw.commons.constant.TranslationTypeEnum;
import com.swd.ljdw.commons.pojo.MileageConvertDTO;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.translate.*;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.MileageUtil;
import com.swd.ljdw.location.constant.ExportTraceParamEnum;
import com.swd.ljdw.location.entity.dto.business.OilStaBo;
import com.swd.ljdw.location.entity.dto.business.OilStaReq;
import com.swd.ljdw.location.entity.fleet.FleetCarStatementDownloadReq;
import com.swd.ljdw.location.service.ExcelHeaderBuilderService;
import com.swd.ljdw.location.service.LanguageTransService;
import com.swd.ljdw.location.service.MileageConvertService;
import com.swd.ljdw.location.util.ListUtils;
import com.swd.ljdw.location.util.StringUtil;
import com.swd.ljdw.location.util.TimeIntervalUtil;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 设置excel的表头
 */
@Service
public class ExcelHeaderBuilderServiceImpl implements ExcelHeaderBuilderService {

    @Autowired
    private LanguageTransService languageTransService;

    @Autowired
    private MileageConvertService mileageCommonService;


    @Override
    public String getOilStaTableHeaders(TokenUser userDto, CarDto car, OilStaReq req, OilStaBo oilStaBo) {
        Integer timeZoneSecond = userDto.getTimeZone();
        String lang = userDto.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();
        
        String mileageUnit = MileageConstant.PREFENCE_KM.equals(userDto.getMileageUnit()) ? MileageConstant.KILOMETRE : MileageConstant.MILE;
        String speedUnit = MileageConstant.PREFENCE_KM.equals(userDto.getMileageUnit()) ? MileageConstant.KILOMETER_PER_HOUR : MileageConstant.MILE_PER_HOUR;

        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String startTime = DateTimeUtil.convertUtc0ToLocalTime(format, req.getStartTime(), timeZoneSecond, userDto.getTimeScale());
        String endTime = DateTimeUtil.convertUtc0ToLocalTime(format, req.getEndTime(), timeZoneSecond, userDto.getTimeScale());
        // 制表时间
        String tabulationTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, userDto.getTimeScale());
        //加油次数
        int refuelCount = oilStaBo.getRefuelCount();
        List<Integer> transCodeList = OilStaTableHeaders.TRANS_CODE_LIST;
        Map<Integer, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT, transCodeList, lang);
        tableHeaders.append(translate.get(OilStaTableHeaders.FUEL_STATISTICS.getTransCode())).append("-").append(translate.get(OilStaTableHeaders.FUEL_EVENTS.getTransCode())).append("|0,6;")
                .append(" ").append(translate.get(OilStaTableHeaders.DEVICE_NAME.getTransCode())).append("：").append(car.getMachineName())
                .append("      ").append(translate.get(OilStaTableHeaders.IMEI.getTransCode())).append("：").append(car.getImei())
                .append("      ").append(translate.get(OilStaTableHeaders.PLATE_NO.getTransCode())).append("：").append(car.getCarNO()).append("|0,6;")
                .append(" ").append(translate.get(OilStaTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,6;")
                .append(" ").append(translate.get(OilStaTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,6;")
                .append(" ").append(translate.get(OilStaTableHeaders.FUEL_CONSUMPTION.getTransCode())).append("：").append(String.format("%.2f", oilStaBo.getOilConsumption())).append("L")

                .append("  ").append(translate.get(OilStaTableHeaders.DRIVING_MILEAGE.getTransCode())).append("：")
                .append(MileageUtil.getMileageByPerfence(oilStaBo.getMileage().toString(), userDto.getMileageUnit()).getMileage2String()).append(mileageUnit)
                .append("  ").append(translate.get(OilStaTableHeaders.AVERAGE_SPEED.getTransCode())).append("：")
                .append(MileageUtil.getSpeedByPerfence(oilStaBo.getSpeedAvg().toString(), userDto.getMileageUnit()).getSpeed2String()).append(speedUnit).append("|0,6;")
                .append(" ").append(translate.get(OilStaTableHeaders.AVERAGE_FUEL_CONSUMPTION.getTransCode())).append("：")
                .append(String.format("%.2f", mileageUnit.equals(MileageConstant.MILE) ? oilStaBo.getFuelAvg() * 1.609344 : oilStaBo.getFuelAvg())).append("L/100").append(mileageUnit)
                
                .append("  ").append(translate.get(OilStaTableHeaders.FUEL_TIMES.getTransCode())).append("：").append(refuelCount)
                .append("  ").append(translate.get(OilStaTableHeaders.FUEL_TOTAL.getTransCode())).append("：").append(String.format("%.2f", oilStaBo.getTotalRefuel())).append("L")
                .append("  ").append(translate.get(OilStaTableHeaders.FUEL_THEFT_TIMES.getTransCode())).append("：").append(oilStaBo.getStealCount())
                .append("  ").append(translate.get(OilStaTableHeaders.TOTAL_FUEL_THEFT_AMOUNT.getTransCode())).append("：").append(String.format("%.2f", oilStaBo.getTotalSteal())).append("L").append("|0,6;")
                .append(translate.get(OilStaTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(OilStaTableHeaders.TYPE.getTransCode())).append("|1,0#")
                .append(translate.get(OilStaTableHeaders.EVENT.getTransCode())).append("|2,0#")
                .append(translate.get(OilStaTableHeaders.TIME.getTransCode())).append("|3,0#")
                .append(translate.get(OilStaTableHeaders.FUEL_TOTAL2.getTransCode())).append("(L)").append("|4,0#")
                .append(translate.get(OilStaTableHeaders.REFUELING_TIME.getTransCode())).append("(S)").append("|5,0#")
                .append(translate.get(OilStaTableHeaders.ADDRESS.getTransCode())).append("|6,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getStatusStatisticsTableHeader(CarDto car, FleetCarStatementDownloadReq req, String lang, TokenUser userDto) {
        List<String> titles = StatusStatisticsTableHeader.getTableHeaders();
        Integer timeZoneSecond = userDto.getTimeZone();
        // 表头顺序固定
        Map<String, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT, titles, lang, StatusStatisticsTableHeader.TRANS_CODE_LIST);
        String startTime = req.getStartTime();
        String endTime = req.getEndTime();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        tableHeaders.append(translate.get(titles.get(0))).append("|0,8;")
                .append(translate.get(titles.get(1))).append("：").append(car.getMachineName()).append("|0,3#")
                .append(translate.get(titles.get(2))).append("：").append(car.getImei()).append("|4,8;")
                .append(translate.get(titles.get(3))).append("：")
                .append(com.swd.ljdw.commons.util.DateTimeUtil.convertUtc0ToLocalTime(startTime, timeZoneSecond, userDto.getTimeScale()))
                .append("~").append(com.swd.ljdw.commons.util.DateTimeUtil.convertUtc0ToLocalTime(endTime, timeZoneSecond, userDto.getTimeScale())).append("|0,8;");

        tableHeaders.append(translate.get(titles.get(4))).append("|0,0#")
                .append(translate.get(titles.get(5))).append("|1,0#")
                .append(translate.get(titles.get(6))).append("|2,0#")
                .append(translate.get(titles.get(7))).append("|3,0#")
                .append(translate.get(titles.get(8))).append("|4,0#")
                .append(translate.get(titles.get(9))).append("|5,0#")
                .append(translate.get(titles.get(10))).append("|6,0#")
                .append(translate.get(titles.get(11))).append("|7,0#")
                .append(translate.get(titles.get(12))).append("|8,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getFleetQueryHistoryTableHeaders(TokenUser user, CarDto car, Integer timeZoneSecond, String startTime,
                                                   String endTime, Integer mileage, String speedUnit) {
        // 表头顺序固定
        String[] titles = new String[]{
                "Historical track", "Vehicle name", "IMEI", "Total mileage",
                "Scope of statistics",
                "Serial number", "Date", "longitude", "latitude", "direction",  "Speed",
                "Positioning mode", "Cumulative mileage"
        };
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();
        Map<String, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT, Arrays.asList(titles), user.getLang(), FleetQueryHistoryTableHeaders.TRANS_CODE_LIST);
        // 米转公里或英里
        MileageConvertDTO mileageConvertDTO = mileageCommonService.m2KmOrMi(user.getUserId(), BigDecimal.valueOf(mileage));
        tableHeaders.append(translate.get(titles[0])).append("|0,7;")
                .append(translate.get(titles[1])).append(": ").append(car.getMachineName()).append("|0,1#")
                .append(translate.get(titles[2])).append(": ").append(car.getImei()).append("|2,3#")
                .append(translate.get(titles[3])).append(": ").append(mileageConvertDTO.getMileageStr()).append("|4,7;")
                .append(translate.get(titles[4])).append(": ").append(DateTimeUtil.convertUtc0ToLocalTime(startTime, timeZoneSecond, user.getTimeScale()))
                .append("~").append(DateTimeUtil.convertUtc0ToLocalTime(endTime, timeZoneSecond, user.getTimeScale())).append("|0,7;");
        tableHeaders.append(translate.get(titles[5])).append("|0,0#")
                .append(translate.get(titles[6])).append("|1,0#")
                .append(translate.get(titles[7])).append("|2,0#")
                .append(translate.get(titles[8])).append("|3,0#")
                .append(translate.get(titles[9])).append("|4,0#")
                .append(translate.get(titles[10])).append("|5,0#")
                .append(translate.get(titles[11])).append("|6,0#")
                .append(translate.get(titles[12])).append("|7,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getOverSpeedDetailTableHeaders(TokenUser userDto, CarDto car, String startTime, String endTime, List<SpeedingDetailsRecord> speedPositions, String speedUnit) {
        Integer timeZoneSecond = userDto.getTimeZone();
        String lang = userDto.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        // 表头顺序固定
        String[] titles = new String[]{"Overspeed Details", "Device Name", "Total Overspeed(times)", "Device number(IMEI)", "Plate No.",
                "Statistics Date", "Tabulation time", "No.", "Start Time", "End Time",
                "Speed", "Speed limit", "Duration", "Distance", "Address"};

        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        startTime = DateTimeUtil.convertUtc0ToLocalTime(format, startTime, timeZoneSecond, userDto.getTimeScale());
        endTime = DateTimeUtil.convertUtc0ToLocalTime(format, endTime, timeZoneSecond, userDto.getTimeScale());

        // 制表时间
        String tabulationTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, userDto.getTimeScale());
        // 距离单位
        String distanceUnit = "km";
        if (MileageConstant.MILE_PER_HOUR.equals(speedUnit)){
            distanceUnit = "mi";
        }

        Map<String, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT,Arrays.asList(titles), lang, OverSpeedDetailTableHeaders.TRANS_CODE_LIST);

        tableHeaders.append(translate.get(titles[0])).append("|0,8;")
                .append(" ").append(translate.get(titles[5])).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,8;")
                .append(" ").append(translate.get(titles[6])).append("：").append(tabulationTime).append("|0,8;")
                .append(translate.get(titles[7])).append("|0,0#")
                .append(translate.get(titles[1])).append("|1,0#")
                .append(translate.get(titles[8])).append("|2,0#")
                .append(translate.get(titles[9])).append("|3,0#")
                .append(translate.get(titles[10])).append("(").append(speedUnit).append(")").append("|4,0#")
                .append(translate.get(titles[11])).append("(").append(speedUnit).append(")").append("|5,0#")
                .append(translate.get(titles[12])).append("|6,0#")
                .append(translate.get(titles[13])).append("(").append(distanceUnit).append(")").append("|7,0#")
                .append(translate.get(titles[14])).append("|8,0#");

        return tableHeaders.toString();
    }

    @Override
    public String getStopDetailTableHeaders(TokenUser userDto, CarDto car, String startTime, String endTime, List<StopDetail> stopDetails) {
        Integer timeZoneSecond = userDto.getTimeZone();
        String lang = userDto.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();
        // 表头顺序固定
        String[] titles = new String[]{"Parking Details", "DeviceDto Name", "Total Stop(times)", "IMEI", "Car No",
                "Statistics Date", "Tabulation time", "Number", "Start Time", "End Time",
                "Static Time", "Address"};

        List<Integer> transCodeList = StopDetailTableHeaders.TRANS_CODE_LIST;
        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        startTime = DateTimeUtil.convertUtc0ToLocalTime(format, startTime, timeZoneSecond, userDto.getTimeScale());
        endTime = DateTimeUtil.convertUtc0ToLocalTime(format, endTime, timeZoneSecond, userDto.getTimeScale());
        // 制表时间
        String tabulationTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, userDto.getTimeScale());
        Map<String, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT,Arrays.asList(titles), lang, StopDetailTableHeaders.TRANS_CODE_LIST);

        tableHeaders.append(translate.get(titles[0])).append("|0,4;")
                .append(" ").append(translate.get(titles[1])).append("：").append(car.getMachineName())
                .append("    ").append(translate.get(titles[2])).append("：").append(stopDetails.size()).append("|0,4;")
                .append(" ").append(translate.get(titles[3])).append("：").append(car.getImei())
                .append("    ").append(translate.get(titles[4])).append("：").append(car.getCarNO()).append("|0,4;")
                .append(" ").append(translate.get(titles[5])).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,4;")
                .append(" ").append(translate.get(titles[6])).append("：").append(tabulationTime).append("|0,4;")
                .append(translate.get(titles[7])).append("|0,0#")
                .append(translate.get(titles[8])).append("|1,0#")
                .append(translate.get(titles[9])).append("|2,0#")
                .append(translate.get(titles[10])).append("|3,0#")
                .append(translate.get(titles[11])).append("|4,0#");
        return tableHeaders.toString();
    }



    @Override
    public String getDistanceStaTableHeaders(TokenUser userDto, CarDto car, String startTime, String endTime, List<DistanceStaResDto> distanceStaResDtos, String mileagePerfence) {
        Integer timeZoneSecond = userDto.getTimeZone();
        String lang = userDto.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();
        // 表头顺序固定
//        String[] titles = new String[]{"Trip Report", "DeviceDto Name", "Trip times", "IMEI", "Plate No.",
//                "Statistics Date", "Tabulation time", "Number", "Start Time", "End Time",
//                "Mileage", "Driving", "Start Location", "End Location", "Address"};
        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        startTime = DateTimeUtil.convertUtc0ToLocalTime(format, startTime, timeZoneSecond, userDto.getTimeScale());
        endTime = DateTimeUtil.convertUtc0ToLocalTime(format, endTime, timeZoneSecond, userDto.getTimeScale());
        // 制表时间
        String tabulationTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, userDto.getTimeScale());
        Map<Integer, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT, DistanceStaTableHeaders.TRANS_CODE_LIST, lang);
        // 总里程
        int totalMileage = distanceStaResDtos.stream()
                .map(DistanceStaResDto::getMileage)
                .filter(Objects::nonNull)
                .mapToInt(Integer::intValue)
                .sum();

        // 总行驶时长
        int totalDrivingTime = distanceStaResDtos.stream()
                .map(item->{
                    return DateTimeUtil.getTime(item.getStartTime(), item.getEndTime());
                })
                .mapToInt(Integer::intValue)
                .sum();

        String speedUnit = MileageConstant.KILOMETRE.equals(mileagePerfence) ? MileageConstant.KILOMETER_PER_HOUR : MileageConstant.MILE_PER_HOUR;

        String totalMileageString = MileageUtil.getMileageByPerfence(Double.toString(totalMileage / 1000D), userDto.getMileageUnit()).getMileage2String();
        String dateTimeString = languageTransService.getDateTimeString(totalDrivingTime, lang);

        tableHeaders.append(translate.get(DistanceStaTableHeaders.DISTANCE_STATISTICS.getTransCode())).append("|0,9;")
                .append(" ").append(translate.get(DistanceStaTableHeaders.DEVICE_NAME.getTransCode())).append("：").append(car.getMachineName())
                .append("    ").append(translate.get(DistanceStaTableHeaders.DISTANCE_TIMES.getTransCode())).append("：").append(distanceStaResDtos.size())

                .append("    ").append(translate.get(DistanceStaTableHeaders.Total_mileage.getTransCode())).append("(").append(mileagePerfence).append(")").append("：").append(totalMileageString)
                .append("    ").append(translate.get(DistanceStaTableHeaders.Driving_time.getTransCode())).append("：").append(dateTimeString)

                .append("|0,9;")
                .append(" ").append(translate.get(DistanceStaTableHeaders.IMEI.getTransCode())).append("：").append(car.getImei())
                .append("    ").append(translate.get(DistanceStaTableHeaders.CAR_NO.getTransCode())).append("：").append(car.getCarNO()).append("|0,9;")
                .append(" ").append(translate.get(DistanceStaTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,9;")
                .append(" ").append(translate.get(DistanceStaTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,9;")

                .append(translate.get(DistanceStaTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(DistanceStaTableHeaders.DEVICE_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(DistanceStaTableHeaders.START_TIME.getTransCode())).append("|2,0#")
                .append(translate.get(DistanceStaTableHeaders.END_TIME.getTransCode())).append("|3,0#")
                .append(translate.get(DistanceStaTableHeaders.MILEAGE.getTransCode())).append("("+mileagePerfence+")").append("|4,0#")
                .append(translate.get(DistanceStaTableHeaders.DRIVING_TIME.getTransCode())).append("|5,0#")
                .append(translate.get(DistanceStaTableHeaders.AVERAGE_SPEED.getTransCode())).append("(").append(speedUnit).append(")").append("|6,0#")
                .append(translate.get(DistanceStaTableHeaders.MAX_SPEED.getTransCode())).append("(").append(speedUnit).append(")").append("|7,0#")
                .append(translate.get(DistanceStaTableHeaders.START_LOCATION.getTransCode())).append("|8,0#")
                .append(translate.get(DistanceStaTableHeaders.END_LOCATION.getTransCode())).append("|9,0#");

        return tableHeaders.toString();
    }

    @Override
    public String getDistanceStaTableHeadersV2(TokenUser userDto, CarDto car, String startTime, String endTime, List<DistanceStaResV2Dto> distanceStaResDtos, DistanceStaStatisticsV2Vo distanceStaStatisticsV2Vo, String mileagePerfence) {
        Integer timeZoneSecond = userDto.getTimeZone();
        String lang = userDto.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();
        // 表头顺序固定
//        String[] titles = new String[]{"Trip Report", "DeviceDto Name", "Trip times", "IMEI", "Plate No.",
//                "Statistics Date", "Tabulation time", "Number", "Start Time", "End Time",
//                "Mileage", "Driving", "Start Location", "End Location", "Address"};
        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        startTime = DateTimeUtil.convertUtc0ToLocalTime(format, startTime, timeZoneSecond, userDto.getTimeScale());
        endTime = DateTimeUtil.convertUtc0ToLocalTime(format, endTime, timeZoneSecond, userDto.getTimeScale());
        // 制表时间
        String tabulationTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, userDto.getTimeScale());
        Map<Integer, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT, DistanceStaTableHeaders.TRANS_CODE_LIST, lang);
        // 总里程
        Integer totalMileage = distanceStaStatisticsV2Vo.getTotalMileage();
        // 总行驶时长
        Long totalDrivingTime = distanceStaStatisticsV2Vo.getRunTime();
        // 总停留时长
        Long totalStopTime = distanceStaStatisticsV2Vo.getStopTime();
        String speedUnit = MileageConstant.KILOMETRE.equals(mileagePerfence) ? MileageConstant.KILOMETER_PER_HOUR : MileageConstant.MILE_PER_HOUR;

        String totalMileageString = MileageUtil.getMileageByPerfence(Double.toString(totalMileage / 1000D), userDto.getMileageUnit()).getMileage2String();
        String totalDrivingTimeString = languageTransService.getDateTimeString(Math.toIntExact(totalDrivingTime), lang);
        String totalStopTimeString = languageTransService.getDateTimeString(Math.toIntExact(totalStopTime), lang);

        tableHeaders.append(translate.get(DistanceStaTableHeaders.DISTANCE_STATISTICS.getTransCode())).append("|0,10;")
                .append(" ").append(translate.get(DistanceStaTableHeaders.DEVICE_NAME.getTransCode())).append("：").append(car.getMachineName())
                .append("    ").append(translate.get(DistanceStaTableHeaders.Total_mileage.getTransCode())).append("(").append(mileagePerfence).append(")").append("：").append(totalMileageString)

                .append("    ").append(translate.get(DistanceStaTableHeaders.Driving_time.getTransCode())).append("：").append(totalDrivingTimeString)
                //TODO 行驶次数
                .append("    ").append(translate.get(DistanceStaTableHeaders.DISTANCE_TIMES.getTransCode())).append("：").append(distanceStaStatisticsV2Vo.getRunCount())
                .append("    ").append(translate.get(DistanceStaTableHeaders.STOP_TIMES.getTransCode())).append("：").append(distanceStaStatisticsV2Vo.getStopCount())
                .append("    ").append(translate.get(DistanceStaTableHeaders.STOP_DURATION.getTransCode())).append("：").append(totalStopTimeString)


                .append("|0,10;")
                .append(" ").append(translate.get(DistanceStaTableHeaders.IMEI.getTransCode())).append("：").append(car.getImei())
                .append("    ").append(translate.get(DistanceStaTableHeaders.CAR_NO.getTransCode())).append("：").append(car.getCarNO()).append("|0,10;")
                .append(" ").append(translate.get(DistanceStaTableHeaders.STATISTICS_DATE.getTransCode())).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,10;")
                .append(" ").append(translate.get(DistanceStaTableHeaders.TABULATION_TIME.getTransCode())).append("：").append(tabulationTime).append("|0,10;")

                .append(translate.get(DistanceStaTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(DistanceStaTableHeaders.DEVICE_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(DistanceStaTableHeaders.STATUS.getTransCode())).append("|2,0#")
                .append(translate.get(DistanceStaTableHeaders.START_TIME.getTransCode())).append("|3,0#")
                .append(translate.get(DistanceStaTableHeaders.END_TIME.getTransCode())).append("|4,0#")
                .append(translate.get(DistanceStaTableHeaders.MILEAGE.getTransCode())).append("("+mileagePerfence+")").append("|5,0#")
                .append(translate.get(DistanceStaTableHeaders.DRIVING_TIME.getTransCode())).append("|6,0#")
                .append(translate.get(DistanceStaTableHeaders.AVERAGE_SPEED.getTransCode())).append("(").append(speedUnit).append(")").append("|7,0#")
                .append(translate.get(DistanceStaTableHeaders.MAX_SPEED.getTransCode())).append("(").append(speedUnit).append(")").append("|8,0#")
                .append(translate.get(DistanceStaTableHeaders.START_LOCATION.getTransCode())).append("|9,0#")
                .append(translate.get(DistanceStaTableHeaders.END_LOCATION.getTransCode())).append("|10,0#");

        return tableHeaders.toString();
    }

    @Override
    public String getIdlingDetailTableHeaders(TokenUser userDto, CarDto car, String startTime, String endTime, List<StopDetail> stopDetails) {
        Integer timeZoneSecond = userDto.getTimeZone();
        String lang = userDto.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();
        // 表头顺序固定
        String[] titles = new String[]{"Idle Speed Statistics", "DeviceDto Name", "Idle times", "IMEI", "Plate No.",
                "Statistics Date", "Tabulation time", "Number", "Start Time", "End Time",
                "Dwell Time", "Address"};
        List<Integer> transCodeList = IdlingDetailTableHeaders.TRANS_CODE_LIST;
        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        startTime = DateTimeUtil.convertUtc0ToLocalTime(format, startTime, timeZoneSecond, userDto.getTimeScale());
        endTime = DateTimeUtil.convertUtc0ToLocalTime(format, endTime, timeZoneSecond, userDto.getTimeScale());
        // 制表时间
        String tabulationTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, userDto.getTimeScale());
        Map<String, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT,Arrays.asList(titles), lang, IdlingDetailTableHeaders.TRANS_CODE_LIST);

        tableHeaders.append(translate.get(titles[0])).append("|0,4;")
                .append(" ").append(translate.get(titles[1])).append("：").append(car.getMachineName())
                .append("    ").append(translate.get(titles[2])).append("：").append(stopDetails.size()).append("|0,4;")
                .append(" ").append(translate.get(titles[3])).append("：").append(car.getImei())
                .append("    ").append(translate.get(titles[4])).append("：").append(car.getCarNO()).append("|0,4;")
                .append(" ").append(translate.get(titles[5])).append("：").append(startTime).append(" ~ ").append(endTime).append("|0,4;")
                .append(" ").append(translate.get(titles[6])).append("：").append(tabulationTime).append("|0,4;")
                .append(translate.get(titles[7])).append("|0,0#")
                .append(translate.get(titles[8])).append("|1,0#")
                .append(translate.get(titles[9])).append("|2,0#")
                .append(translate.get(titles[10])).append("|3,0#")
                .append(translate.get(titles[11])).append("|4,0#");
        return tableHeaders.toString();
    }


    @Override
    public String getIdlingDetailPDFTableHeaders(TokenUser userDto) {
        String lang = userDto.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();
        // 表头顺序固定
        String[] titles = new String[]{"From", "To", "Static Time", "Address"};
        List<Integer> transCodeList = IdlingDetailPDFTableHeaders.TRANS_CODE_LIST;
        Map<String, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT,Arrays.asList(titles), lang, IdlingDetailPDFTableHeaders.TRANS_CODE_LIST);

        tableHeaders.append(translate.get(titles[0])).append("|0,0#")
                .append(translate.get(titles[1])).append("|1,0#")
                .append(translate.get(titles[2])).append("|2,0#")
                .append(translate.get(titles[3])).append("|3,0#");
        return tableHeaders.toString();
    }


    @Override
    public String getQueryHistoryTableHeaders(TokenUser userDto, String carNo, Integer timeZoneSecond, String startTime,
                                              String endTime, Integer mileage, Long driveTime, String speedUnit, String stateParams) {
        String lang = userDto.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();
        // 表头顺序固定
        List<Integer> transCodeList = OueryHistoryTableHeaders.TRANS_CODE_LIST;
        List<Long> stateParamIds = ListUtils.getNonRepeatLongList(stateParams);
        Map<Integer, String> translateMap = languageTransService.translate(TranslationTypeEnum.EXPORT,transCodeList , lang);

        long timeInterval = DateTimeUtil.stringToDateTime(endTime).getTime() - DateTimeUtil.stringToDateTime(startTime).getTime();
        long hour = timeInterval / (1000 * 60 * 60);
        long min = timeInterval / (1000 * 60) - hour * 60;
        long sec = timeInterval / (1000) - hour * 60 * 60 - min * 60;


        String timeIntervalStr = TimeIntervalUtil.formatToHHMMSS(driveTime * 1000);
        // 查询用户里程偏好设置
        // 米转公里或英里
        MileageConvertDTO mileageConvertDTO = mileageCommonService.m2KmOrMi(userDto.getUserId(), BigDecimal.valueOf(mileage));

        int size = stateParamIds.size();
        tableHeaders.append(translateMap.get(TabelHeadersTranscodeConstant.TRACK_DETAILS_STATISTICS)).append(String.format("|0,%s;", size - 1))
                .append(translateMap.get(TabelHeadersTranscodeConstant.PLATE_NO)).append(": ").append(carNo).append("|0,1#")
                .append(translateMap.get(TabelHeadersTranscodeConstant.TOTAL_MILEAGE)).append(": ").append(mileageConvertDTO.getMileageStr()).append("|2,2#")
                .append(translateMap.get(TabelHeadersTranscodeConstant.TOTAL_DATE)).append(": ").append(hour).append(":").append(min).append(":").append(sec).append(String.format("|5,%s;", size - 6))
                .append(translateMap.get(TabelHeadersTranscodeConstant.STATISTICS_DATE)).append(": ")
                .append(DateTimeUtil.convertUtc0ToLocalTime(startTime, timeZoneSecond, userDto.getTimeScale()))
                .append("~").append(DateTimeUtil.convertUtc0ToLocalTime(endTime, timeZoneSecond, userDto.getTimeScale())).append("|0,1#;")

                .append(translateMap.get(TabelHeadersTranscodeConstant.DRIVING_TIME)).append(": ").append(timeIntervalStr).append("|2,2#")
                .append(translateMap.get(TabelHeadersTranscodeConstant.TABULATION_TIME)).append(": ").append(DateTimeUtil.convertUtc0ToLocalTime(DateTimeUtil.getUTCNowTime(), timeZoneSecond, userDto.getTimeScale()))
                .append(String.format("|5,%s;", size - 6));


        AtomicInteger i = new AtomicInteger();
        Map<String, String> traceParamMap = ExportTraceParamEnum.traceParamMap;
        Map<String, Integer> traceParamTransCodeMap = ExportTraceParamEnum.traceParamTransCodeMap;
        stateParamIds.forEach(index -> {
            Integer transCode = traceParamTransCodeMap.get(String.valueOf(index));
            if (stateParamIds.contains(Long.valueOf(index))){
                String translationValue = translateMap.get(transCode);
                String enTitle = traceParamMap.get(String.valueOf(index));
                tableHeaders.append(StringUtil.isBlank(translationValue) ? enTitle : translationValue);
                if (enTitle.equals(ExportTraceParamEnum.SPEED.getEnTitle())) {
                    tableHeaders.append("（" + speedUnit + "）");
                }
                if (enTitle.equals(ExportTraceParamEnum.MAIN_FUEL_TANK.getEnTitle())) {
                    tableHeaders.append("（L）");
                }
                if (enTitle.equals(ExportTraceParamEnum.SUB_FUEL_TANK.getEnTitle())) {
                    tableHeaders.append("（L）");
                }
                if (enTitle.equals(ExportTraceParamEnum.TEMPERATURE.getEnTitle())) {
                    tableHeaders.append("（℃）");
                }
                if (enTitle.equals(ExportTraceParamEnum.HUMIDITY.getEnTitle())) {
                    tableHeaders.append("（%）");
                }
                tableHeaders.append(String.format("|%s,0#;", i.getAndIncrement()));
            }
        });
        return tableHeaders.toString();
    }

    /***
     * 获取轨迹参数
     * @param stateParamIds:  轨迹参数index
     * @return List<String>
     */
    public List<String> getTaskTraceInfoTitle(List<Long> stateParamIds) {
        if (CollectionUtils.isEmpty(stateParamIds)) {
            return Collections.emptyList();
        }
        return stateParamIds.stream().map(Object::toString)
                .map(ExportTraceParamEnum.traceParamMap::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public String getCarChargingStaTableHeaders(String lang) {
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();
        // 表头顺序固定
        String[] titles = new String[]{
                "Number",
                "DeviceDto Name",
                "IMEI",
                "Start time",
                "Start power percent",
                "End time",
                "End power percent",
                "Accumulate Power percent",
                "Accumulate charging time",
                "Address"
        };
        List<Integer> transCodeList = CarChargingStaTableHeaders.TRANS_CODE_LIST;
        Map<String, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT,Arrays.asList(titles), lang, transCodeList);
        tableHeaders.append(translate.get(titles[0])).append("|0,0#")
                .append(translate.get(titles[1])).append("|1,0#")
                .append(translate.get(titles[2])).append("|2,0#")
                .append(translate.get(titles[3])).append("|3,0#")
                .append(translate.get(titles[4])).append("|4,0#")
                .append(translate.get(titles[5])).append("|5,0#")
                .append(translate.get(titles[6])).append("|6,0#")
                .append(translate.get(titles[7])).append("|7,0#")
                .append(translate.get(titles[8])).append("|8,0#")
                .append(translate.get(titles[9])).append("|9,0#");
        return tableHeaders.toString();
    }


    @Override
    public String getStaOverviewTableHeaders(String lang , String mileageUnit) {
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        List<Integer> transCodeList = StaOverviewTableHeaders.TRANS_CODE_LIST;
        Map<Integer, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT.getType(),transCodeList, lang);

        tableHeaders.append(translate.get(StaOverviewTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(StaOverviewTableHeaders.DEVICE_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(StaOverviewTableHeaders.MILEAGE.getTransCode())).append("(").append(mileageUnit).append(")").append("|2,0#")
                .append(translate.get(StaOverviewTableHeaders.OVER_SPEED_TIMES.getTransCode())).append("|3,0#")
                .append(translate.get(StaOverviewTableHeaders.STOP_TIMES.getTransCode())).append("|4,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getMileageStaTableHeaders(TokenUser userDto,String speedUnit, String mileageUnit, CarDto carDto, String startTime, String endTime) {
        Integer timeZoneSecond = userDto.getTimeZone();
        String lang = userDto.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String startLocalTime = DateTimeUtil.convertUtc0ToLocalTime(format, startTime, timeZoneSecond, userDto.getTimeScale());
        String endLocalTime = DateTimeUtil.convertUtc0ToLocalTime(format, endTime, timeZoneSecond, userDto.getTimeScale());
        // 制表时间
        String tabulationTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, userDto.getTimeScale());
        List<Integer> transCodeList = MileageStaTableHeaders.TRANS_CODE_LIST;
        Map<Integer, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT,transCodeList, lang);

        tableHeaders
                .append(translate.get(MileageStaTableHeaders.Mileage_Statistics.getTransCode())).append("|0,8;")
                .append(translate.get(MileageStaTableHeaders.DEVICE_NAME.getTransCode())).append("：").append(carDto.getMachineName()).append("|0,8;")
                .append(translate.get(MileageStaTableHeaders.IMEI.getTransCode())).append("：").append(carDto.getImei()).append("  ")
                .append(translate.get(MileageStaTableHeaders.PLATE_NO.getTransCode())).append("：").append(carDto.getCarNO()).append("|0,8;")
                .append(translate.get(MileageStaTableHeaders.STATISTICS_DATE.getTransCode())).append(": ").append(startLocalTime).append(" ~ ").append(endLocalTime).append("|0,8;")
                .append(translate.get(MileageStaTableHeaders.TABULATION_TIME.getTransCode())).append(": ").append(tabulationTime).append("|0,8;");

        tableHeaders.append(translate.get(MileageStaTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(MileageStaTableHeaders.DEVICE_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(MileageStaTableHeaders.IMEI.getTransCode())).append("|2,0#")
                .append(translate.get(MileageStaTableHeaders.DATE.getTransCode())).append("|3,0#")
                .append(translate.get(MileageStaTableHeaders.MILEAGE.getTransCode())).append("(" + mileageUnit + ")").append("|4,0#")
                .append(translate.get(MileageStaTableHeaders.OVER_SPEED_TIMES.getTransCode())).append("|5,0#")
                .append(translate.get(MileageStaTableHeaders.OVER_SPEED_VALUE.getTransCode())).append("(" + speedUnit + ")").append("|6,0#")
                .append(translate.get(MileageStaTableHeaders.STOP_TIMES.getTransCode())).append("|7,0#")
                .append(translate.get(MileageStaTableHeaders.OIL_CONSUME.getTransCode())).append("|8,0#");
        return tableHeaders.toString();
    }
    @Override
    public String getDrivingAnalysisHeaders(TokenUser user) {
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();

        List<Integer> transCodeList = DrivingAnalysisHeaders.TRANS_CODE_LIST;
        Map<Integer, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT.getType(),transCodeList, lang);

        String mileagePreference = MileageConstant.PREFENCE_KM.equals(user.getMileageUnit()) ? MileageConstant.KILOMETRE_LOWER : MileageConstant.MILE_LOWER;
        String times = translate.get(DrivingAnalysisHeaders.TIMES.getTransCode());

        tableHeaders.append(translate.get(DrivingAnalysisHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(DrivingAnalysisHeaders.DEVICE_NAME.getTransCode())).append("|1,0#")
                .append(translate.get(DrivingAnalysisHeaders.CUSTOMER.getTransCode())).append("|2,0#")
                .append(translate.get(DrivingAnalysisHeaders.IMEI.getTransCode())).append("|3,0#")
                .append(translate.get(DrivingAnalysisHeaders.MILEAGE.getTransCode())).append("(").append(mileagePreference).append(")").append("|4,0#")
                .append(translate.get(DrivingAnalysisHeaders.DRIVING_TIME.getTransCode())).append("|5,0#")
                .append(translate.get(DrivingAnalysisHeaders.SHARP_TURN.getTransCode())).append("(").append(times).append(")").append("|6,0#")
                .append(translate.get(DrivingAnalysisHeaders.ACCELERATION.getTransCode())).append("(").append(times).append(")").append("|7,0#")
                .append(translate.get(DrivingAnalysisHeaders.SLOW_DOWN.getTransCode())).append("(").append(times).append(")").append("|8,0#")
                .append(translate.get(DrivingAnalysisHeaders.START_TIME.getTransCode())).append("|9,0#")
                .append(translate.get(DrivingAnalysisHeaders.START_LOCATION.getTransCode())).append("|10,0#")
                .append(translate.get(DrivingAnalysisHeaders.END_TIME.getTransCode())).append("|11,0#")
                .append(translate.get(DrivingAnalysisHeaders.END_LOCATION.getTransCode())).append("|12,0#");
        return tableHeaders.toString();
    }

    @Override
    public String getFleetDrivingStatisticsTableHeaders(TokenUser user, String startTime, String endTime, String mileagePreference) {
        Integer timeZoneSecond = user.getTimeZone();
        String lang = user.getLang();
        //设置表头
        StringBuilder tableHeaders = new StringBuilder();
        // 表头顺序固定
        String[] titles = new String[]{"Driving Statistics", "Tabulation time", "Statistics Date",
                "Device Name", "Total mileage", "Sport", "Idle", "Still"};

        // 前端传递的是UTC时区的时间，导出excel需要回正
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd HH:mm");
        startTime = DateTimeUtil.convertUtc0ToLocalTime(format, startTime, timeZoneSecond, user.getTimeScale());
        endTime = DateTimeUtil.convertUtc0ToLocalTime(format, endTime, timeZoneSecond, user.getTimeScale());
        // 制表时间
        String tabulationTime = DateTimeUtil.convertUtc0ToLocalTime(format, DateTimeUtil.getUTCNowTime(), timeZoneSecond, user.getTimeScale());
        Map<String, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT, Arrays.asList(titles), lang, FleetDrivingStatisticsTableHeaders.TRANS_CODE_LIST);

        tableHeaders.append(translate.get(titles[0])).append("|0,4;")
                .append(" ").append(translate.get(titles[1])).append("：").append(tabulationTime).append("|0,4;")
                .append(" ").append(translate.get(titles[2])).append("：").append(startTime).append(" - ").append(endTime).append("|0,4;")
                .append(translate.get(titles[3])).append("|0,0#")
                .append(translate.get(titles[4])).append("(").append(mileagePreference).append(")").append("|1,0#")
                .append(translate.get(titles[5])).append("|2,0#")
                .append(translate.get(titles[6])).append("|3,0#")
                .append(translate.get(titles[7])).append("|4,0#");
        return tableHeaders.toString();
    }
    
    @Override
    public String getOilDetailExportTableHeaders(TokenUser user, String startTime, String endTime, String machineName) {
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
        Map<Integer, String> translate = languageTransService.translate(TranslationTypeEnum.EXPORT, FuelStatisticsTableHeaders.TRANS_CODE_LIST, lang);
        
        tableHeaders.append(translate.get(FuelStatisticsTableHeaders.FUEL_STATISTICS.getTransCode())).append("-").append(translate.get(FuelStatisticsTableHeaders.FUEL_DETAILS.getTransCode())).append("|0,7;")
                .append(translate.get(FuelStatisticsTableHeaders.STATISTICS_DATE.getTransCode())).append(": ").append(startLocalTime).append(" ~ ").append(endLocalTime).append("|0,7;")
                .append(translate.get(FuelStatisticsTableHeaders.TABULATION_TIME.getTransCode())).append(": ").append(tabulationTime).append("|0,7;")
                .append(translate.get(FuelStatisticsTableHeaders.DEVICE_NAME.getTransCode())).append(": ").append(machineName).append("|0,7;")
                .append(translate.get(FuelStatisticsTableHeaders.NUMBER.getTransCode())).append("|0,0#")
                .append(translate.get(FuelStatisticsTableHeaders.MAIN_FUEL_TANK.getTransCode())).append("|1,0#")
                .append(translate.get(FuelStatisticsTableHeaders.AUXILIARY_TANK.getTransCode())).append("|2,0#")
                .append(translate.get(FuelStatisticsTableHeaders.SPEED.getTransCode())).append("|3,0#")
                .append("ACC").append("|4,0#")
                .append(translate.get(FuelStatisticsTableHeaders.FUEL_RATE.getTransCode())).append("(L/min)").append("|5,0#")
                .append(translate.get(FuelStatisticsTableHeaders.TIME.getTransCode())).append("|6,0#")
                .append(translate.get(FuelStatisticsTableHeaders.ADDRESS.getTransCode())).append("|7,0#");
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
