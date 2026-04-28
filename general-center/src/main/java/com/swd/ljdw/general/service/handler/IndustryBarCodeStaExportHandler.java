package com.swd.ljdw.general.service.handler;

import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseBriefInfoDto;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.entity.dto.mid.CarDto;
import com.swd.ljdw.general.entity.pojo.*;
import com.swd.ljdw.general.feign.BarCodeService;
import com.swd.ljdw.general.feign.CarService;
import com.swd.ljdw.general.feign.DepartmentService;
import com.swd.ljdw.general.service.CalibrateService;
import com.swd.ljdw.general.service.ExcelHeaderBuilderService;
import com.swd.ljdw.general.service.MapService;
import com.swd.ljdw.general.service.UserService;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @Description 报表任务-条码统计
 * @Author ch
 * @Since 2023/7/8 14:17
 */
@Component
public class IndustryBarCodeStaExportHandler implements ExportHandler {

    @Autowired
    private CalibrateService calibrateService;
    @Autowired
    private BarCodeService barCodeService;
    @Autowired
    private CarService carService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;
    @Autowired
    private MapService mapService;

    @Override
    public int handleExportType() {
        return ExportTaskConstant.ExportType.BAR_CODE_STA;
    }

    @Override
    public ExportHandleResult handleExportTableHeadersAndData(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user, List<ExportTaskCar> exportTaskCarList) {
        ExportHandleResult exportHandleResult = new ExportHandleResult();
        // 处理筛选时间
        String startTime = DateTimeUtil.DateTimeToString(exportTask.getExportStartTime());
        String endTime = DateTimeUtil.DateTimeToString(exportTask.getExportEndTime());

        String barCodeStaHeaders = excelHeaderBuilderService.getBarCodeStaHeaders(user,startTime,endTime,exportTask);
        exportHandleResult.setTableHeaders(barCodeStaHeaders);
        exportHandleResult.setDataList(handleExportData(exportTask, exportTaskCar, user));
        return exportHandleResult;
    }

    private List<List<String>> handleExportData(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user) {
        List<List<String>> result = new ArrayList<>();

        String barCode = null;
        Integer mapType = MapConstant.MAP_BAIDU;

        List<BarCode> barCodes = new ArrayList<BarCode>();
        // 处理筛选时间
        String startTime = DateTimeUtil.dateTimeToString(exportTask.getExportStartTime());
        String endTime = DateTimeUtil.dateTimeToString(exportTask.getExportEndTime());

        CarDto car = carService.getByImei(exportTaskCar.getImei());

        //总数
        Integer count = barCodeService.queryCount(exportTaskCar.getImei(), startTime, endTime, barCode);

        if (count > 0) {
            barCodes.addAll(barCodeService.query(exportTaskCar.getImei(), startTime, endTime, barCode, count, 1));
        }
//        List<BarCode> barCodes = barCodeService.query(exportTaskCar.getImei(), startTime, endTime, barCode);

        if (CollectionUtils.isNotEmpty(barCodes)) {
            Long entId = Optional.ofNullable(car.getEntId()).orElse(exportTask.getEntId());
            RemoteEnterpriseBriefInfoDto data = remoteEnterpriseService.getBaseEntById(entId).getData();
            String customerName = Objects.isNull(data)?"":data.getEntName();

            // 批量解析地址
            List<AddressVO> addressVOS = AddressConvertFactory.covertToAddressVOs(barCodes, BarCode::getLonc, BarCode::getLatc);
            Map<String, String> addressParseMap = mapService.parseAddressBatch(addressVOS, user.getUserId(), user.getLang());

            int i = 1;
            for (BarCode b : barCodes) {
                Coordinate coor = calibrateService.calCoordinate(b.getLat(), b.getLon(), mapType);
                ArrayList<String> list = new ArrayList<>();
                list.add(i + "");
                list.add(car.getCarNO() == null ? "" : car.getCarNO());
                list.add(customerName);
                list.add(b.getJoinTime());
                list.add(b.getBarCode());
                list.add(coor.getLatc() + "");
                list.add(coor.getLonc() + "");

                list.add(AddressConvertFactory.getAddressFromMap(addressParseMap, b, BarCode::getLonc, BarCode::getLatc));
                result.add(list);
                i++;
            }
        }
        return result;
    }

}
