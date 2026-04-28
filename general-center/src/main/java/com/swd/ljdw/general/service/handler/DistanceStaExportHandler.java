package com.swd.ljdw.general.service.handler;

import cn.hutool.core.bean.BeanUtil;
import com.swd.ljdw.api.feign.location.RemotePositionService;
import com.swd.ljdw.api.pojo.general.PositionDistance;
import com.swd.ljdw.api.pojo.location.enums.TrackSegmentStatus;
import com.swd.ljdw.api.pojo.location.mileage.DistanceStaReqV2Dto;
import com.swd.ljdw.api.pojo.location.mileage.DistanceStaResV2Dto;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.MileageConstant;
import com.swd.ljdw.commons.constant.PlatformConstant;
import com.swd.ljdw.commons.constant.TdengineColumnType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.translate.DistanceStaTableHeaders;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.MileageUtil;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.entity.dto.mid.CarDto;
import com.swd.ljdw.general.entity.pojo.DistanceSta;
import com.swd.ljdw.general.entity.pojo.ExportTask;
import com.swd.ljdw.general.entity.pojo.ExportTaskCar;
import com.swd.ljdw.general.entity.pojo.Position;
import com.swd.ljdw.general.feign.CarService;
import com.swd.ljdw.general.feign.PositionService;
import com.swd.ljdw.general.service.CalibrateService;
import com.swd.ljdw.general.service.ExcelHeaderBuilderService;
import com.swd.ljdw.general.service.LanguageTransService;
import com.swd.ljdw.general.service.MileageConvertService;
import com.swd.ljdw.general.util.DistanceStaUtil;
import com.swd.ljdw.general.util.HistoryFilterUtil;
import com.swd.ljdw.general.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description 导出处理类-行程统计
 * @Author ZCone
 * @Since 2023/7/8 17:37
 */
@Slf4j
@Component
public class DistanceStaExportHandler implements ExportHandler {

    @Autowired
    private PositionService positionService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private CarService carService;
    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private MileageConvertService mileageConvertService;
    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private RemotePositionService remotePositionService;

    @Override
    public int handleExportType() {
        return ExportTaskConstant.ExportType.DISTANCE_STA;
    }

