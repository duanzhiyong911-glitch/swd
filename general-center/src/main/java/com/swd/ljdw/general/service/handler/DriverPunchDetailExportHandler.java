package com.swd.ljdw.general.service.handler;

import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.PlatformConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.entity.pojo.DriverPunchVO;
import com.swd.ljdw.general.entity.pojo.ExportTask;
import com.swd.ljdw.general.entity.pojo.ExportTaskCar;
import com.swd.ljdw.general.feign.DriverPunchService;
import com.swd.ljdw.general.service.ExcelHeaderBuilderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description 导出处理类-司机打卡明细
 * @Author ZCone
 * @Since 2023/7/10 14:05
 */
@Component
public class DriverPunchDetailExportHandler implements ExportHandler {

    @Autowired
    private DriverPunchService driverPunchService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;

    @Override
    public int handleExportType() {
        return ExportTaskConstant.ExportType.DRIVER_PUNCH_DETAIL;
    }

    @Override
    public ExportHandleResult handleExportTableHeadersAndData(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user, List<ExportTaskCar> exportTaskCarList) {
        ExportHandleResult exportHandleResult = new ExportHandleResult();
        exportHandleResult.setTableHeaders(excelHeaderBuilderService.getPunchDetailTableHeaders(user, exportTask));
        exportHandleResult.setDataList(handleExportData(exportTask, exportTaskCarList, user));
        return exportHandleResult;
    }

    private List<List<String>> handleExportData(ExportTask exportTask, List<ExportTaskCar> exportTaskCarList, TokenUser user) {
        Date startTime = exportTask.getExportStartTime();
        Date endTime = exportTask.getExportEndTime();
        List<Long> carIdList = exportTaskCarList.stream().map(ExportTaskCar::getCarId).collect(Collectors.toList());
        List<DriverPunchVO> driverPunchVos = driverPunchService.punchDetailByCarId(carIdList, startTime, endTime, MapConstant.MAP_BAIDU);
        List<List<String>> result = new ArrayList<>();
        String lang = user.getLang().toUpperCase();
        List<String> items;
        int xh = 1;
        for (DriverPunchVO driverPunchVO : driverPunchVos) {
            items = new ArrayList<>();
            items.add(String.valueOf(xh++));
            items.add(Optional.ofNullable(driverPunchVO.getDriverName()).orElse("未知司机"));
            items.add(Optional.ofNullable(driverPunchVO.getCardNumber()).orElse("-"));
            items.add(Optional.ofNullable(driverPunchVO.getMachineName()).orElse(""));
            items.add(driverPunchVO.getBelongName());
            items.add(DateTimeUtil.converUtC0ToLoaclTime(DateTimeUtil.DateTimeToString(driverPunchVO.getPunchTime()), user.getTimeZone(), user.getTimeScale()));
            if (Objects.nonNull(driverPunchVO.getPunchLonc()) && Objects.nonNull(driverPunchVO.getPunchLatc())) {
                String address = lang.contains("CN")
                        ? PlatformConstant.interiorURL + PlatformConstant.latStr + driverPunchVO.getPunchLatc() + "&" + PlatformConstant.lngStr + driverPunchVO.getPunchLonc()
                        : PlatformConstant.foreignURL + driverPunchVO.getPunchLatc() + "," + driverPunchVO.getPunchLonc();
                items.add(address);
            }
            result.add(items);
        }
        return result;
    }

}
