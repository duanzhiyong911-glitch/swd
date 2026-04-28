package com.swd.ljdw.location.controller;

import com.swd.ljdw.api.feign.device.RemoteCarBluetoothService;
import com.swd.ljdw.api.pojo.location.api.CarBluetoothDTO;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.commons.enums.BluetoothBizType;
import com.swd.ljdw.location.elasticjob.handler.BluetoothOilVolumeStatFilingJobHandler;
import com.swd.ljdw.location.entity.dto.business.BluetoothOilStatTaskMsg;
import com.swd.ljdw.location.feign.service.CarService;
import com.swd.ljdw.location.util.LogUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * <p>
 * 前端控制器
 * </p>
 *
 * @author ch
 * @since 2024-03-13
 */
@Api(tags = "蓝牙油量归档手动触发器")
@RestController
@RequestMapping("/bluetooth/oilVolume")
public class BluetoothOilVolumeAnalysisController {
    @Autowired
    private BluetoothOilVolumeStatFilingJobHandler bluetoothOilVolumeStatFilingJobHandler;
    @Autowired
    private RemoteCarBluetoothService remoteCarBluetoothService;
    @Autowired
    private CarService carService;


    @ApiOperation("油量统计归档手动触发-批量归档")
    @PostMapping("/triggerOilArchiving")
    public String triggerOilArchiving(@RequestBody BluetoothOilStatTaskMsg oilStatTaskMsg) {
        bluetoothOilVolumeStatFilingJobHandler.bluetoothOilVolumeStatTaskHandler(oilStatTaskMsg);
        LogUtil.info("===油量统计归档手动触发===");
        return "success";
    }

    @ApiOperation("油量统计归档手动触发-单设备")
    @PostMapping("/singleTriggerOil")
    public String singleTriggerOil(@RequestBody BluetoothOilStatTaskMsg oilStatTaskMsg) {
        CarDto byImei = carService.getByImei(oilStatTaskMsg.getImei());
        if (Objects.isNull(byImei)) {
            return "车辆不存在";
        }
        List<CarBluetoothDTO> carImeiDtos = remoteCarBluetoothService.getEnableBluetoothListByCarIdAndBizTypes(byImei.getCarId(),
                Arrays.asList(BluetoothBizType.AUXILIARY_FUEL_TANK.getType(), BluetoothBizType.MAIN_FUEL_TANK.getType()));
        Map<String, List<BluetoothOilStatTaskMsg.FuelTankInfo>> resultMap = carImeiDtos.stream()
                .collect(Collectors.groupingBy(CarBluetoothDTO::getImei,
                        Collectors.mapping(
                                dto -> {
                                    BluetoothOilStatTaskMsg.FuelTankInfo info = new BluetoothOilStatTaskMsg.FuelTankInfo();
                                    info.setBizType(dto.getBizType());
                                    info.setMac(dto.getMac());
                                    return info;
                                },
                                Collectors.toList()
                        )));

        resultMap.forEach((imei, fuelTankInfo) -> {
            oilStatTaskMsg.setImei(imei);
            oilStatTaskMsg.setFuelTankInfos(fuelTankInfo);
        });
        bluetoothOilVolumeStatFilingJobHandler.sendBluetoothOilStatTask(oilStatTaskMsg);
        LogUtil.info("===油量统计归档手动触发===");
        return "success";
    }


    @ApiOperation("油量统计归档手动触发-定时任务触发器")
    @PostMapping("/timedTasksTrigger")
    public String timedTasksTrigger() {
        bluetoothOilVolumeStatFilingJobHandler.bluetoothOilVolumeStatTask();
        LogUtil.info("===油量统计归档手动触发===");
        return "success";
    }


}
