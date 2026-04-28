package com.swd.ljdw.general.service.handler;

import cn.hutool.core.collection.CollUtil;
import com.swd.ljdw.api.feign.alarm.RemoteTemperatureHumidityAlarmService;
import com.swd.ljdw.api.feign.device.RemoteCarGroupService;
import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.api.feign.device.RemoteLabelService;
import com.swd.ljdw.api.pojo.alarm.RemoteAlarmDetailReqDto;
import com.swd.ljdw.api.pojo.alarm.RemoteCarTempHumidAlarmDetailDto;
import com.swd.ljdw.api.pojo.device.RemoteLabelDto;
import com.swd.ljdw.api.pojo.device.api.CarGroupDto;
import com.swd.ljdw.commons.enums.MapTypeEnum;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.constant.translate.TempHumidAlarmTaskHeaders;
import com.swd.ljdw.general.entity.pojo.AddressVO;
import com.swd.ljdw.general.entity.pojo.ExportTask;
import com.swd.ljdw.general.entity.pojo.ExportTaskCar;
import com.swd.ljdw.general.service.ExcelHeaderBuilderService;
import com.swd.ljdw.general.service.LanguageTransService;
import com.swd.ljdw.general.service.MapService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @Description TempHumidDetail
 * @Author wangyi
 * @Date 2024-08-16
 */
@Component
@RequiredArgsConstructor
public class TempHumidDetailHandler implements ExportHandler {

    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private RemoteTemperatureHumidityAlarmService temperatureHumidityAlarmService;
    @Autowired
    private MapService mapService;
    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private RemoteCarService carService;
    @Autowired
    private RemoteCarGroupService carGroupService;
    @Autowired
    private RemoteLabelService labelService;
    
    /**
     * @return
     */
    @Override
    public int handleExportType() {
        return ExportTaskConstant.ExportType.ALARM_TEMP_HUMID_STA;
    }
    
    /**
     * @param exportTask
     * @param exportTaskCar
     * @param user
     * @param exportTaskCarList
     * @return
     */
    @Override
    public ExportHandleResult handleExportTableHeadersAndData(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user, List<ExportTaskCar> exportTaskCarList) {
        String startTime = DateTimeUtil.DateTimeToString(exportTask.getExportStartTime());
        String endTime = DateTimeUtil.DateTimeToString(exportTask.getExportEndTime());
        
        List<RemoteCarTempHumidAlarmDetailDto> alarmDetails = getCarTempHumidAlarmDetails(exportTaskCar, startTime, endTime);
        List<List<String>> result = new ArrayList<>();
        
        if (CollUtil.isNotEmpty(alarmDetails)) {
            // 批量解析地址
            List<AddressVO> addressVOS = AddressConvertFactory.covertToAddressVOs(alarmDetails, RemoteCarTempHumidAlarmDetailDto::getLon, RemoteCarTempHumidAlarmDetailDto::getLat);
            Map<String, String> addressParseMap = mapService.parseAddressBatch(addressVOS, user.getUserId(), user.getLang());
            
            List<Integer> transString = Arrays.asList(66, 337, 338);
//            Map<String, String> translate = languageTransService.translate(transString, user.getLang());
            Map<Integer, String> translate = languageTransService.translate(TempHumidAlarmTaskHeaders.TRANS_TYPE, transString, user.getLang());
            // 查询车组名称
            String carGroupName = getCarGroupName(exportTaskCar, translate);
            int count = 1;
            for (RemoteCarTempHumidAlarmDetailDto alarmDetail : alarmDetails) {
                // 组装数据
                count = assembleExcel(user, alarmDetail, count, carGroupName, translate, addressParseMap, result);
            }
        }
        
        String tableHeaders = excelHeaderBuilderService.getTempHumidAlarmTaskHeaders(user, startTime, endTime, exportTaskCar.getMachineName());
        
        // 导出标题，国际化
        ExportHandleResult exportHandleResult = new ExportHandleResult();
        exportHandleResult.setTableHeaders(tableHeaders);
        exportHandleResult.setDataList(result);
        return exportHandleResult;
    }
    
    private int assembleExcel(TokenUser user, RemoteCarTempHumidAlarmDetailDto alarmDetail, int count, String carGroupName, Map<Integer, String> translate, Map<String, String> addressParseMap, List<List<String>> result) {
        List<String> items = new ArrayList<>();
        String tagId = "-";
        // 查询子标签id
        if (alarmDetail.getLabelId() != -1) {
            RemoteLabelDto label = labelService.getById(alarmDetail.getLabelId()).getData();
            tagId = label != null ? label.getTagId() : "-";
        }
        items.add(String.valueOf(count++));
        items.add(carGroupName);
        items.add(tagId);
        items.add(alarmDetail.getTempAvg() == null ? "-" : integer2Divide100String(alarmDetail.getTempAvg()));
        items.add(alarmDetail.getAlarmType() == 1
                ? translate.get(337)
                : translate.get(338));
        items.add(alarmDetail.getDuration() == null ? "-" : Long.toString(alarmDetail.getDuration() / 60));
        items.add(DateTimeUtil.converUtC0ToLoaclTime(alarmDetail.getStartTime(), user.getTimeZone(), user.getTimeScale()));
        items.add(alarmDetail.getEndTime() == null ? "-" : DateTimeUtil.converUtC0ToLoaclTime(alarmDetail.getEndTime(), user.getTimeZone(), user.getTimeScale()));
        items.add(AddressConvertFactory.getAddressFromMap(addressParseMap, alarmDetail, RemoteCarTempHumidAlarmDetailDto::getLonc, RemoteCarTempHumidAlarmDetailDto::getLatc));
        result.add(items);
        return count;
    }
    
    private List<RemoteCarTempHumidAlarmDetailDto> getCarTempHumidAlarmDetails(ExportTaskCar exportTaskCar, String startTime, String endTime) {
        RemoteAlarmDetailReqDto alarmDetailDto = new RemoteAlarmDetailReqDto();
        alarmDetailDto.setDeviceId(exportTaskCar.getCarId());
        alarmDetailDto.setStartTime(startTime);
        alarmDetailDto.setEndTime(endTime);
        alarmDetailDto.setAddressParsePlatform(MapTypeEnum.baidu.getAddressParsePlatform());
        List<RemoteCarTempHumidAlarmDetailDto> alarmDetails = temperatureHumidityAlarmService.queryAlarmDetail(alarmDetailDto).getData();
        return alarmDetails;
    }
    
    private String getCarGroupName(ExportTaskCar exportTaskCar, Map<Integer, String> translate) {
        Integer carGroupId = carService.getByCarIdApi(exportTaskCar.getCarId()).getData().getCarGroupId();
        String carGroupName = translate.get(66);
        if (carGroupId != null) {
            CarGroupDto carGroup = carGroupService.getByCarGroupId(Long.valueOf(carGroupId)).getData();
            carGroupName = carGroup != null ? carGroup.getName() : translate.get(66);
        }
        return carGroupName;
    }
    
    /**
     * 将int型数据除以100转换为String类型
     *
     * @param value
     * @return
     */
    private String integer2Divide100String(Integer value) {
        return new BigDecimal(value).divide(new BigDecimal(100), 2, RoundingMode.HALF_UP).toString();
    }
}
