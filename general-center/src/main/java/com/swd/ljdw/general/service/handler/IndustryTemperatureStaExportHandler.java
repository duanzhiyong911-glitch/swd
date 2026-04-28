package com.swd.ljdw.general.service.handler;

import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.entity.dto.mid.CarDto;
import com.swd.ljdw.general.entity.pojo.*;
import com.swd.ljdw.general.feign.CarService;
import com.swd.ljdw.general.feign.PositionService;
import com.swd.ljdw.general.service.CalibrateService;
import com.swd.ljdw.general.service.ExcelHeaderBuilderService;
import com.swd.ljdw.general.service.MapService;
import com.swd.ljdw.general.util.ExDataUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @description 报表任务-温度统计
 * @author ch
 * @Since 2023/7/8 14:17
 */
@Component
public class IndustryTemperatureStaExportHandler implements ExportHandler {

    @Autowired
    private PositionService positionService;
    @Autowired
    private CalibrateService calibrateService;

    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private MapService mapService;
    @Autowired
    private CarService carService;

    @Override
    public int handleExportType() {
        return ExportTaskConstant.ExportType.TEMPERATURE_STA;
    }

    @Override
    public ExportHandleResult handleExportTableHeadersAndData(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user, List<ExportTaskCar> exportTaskCarList) {
        ExportHandleResult exportHandleResult = new ExportHandleResult();
        // 处理筛选时间
        String startTime = DateTimeUtil.DateTimeToString(exportTask.getExportStartTime());
        String endTime = DateTimeUtil.DateTimeToString(exportTask.getExportEndTime());

        CarDto car = carService.getByCarId(exportTaskCar.getCarId());

        String temperatureStaHeaders = excelHeaderBuilderService.getTemperatureStaHeaders(user,startTime,endTime,
                exportTask,exportTaskCar,car);

        exportHandleResult.setTableHeaders(temperatureStaHeaders);
        exportHandleResult.setDataList(handleExportData(exportTask, exportTaskCar, user));
        return exportHandleResult;
    }

    private List<List<String>> handleExportData(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user) {
        // 处理筛选时间
        String exportStartTimeStr = DateTimeUtil.dateTimeToString(exportTask.getExportStartTime());
        String exportEndTimeStr = DateTimeUtil.dateTimeToString(exportTask.getExportEndTime());

        // 解析额外参数
        Map<String, String> paramMap = ExportTaskConstant.parseParamValue(exportTask.getParameterValue());
        String timeIntervalStr = paramMap.get(ExportTaskConstant.ParameterValue.TIME_INTERVAL);
        Long timeInterval = Long.valueOf(timeIntervalStr);
        Integer mapType = MapConstant.MAP_BAIDU;

        List<Position> statisDataList = positionService.getByImeiAndTime(exportTaskCar.getImei(), exportStartTimeStr, exportEndTimeStr, mapType);

        //时间间隔
        if (timeInterval != null && timeInterval > 0) {
            statisDataList = timeIntervalFilterFast(statisDataList, timeInterval);
        }
        // 结果集
        List<List<String>> result = new ArrayList<>();
        if (statisDataList.size() == 0) {
            return result;
        }

        /**校验经纬度*/
        for (Position pos : statisDataList) {
            if (pos.getLat() != null && pos.getLon() != null) {
                Coordinate coor = calibrateService.calCoordinate(pos.getLat(), pos.getLon(), mapType);
                pos.setLatc(coor.getLatc());
                pos.setLonc(coor.getLonc());
            }
        }

        PositionView startView = ExDataUtil.exDataParse(statisDataList.get(0));
        startView = startView == null ? new PositionView() : startView;
        int temp = startView.getTemperature() == null ? 0 : startView.getTemperature();
        String staTime = statisDataList.get(0).getPointDt();
        int j = 1;

        String stime = null, eTime = null, sTem = null, eTem = null, lat = null, lon = null;

        // 批量解析地址
        List<AddressVO> addressVOS = AddressConvertFactory.covertToAddressVOs(statisDataList, Position::getLonc, Position::getLatc);
        Map<String, String> addressParseMap = mapService.parseAddressBatch(addressVOS, user.getEntId(), user.getLang());

        for (int i = 1; i < statisDataList.size(); i++) {
            String exData = statisDataList.get(i).getExData();
            ExDataDTO exDataDTO = ExDataUtil.autoParseExData(exData);
            PositionView tempView = ExDataUtil.exDataParse(statisDataList.get(i));
            tempView = tempView == null ? new PositionView() : tempView;
            int subTemp = tempView.getTemperature() == null ? 0 : tempView.getTemperature();
            if (temp != subTemp && Math.abs(subTemp - temp) >= 2) {
                sTem = temp + "";
                eTem = subTemp + "";
                stime = staTime;
                eTime = statisDataList.get(i).getPointDt();
                ArrayList<String> list = new ArrayList<>();
                list.add(j + "");
                list.add(statisDataList.get(i).getPointDt());

                list.add(!Objects.isNull(exDataDTO.getTemperature0()) ? String.valueOf(exDataDTO.getTemperature0()) : "");
                list.add(!Objects.isNull(exDataDTO.getTemperature1()) ? String.valueOf(exDataDTO.getTemperature1()) : "");
                list.add(!Objects.isNull(exDataDTO.getTemperature2()) ? String.valueOf(exDataDTO.getTemperature2()) : "");
                list.add(!Objects.isNull(exDataDTO.getTemperature3()) ? String.valueOf(exDataDTO.getTemperature3()) : "");

                list.add(AddressConvertFactory.getAddressFromMap(addressParseMap, statisDataList.get(i), Position::getLonc, Position::getLatc));
                result.add(list);

                temp = subTemp;
                staTime = eTime;
                j++;
            }
        }
        return result;
    }

    private List<Position> timeIntervalFilterFast(List<Position> positions, Long interval) {
        if (positions == null || positions.size() == 0 || interval == null || interval.equals(0L)) {
            return positions;
        }
        //查询数据开始结束时间
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        long startTimeQuery = 0;
        long endTimeQuery = 0;
        try {
            startTimeQuery = sdf.parse((positions.get(0).getPointDt())).getTime() / 1000;
            endTimeQuery = sdf.parse(positions.get(positions.size() - 1).getPointDt()).getTime() / 1000;

            long initialCapacity = (endTimeQuery - startTimeQuery) / interval + 2;
            List<Long> timeSpans = new ArrayList<>((int) initialCapacity);
            for (long i = startTimeQuery; i < endTimeQuery; i = i + interval) {
                timeSpans.add(i);
            }
            //按时间间隔进行数据的过滤
            List<Position> filterPositions = new ArrayList<>((int) initialCapacity);
            int i = 0;
            int dataIndex = 0;
            for (; i < timeSpans.size() - 1; i++) {
                long spanStart = timeSpans.get(i);
                long spanEnd = timeSpans.get(i + 1);
                for (int j = dataIndex; j < positions.size(); j++) {
                    long dataTime = sdf.parse(positions.get(j).getPointDt()).getTime() / 1000;
                    if (dataTime >= spanStart && dataTime < spanEnd) {
                        filterPositions.add(positions.get(j));
                        dataIndex++;
                        break;
                    }
                    if (dataTime >= spanEnd) {
                        // 无需校验接下来的数据时间
                        dataIndex = j;
                        break;
                    }
                }
            }
            return filterPositions;
        } catch (ParseException e) {
            e.printStackTrace();
            throw new RuntimeException(e);
        }
    }
}
