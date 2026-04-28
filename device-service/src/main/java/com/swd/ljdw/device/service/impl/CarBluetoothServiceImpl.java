package com.swd.ljdw.device.service.impl;

import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.GeneralConstant;
import com.swd.ljdw.commons.constant.MachineTypeID;
import com.swd.ljdw.commons.constant.PositionEumDef;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.BluetoothBizType;
import com.swd.ljdw.commons.enums.BluetoothStatusType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.BluetoothEnableStatusDto;
import com.swd.ljdw.device.entity.CarBluetooth;
import com.swd.ljdw.device.entity.CarBluetoothPairLog;
import com.swd.ljdw.device.entity.pojo.monitor.MonitorStatusVo;
import com.swd.ljdw.device.helper.DeviceBluetoothHelper;
import com.swd.ljdw.device.mapper.core.CarBluetoothMapper;
import com.swd.ljdw.device.mapper.core.CarBluetoothPairLogMapper;
import com.swd.ljdw.device.service.CarBluetoothService;
import com.swd.ljdw.device.service.RedisService;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author lrk
 * @date 2025/8/29
 */
@Service
public class CarBluetoothServiceImpl extends ServiceImpl<CarBluetoothMapper, CarBluetooth> implements CarBluetoothService {

    @Autowired
    private CarBluetoothMapper carBluetoothMapper;
    @Autowired
    private CarBluetoothPairLogMapper carBluetoothPairLogMapper;

    @Autowired
    private RedisService redisService;
    @Autowired
    private DeviceBluetoothHelper deviceBluetoothHelper;

    @Override
    public CarBluetooth getByCarIdAndBizType(Long carId, BluetoothBizType bizType) {
        if (Objects.isNull(carId) || Objects.isNull(bizType)) {
            return null;
        }
        QueryWrapper<CarBluetooth> wrapper = new QueryWrapper<>();
        wrapper.eq("car_id", carId);
        wrapper.eq("biz_type", bizType.getType());
        return carBluetoothMapper.selectOne(wrapper);
    }

    @Override
    public CarBluetooth getByImeiAndBizType(String imei, BluetoothBizType bizType) {
        if (StringUtils.isBlank(imei) || Objects.isNull(bizType)) {
            return null;
        }
        QueryWrapper<CarBluetooth> wrapper = new QueryWrapper<>();
        wrapper.eq("imei", imei);
        wrapper.eq("biz_type", bizType.getType());
        return carBluetoothMapper.selectOne(wrapper);
    }

    @Override
    public void disableByCarAndBizType(Long carId, String imei, Integer bizType, String mac) {
        carBluetoothMapper.disableByCarIdAndBizType(carId, bizType, BluetoothBizType.needWipeMac(bizType));
        carBluetoothPairLogMapper.insert(CarBluetoothPairLog.buildUnPairLog(carId, imei, bizType, mac));
        deviceBluetoothHelper.updateEnableCache(new BluetoothEnableStatusDto(false, imei, bizType));

        String bluetoothTerHashKey = RedisConstant.getBluetoothTerKey(imei);
        redisService.del(bluetoothTerHashKey, RedisConstant.getRedisTerBluetoothStatus(BluetoothBizType.getByType(bizType)));
        List<CarBluetooth> carBluetoothList = listEnableBluetooth(carId);
        // 从mysql查出来再更新缓存
        redisService.set(bluetoothTerHashKey, RedisConstant.REDIS_TER_BLUETOOTH_MODULE,
                JSONUtil.toJsonStr(buildModuleMap(carBluetoothList)));
    }

    @Override
    public void enableByCarAndBizTypeAndMac(Long carId, String imei, Integer type, String mac, String serNo, String name) {
        enableByCarAndBizTypeAndMac(carId, imei, type, mac, true, serNo, name);
    }

    @Override
    public void enableByCarAndBizTypeAndMac(Long carId, String imei, Integer type, String mac, Boolean isOpen) {
        enableByCarAndBizTypeAndMac(carId, imei, type, mac, isOpen, StringUtils.EMPTY, StringUtils.EMPTY);
    }

