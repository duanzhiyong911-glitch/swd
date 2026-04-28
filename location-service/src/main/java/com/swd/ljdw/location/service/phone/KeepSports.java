package com.swd.ljdw.location.service.phone;

import com.swd.ljdw.location.constant.PhonePositionStatus;
import com.swd.ljdw.location.entity.po.PhonePosition;
import com.swd.ljdw.location.service.PhonePositionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author yanzu
 * @description 持续运动
 * @create 2023-06-20 10:12
 **/
@Slf4j
@Component
public class KeepSports implements PositionBehaviour {

    @Autowired
    private PhonePositionService phonePositionService;

    @Override
    public void changeStatus(PhonePosition phonePosition, List<PhonePosition> list) {
        phonePosition.setStatus(PhonePositionStatus.SPORTS);
        phonePositionService.inputStatusChangeCache(phonePosition);
        log.info("设备 {} 运动中。。。。。。。。。。。。。",phonePosition.getImei());
    }
}
