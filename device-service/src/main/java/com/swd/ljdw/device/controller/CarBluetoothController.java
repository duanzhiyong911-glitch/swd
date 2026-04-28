package com.swd.ljdw.device.controller;

import com.swd.ljdw.api.feign.device.RemoteCarBluetoothService;
import com.swd.ljdw.api.pojo.location.api.CarBluetoothDTO;
import com.swd.ljdw.commons.enums.BluetoothBizType;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.CarBluetooth;
import com.swd.ljdw.device.service.CarBluetoothService;
import com.swd.ljdw.device.util.BeanUtil;
import io.swagger.annotations.Api;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * @author LSY
 * @since 2024/3/26
 */
@Api(tags = "车辆分配")
@RestController
@RequestMapping(RemoteCarBluetoothService.PATH)
public class CarBluetoothController extends AbstractController implements RemoteCarBluetoothService {

    @Autowired
    private CarBluetoothService carBluetoothService;


    @Override
    @GetMapping("/getByCarId")
    public JsonResult<List<CarBluetoothDTO>> getByCarId(Long carId) {
        List<CarBluetooth> carBluetooths = carBluetoothService.listEnableBluetooth(carId);
        List<CarBluetoothDTO> carBluetoothDTOS = new ArrayList<>();
        BeanUtils.copyProperties(carBluetooths, carBluetoothDTOS);
        return JsonResponseUtil.succ(carBluetoothDTOS);
    }

    @GetMapping("/getEnableOilBluetoothCount")
    @Override
    public Long getEnableOilBluetoothCount() {
        Long count = carBluetoothService.getEnableBluetoothCountByBizType(Arrays.asList(BluetoothBizType.MAIN_FUEL_TANK.getType()
                , BluetoothBizType.AUXILIARY_FUEL_TANK.getType()));
        return count;
    }

    @Override
    @GetMapping("/getOilBluetoothListByPage")
    public List<CarBluetoothDTO> getOilBluetoothListByPage(Map<String, Object> page) {
        List<CarBluetooth> res = carBluetoothService.getOilBluetoothListByPage(page);
        return BeanUtil.copyToList(res, CarBluetoothDTO.class);
    }

    @Override
    @GetMapping("/getEnableBluetoothListByCarIdAndBizTypes")
    public List<CarBluetoothDTO> getEnableBluetoothListByCarIdAndBizTypes(@RequestParam("carId") Long carId,
                                                                          @RequestParam("types") List<Integer> types) {
        List<CarBluetooth> res = carBluetoothService.getEnableBluetoothListByCarIdAndBizTypes(carId, types);
        return BeanUtil.copyToList(res, CarBluetoothDTO.class);
    }

    @Override
    public boolean isEnable(String imei, BluetoothBizType type) {
        return carBluetoothService.isEnable(imei, type);
    }

    @Override
    public String getMacByBizType(String imei, BluetoothBizType type) {
        return carBluetoothService.getEnableMacByBizType(imei, type);
    }

    @Override
    @GetMapping("/listAllEnableBluetooth")
    public List<CarBluetoothDTO> listAllEnableBluetooth() {
        return BeanUtil.copyToList(carBluetoothService.listAllEnableBluetooth(), CarBluetoothDTO.class);
    }

    @Override
    @GetMapping("/getNameByCarIdAndBizType")
    public String getNameByCarIdAndBizType(@RequestParam("carId") Long carId, @RequestParam("type") BluetoothBizType type) {
        CarBluetooth carBluetooth = carBluetoothService.getByCarIdAndBizType(carId, type);
        return Objects.nonNull(carBluetooth) ? carBluetooth.getName() : null;
    }
}
