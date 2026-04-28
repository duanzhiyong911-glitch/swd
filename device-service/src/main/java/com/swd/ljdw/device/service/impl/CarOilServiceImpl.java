package com.swd.ljdw.device.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.PositionEumDef;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.BluetoothBizType;
import com.swd.ljdw.commons.enums.DataTransmissionType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.BluetoothEnableStatusDto;
import com.swd.ljdw.device.convertor.CarOilConvertor;
import com.swd.ljdw.device.entity.CarBluetooth;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.CarOilDto;
import com.swd.ljdw.device.entity.dto.OrderLogDto;
import com.swd.ljdw.device.entity.dto.req.CarOilBluetoothConfigReq;
import com.swd.ljdw.device.mapper.core.CarOilDao;
import com.swd.ljdw.device.service.CarBluetoothService;
import com.swd.ljdw.device.service.CarOilService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.CarUtilService;
import com.swd.ljdw.device.service.OrderLogService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.mq.MQProducer;
import com.swd.ljdw.device.util.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Slf4j
@Service("carOilService")
public class CarOilServiceImpl implements CarOilService {

    /**
     * 副油箱
     */
    private static final int AUXILIARY_FUEL_TANK = 1;

    @Autowired
    private CarOilDao carOilDao;
    @Autowired
    private RedisService redisService;
    @Autowired
    private CarUtilService carUtilService;
    @Autowired
    private CarBluetoothService carBluetoothService;
    @Autowired
    private OrderLogService orderLogService;
    @Autowired
    private CarService carService;
    @Autowired
    private MQProducer mqProducer;

    @Override
    public void insert(CarOilDto carOilDto) {
        carOilDao.insert(CarOilConvertor.INSTANCE.savePoFromDto(carOilDto));
    }

    @Override
    public CarOilDto getByCarId(Long carId) {
        return CarOilConvertor.INSTANCE.saveDtoFromPo(carOilDao.getByCarId(carId));
    }

    @Override
    public CarOilDto getCarOilByIdAndGrade(Long carId, Integer oilTankGrade) {
        Map<String, Object> params = new HashMap<>();
        params.put("carId", carId);
        params.put("oilTankGrade", oilTankGrade);
        List<CarOilDto> carOilDtos = CarOilConvertor.INSTANCE.saveDtoListFromPo(carOilDao.listCarOils(params));
        CarOilDto carOilDto = null;
        if (carOilDtos != null && carOilDtos.size() > 0) {
            carOilDto = carOilDtos.get(0);
        }
        return carOilDto;
    }

    @Override
    public List<CarOilDto> listCarOils(Long carId, Integer oilTankGrade) {
        Map<String, Object> params = new HashMap<>(2);
        params.put("carId", carId);
        params.put("oilTankGrade", oilTankGrade);
        List<CarOilDto> carOilDtoList = CarOilConvertor.INSTANCE.saveDtoListFromPo(carOilDao.listCarOils(params));
        if (carOilDtoList != null && carOilDtoList.size() > 0) {
            for (CarOilDto carOilDto : carOilDtoList) {
                if (carOilDto.getMaxResistance() == null || carOilDto.getMinResistance() == null ||
                        carOilDto.getOilAlarmCapacity() == null || carOilDto.getFullCapacity() == null) {
                    continue;
                }
                Integer maxResistance = carOilDto.getMaxResistance();
                Integer minResistance = carOilDto.getMinResistance();
                Integer oilAlarmCapacity = carOilDto.getOilAlarmCapacity();
                Integer fullCapacity = carOilDto.getFullCapacity();
                if (carOilDto.getEmptyRule() == 0) {
                    maxResistance = carOilDto.getMaxResistance();
                    minResistance = carOilDto.getMinResistance();
                }
                if (fullCapacity == 0) {
                    carOilDto.setConfigOilChange(0);
                } else {
                    Integer configOilChange = ((maxResistance - minResistance) * oilAlarmCapacity) / fullCapacity;
                    carOilDto.setConfigOilChange(configOilChange);
                }
            }
        }
        return carOilDtoList;
    }

    @Override
    public void update(CarOilDto carOilDto) {
        carOilDao.update(CarOilConvertor.INSTANCE.savePoFromDto(carOilDto));
    }

    @Override
    public void del(Long carId) {
        carOilDao.del(carId);
    }

