package com.swd.ljdw.general.service.handler;

import cn.hutool.core.util.StrUtil;
import com.swd.ljdw.commons.constant.PlatformConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.constant.translate.AccStaDetailTableHeaders;
import com.swd.ljdw.general.entity.pojo.AccHistory;
import com.swd.ljdw.general.entity.pojo.ExportTask;
import com.swd.ljdw.general.entity.pojo.ExportTaskCar;
import com.swd.ljdw.general.feign.AccHistoryService;
import com.swd.ljdw.general.feign.CarService;
import com.swd.ljdw.general.service.CalibrateService;
import com.swd.ljdw.general.service.ExcelHeaderBuilderService;
import com.swd.ljdw.general.service.LanguageTransService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description 导出处理类-ACC统计
 * @Author ZCone
 * @Since 2023/7/8 17:29
 */
@Component
public class AccStaExportHandler implements ExportHandler {

    @Autowired
    private AccHistoryService accHistoryService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private LanguageTransService languageTransService;
    @Autowired
    private CarService carService;

    @Override
    public int handleExportType() {
        return ExportTaskConstant.ExportType.ACC_STA;
    }

    @Override
    public ExportHandleResult handleExportTableHeadersAndData(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user, List<ExportTaskCar> exportTaskCarList) {
        String lang = user.getLang();
        Integer timeZone = user.getTimeZone();
        String startTime = DateTimeUtil.dateTimeToString(exportTask.getExportStartTime());
        String endTime = DateTimeUtil.dateTimeToString(exportTask.getExportEndTime());

        // 处理翻译
        Map<Integer, String> translate = languageTransService.translate(AccStaDetailTableHeaders.TRANS_TYPE, AccStaDetailTableHeaders.TRANS_CODE_LIST, lang);

        // 1. 导出标题,国际化
        String tableHeaders = excelHeaderBuilderService.getAccStaDetailTableHeaders(user, translate, timeZone, null, startTime, endTime, exportTask);

        // 2. 准备查询参数
        Map<String, String> paramMap = ExportTaskConstant.parseParamValue(exportTask.getParameterValue());
        String accString = paramMap.get(ExportTaskConstant.ParameterValue.ACC);
        Integer accState = StrUtil.isNotBlank(accString) ?
                (Objects.equals(accString, "1") ? 1 : 0) : null;

        // 处理车辆名称
        Map<String, String> machineNameMap = exportTaskCarList.stream().collect(Collectors.toMap(ExportTaskCar::getImei, ExportTaskCar::getMachineName, (o1, o2) -> o1));

        List<AccHistory> accHistorys = new ArrayList<>();
        for (ExportTaskCar exportTaskCarDto : exportTaskCarList) {
            Long carId = exportTaskCarDto.getCarId();
            Integer count = accHistoryService.queryCount(carId, accState, startTime, endTime);
            if (count > 0) {
                List<AccHistory> query = accHistoryService.query(carId, accState, startTime, endTime, count, 1);
                query.forEach(item->item.setMachineName(exportTaskCarDto.getMachineName()));
                accHistorys.addAll(query);
            }
        }

        List<List<String>> result = new ArrayList<>();
        lang = lang.toUpperCase();

        int xh = 1;
        List<String> items;
        for (AccHistory accHistory : accHistorys) {
            String accHistoryStartTime = DateTimeUtil.add(accHistory.getPointDt(), -accHistory.getTime(), Calendar.SECOND);
            String accHistoryEndTime = accHistory.getPointDt();

            items = new ArrayList<>();
            items.add(String.valueOf(xh++));
            items.add(machineNameMap.get(accHistory.getImei()));
            items.add(accHistory.getImei());
            String status = Objects.equals(1, accHistory.getState()) ?
                    translate.get(AccStaDetailTableHeaders.ACC_ON.getTransCode()) : translate.get(AccStaDetailTableHeaders.ACC_OFF.getTransCode());
            items.add(status);
            items.add(DateTimeUtil.convertUtc0ToLocalTime(accHistoryStartTime, timeZone, user.getTimeScale()));
            items.add(DateTimeUtil.convertUtc0ToLocalTime(accHistoryEndTime, timeZone, user.getTimeScale()));
            items.add(languageTransService.getDateTimeString(accHistory.getTime(), lang));
            // 国内
            if (lang.contains("CN")) {
                items.add(PlatformConstant.interiorURL + PlatformConstant.latStr + accHistory.getLat() + "&" + PlatformConstant.lngStr + accHistory.getLon());
            } else {
                items.add(PlatformConstant.foreignURL + accHistory.getLat() + "," + accHistory.getLon());
            }
            result.add(items);
        }
        ExportHandleResult exportHandleResult = new ExportHandleResult();
        exportHandleResult.setTableHeaders(tableHeaders);
        exportHandleResult.setDataList(result);
        return exportHandleResult;
    }
}
