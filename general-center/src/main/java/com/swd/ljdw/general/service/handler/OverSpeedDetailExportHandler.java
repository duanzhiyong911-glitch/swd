package com.swd.ljdw.general.service.handler;

import com.swd.ljdw.api.pojo.device.SpeedingDetailsRecord;
import com.swd.ljdw.commons.constant.MileageConstant;
import com.swd.ljdw.commons.pojo.SpeedConvertDTO;
import com.swd.ljdw.commons.pojo.MileageConvertDTO;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.TimeRangeCuttingUtils;
import com.swd.ljdw.commons.util.TimeStringConverter;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.entity.dto.feign.SpeedingDetailsExportDto;
import com.swd.ljdw.general.entity.pojo.AddressVO;
import com.swd.ljdw.general.entity.pojo.ExportTask;
import com.swd.ljdw.general.entity.pojo.ExportTaskCar;
import com.swd.ljdw.general.feign.SpeedDetailsRecordService;
import com.swd.ljdw.general.service.ExcelHeaderBuilderService;
import com.swd.ljdw.general.service.LanguageTransService;
import com.swd.ljdw.general.service.MapService;
import com.swd.ljdw.general.service.MileageConvertService;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description 导出处理类-超速详单
 * @Author ZCone
 * @Since 2023/7/8 13:54
 */
@Component
public class OverSpeedDetailExportHandler implements ExportHandler {

    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private MileageConvertService mileageConvertService;
    @Autowired
    private MapService mapService;
    @Autowired
    private SpeedDetailsRecordService speedDetailsRecordService;
    @Autowired
    private LanguageTransService languageTransService;

    @Override
    public int handleExportType() {
        return ExportTaskConstant.ExportType.OVER_SPEED_DETAIL;
    }

    @Override
    public ExportHandleResult handleExportTableHeadersAndData(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user, List<ExportTaskCar> exportTaskCarList) {
        String exportStartTime = DateTimeUtil.dateTimeToString(exportTask.getExportStartTime());
        String exportEndTime = DateTimeUtil.dateTimeToString(exportTask.getExportEndTime());
        List<Long> carIds = exportTaskCarList.stream().map(ExportTaskCar::getCarId).collect(Collectors.toList());

        SpeedingDetailsExportDto speedingDetailsExportDto = new SpeedingDetailsExportDto();
        speedingDetailsExportDto.setStartTime(exportStartTime);
        speedingDetailsExportDto.setEndTime(exportEndTime);
        speedingDetailsExportDto.setCarIds(carIds);

        List<SpeedingDetailsRecord> speedPositions = new ArrayList<>();
        List<TimeRangeCuttingUtils.TimeRange> timeRanges = TimeRangeCuttingUtils.splitTimeByDays(exportStartTime, exportEndTime, 5);
        timeRanges.forEach(item -> {
            speedingDetailsExportDto.setStartTime(item.getStart());
            speedingDetailsExportDto.setEndTime(item.getEnd());
            List<SpeedingDetailsRecord> exportTaskOverSpeedList = speedDetailsRecordService.getExportTaskOverSpeedList(speedingDetailsExportDto);
            speedPositions.addAll(exportTaskOverSpeedList);
        });

        // 批量解析地址
        List<AddressVO> addressVOS = AddressConvertFactory.covertToAddressVOs(speedPositions,
                SpeedingDetailsRecord::getStartLon, SpeedingDetailsRecord::getStartLat);
        Map<String, String> addressParseMap = mapService.parseAddressBatch(addressVOS, user.getEntId(), user.getLang());

        String speedUnit = MileageConstant.PREFENCE_KM.equals(user.getMileageUnit()) ? MileageConstant.KILOMETER_PER_HOUR : MileageConstant.MILE_PER_HOUR;
        // 导出标题,国际化
        String tableHeaders = excelHeaderBuilderService.getOverSpeedDetailTableHeaders(user, null, exportStartTime, exportEndTime, null, speedUnit);

        List<List<String>> result = getResultLists(speedPositions, speedUnit, user, addressParseMap);
        ExportHandleResult exportHandleResult = new ExportHandleResult();
        exportHandleResult.setTableHeaders(tableHeaders);
        exportHandleResult.setDataList(result);
        return exportHandleResult;
    }

    @NotNull
    private List<List<String>> getResultLists(List<SpeedingDetailsRecord> speedPositions, String speedUnit, TokenUser userDtoToken, Map<String, String> addressParseMap) {
        List<List<String>> result=new ArrayList<>();
        int xh = 1;
        List<String> items;
        for(SpeedingDetailsRecord item: speedPositions){
            String startTime = DateTimeUtil.DateTimeToString(item.getStartTime());
            String endTime = DateTimeUtil.DateTimeToString(item.getEndTime());
            BigDecimal speed = BigDecimal.valueOf(item.getSpeed());
            BigDecimal speedLimit = BigDecimal.valueOf(item.getSpeedLimit());
            Integer distance = item.getDistance();
            String distanceStr = "0";
            // 如果用户里程设置是英里，速度单位从km/h转换成mph
            if (MileageConstant.MILE_PER_HOUR.equals(speedUnit)){
                SpeedConvertDTO speedConvertDTO = mileageConvertService.kmh2Mph(speed);
                speed = speedConvertDTO.getSpeed();
                SpeedConvertDTO speedLimitConvertDTO = mileageConvertService.kmh2Mph(speedLimit);
                speedLimit = speedLimitConvertDTO.getSpeed();

                MileageConvertDTO mileageConvertDTO = mileageConvertService.m2Mi(BigDecimal.valueOf(distance));
                distanceStr = String.valueOf(mileageConvertDTO.getMileage());
            } else {
                MileageConvertDTO mileageConvertDTO = mileageConvertService.m2Km(BigDecimal.valueOf(distance));
                distanceStr = String.valueOf(mileageConvertDTO.getMileage());
            }

            items = new ArrayList<>();
            items.add(String.valueOf(xh++));
            items.add(item.getMachineName());
            items.add(DateTimeUtil.convertUtc0ToLocalTime(startTime, userDtoToken.getTimeZone(), userDtoToken.getTimeScale()));
            items.add(DateTimeUtil.convertUtc0ToLocalTime(endTime, userDtoToken.getTimeZone(), userDtoToken.getTimeScale()));
            items.add(speed + "");
            items.add(speedLimit + "");
            items.add(TimeStringConverter.convertToHHMMSS(String.valueOf(item.getDuration())));
            items.add(distanceStr + "");
            items.add(AddressConvertFactory.getAddressFromMap(addressParseMap, item, SpeedingDetailsRecord::getStartLon, SpeedingDetailsRecord::getStartLat));
            result.add(items);
        }
        return result;
    }

}
