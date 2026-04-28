package com.swd.ljdw.alarm.service.impl;

import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.service.LocationSceneDispatchService;
import com.swd.ljdw.alarm.service.MQProducer;
import com.swd.ljdw.alarm.util.RedisUtils;
import com.swd.ljdw.commons.constant.RedisConstant;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @author LSY
 * @since 2022/8/5
 */
@Service
public class LocationSceneDispatchServiceImpl implements LocationSceneDispatchService {
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private TwRmCacheService twRmCacheService;
    @Override
    public void dispatch(PositionDto position) {
        String imei = position.getImei();
        // 金域医疗场景 ,不使用了金域医疗
//        if (redisUtils.hasKey(RedisConstant.getKingmedSceneKey(imei))) {
//            mqProducer.sendKingmedAssetsLocation(position);
//        }
        // 浙江绿色惠联
        if (redisUtils.hasKey(RedisConstant.getHellogilSceneKey(imei))) {
            mqProducer.sendHellogilAssetsLocation(position);
        }
        // 艾信
        if (redisUtils.hasKey(RedisConstant.getAisimSceneKey(imei))) {
            mqProducer.sendAisimAssetsLocation(position);
        }
        // 台湾锐猛
        if (twRmCacheService.isTwRmImei(imei)){
            mqProducer.sendTwRmLocation(position);
        }

    }
}