    @Override
    public List<CarBluetooth> listEnableBluetooth(Long carId) {
        QueryWrapper<CarBluetooth> wrapper = new QueryWrapper<>();
        wrapper.eq("car_id", carId);
        wrapper.eq("enable", true);
        return carBluetoothMapper.selectList(wrapper);
    }

    @Override
    public List<CarBluetooth> listAllEnableBluetooth() {
        QueryWrapper<CarBluetooth> wrapper = new QueryWrapper<>();
        wrapper.eq("enable", true);
        return carBluetoothMapper.selectList(wrapper);
    }

    @Override
    public List<CarBluetooth> listBluetoothByCarId(Long carId) {
        QueryWrapper<CarBluetooth> wrapper = new QueryWrapper<>();
        wrapper.eq("car_id", carId);
        return carBluetoothMapper.selectList(wrapper);
    }

    @Override
    public boolean isEnable(String imei, BluetoothBizType bizType) {
        return deviceBluetoothHelper.isEnable(imei, bizType);
    }

    @Override
    public Long getEnableBluetoothCountByBizType(List<Integer> bizTypes) {
        LambdaQueryWrapper<CarBluetooth> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CarBluetooth::getEnable, true)
                .in(CarBluetooth::getBizType, bizTypes);
        return carBluetoothMapper.selectCount(queryWrapper);
    }

    @Override
    public List<CarBluetooth> getOilBluetoothListByPage(Map<String, Object> page) {
        return carBluetoothMapper.getOilBluetoothListByPage(page);
    }

    @Override
    public List<CarBluetooth> getEnableBluetoothListByCarIdAndBizTypes(Long carId, List<Integer> types) {
        LambdaQueryWrapper<CarBluetooth> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CarBluetooth::getEnable, true)
                .eq(CarBluetooth::getCarId, carId)
                .in(CarBluetooth::getBizType, types);
        return carBluetoothMapper.selectList(queryWrapper);
    }

    @Override
    public List<CarBluetooth> getEnableBluetoothListByCarId(Long carId) {
        LambdaQueryWrapper<CarBluetooth> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CarBluetooth::getEnable, true).eq(CarBluetooth::getCarId, carId);
        return carBluetoothMapper.selectList(queryWrapper);
    }

    @Override
    public String handleBluetoothInfo(MonitorStatusVo statusVo, String exData, int machineType, String imei) {
        if (!MachineTypeID.BLUETOOTH_MACHINE_TYPE.contains(machineType)) {
            return exData;
        }
        Map<String, Object> sourceMap = parseStringToMap(exData);
        handleHeavyDuty(sourceMap, imei);
        handleMainFuelTank(sourceMap, imei, statusVo);
        handleAuxiliaryFuelTank(sourceMap, imei);
        handleDoorContact(imei, BluetoothBizType.DOOR_CONTACT_1, PositionEumDef.DOOR_CONTACT_1_STATE, PositionEumDef.DOOR_CONTACT_1_NAME, sourceMap);
        handleDoorContact(imei, BluetoothBizType.DOOR_CONTACT_2, PositionEumDef.DOOR_CONTACT_2_STATE, PositionEumDef.DOOR_CONTACT_2_NAME, sourceMap);
        return parseMapToString(sourceMap);
    }

    @Override
    public void checkIfExist(String mac, BluetoothBizType bizType, Long carId) {
        if (StringUtils.isBlank(mac)) {
            return;
        }
        QueryWrapper<CarBluetooth> wrapper = new QueryWrapper<>();
        wrapper.eq("mac", mac);
        // 判断是否存在
        boolean exists = carBluetoothMapper.exists(wrapper);
        if (!exists) {
            return;
        }
        wrapper.eq("biz_type", bizType.getType());
        wrapper.eq("car_id", carId);
        // 判断是否是自身
        boolean myself = carBluetoothMapper.exists(wrapper);
        if (!myself) {
            throw new BaseException(DetailedErrorType.MAC_ALREADY_EXISTS);
        }
    }

    @Override
    public void deleteByCarIds(List<Long> carIds) {
        QueryWrapper<CarBluetooth> wrapper = new QueryWrapper<>();
        wrapper.in("car_id", carIds);
        List<CarBluetooth> carBluetooths = carBluetoothMapper.selectList(wrapper);
        if (CollectionUtils.isEmpty(carBluetooths)) {
            return;
        }
        carBluetoothMapper.delete(wrapper);
        carBluetooths.forEach(v -> carBluetoothPairLogMapper.insert(CarBluetoothPairLog.buildUnPairLog(v.getCarId(), v.getImei(), v.getBizType(), v.getMac())));
        String[] keys = carBluetooths.stream().map(v -> RedisConstant.getBluetoothTerKey(v.getImei())).toArray(String[]::new);
        redisService.delPipeline(keys);
    }

    @Override
    public String getEnableMacByBizType(String imei, BluetoothBizType bizType) {
        String moduleStr = redisService.get(RedisConstant.getBluetoothTerKey(imei), RedisConstant.REDIS_TER_BLUETOOTH_MODULE);
        if (StringUtils.isBlank(moduleStr)) {
            return null;
        }
        Map<String, Integer> moduleMap = JSONUtil.toBean(moduleStr, HashMap.class);
        Map<Integer, String> reverseModuleMap = moduleMap.entrySet().stream()
                .collect(Collectors.toMap(Map.Entry::getValue, Map.Entry::getKey, (a, b) -> a));
        return reverseModuleMap.get(bizType.getType());
    }

    private void enableByCarAndBizTypeAndMac(Long carId, String imei, Integer type, String mac, Boolean isOpen, String serNo, String name) {
        carBluetoothMapper.saveOrUpdateByCarIdAndBizTypeAndMac(carId, type, imei, mac, isOpen, serNo, name);
        carBluetoothPairLogMapper.insert(CarBluetoothPairLog.buildPairLog(carId, imei, type, mac));
        deviceBluetoothHelper.updateEnableCache(new BluetoothEnableStatusDto(true, imei, type));
        redisService.set(RedisConstant.getBluetoothTerKey(imei),
                RedisConstant.getRedisTerBluetoothStatus(BluetoothBizType.getByType(type)),
                BluetoothStatusType.MATCHING.getType().toString());
        // 从mysql查出来再更新缓存
        List<CarBluetooth> carBluetoothList = listEnableBluetooth(carId);
        redisService.set(RedisConstant.getBluetoothTerKey(imei), RedisConstant.REDIS_TER_BLUETOOTH_MODULE,
                JSONUtil.toJsonStr(buildModuleMap(carBluetoothList)));
    }

    private void handleDoorContact(String imei, BluetoothBizType doorContact, String doorContactState, String doorContactName, Map<String, Object> sourceMap) {
        if (!isEnable(imei, doorContact)) {
            return;
        }
        String mac = getEnableMacByBizType(imei, doorContact);
        if (StringUtils.isBlank(mac)) {
            return;
        }
        String lastPosStr = redisService.get(RedisConstant.getBluetoothTerKey(imei),
                RedisConstant.getRedisTerBluetoothLastPos(mac, doorContact.getType().toString()));
        if (StringUtils.isBlank(lastPosStr)) {
            return;
        }
        PositionDto position = JSONObject.parseObject(lastPosStr, PositionDto.class);
        if (position.getExDataMap().containsKey(doorContactState)) {
            sourceMap.put(doorContactState, position.getExDataMap().get(doorContactState));
            sourceMap.put(doorContactName, getByImeiAndBizType(imei, doorContact).getName());
        }
    }

    private String parseMapToString(Map<String, Object> sourceMap) {
        if (MapUtils.isEmpty(sourceMap)) {
            return StringUtils.EMPTY;
        }
        return sourceMap.entrySet().stream()
                .map(entry -> entry.getKey() + "=" + entry.getValue())
                .collect(Collectors.joining(";"));
    }

    private void handleAuxiliaryFuelTank(Map<String, Object> sourceMap, String imei) {
        if (!isEnable(imei, BluetoothBizType.AUXILIARY_FUEL_TANK)) {
            return;
        }
        String mac = getEnableMacByBizType(imei, BluetoothBizType.AUXILIARY_FUEL_TANK);
        if (StringUtils.isBlank(mac)) {
            return;
        }
        String lastPosStr = redisService.get(RedisConstant.getBluetoothTerKey(imei), RedisConstant.getRedisTerBluetoothLastPos(mac, null));
        if (StringUtils.isBlank(lastPosStr)) {
            return;
        }
        PositionDto position = JSONObject.parseObject(lastPosStr, PositionDto.class);
        if (position.getExDataMap().containsKey("ov1")) {
            sourceMap.put("ov1", position.getExDataMap().get("ov1"));
        }
        if (position.getExDataMap().containsKey("ob1")) {
            sourceMap.put("ob1", position.getExDataMap().get("ob1"));
        }
        if (position.getExDataMap().containsKey("resex")) {
            sourceMap.put("resex", position.getExDataMap().get("resex"));
        }
    }

    private void handleMainFuelTank(Map<String, Object> sourceMap, String imei, MonitorStatusVo statusVo) {
        if (!isEnable(imei, BluetoothBizType.MAIN_FUEL_TANK)) {
            return;
        }
        String mac = getEnableMacByBizType(imei, BluetoothBizType.MAIN_FUEL_TANK);
        if (StringUtils.isBlank(mac)) {
            return;
        }
        String lastPosStr = redisService.get(RedisConstant.getBluetoothTerKey(imei), RedisConstant.getRedisTerBluetoothLastPos(mac, null));
        if (StringUtils.isBlank(lastPosStr)) {
            return;
        }
        PositionDto position = JSONObject.parseObject(lastPosStr, PositionDto.class);
        if (position.getExDataMap().containsKey("ov")) {
            sourceMap.put("ov", position.getExDataMap().get("ov"));
        }
        if (position.getExDataMap().containsKey("ob")) {
            sourceMap.put("ob", position.getExDataMap().get("ob"));
        }
        if (position.getExDataMap().containsKey("res")) {
            sourceMap.put("res", position.getExDataMap().get("res"));
        }
        statusVo.setPointTime(Long.valueOf(position.getPointDt()));
    }

    private void handleHeavyDuty(Map<String, Object> sourceMap, String imei) {
        if (!isEnable(imei, BluetoothBizType.HEAVY_DUTY)) {
            return;
        }
        String mac = getEnableMacByBizType(imei, BluetoothBizType.HEAVY_DUTY);
        if (StringUtils.isBlank(mac)) {
            return;
        }
        String lastPosStr = redisService.get(RedisConstant.getBluetoothTerKey(imei), RedisConstant.getRedisTerBluetoothLastPos(mac, null));
        if (StringUtils.isBlank(lastPosStr)) {
            return;
        }
        PositionDto position = JSONObject.parseObject(lastPosStr, PositionDto.class);
        if (position.getExDataMap().containsKey(GeneralConstant.HEAVY_DUTY_VALUE)) {
            sourceMap.put(GeneralConstant.HEAVY_DUTY_VALUE, position.getExDataMap().get(GeneralConstant.HEAVY_DUTY_VALUE));
        }
        if (position.getExDataMap().containsKey(GeneralConstant.HEAVY_DUTY_VOLTAGE)) {
            sourceMap.put(GeneralConstant.HEAVY_DUTY_VOLTAGE, position.getExDataMap().get(GeneralConstant.HEAVY_DUTY_VOLTAGE));
        }
    }

    private Map<String, Object> parseStringToMap(String exData) {
        if (StringUtils.isBlank(exData)) {
            return Collections.emptyMap();
        }

        Map<String, Object> map = new HashMap<>();
        String[] pairs = exData.split(";");
        for (String pair : pairs) {
            String[] keyAndValue = pair.split("=");
            if (keyAndValue.length == 2) {
                map.put(keyAndValue[0], keyAndValue[1]);
            }
        }
        return map;
    }

    private Map<String, Integer> buildModuleMap(List<CarBluetooth> carBluetooths) {
        if (CollectionUtils.isEmpty(carBluetooths)) {
            return Collections.emptyMap();
        }
        return carBluetooths.stream().collect(Collectors.toMap(CarBluetooth::getMac, CarBluetooth::getBizType, (a, b) -> a));
    }
}
