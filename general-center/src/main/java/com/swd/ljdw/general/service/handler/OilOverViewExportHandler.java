package com.swd.ljdw.general.service.handler;

import com.swd.ljdw.api.feign.location.RemotePositionService;
import com.swd.ljdw.api.pojo.device.OilStaBo;
import com.swd.ljdw.api.pojo.location.statistics.RemoteOilOverViewDto;
import com.swd.ljdw.api.pojo.location.statistics.RemoteOilOverViewVo;
import com.swd.ljdw.commons.constant.AddrParsePlatformConstant;
import com.swd.ljdw.commons.constant.MileageConstant;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.MileageUtil;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.entity.dto.mid.CarDto;
import com.swd.ljdw.general.entity.pojo.ExportTask;
import com.swd.ljdw.general.entity.pojo.ExportTaskCar;
import com.swd.ljdw.general.feign.CarService;
import com.swd.ljdw.general.service.ExcelHeaderBuilderService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * @Description OilOverViewExportHandler
 * @Author wangyi
 * @Date 2024-07-16
 */
@Component
@RequiredArgsConstructor
public class OilOverViewExportHandler implements ExportHandler {

    @Autowired
    private CarService carService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private RemotePositionService remotePositionService;

    @Override
    public int handleExportType() {
        return ExportTaskConstant.ExportType.OIL_OVERVIEW;
    }

    @Override
    public ExportHandleResult handleExportTableHeadersAndData(ExportTask exportTask, ExportTaskCar exportTaskCar, TokenUser user, List<ExportTaskCar> exportTaskCarList) {
        //0507修正直接使用UTC时间
        String startTime = DateTimeUtil.DateTimeToString(exportTask.getExportStartTime());
        String endTime = DateTimeUtil.DateTimeToString(exportTask.getExportEndTime());

        // 创建请求参数
        RemoteOilOverViewDto reqDto = new RemoteOilOverViewDto(user.getUserId(), startTime, endTime, AddrParsePlatformConstant.MAP_GOOGLE, true, 0, null, null);
        if (exportTaskCar != null && !exportTaskCarList.contains(exportTaskCar)) {
            exportTaskCarList.add(exportTaskCar);
        }

        List<com.swd.ljdw.api.pojo.location.third.CarDto> treeCars = new ArrayList<>(exportTaskCarList.size());
        exportTaskCarList.forEach(exportTaskCars -> {
            CarDto carDto = carService.getByCarId(exportTaskCars.getCarId());
            com.swd.ljdw.api.pojo.location.third.CarDto convert =  new com.swd.ljdw.api.pojo.location.third.CarDto();
            BeanUtils.copyProperties(carDto, convert);
            treeCars.add(convert);
        });

        reqDto.setTreeCars(treeCars);
        reqDto.setUser(user);
        RemoteOilOverViewVo oilOverViewVo = remotePositionService.getRemoteOilOverView(reqDto).getData();
        // 获取油电打印结果
        // 获取表格行数
        List<List<String>> tableSheet = new ArrayList<>();
        String tableHeaders = excelHeaderBuilderService.getOilOverViewHeader(user, startTime, endTime);
        List<OilStaBo> oilStaBoList = oilOverViewVo.getOilStaBoList();
        // 拼接打印数据
        for (int i = 0; i < oilStaBoList.size(); i++) {
            List<String> tableRow = this.getStrings(oilStaBoList, i, user);
            tableSheet.add(tableRow);
        }

        return new ExportHandleResult(tableHeaders, tableSheet);
    }

    private List<String> getStrings(List<OilStaBo> oilStaBoList, int i, TokenUser user) {
        List<String> tableRow = new ArrayList<>();
        OilStaBo oilStaBo = oilStaBoList.get(i);
        tableRow.add(i + 1 + "");
        tableRow.add(oilStaBo.getMachineName());
        tableRow.add(oilStaBo.getUserName());
        tableRow.add(String.format("%.2f", oilStaBo.getOilConsumption()));
        tableRow.add(MileageUtil.getMileageByPerfence(Double.toString(oilStaBo.getMileage()), user.getMileageUnit()).getMileage2String());
        tableRow.add(MileageUtil.getSpeedByPerfence(Double.toString(oilStaBo.getSpeedAvg()), user.getMileageUnit()).getSpeed2String());

        double fuelAvg = oilStaBo.getFuelAvg();
        // 公英里转换
        if (MileageConstant.PREFENCE_MI.equals(user.getMileageUnit())) {
            fuelAvg = BigDecimal.valueOf(oilStaBo.getFuelAvg()).multiply(BigDecimal.valueOf(1.609344)).doubleValue();
        }

        tableRow.add(String.format("%.2f", fuelAvg));
        tableRow.add(oilStaBo.getRefuelCount().toString());
        tableRow.add(String.format("%.2f", oilStaBo.getTotalRefuel()));
        tableRow.add(oilStaBo.getStealCount().toString());
        tableRow.add(String.format("%.2f", oilStaBo.getTotalSteal()));
        return tableRow;
    }
}
