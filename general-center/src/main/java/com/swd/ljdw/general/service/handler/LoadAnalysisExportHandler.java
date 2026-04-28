package com.swd.ljdw.general.service.handler;


import com.swd.ljdw.api.feign.device.RemoteCarBluetoothService;
import com.swd.ljdw.api.feign.location.RemotePositionService;
import com.swd.ljdw.api.helper.BluetoothHelper;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.GeneralConstant;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.MileageConstant;
import com.swd.ljdw.commons.enums.BluetoothBizType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.SpeedConvertDTO;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.general.constant.ExportTaskConstant;
import com.swd.ljdw.general.entity.api.heavyDuty.HeavyDutyPageVO;
import com.swd.ljdw.general.entity.pojo.AddressVO;
import com.swd.ljdw.general.entity.pojo.ExportTask;
import com.swd.ljdw.general.entity.pojo.ExportTaskCar;
import com.swd.ljdw.general.feign.PositionService;
import com.swd.ljdw.general.service.ExcelHeaderBuilderService;
import com.swd.ljdw.general.service.MapService;
import com.swd.ljdw.general.service.MileageConvertService;
import com.swd.ljdw.general.util.ExDataUtil;
import com.swd.ljdw.general.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * 导出处理类-载重分析
 */
@Component
public class LoadAnalysisExportHandler implements ExportHandler {

    @Autowired
    private PositionService positionService;
    @Autowired
    private ExcelHeaderBuilderService excelHeaderBuilderService;
    @Autowired
    private MapService mapService;
    @Autowired
    private MileageConvertService mileageConvertService;
    @Autowired
    private RemoteCarBluetoothService remoteCarBluetoothService;
    @Autowired
    private RemotePositionService remotePositionService;
    @Autowired
    private BluetoothHelper bluetoothHelper;


    @Override
    public int handleExportType() {
        return ExportTaskConstant.ExportType.LOAD_ANALYSIS;
    }

    @Override
    public ExportHandleResult handleExportTableHeadersAndData(ExportTask exportTask, ExportTaskCar exportTaskCar,
                                                              TokenUser user, List<ExportTaskCar> exportTaskCarList) {
        String startTime = DateTimeUtil.DateTimeToString(exportTask.getExportStartTime());
        String endTime = DateTimeUtil.DateTimeToString(exportTask.getExportEndTime());
        String imei = exportTaskCar.getImei();
        Long diffDays = DateTimeUtil.diffDays(endTime, startTime);
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }
        // 根据用户里程设置获取速度单位 公里每小时km/h 或 英里每小时mph
        String speedUnit = mileageConvertService.getSpeedUnit(user.getUserId());

        List<PositionDto> positions = getPositionList(imei, startTime, endTime);

        List<HeavyDutyPageVO> res = positions.stream().map(item -> {
            String heavyDutyValueStr = ExDataUtil.getKeyValue(item.getExData(), GeneralConstant.HEAVY_DUTY_VALUE);
            HeavyDutyPageVO heavyDutyPageVO = new HeavyDutyPageVO();
            BigDecimal speed = BigDecimal.valueOf(item.getSpeed());
            // 如果速度单位是mph，则速度换算成英里每小时
            if (MileageConstant.MILE_PER_HOUR.equals(speedUnit)) {
                SpeedConvertDTO speedConvertDTO = mileageConvertService.kmh2Mph(speed);
                speed = speedConvertDTO.getSpeed();
            }
            heavyDutyPageVO.setSpeed(speed);
            heavyDutyPageVO.setLat(item.getLat());
            heavyDutyPageVO.setLon(item.getLon());
            heavyDutyPageVO.setLonc(item.getLonc());
            heavyDutyPageVO.setLatc(item.getLatc());
            heavyDutyPageVO.setPointDt(item.getPointDt());
            heavyDutyPageVO.setHeavyDuty(StringUtil.isNotBlank(heavyDutyValueStr) ? Double.parseDouble(heavyDutyValueStr) : 0);
            return heavyDutyPageVO;
        }).collect(Collectors.toList());

        // 批量解析地址
        List<AddressVO> addressVOS = AddressConvertFactory.covertToAddressVOs(res,
                HeavyDutyPageVO::getLon, HeavyDutyPageVO::getLat);
        Map<String, String> addressParseMap = mapService.parseAddressBatch(addressVOS, user.getEntId(), user.getLang());

        /*导出标题,国际化*/
        String tableHeaders = excelHeaderBuilderService.getLoadReportHeaders(user.getLang(), speedUnit);

        int xh = 1;
        List<String> items;
        List<List<String>> result = new ArrayList<>();
        for (HeavyDutyPageVO accHistory : res) {
            items = new ArrayList<>();
            items.add(String.valueOf(xh++));
            items.add(String.valueOf(accHistory.getHeavyDuty()));
            items.add(String.valueOf(accHistory.getSpeed()));
            items.add(DateTimeUtil.convertUtc0ToLocalTime(accHistory.getPointDt(), user.getTimeZone(), user.getTimeScale()));
            items.add(AddressConvertFactory.getAddressFromMap(addressParseMap, accHistory, HeavyDutyPageVO::getLon, HeavyDutyPageVO::getLat));
            result.add(items);
        }

        ExportHandleResult exportHandleResult = new ExportHandleResult();
        exportHandleResult.setTableHeaders(tableHeaders);
        exportHandleResult.setDataList(result);
        return exportHandleResult;
    }

    private List<PositionDto> getPositionList(String imei, String startTime, String endTime) {
        if (bluetoothHelper.isEnable(imei, BluetoothBizType.HEAVY_DUTY)) {
            String mac = remoteCarBluetoothService.getMacByBizType(imei, BluetoothBizType.HEAVY_DUTY);
            JsonResult<List<PositionDto>> result = remotePositionService.getBluetoothLoadListFeign(imei, mac,
                    startTime, endTime, MapConstant.MAP_BAIDU, null, null);
            return result.getData();
        } else {
            JsonResult<List<PositionDto>> result = remotePositionService.getLoadListByImeiAndTimeFeign(imei, startTime,
                    endTime, MapConstant.MAP_BAIDU, null, null);
            return result.getData();
        }
    }

}
