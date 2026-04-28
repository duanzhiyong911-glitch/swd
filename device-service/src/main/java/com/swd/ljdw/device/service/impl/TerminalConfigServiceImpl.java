package com.swd.ljdw.device.service.impl;

import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.req.TerminalConfigReqDto;
import com.swd.ljdw.device.entity.dto.res.TerminalConfigResDto;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.TerminalConfigService;
import com.swd.ljdw.device.util.RedisUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2023/6/13
 */
@Service
public class TerminalConfigServiceImpl implements TerminalConfigService {
    @Autowired
    private CarService carService;
    @Autowired
    private RedisService redisService;

    @Override
    public TerminalConfigResDto getTerminalConfig(Long carId) {
        CarDto car = carService.getByCarId(carId);
        if (Objects.isNull(car)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        String consumerSwitchSignal = redisService.get(RedisUtil.getTerHashId(car.getImei()), RedisConstant.CONSUME_SWITCH_SIGNAL);
        return new TerminalConfigResDto(consumerSwitchSignal);
    }

    @Override
    public void updateTerminalConfig(TerminalConfigReqDto terminalConfig) {
        Long carId = terminalConfig.getCarId();
        String consumeSwitchSignal = terminalConfig.getConsumeSwitchSignal();
        if (Objects.isNull(carId)) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        }
        CarDto car = carService.getByCarId(carId);
        if (Objects.isNull(car)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }
        String imei = car.getImei();
        // 开关设置为空，则更新缓存
        if (StringUtils.isBlank(consumeSwitchSignal)) {
            String redisConsumeSwitchSignal = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.CONSUME_SWITCH_SIGNAL);
            if (StringUtils.isNotBlank(redisConsumeSwitchSignal)) {
                redisService.del(RedisUtil.getTerHashId(imei), RedisConstant.CONSUME_SWITCH_SIGNAL);
            }
            return;
        }
        // 校验是否有相同开关键
        validSameExt(consumeSwitchSignal);

        if (!StringUtils.containsAny(consumeSwitchSignal,
                RedisConstant.CONSUME_SWITCH_SIGNAL_DOOR, RedisConstant.CONSUME_SWITCH_SIGNAL_AC)) {
            throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
        }

        redisService.set(RedisUtil.getTerHashId(imei), RedisConstant.CONSUME_SWITCH_SIGNAL, consumeSwitchSignal);
    }

    private void validSameExt(String consumeSwitchSignal) {
        if (StringUtils.isBlank(consumeSwitchSignal)) {
            return;
        }
        List<String> consumeSwitches = new ArrayList<>();
        String[] lines = consumeSwitchSignal.split(",");
        for (String line : lines) {
            String[] consumeSwitch = line.split(":");
            if (consumeSwitches.contains(consumeSwitch[1])) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
            consumeSwitches.add(consumeSwitch[1]);
        }
    }

}
