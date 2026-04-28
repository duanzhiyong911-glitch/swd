package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.location.api.CarBluetoothDTO;
import com.swd.ljdw.commons.enums.BluetoothBizType;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteCarBluetoothService.PATH)
public interface RemoteCarBluetoothService {

    String PATH = "/carBluetooth";

    @GetMapping("/getByCarId")
    JsonResult<List<CarBluetoothDTO>> getByCarId(Long carId);

    @GetMapping("/getEnableOilBluetoothCount")
    Long getEnableOilBluetoothCount();

    @GetMapping("/getOilBluetoothListByPage")
    List<CarBluetoothDTO> getOilBluetoothListByPage(@RequestBody Map<String, Object> page);

    @GetMapping("/getEnableBluetoothListByCarIdAndBizTypes")
    List<CarBluetoothDTO> getEnableBluetoothListByCarIdAndBizTypes(@RequestParam("carId") Long carId,@RequestParam("types") List<Integer> types);

    @Deprecated
    @GetMapping("/isEnable")
    boolean isEnable(@RequestParam("imei") String imei, @RequestParam("type") BluetoothBizType type);

    @GetMapping("/getMacByBizType")
    String getMacByBizType(@RequestParam("imei") String imei, @RequestParam("type")  BluetoothBizType type);

    @GetMapping("/listAllEnableBluetooth")
    List<CarBluetoothDTO> listAllEnableBluetooth();

    @GetMapping("/getNameByCarIdAndBizType")
    String getNameByCarIdAndBizType(@RequestParam("carId") Long carId, @RequestParam("type") BluetoothBizType type);

}
