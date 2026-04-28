package com.swd.ljdw.general.service.handler;

import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.PlatformConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.constant.PunchRecordConstant;
import com.swd.ljdw.general.entity.dto.mid.CarDto;
import com.swd.ljdw.general.entity.pojo.*;
import com.swd.ljdw.general.feign.CarService;
import com.swd.ljdw.general.feign.DepartmentService;
import com.swd.ljdw.general.feign.PunchRecordService;
import com.swd.ljdw.general.service.CalibrateService;
import com.swd.ljdw.general.service.ExcelHeaderBuilderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.text.DecimalFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Description 导出处理类-人员打卡
 * @Author ZCone
 * @Since 2023/7/10 14:37
 */
@Component
public class PeoplePunchExportHandler implements ExportHandler {

    @Autowired
    private PunchRecordService punchRecordService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private DepartmentService departmentService;
    @Autowired
    private CarService carService;

    @Override
    public int handleExportType() {
        return ExportTaskConstant.ExportType.PERSON_PUNCH;
    }

    @Override
    public ExportHandleResult handleExportTableHeadersAndData(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user, List<ExportTaskCar> exportTaskCarList) {
        ExportHandleResult exportHandleResult = new ExportHandleResult();
        exportHandleResult.setTableHeaders(excelHeaderBuilderService.getPeoplePunchTableHeaders(user, exportTask));
        exportHandleResult.setDataList(handleExportData(exportTask, exportTaskCarList, user));
        return exportHandleResult;
    }

    private List<List<String>> handleExportData(ExportTask exportTask, List<ExportTaskCar> exportTaskCarList, TokenUser user) {
        String startTime = DateTimeUtil.dateTimeToString(exportTask.getExportStartTime());
        String endTime = DateTimeUtil.dateTimeToString(exportTask.getExportEndTime());
        List<String> imeiList = exportTaskCarList.stream().map(ExportTaskCar::getImei).collect(Collectors.toList());
        List<List<String>> result = new ArrayList<>();
        String lang = user.getLang().toUpperCase();
        List<String> items = new ArrayList<>();
        List<PunchRecord> punchRecordList = punchRecordService.getListByImeiList(imeiList, startTime, endTime, user.getTimeZone());
        List<CarDto> carList = carService.getByImeis(imeiList);
        Map<String, String> imeiToName = carList.stream().collect(Collectors.toMap(CarDto::getImei, CarDto::getMachineName));
        DecimalFormat df = new DecimalFormat( "#.######");

        // 校准后的地址Map
        Map<String, Point> calibrationMap = new HashMap<>();
        punchRecordList.forEach(record -> calibrationMap.put(record.getLon() + "," + record.getLat(), calibrateService.calibrateOffSet(record.getLon(), record.getLat(), MapConstant.MAP_BAIDU)));

        Long deptId = Optional.ofNullable(exportTask.getDeptId()).orElse(user.getDeptId());
        Department department = departmentService.getByDeptId(deptId);

        for (PunchRecord record : punchRecordList) {
            items.add(imeiToName.get(record.getImei()));
            items.add(department.getDeptName());
            items.add(record.getPunchTime().substring(0, 10));
            items.add(PunchRecordConstant.workTypeEnum.getMsgByCode(record.getType()));
            items.add(record.getPunchTime());
            items.add(PunchRecordConstant.stateEnum.getMsgByCode(record.getState()));

            Point p = calibrationMap.get(record.getLon() + "," + record.getLat());
            record.setLonc(Double.parseDouble(df.format(p.getX())));
            record.setLatc(Double.parseDouble(df.format(p.getY())));
            String punchAddress = PlatformConstant.foreignURL + record.getLatc() + "," + record.getLonc();
            if (lang.contains("CN")) {
                punchAddress = PlatformConstant.interiorURL + PlatformConstant.latStr + record.getLatc() + "&" + PlatformConstant.lngStr + record.getLonc();
            }
            items.add(punchAddress);
            result.add(items);
        }
        return result;
    }


}