    @Override
    public ExportHandleResult handleExportTableHeadersAndData(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user, List<ExportTaskCar> exportTaskCarList) {

        Map<Integer, String> translate = languageTransService.translate(DistanceStaTableHeaders.TRANS_TYPE, DistanceStaTableHeaders.TRANS_CODE_LIST, user.getLang());

        String startTime = DateTimeUtil.dateTimeToString(exportTask.getExportStartTime());
        String endTime = DateTimeUtil.dateTimeToString(exportTask.getExportEndTime());
        String tableHeaders = excelHeaderBuilderService.getDistanceStaTableHeaders(user, null, startTime, endTime, null);
        if (exportTaskCar == null && exportTaskCarList==null){
            ExportHandleResult exportHandleResult = new ExportHandleResult();
            exportHandleResult.setTableHeaders(tableHeaders);
            exportHandleResult.setDataList(null);
            return exportHandleResult;
        }

        // 获取用户里程偏好设置
        String mileagePerfence = MileageConstant.PREFENCE_KM.equals(user.getMileageUnit()) ? MileageConstant.KILOMETRE : MileageConstant.MILE;
//        long start = System.currentTimeMillis();
        Long carId = exportTaskCar.getCarId();
        CarDto car = carService.getByCarId(carId);
//        log.info("获取设备数据耗时：{}ms",System.currentTimeMillis()-start);

        // 解析额外参数
        Map<String, String> paramMap = ExportTaskConstant.parseParamValue(exportTask.getParameterValue());
        String intervalTimeString = paramMap.get(ExportTaskConstant.ParameterValue.TIME_INTERVAL);
        Long intervalTime = StringUtil.isNotBlank(intervalTimeString) ? Long.parseLong(intervalTimeString) : null;
        String mileageString = paramMap.get(ExportTaskConstant.ParameterValue.MILEAGE);
        Integer mileage = StringUtil.isNotBlank(mileageString) ? Integer.parseInt(mileageString) : null;
        String driveTimeString = paramMap.get(ExportTaskConstant.ParameterValue.DRIVE_TIME);
        Integer driveTime = StringUtil.isNotBlank(driveTimeString) ? Integer.parseInt(driveTimeString) : null;
        String statusString = paramMap.get(ExportTaskConstant.ParameterValue.STATUS);
        Integer status = StringUtil.isNotBlank(statusString) ? Integer.parseInt(statusString) : null;
        DistanceStaReqV2Dto req = new DistanceStaReqV2Dto()
                .setCarId(carId)
                .setMapType(MapConstant.MAP_BAIDU)
                .setIntervalTime(intervalTime)
                .setMileage(mileage)
                .setPointType(0)
                .setStatus(TrackSegmentStatus.of(status))
                .setStartTime(startTime)
                .setEndTime(endTime)
                .setPageIndex(-1)
                .setDriveTime(driveTime);
        JsonResult<List<DistanceStaResV2Dto>> listJsonResult = remotePositionService.distanceStaV2(req);
        List<DistanceStaResV2Dto> data = listJsonResult.getData();

//        List<PositionDistance> positionsDis = positionService.getByImeiAndTimeForDistanceSta(car.getImei(), startTime, endTime, MapConstant.MAP_BAIDU, TdengineColumnType.DISTANCE.getType());
//        List<PositionDistance> filterPositions = HistoryFilterUtil.filterPositionDistance(positionsDis);
//
//
//        List<List<PositionDistance>> driveSpanList = DistanceStaUtil.getDriveSpanPositionDistance(filterPositions, intervalTime);

//        List<DistanceSta> distanceStas = new ArrayList<>();
//        if (driveSpanList.size() > 0) {
//            distanceStas = DistanceStaUtil.getDriveSpanStatisticAllNew(carId, driveSpanList);
//
//            distanceStas = distanceStas.stream()
//                    .sorted(Comparator.comparing(DistanceSta::getStartTime))
//                    .filter(distanceSta -> {
//                        distanceSta.setMachineName(car.getMachineName());
//                        if (mileage == null && driveTime == null) {
//                            return true;
//                        }
//                        distanceSta.setImei(car.getImei());
//                        Integer dbMileage = distanceSta.getMileage();
//                        int driveDuration = DateTimeUtil.getSeconds(distanceSta.getStartTime(), distanceSta.getEndTime());
//                        boolean meetMileage = mileage != null && dbMileage > (mileage * 1000);
//                        boolean meetDriveTime = driveTime != null && driveDuration > (driveTime * 60);
//
//                        return meetMileage || meetDriveTime;
//                    })
//                    .collect(Collectors.toList());
//        }

        // 导出标题,国际化
        List<List<String>> result = new ArrayList<>();
        String lang = user.getLang().toUpperCase();
        DecimalFormat df = new DecimalFormat("#.##");

        List<String> items;
        int xh = 1;
        if (data!=null && data.size()>0){
            for (DistanceStaResV2Dto distanceSta : data) {
                items = new ArrayList<>();
                items.add(String.valueOf(xh++));
                items.add(distanceSta.getMachineName());

                if (distanceSta.getStatus() == TrackSegmentStatus.DRIVE){
                    items.add(translate.get(DistanceStaTableHeaders.DRIVING.getTransCode()));
                }else if (distanceSta.getStatus() == TrackSegmentStatus.STOP){
                    items.add(translate.get(DistanceStaTableHeaders.STAYING.getTransCode()));
                }else {
                    items.add("");
                }

                items.add(DateTimeUtil.convertUtc0ToLocalTime(distanceSta.getStartTime(), user.getTimeZone(), user.getTimeScale()));
                items.add(DateTimeUtil.convertUtc0ToLocalTime(distanceSta.getEndTime(), user.getTimeZone(), user.getTimeScale()));

                double distanceKm = distanceSta.getMileage() / 1000D;
                items.add(MileageUtil.getMileageByPerfence(Double.toString(distanceKm), user.getMileageUnit()).getMileage2String());
                items.add(languageTransService.getDateTimeString(DateTimeUtil.getTime(distanceSta.getStartTime(), distanceSta.getEndTime()), lang));
                if (mileagePerfence.equals(MileageConstant.MILE)){
                    //公里转英里
                    items.add(mileageConvertService.kmh2Mph(BigDecimal.valueOf(distanceSta.getAverageSpeed())).getSpeed2String());
                    items.add(mileageConvertService.kmh2Mph(BigDecimal.valueOf(distanceSta.getMaxSpeed())).getSpeed2String());
                }else {
                    items.add(BigDecimal.valueOf(distanceSta.getAverageSpeed()).setScale(2, RoundingMode.HALF_UP).toString());
                    items.add(BigDecimal.valueOf(distanceSta.getMaxSpeed()).setScale(2, RoundingMode.HALF_UP).toString());
                }
                String startP = PlatformConstant.foreignURL + distanceSta.getStartLat() + "," + distanceSta.getStartLon();
                String endP = PlatformConstant.foreignURL + distanceSta.getEndLat() + "," + distanceSta.getEndLon();
                // 国内
                if (lang.contains("CN")) {
                    startP = PlatformConstant.interiorURL + PlatformConstant.latStr + distanceSta.getStartLat() + "&" + PlatformConstant.lngStr + distanceSta.getStartLon();
                    endP = PlatformConstant.interiorURL + PlatformConstant.latStr + distanceSta.getEndLat() + "&" + PlatformConstant.lngStr + distanceSta.getEndLon();
                }
                items.add(startP);
                items.add(endP);
                result.add(items);
            }
        }

        ExportHandleResult exportHandleResult = new ExportHandleResult();
        exportHandleResult.setTableHeaders(tableHeaders);
        exportHandleResult.setDataList(result);
        return exportHandleResult;
    }
}
