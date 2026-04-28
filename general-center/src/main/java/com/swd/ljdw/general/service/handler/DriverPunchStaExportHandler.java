package com.swd.ljdw.general.service.handler;

import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.PlatformConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.entity.pojo.DriverPunchStaVO;
import com.swd.ljdw.general.entity.pojo.ExportTask;
import com.swd.ljdw.general.entity.pojo.ExportTaskCar;
import com.swd.ljdw.general.feign.DriverPunchService;
import com.swd.ljdw.general.service.ExcelHeaderBuilderService;
import com.swd.ljdw.general.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description 导出处理类-司机打卡汇总
 * @Author ZCone
 * @Since 2023/7/10 14:22
 */
@Component
public class DriverPunchStaExportHandler implements ExportHandler {

    @Autowired
    private DriverPunchService driverPunchService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;

    @Override
    public int handleExportType() {
        return ExportTaskConstant.ExportType.DRIVER_PUNCH_STA;
    }

    @Override
    public ExportHandleResult handleExportTableHeadersAndData(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user, List<ExportTaskCar> exportTaskCarList) {
        ExportHandleResult exportHandleResult = new ExportHandleResult();
        exportHandleResult.setTableHeaders(excelHeaderBuilderService.getPunchStaTableHeaders(user, exportTask));
        exportHandleResult.setDataList(handleExportData(exportTask, exportTaskCarList, user));
        return exportHandleResult;
    }

    private List<List<String>> handleExportData(ExportTask exportTask, List<ExportTaskCar> exportTaskCarList, TokenUser user) {
        Date startTime = exportTask.getExportStartTime();
        Date endTime = exportTask.getExportEndTime();
        List<Long> carIdList = exportTaskCarList.stream().map(ExportTaskCar::getCarId).collect(Collectors.toList());
        List<DriverPunchStaVO> driverPunchStaVos = driverPunchService.punchStaByCarId(carIdList, startTime, endTime, MapConstant.MAP_BAIDU, user);
        List<List<String>> result = new ArrayList<>();
        String lang = user.getLang().toUpperCase();
        List<String> items;
        int xh = 1;
        for (DriverPunchStaVO driverPunchStaVO : driverPunchStaVos) {
            items = new ArrayList<>();
            items.add(String.valueOf(xh++));
            items.add(Optional.ofNullable(driverPunchStaVO.getDriverName()).orElse("未知司机"));
            items.add(Optional.ofNullable(driverPunchStaVO.getCardNumber()).orElse("-"));
            items.add(Optional.ofNullable(driverPunchStaVO.getMachineName()).orElse(""));
            items.add(driverPunchStaVO.getBelongName());
            items.add(Objects.equals(driverPunchStaVO.getPunchMethod(), 1) ? "设备" : "系统匹配");
            items.add(Objects.equals(driverPunchStaVO.getPunchStatus(), 1) ? "正常打卡" : "系统匹配");
            items.add(DateTimeUtil.convertUtc0ToLocalTime(DateTimeUtil.dateTimeToString(driverPunchStaVO.getPunchTime()), user.getTimeZone()));
            String punchAddress = PlatformConstant.foreignURL + driverPunchStaVO.getPunchLatc() + "," + driverPunchStaVO.getPunchLonc();
            if (lang.contains("CN")) {
                punchAddress = PlatformConstant.interiorURL + PlatformConstant.latStr + driverPunchStaVO.getPunchLatc() + "&" + PlatformConstant.lngStr + driverPunchStaVO.getPunchLonc();
            }
            items.add(punchAddress);
            items.add(Objects.nonNull(driverPunchStaVO.getWithdrawalMethod()) ?
                    (Objects.equals(driverPunchStaVO.getWithdrawalMethod(), 1) ? "设备" : "系统匹配") : "");
            items.add(Objects.nonNull(driverPunchStaVO.getWithdrawalStatus()) ?
                    (Objects.equals(driverPunchStaVO.getWithdrawalStatus(), 1) ? "正常退卡" : "系统匹配") : "");
            String withdrawalTime = Objects.nonNull(driverPunchStaVO.getWithdrawalTime()) ? DateTimeUtil.dateTimeToString(driverPunchStaVO.getWithdrawalTime()) : "";
            items.add(StringUtil.isNotBlank(withdrawalTime) ? DateTimeUtil.convertUtc0ToLocalTime(withdrawalTime, user.getTimeZone()) : withdrawalTime);
            String withdrawalAddress = "";
            if (Objects.nonNull(driverPunchStaVO.getWithdrawalLonc()) && Objects.nonNull(driverPunchStaVO.getWithdrawalLatc())) {
                withdrawalAddress = PlatformConstant.foreignURL + driverPunchStaVO.getWithdrawalLatc() + "," + driverPunchStaVO.getWithdrawalLonc();
                if (lang.contains("CN")) {
                    withdrawalAddress = PlatformConstant.interiorURL + PlatformConstant.latStr + driverPunchStaVO.getWithdrawalLatc() + "&" + PlatformConstant.lngStr + driverPunchStaVO.getWithdrawalLonc();
                }
            }
            items.add(withdrawalAddress);
            result.add(items);
        }
        return result;
    }

}
