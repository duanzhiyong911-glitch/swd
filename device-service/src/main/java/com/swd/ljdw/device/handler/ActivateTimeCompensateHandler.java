package com.swd.ljdw.device.handler;


import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.po.Car;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.RedisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.Lists;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class ActivateTimeCompensateHandler {

    private final CarService carService;
    private final RedisService redisService;

    public void activeTimeCompensate() {

        List<CarDto> runningAndNotActivatedDevices = carService.getRunningAndNotActivatedDevices();
        if (CollectionUtils.isEmpty(runningAndNotActivatedDevices)) {
            log.info("激活补偿任务执行完成,无需要补偿激活时间的活动设备");
            return;
        }
        List<String> imeis = runningAndNotActivatedDevices.stream().map(CarDto::getImei).collect(Collectors.toList());
        List<String> keys = Lists.newArrayList();
        List<String> fields = Lists.newArrayList();
        fields.add(RedisConstant.REDIS_TER_ACTIVE_TIME_OLD);
        fields.add(RedisConstant.REDIS_TER_ACTIVE_TIME);
        imeis.stream().forEach(imei -> keys.add(RedisConstant.TERMINAL_IMEI_HEAD + imei));
        Map<String, Map<String, String>> terImeiMap = redisService.getByHashIdsSlave(keys, fields);


        Map<String, Map<String, String>> hsetBatchMap = new HashMap<>();


        List<Car> cars = new ArrayList<>();
        Set<String> updateImeis = new HashSet<>();
        for (CarDto carDto : runningAndNotActivatedDevices) {
            String createTime = carDto.getCreateTime();
            String imei = carDto.getImei();
            Car car = new Car();
            car.setCarId(carDto.getCarId());
            car.setActiveTime(createTime);
            cars.add(car);

            String activeTime = "";
            Map<String, String> stringStringMap = terImeiMap.get(RedisConstant.getTerHashId(imei));
            if (!CollectionUtils.isEmpty(stringStringMap)) {
                String oldActiveTime = stringStringMap.get(RedisConstant.REDIS_TER_ACTIVE_TIME_OLD);
                if (!StringUtils.isEmpty(oldActiveTime)) {
                    activeTime = oldActiveTime;
                }
                String newActiveTime = stringStringMap.get(RedisConstant.REDIS_TER_ACTIVE_TIME);
                if (!StringUtils.isEmpty(newActiveTime)) {
                    activeTime = newActiveTime;
                }
            }

            if (StringUtils.isEmpty(activeTime)) {
                HashMap<String, String> map = new HashMap<>();
                map.put(RedisConstant.REDIS_TER_ACTIVE_TIME, createTime);
                hsetBatchMap.put(RedisConstant.getTerHashId(carDto.getImei()), map);
            }

            updateImeis.add(imei);
        }
        if (!CollectionUtils.isEmpty(cars)) {
            carService.updateBatchById(cars);
        }
        if (!CollectionUtils.isEmpty(hsetBatchMap)) {
            redisService.hsetBatch(hsetBatchMap);
        }

        if (!CollectionUtils.isEmpty(updateImeis)) {
            log.info("激活补偿任务执行完成,更新设备激活时间成功,imeis:{}", JSONObject.toJSONString(updateImeis));
        }
    }

    /**
     * 所有设备激活时间 缓存 补偿
     */
    public void allDevicesActiveTimeCompensate() {
        Long carId = null;
        List<CarDto> activeCars = carService.getActiveCars(carId, 1000);

        List<String> imeis = activeCars.stream().map(CarDto::getImei).collect(Collectors.toList());
        List<String> keys = Lists.newArrayList();
        List<String> fields = Lists.newArrayList();
        fields.add(RedisConstant.REDIS_TER_ACTIVE_TIME_OLD);
        fields.add(RedisConstant.REDIS_TER_ACTIVE_TIME);
        imeis.stream().forEach(imei -> keys.add(RedisConstant.getTerHashId(imei)));
        Map<String, Map<String, String>> terImeiMap = redisService.getByHashIdsSlave(keys, fields);


        while (!CollectionUtils.isEmpty(activeCars)) {
            Map<String, Map<String, String>> hsetBatchMap = new HashMap<>();

            for (int i = 0; i < activeCars.size(); i++) {
                CarDto carDto = activeCars.get(i);
                String imei = carDto.getImei();
                String createTime = carDto.getCreateTime();

                String activeTime = "";
                Map<String, String> stringStringMap = terImeiMap.get(RedisConstant.getTerHashId(imei));
                if (!CollectionUtils.isEmpty(stringStringMap)) {
                    String oldActiveTime = stringStringMap.get(RedisConstant.REDIS_TER_ACTIVE_TIME_OLD);
                    if (!StringUtils.isEmpty(oldActiveTime)) {
                        activeTime = oldActiveTime;
                    }
                    String newActiveTime = stringStringMap.get(RedisConstant.REDIS_TER_ACTIVE_TIME);
                    if (!StringUtils.isEmpty(newActiveTime)) {
                        activeTime = newActiveTime;
                    }
                }

                if (StringUtils.isEmpty(activeTime)) {
                    HashMap<String, String> map = new HashMap<>();
                    map.put(RedisConstant.REDIS_TER_ACTIVE_TIME, createTime);
                    hsetBatchMap.put(RedisConstant.getTerHashId(carDto.getImei()), map);
                }

                if (i == activeCars.size() - 1) {
                    carId = carDto.getCarId();
                    if (!CollectionUtils.isEmpty(hsetBatchMap)) {
                        redisService.hsetBatch(hsetBatchMap);
                    }
                    hsetBatchMap = new HashMap<>();
                }
            }
            activeCars = carService.getActiveCars(carId, 1000);
        }
    }

}
