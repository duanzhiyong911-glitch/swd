package com.swd.ljdw.location.service.phone;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.StrUtil;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.location.constant.PhonePositionStatus;
import com.swd.ljdw.location.entity.po.PhonePosition;
import com.swd.ljdw.location.service.RedisService;
import com.swd.ljdw.location.service.PhonePositionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author yanzu
 * @description 持续静止
 * @create 2023-06-20 10:12
 **/
@Slf4j
@Component
public class KeepMotionless implements PositionBehaviour {

    @Autowired
    private PhonePositionService phonePositionService;

    @Autowired
    private RedisService redisService;

    @Override
    public void changeStatus(PhonePosition phonePosition, List<PhonePosition> list) {
        phonePosition.setStatus(PhonePositionStatus.MOTIONLESS);
        String ter = RedisConstant.getTerHashId(phonePosition.getImei());
        String stop = redisService.get(ter, RedisConstant.REDIS_TER_STOP);
        if (StrUtil.isBlank(stop)){
            //更新最后静止时间
            String now = String.valueOf(DateUtil.current());
            redisService.set(ter, RedisConstant.REDIS_TER_STOP,now);
        }
        phonePositionService.inputStatusChangeCache(phonePosition);
        log.info("设备 {} 静止中。。。。。。。。。。。。。",phonePosition.getImei());
    }
}