    @Override
    public void deleteCarOil(Long carId, Integer oilTankGrade) {
        Map<String, Object> params = new HashMap<>(2);
        params.put("carId", carId);
        params.put("oilTankGrade", oilTankGrade);
        carOilDao.deleteCarOil(params);

        //同步到redis
        String imei = carUtilService.getImeiByCarId(carId);
        String grade = oilTankGrade.equals(0) ? "" : (oilTankGrade + "");
        redisService.del(RedisUtil.getTerHashId(imei), RedisConstant.REDIS_TER_OIL + grade);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void editSyn(CarOilDto carOilDto, Integer auxTankSwitch) {
        Long carId = carOilDto.getCarId();
        Integer oilTankGrade = carOilDto.getOilTankGrade();
        Integer maxResistance = carOilDto.getMaxResistance();
        Integer minResistance = carOilDto.getMinResistance();
        Integer fullCapacity = carOilDto.getFullCapacity();

        String imei = carUtilService.getImeiByCarId(carId);
        String terHashId = RedisUtil.getTerHashId(imei);
        String grade = oilTankGrade.equals(0) ? StringUtils.EMPTY : Objects.toString(oilTankGrade);

        if (oilTankGrade.equals(1) && PositionEumDef.EXT_AUXILIARY_TANK_SWITCH_OFF_VAL.equals(auxTankSwitch)) {
            // 设置车辆与副油箱的关联
            redisService.set(terHashId, RedisConstant.AUXILIARY_TANK_SWITCH, String.valueOf(auxTankSwitch));
            // 关闭副油箱蓝牙模块
            redisService.delToSet(RedisConstant.getDeviceEnableBluetoothKey(imei), BluetoothBizType.AUXILIARY_FUEL_TANK.getType().toString());
            log.debug("imei:{},修改开关状态为关闭，不修改副油箱配置", imei);
            return;
        }

        if (Objects.isNull(maxResistance) && Objects.isNull(minResistance) && Objects.isNull(fullCapacity)) {
            // 删除
            deleteCarOil(carId, oilTankGrade);
            disableDeviceBluetooth(carId, imei, oilTankGrade, carOilDto.getMac());
        } else if (Objects.isNull(maxResistance) || Objects.isNull(minResistance) || Objects.isNull(fullCapacity)) {
            throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
        } else {
            //查詢是否存在
            CarOilDto carOilDtoDb = getCarOilByIdAndGrade(carId, oilTankGrade);

            //更新數據庫
            if (carOilDtoDb == null) {
                insert(carOilDto);
            } else {
                update(carOilDto);
            }

            if (DataTransmissionType.isBluetooth(carOilDto.getDataTransmissionType())) {
                carBluetoothService.checkIfExist(carOilDto.getMac(), getBizTypeByOilTankGrade(oilTankGrade), carId);
                updateDeviceBluetooth(carId, imei, oilTankGrade, carOilDto.getMac(), true);
            } else {
                disableDeviceBluetooth(carId, imei, oilTankGrade, carOilDto.getMac());
            }

            redisService.set(terHashId, RedisConstant.REDIS_TER_OIL + grade, JSON.toJSONString(carOilDto));
        }
        // 更新副油箱开关
        if (oilTankGrade.equals(1)) {
            // 设置车辆与副油箱的关联
            redisService.set(terHashId, RedisConstant.AUXILIARY_TANK_SWITCH, String.valueOf(auxTankSwitch));
        }
    }

    @Override
    public void fillDeviceBluetoothInfo(CarDto car, List<CarOilDto> carOils) {
        List<CarBluetooth> carBluetoothList = carBluetoothService.listBluetoothByCarId(car.getCarId());
        // 主油箱蓝牙模块
        CarBluetooth mainFuelTank = carBluetoothList.stream().filter(v -> BluetoothBizType.MAIN_FUEL_TANK.getType().equals(v.getBizType())).findFirst().orElse(null);
        // 副油箱蓝牙模块
        CarBluetooth auxiliaryFuelTank = carBluetoothList.stream().filter(v -> BluetoothBizType.AUXILIARY_FUEL_TANK.getType().equals(v.getBizType())).findFirst().orElse(null);

        // 为空时需手动创建
        if (CollectionUtils.isEmpty(carOils)) {
            carOils.add(CarOilDto.builder().oilTankGrade(0).build());
            carOils.add(CarOilDto.builder().oilTankGrade(1).build());
        }
        carOils.forEach(v -> {
            if (Objects.equals(AUXILIARY_FUEL_TANK, v.getOilTankGrade()) && Objects.nonNull(auxiliaryFuelTank)) {
                setInfo(v, auxiliaryFuelTank, car, BluetoothBizType.AUXILIARY_FUEL_TANK, v.getOilTankGrade());
            } else if (!Objects.equals(AUXILIARY_FUEL_TANK, v.getOilTankGrade()) && Objects.nonNull(mainFuelTank)) {
                setInfo(v, mainFuelTank, car, BluetoothBizType.MAIN_FUEL_TANK, v.getOilTankGrade());
            } else {
                v.setDataTransmissionType(DataTransmissionType.WIRED.getType());
            }
        });
    }

    @Override
    public void editBluetooth(CarOilBluetoothConfigReq bluetoothConfigReq) {
        CarDto carDto = carService.getByCarId(bluetoothConfigReq.getCarId());
        boolean isOpen = false;
        if (Objects.equals(AUXILIARY_FUEL_TANK, bluetoothConfigReq.getOilTankGrade())) {
            // 副油箱蓝牙设备需判断副油箱开关是否开启
            String auxiliaryTankSwitch = redisService.get(RedisUtil.getTerHashId(carDto.getImei()), RedisConstant.AUXILIARY_TANK_SWITCH);
            if (StringUtils.equals(auxiliaryTankSwitch, PositionEumDef.EXT_AUXILIARY_TANK_SWITCH_ON_VAL.toString())) {
                isOpen = true;
            }
        } else {
            isOpen = true;
        }
        carBluetoothService.checkIfExist(bluetoothConfigReq.getMac(), getBizTypeByOilTankGrade(bluetoothConfigReq.getOilTankGrade()), bluetoothConfigReq.getCarId());
        updateDeviceBluetooth(carDto.getCarId(), carDto.getImei(), bluetoothConfigReq.getOilTankGrade(), bluetoothConfigReq.getMac(), isOpen);
        updateConfigurationCache(carDto, bluetoothConfigReq);
    }

    private void updateConfigurationCache(CarDto carDto, CarOilBluetoothConfigReq bluetoothConfigReq) {
        String oilTankGradeStr = Objects.equals(bluetoothConfigReq.getOilTankGrade(), AUXILIARY_FUEL_TANK) ? bluetoothConfigReq.getOilTankGrade().toString() : StringUtils.EMPTY;
        String carOilStr = redisService.get(RedisUtil.getTerHashId(carDto.getImei()), RedisConstant.REDIS_TER_OIL + oilTankGradeStr);
        CarOilDto carOilDto = new CarOilDto();
        if (StringUtils.isNotBlank(carOilStr)) {
            carOilDto = JSONObject.parseObject(carOilStr, CarOilDto.class);
        }
        carOilDto.setMac(bluetoothConfigReq.getMac());
        carOilDto.setDataTransmissionType(DataTransmissionType.BLUETOOTH.getType());
        carOilDto.setSerNO(bluetoothConfigReq.getSerNO());
        redisService.set(RedisUtil.getTerHashId(carDto.getImei()), RedisConstant.REDIS_TER_OIL + oilTankGradeStr, JSON.toJSONString(carOilDto));
    }

    private void setInfo(CarOilDto carOilDto, CarBluetooth carBluetooth, CarDto car, BluetoothBizType bizType, Integer oilTankGrade) {
        if (BooleanUtils.isTrue(carBluetooth.getEnable())) {
            carOilDto.setDataTransmissionType(DataTransmissionType.BLUETOOTH.getType());
        } else {
            carOilDto.setDataTransmissionType(DataTransmissionType.WIRED.getType());
        }
        carOilDto.setMac(carBluetooth.getMac());
        String lastPosStr = redisService.get(RedisConstant.getBluetoothTerKey(car.getImei()), RedisConstant.getRedisTerBluetoothLastPos(carBluetooth.getMac(), null));
        if (StringUtils.isBlank(lastPosStr)) {
            carOilDto.setIsLowPower(false);
        } else {
            PositionDto positionDto = JSONObject.parseObject(lastPosStr, PositionDto.class);
            String voltage = positionDto.getExDataMap().get("v");
            carOilDto.setIsLowPower(Double.compare(HeavyDutyServiceImpl.S5L_BLUETOOTH_LOW_POWER_THRESHOLD, Double.parseDouble(voltage)) > 0);
        }

        // 主油箱没有后缀，副油箱后缀是1
        String oilTankGradeStr = Objects.equals(oilTankGrade, AUXILIARY_FUEL_TANK) ? oilTankGrade.toString() : StringUtils.EMPTY;
        String carOilStr = redisService.get(RedisUtil.getTerHashId(car.getImei()), RedisConstant.REDIS_TER_OIL + oilTankGradeStr);
        CarOilDto carOil = JSONObject.parseObject(carOilStr, CarOilDto.class);
        if (Objects.nonNull(carOil)) {
            carOilDto.setSerNO(carOil.getSerNO());
            OrderLogDto orderLogDto = orderLogService.getBySerNO(carOil.getSerNO());
            if (Objects.nonNull(orderLogDto)) {
                carOilDto.setRemoteControlState(orderLogDto.getState());
            }
        }
    }

    private void updateDeviceBluetooth(Long carId, String imei, Integer oilTankGrade, String mac, boolean isOpen) {
        Integer bizType = getBizTypeByOilTankGrade(oilTankGrade).getType();
        carBluetoothService.enableByCarAndBizTypeAndMac(carId, imei, bizType, mac, isOpen);
        BluetoothEnableStatusDto bluetoothEnableStatusDto = new BluetoothEnableStatusDto(true, imei, bizType);
        mqProducer.sendUpdateBluetoothEnableStatusMsg(bluetoothEnableStatusDto);
    }

    private void disableDeviceBluetooth(Long carId, String imei, Integer oilTankGrade, String mac) {
        Integer bizType = getBizTypeByOilTankGrade(oilTankGrade).getType();
        carBluetoothService.disableByCarAndBizType(carId, imei, bizType, mac);
        BluetoothEnableStatusDto bluetoothEnableStatusDto = new BluetoothEnableStatusDto(false, imei, bizType);
        mqProducer.sendUpdateBluetoothEnableStatusMsg(bluetoothEnableStatusDto);
    }

    private BluetoothBizType getBizTypeByOilTankGrade(Integer oilTankGrade) {
        return Objects.equals(AUXILIARY_FUEL_TANK, oilTankGrade) ? BluetoothBizType.AUXILIARY_FUEL_TANK : BluetoothBizType.MAIN_FUEL_TANK;
    }


}