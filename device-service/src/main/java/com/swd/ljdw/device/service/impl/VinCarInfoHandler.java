package com.swd.ljdw.device.service.impl;

import com.alibaba.fastjson.JSON;
import com.swd.ljdw.commons.constant.CarInfoConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.device.entity.pojo.CarInfoChangeMsg;
import com.swd.ljdw.device.service.CarInfoHandler;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.mq.MQProducer;
import io.netty.buffer.ByteBuf;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;

/**
 * @author LSY
 * @since 2023/2/2
 */
@Slf4j
@Component
public class VinCarInfoHandler implements CarInfoHandler {
    @Autowired
    private RedisService redisService;
    @Autowired
    private MQProducer mqProducer;

    private static final String VIN_PLACEHOLDER = new String(new byte[]{
            0x00, 0x00, 0x00, 0x00, 0x00,
            0x00, 0x00, 0x00, 0x00, 0x00,
            0x00, 0x00, 0x00, 0x00, 0x00,
            0x00, 0x00});
    private static final String VIN_PLACEHOLDER_20 = new String(new byte[]{
            0x20, 0x20, 0x20, 0x20, 0x20,
            0x20, 0x20, 0x20, 0x20, 0x20,
            0x20, 0x20, 0x20, 0x20, 0x20,
            0x20, 0x20});
    
    private static final String VIN_PLACEHOLDER_FF = "�����������������";
    
    private static final List<String> VIN_PLACEHOLDER_LIST = Arrays.asList(
            VIN_PLACEHOLDER,
            VIN_PLACEHOLDER_20,
            VIN_PLACEHOLDER_FF
    );
    
    private static final String INVALID_VALUE = "";

    @Override
    public String handleInfo() {
        return CarInfoConstant.VIN;
    }

    @Override
    public void handle(String imei, String vin, LocalDateTime changeTime) {
        String terKey = RedisConstant.TERMINAL_IMEI_HEAD + imei;
        Map<String, String> map = redisService.hmget(terKey, Arrays.asList(RedisConstant.REDIS_TER_VIN, RedisConstant.REDIS_TER_VIN_CHANGE_TIME, RedisConstant.PLUGGED_STATUS));
        String oldVin = map.get(RedisConstant.REDIS_TER_VIN);
        String oldChangeTime = map.get(RedisConstant.REDIS_TER_VIN_CHANGE_TIME);
        String pluggedStatus = map.get(RedisConstant.PLUGGED_STATUS);
        if (StringUtils.isNotBlank(oldChangeTime)
                && LocalDateTime.parse(oldChangeTime, DateTimeUtil.FULL_DATE_TIME_FORMATTER).isAfter(changeTime)) {
            log.warn("{}丢弃补传车辆信息", imei);
            return;
        }

        oldVin = transferOldVin(oldVin);
        vin = transferVin(vin);

        if (Objects.equals(pluggedStatus, RedisConstant.PLUGGED_STATUS_UNPLUGGED)
                && Objects.equals(vin, INVALID_VALUE)) {
            log.info("{}拔出状态过滤无效vin码", imei);
            return;
        }

        String changeTimeStr = changeTime.format(DateTimeUtil.FULL_DATE_TIME_FORMATTER);
        if (Objects.isNull(vin)) {
            redisService.del(terKey, RedisConstant.REDIS_TER_VIN);
            redisService.set(terKey, RedisConstant.REDIS_TER_VIN_CHANGE_TIME, changeTimeStr);
        } else {
            Map<String, String> keyValues = new HashMap<>(2);
            keyValues.put(RedisConstant.REDIS_TER_VIN, vin);
            keyValues.put(RedisConstant.REDIS_TER_VIN_CHANGE_TIME, changeTimeStr);
            redisService.setAll(terKey, keyValues);
        }
        log.info("{}车辆信息变更，原VIN:{}, 新VIN{}", imei, oldVin, vin);
        if (!Objects.equals(oldVin, vin)) {
            CarInfoChangeMsg carInfoChangeMsg = new CarInfoChangeMsg(imei, CarInfoConstant.VIN, oldVin, vin, changeTime);
            mqProducer.sendOpenSourceCarInfo(JSON.toJSONString(carInfoChangeMsg));
        }
    }

    /** 兼容旧数据，redis不存在VIN_PLACEHOLDER后可以删除此方法调用 */
    private String transferOldVin(String oldVin) {
        if (Objects.equals(oldVin, VIN_PLACEHOLDER)) {
            return INVALID_VALUE;
        }
        return oldVin;
    }

    private String transferVin(String vin) {
        if (Objects.isNull(vin)) {
            return null;
        }
        if (VIN_PLACEHOLDER_LIST.contains(vin)) {
            return INVALID_VALUE;
        } else if (StringUtils.isBlank(vin)) {
            return null;
        }
        return vin;
    }
}
