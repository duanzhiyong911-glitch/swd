package com.swd.ljdw.device.service.dealyAlarm.fegin;

import com.swd.ljdw.device.entity.dto.mid.CarAlarmSwitchDto;
import com.swd.ljdw.device.entity.pojo.vo.CarAlarmSwitchVo;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.dealyAlarm.DelayAlarmService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;

/**
 * @author xJh
 * @date 2025/7/14
 **/
@RestController
@RequestMapping("/delay/alarm")
@RequiredArgsConstructor
public class DelayAlarmController {

    private final DelayAlarmService delayAlarmService;

    private final CarService carService;


    //updateCarAlarmSwitchConfig
    @PostMapping("/updateCarAlarmSwitchConfig")
    public void updateCarAlarmSwitchConfig(@RequestBody CarAlarmSwitchDto config) {
        CarAlarmSwitchVo configVo = new CarAlarmSwitchVo();
        configVo.setSwitches(Collections.singletonList(config));
        configVo.setImeis(Collections.singletonList(carService.getImeiByCarId(config.getCarId())));
        delayAlarmService.updateCarAlarmSwitchConfig(configVo);
    }

}
