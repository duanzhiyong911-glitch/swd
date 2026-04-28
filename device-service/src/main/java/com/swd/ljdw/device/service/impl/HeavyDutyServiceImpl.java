package com.swd.ljdw.device.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.api.feign.location.RemotePositionService;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.CarAlarmSwitchConstant;
import com.swd.ljdw.commons.constant.GeneralConstant;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.MileageConstant;
import com.swd.ljdw.commons.constant.PlatformConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.enums.BluetoothBizType;
import com.swd.ljdw.commons.enums.DataTransmissionType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.BluetoothEnableStatusDto;
import com.swd.ljdw.commons.pojo.SpeedConvertDTO;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.ExportExcelUtils;
import com.swd.ljdw.commons.util.RedisUtil;
import com.swd.ljdw.device.entity.CarBluetooth;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.OrderLogDto;
import com.swd.ljdw.device.entity.dto.mid.CarAlarmSwitchDto;
import com.swd.ljdw.device.entity.heavyDuty.HeavyDutyBluetoothConfigReq;
import com.swd.ljdw.device.entity.heavyDuty.HeavyDutyConfigReq;
import com.swd.ljdw.device.entity.heavyDuty.HeavyDutyConfigVO;
import com.swd.ljdw.device.entity.heavyDuty.HeavyDutyPageReq;
import com.swd.ljdw.device.entity.heavyDuty.HeavyDutyPageVO;
import com.swd.ljdw.device.entity.heavyDuty.LatestVoltageVO;
import com.swd.ljdw.device.feign.CarAlarmSwitchService;
import com.swd.ljdw.device.feign.UserService;
import com.swd.ljdw.device.service.CarBluetoothService;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.ExcelHeaderBuilderService;
import com.swd.ljdw.device.service.HeavyDutyService;
import com.swd.ljdw.device.service.LanguageTransService;
import com.swd.ljdw.device.service.MileageConvertService;
import com.swd.ljdw.device.service.OrderLogService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.mq.MQProducer;
import com.swd.ljdw.device.util.ExDataUtil;
import com.swd.ljdw.device.util.StringUtil;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @author ch
 */
@Service
@RequiredArgsConstructor
public class HeavyDutyServiceImpl implements HeavyDutyService {

    public static final double S5L_BLUETOOTH_LOW_POWER_THRESHOLD = 3.5d;

    public final UserService userService;
    public final CarService carService;
    public final RedisService redisService;
    public final RemotePositionService remotePositionService;
    public final ExcelHeaderBuilderService excelHeaderBuilderService;
    public final LanguageTransService languageTransService;
    private final MileageConvertService mileageConvertService;
    private final CarBluetoothService carBluetoothService;
    private final OrderLogService orderLogService;
    private final CarAlarmSwitchService carAlarmSwitchService;
    private final MQProducer mqProducer;


    @Transactional(rollbackFor = Exception.class)
    public void setLoadConfiguration(HeavyDutyConfigReq req, TokenUser user) {
        Long carId = req.getCarId();

        CarDto carDB = carService.getByCarIdServiceTime(carId);
        if (carDB == null) {
            throw new BaseException(
                    ErrorTranslateCode.CAR_NO_EXIST.getTransCode(),
                    ErrorTranslateCode.CAR_NO_EXIST.getErrorCode(),
                    ErrorTranslateCode.CAR_NO_EXIST.getErrorDesc(),
                    null
            );
        }

        carBluetoothService.checkIfExist(req.getMac(), BluetoothBizType.HEAVY_DUTY, carDB.getCarId());

        // 设置载重配置
        String reqJsonStr = JSON.toJSONString(req);
        JSONObject jsonObject = JSONObject.parseObject(reqJsonStr);
        jsonObject.remove("switches");
        updateDeviceBluetooth(carDB, req);
        redisService.set(RedisConstant.getTerHashId(carDB.getImei()), RedisConstant.REDIS_TER_HEAVY_DUTY_CONFIG, jsonObject.toJSONString());
    }

    @Override
    public void setLoadBluetoothConfiguration(HeavyDutyBluetoothConfigReq req, TokenUser user) {
        CarDto carDto = carService.getByCarId(req.getCarId());
        carBluetoothService.checkIfExist(req.getMac(), BluetoothBizType.HEAVY_DUTY, carDto.getCarId());
        HeavyDutyConfigReq convertReq = new HeavyDutyConfigReq();
        BeanUtils.copyProperties(req, convertReq);
        convertReq.setDataTransmissionType(DataTransmissionType.BLUETOOTH.getType());
        updateDeviceBluetooth(carDto, convertReq);
        updateConfigurationCache(carDto, convertReq);
    }

    private void updateConfigurationCache(CarDto carDto, HeavyDutyConfigReq configReq) {
        String heavyDutyConfigStr = redisService.get(RedisConstant.getTerHashId(carDto.getImei()), RedisConstant.REDIS_TER_HEAVY_DUTY_CONFIG);
        HeavyDutyConfigVO heavyDutyConfigVO;
        if (StringUtils.isBlank(heavyDutyConfigStr)) {
            heavyDutyConfigVO = buildDefaultHeavyDutyConfigVo();
        } else {
            heavyDutyConfigVO = JSON.parseObject(heavyDutyConfigStr, HeavyDutyConfigVO.class);
        }
        heavyDutyConfigVO.setMac(configReq.getMac());
        heavyDutyConfigVO.setDataTransmissionType(configReq.getDataTransmissionType());
        heavyDutyConfigVO.setSerNO(configReq.getSerNO());
        redisService.set(RedisConstant.getTerHashId(carDto.getImei()), RedisConstant.REDIS_TER_HEAVY_DUTY_CONFIG, JSONObject.toJSONString(heavyDutyConfigVO));
    }

    @Override
    public HeavyDutyConfigVO getLoadConfiguration(Long carId, TokenUser user) {
        String lang = user.getLang();
        CarDto carDB = carService.getByCarId(carId);
        if (carDB == null) {
            throw new BaseException(
                    ErrorTranslateCode.CAR_NO_EXIST.getTransCode(),
                    ErrorTranslateCode.CAR_NO_EXIST.getErrorCode(),
                    ErrorTranslateCode.CAR_NO_EXIST.getErrorDesc(),
                    null
            );
        }

        String heavyDutyConfigStr = redisService.get(RedisConstant.getTerHashId(carDB.getImei()), RedisConstant.REDIS_TER_HEAVY_DUTY_CONFIG);
        HeavyDutyConfigVO heavyDutyConfigVO = JSON.parseObject(heavyDutyConfigStr, HeavyDutyConfigVO.class);
        if (StringUtil.isNotBlank(heavyDutyConfigStr)) {
            fillBluetoothStatus(heavyDutyConfigVO, carDB);
            return heavyDutyConfigVO;
        } else {
            return buildDefaultHeavyDutyConfigVo();
        }
    }

    @Override
    public LatestVoltageVO getLatestVoltage(Long carId, TokenUser user, Integer dataTransmissionType) {
        CarDto carDB = carService.getByCarId(carId);
        if (carDB == null) {
            throw new BaseException(
                    ErrorTranslateCode.CAR_NO_EXIST.getTransCode(),
                    ErrorTranslateCode.CAR_NO_EXIST.getErrorCode(),
                    ErrorTranslateCode.CAR_NO_EXIST.getErrorDesc(),
                    null
            );
        }

        String onLine = redisService.get(RedisUtil.getTerHashId(carDB.getImei()), RedisConstant.REDIS_TER_ONLINE);
        if (StringUtil.isBlank(onLine) || onLine.equals("0")) {
            throw new BaseException(ErrorTranslateCode.DEVICE_OFF_LINE);
        }

        // 蓝牙模块则查询蓝牙的值
        if (DataTransmissionType.isBluetooth(dataTransmissionType)) {
            CarBluetooth carBluetooth = carBluetoothService.getByCarIdAndBizType(carDB.getCarId(), BluetoothBizType.HEAVY_DUTY);
            if (Objects.nonNull(carBluetooth)) {
                String lastPos = redisService.get(RedisConstant.getBluetoothTerKey(carDB.getImei()), RedisConstant.getRedisTerBluetoothLastPos(carBluetooth.getMac(), null));
                if (StringUtils.isNotBlank(lastPos)) {
                    PositionDto positionDto = JSONObject.parseObject(lastPos, PositionDto.class);
                    String exData = positionDto.getExData();
                    String keyValue = ExDataUtil.getKeyValue(exData, GeneralConstant.HEAVY_DUTY_VOLTAGE);
                    if (StringUtil.isNotBlank(keyValue)) {
                        return LatestVoltageVO.builder().heavyDutyVoltage(Double.valueOf(keyValue)).build();
                    }
                }
            }
        } else {
            JsonResult<PositionDto> result = remotePositionService.getLoadLastPositionByImeiFeign(carDB.getImei());
            PositionDto lastPosition = result.getData();
            if (Objects.nonNull(lastPosition)) {
                String exData = lastPosition.getExData();
                String keyValue = ExDataUtil.getKeyValue(exData, GeneralConstant.HEAVY_DUTY_VOLTAGE);
                if (StringUtil.isNotBlank(keyValue)) {
                    return LatestVoltageVO.builder().heavyDutyVoltage(Double.valueOf(keyValue)).build();
                }
            }
        }
        return null;
    }

    @Override
    public List<HeavyDutyPageVO> getList(HeavyDutyPageReq req, TokenUser user) {
        Long carId = req.getCarId();

        Long diffDays = DateTimeUtil.diffDays(req.getEndTime(), req.getStartTime());
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(ErrorTranslateCode.TIME_SPAN_ERROR);
        }
        CarDto car = carService.getByCarId(carId);
        if (car == null) {
            throw new BaseException(
                    ErrorTranslateCode.CAR_NO_EXIST.getTransCode(),
                    ErrorTranslateCode.CAR_NO_EXIST.getErrorCode(),
                    ErrorTranslateCode.CAR_NO_EXIST.getErrorDesc(),
                    null
            );
        }
        // 根据用户里程设置获取速度单位 公里每小时km/h 或 英里每小时mph
        String speedUnit = mileageConvertService.getSpeedUnit(user.getUserId());

        List<PositionDto> positions = getPositionList(car, req);
        if (CollectionUtils.isEmpty(positions)) {
            return Collections.emptyList();
        }

        List<HeavyDutyPageVO> res = positions.stream().map(item -> {
            String heavyDutyValueStr = ExDataUtil.getKeyValue(item.getExData(), GeneralConstant.HEAVY_DUTY_VALUE);
            HeavyDutyPageVO heavyDutyPageVO = new HeavyDutyPageVO();
            BigDecimal speed = BigDecimal.valueOf(item.getSpeed());
            // 如果速度单位是mph，则速度换算成英里每小时
            if (MileageConstant.MILE_PER_HOUR.equals(speedUnit)) {
                SpeedConvertDTO speedConvertDTO = mileageConvertService.kmh2Mph(speed);
                speed = speedConvertDTO.getSpeed();
            }
            heavyDutyPageVO.setSpeed(speed);
            heavyDutyPageVO.setLat(item.getLat());
            heavyDutyPageVO.setLon(item.getLon());
            heavyDutyPageVO.setLonc(item.getLonc());
            heavyDutyPageVO.setLatc(item.getLatc());
            heavyDutyPageVO.setPointDt(item.getPointDt());
            heavyDutyPageVO.setHeavyDuty(StringUtil.isNotBlank(heavyDutyValueStr) ? Double.parseDouble(heavyDutyValueStr) : 0);
            return heavyDutyPageVO;
        }).collect(Collectors.toList());
        return res;
    }

    @Override
    public Integer getCount(HeavyDutyPageReq req, TokenUser user) {
        Long carId = req.getCarId();

        Long diffDays = DateTimeUtil.diffDays(req.getEndTime(), req.getStartTime());
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(ErrorTranslateCode.TIME_SPAN_ERROR);
        }
        CarDto car = carService.getByCarId(carId);
        if (car == null) {
            throw new BaseException(
                    ErrorTranslateCode.CAR_NO_EXIST.getTransCode(),
                    ErrorTranslateCode.CAR_NO_EXIST.getErrorCode(),
                    ErrorTranslateCode.CAR_NO_EXIST.getErrorDesc(),
                    null
            );
        }
        JsonResult<Integer> result = remotePositionService.getCountByImeiAndTimeFeign(car.getImei(),
                req.getStartTime(),
                req.getEndTime(),
                MapConstant.MAP_BAIDU);

        return Optional.ofNullable(result)
                .map(JsonResult::getData)
                .orElse(0);
    }

    @Override
    public void export(HeavyDutyPageReq req, TokenUser user, HttpServletResponse response) {
        String lang = user.getLang().toUpperCase();
        Long diffDays = DateTimeUtil.diffDays(req.getEndTime(), req.getStartTime());
        if (diffDays < 0 || diffDays > 31) {
            throw new BaseException(ErrorTranslateCode.TIME_SPAN_ERROR);
        }
        CarDto car = carService.getByCarId(req.getCarId());
        if (car == null) {
            throw new BaseException(
                    ErrorTranslateCode.CAR_NO_EXIST.getTransCode(),
                    ErrorTranslateCode.CAR_NO_EXIST.getErrorCode(),
                    ErrorTranslateCode.CAR_NO_EXIST.getErrorDesc(),
                    null
            );
        }

        List<PositionDto> positions = getPositionList(car, req);
        // 根据用户里程设置获取速度单位 公里每小时km/h 或 英里每小时mph
        String speedUnit = mileageConvertService.getSpeedUnit(user.getUserId());

        List<HeavyDutyPageVO> res = positions.stream().map(item -> {
            String heavyDutyValueStr = ExDataUtil.getKeyValue(item.getExData(), GeneralConstant.HEAVY_DUTY_VALUE);
            HeavyDutyPageVO heavyDutyPageVO = new HeavyDutyPageVO();
            BigDecimal speed = BigDecimal.valueOf(item.getSpeed());
            // 如果速度单位是mph，则速度换算成英里每小时
            if (MileageConstant.MILE_PER_HOUR.equals(speedUnit)) {
                SpeedConvertDTO speedConvertDTO = mileageConvertService.kmh2Mph(speed);
                speed = speedConvertDTO.getSpeed();
            }
            heavyDutyPageVO.setSpeed(speed);
            heavyDutyPageVO.setLat(item.getLat());
            heavyDutyPageVO.setLon(item.getLon());
            heavyDutyPageVO.setLonc(item.getLonc());
            heavyDutyPageVO.setLatc(item.getLatc());
            heavyDutyPageVO.setPointDt(item.getPointDt());
            heavyDutyPageVO.setHeavyDuty(StringUtil.isNotBlank(heavyDutyValueStr) ? Double.parseDouble(heavyDutyValueStr) : 0);
            return heavyDutyPageVO;
        }).collect(Collectors.toList());

        /*导出标题,国际化*/
        String tableHeaders = excelHeaderBuilderService.getLoadReportHeaders(user.getLang(), speedUnit);

        int xh = 1;
        List<String> items;
        List<List<String>> result = new ArrayList<>();
        for (HeavyDutyPageVO accHistory : res) {
            items = new ArrayList<>();
            items.add(String.valueOf(xh++));
            items.add(String.valueOf(accHistory.getHeavyDuty()));
            items.add(String.valueOf(accHistory.getSpeed()));
            items.add(DateTimeUtil.convertUtc0ToLocalTime(accHistory.getPointDt(), user.getTimeZone(), user.getTimeScale()));
            if (lang.contains("CN")) {//国内
                items.add(PlatformConstant.interiorURL + PlatformConstant.latStr + accHistory.getLat() + "&" + PlatformConstant.lngStr + accHistory.getLon());
            } else {
                items.add(PlatformConstant.foreignURL + accHistory.getLat() + "," + accHistory.getLon());
            }
            result.add(items);
        }
        ExportExcelUtils.exportExcelByList(response, tableHeaders, DateTimeUtil.getNowTimeyyyyMMdd(), result);
    }

    private void fillBluetoothStatus(HeavyDutyConfigVO configVO, CarDto carDto) {
        if (!DataTransmissionType.isBluetooth(configVO.getDataTransmissionType())) {
            return;
        }
        String lastPosStr = redisService.get(RedisConstant.getBluetoothTerKey(carDto.getImei()), RedisConstant.getRedisTerBluetoothLastPos(configVO.getMac(), null));
        if (StringUtils.isBlank(lastPosStr)) {
            configVO.setIsLowPower(false);
        } else {
            PositionDto positionDto = JSONObject.parseObject(lastPosStr, PositionDto.class);
            String voltage = positionDto.getExDataMap().get("v");
            configVO.setIsLowPower(Double.compare(HeavyDutyServiceImpl.S5L_BLUETOOTH_LOW_POWER_THRESHOLD, Double.parseDouble(voltage)) > 0);
        }

        String serNO = configVO.getSerNO();
        OrderLogDto orderLogDto = orderLogService.getBySerNO(serNO);
        if (Objects.nonNull(orderLogDto)) {
            configVO.setRemoteControlState(orderLogDto.getState());
        }
    }

    private List<PositionDto> getPositionList(CarDto car, HeavyDutyPageReq req) {
        if (carBluetoothService.isEnable(car.getImei(), BluetoothBizType.HEAVY_DUTY)) {
            String mac = carBluetoothService.getEnableMacByBizType(car.getImei(), BluetoothBizType.HEAVY_DUTY);
            JsonResult<List<PositionDto>> result = remotePositionService.getBluetoothLoadListFeign(car.getImei(), mac,
                    req.getStartTime(), req.getEndTime(), MapConstant.MAP_BAIDU, null, null);
            return result.getData();
        } else {
            JsonResult<List<PositionDto>> result = remotePositionService.getLoadListByImeiAndTimeFeign(car.getImei(),
                    req.getStartTime(), req.getEndTime(), MapConstant.MAP_BAIDU, null, null);
            return result.getData();
        }
    }

    /**
     * 更新蓝牙配置
     *
     * @param carDto    车辆
     * @param configReq 载重设置
     */
    private void updateDeviceBluetooth(CarDto carDto, HeavyDutyConfigReq configReq) {
        // 判断载重开关是否开启
        CarAlarmSwitchDto carAlarmSwitchDto = carAlarmSwitchService.getByCarIdAndType(carDto.getCarId(), CarAlarmSwitchConstant.LOAD_MAIN_SWITCH);
        boolean isOpen = Objects.nonNull(carAlarmSwitchDto) ? carAlarmSwitchDto.getIsOpen() : false;
        // 如果是蓝牙模式，更新蓝牙配置，否则标记为未使用
        if (DataTransmissionType.isBluetooth(configReq.getDataTransmissionType())) {
            carBluetoothService.enableByCarAndBizTypeAndMac(carDto.getCarId(), carDto.getImei(),
                    BluetoothBizType.HEAVY_DUTY.getType(), configReq.getMac(), isOpen);
            BluetoothEnableStatusDto bluetoothEnableStatusDto = new BluetoothEnableStatusDto(true, carDto.getImei(), BluetoothBizType.HEAVY_DUTY.getType());
            mqProducer.sendUpdateBluetoothEnableStatusMsg(bluetoothEnableStatusDto);
        } else {
            carBluetoothService.disableByCarAndBizType(carDto.getCarId(), carDto.getImei(), BluetoothBizType.HEAVY_DUTY.getType(), configReq.getMac());
            BluetoothEnableStatusDto bluetoothEnableStatusDto = new BluetoothEnableStatusDto(false,carDto.getImei(), BluetoothBizType.HEAVY_DUTY.getType());
            mqProducer.sendUpdateBluetoothEnableStatusMsg(bluetoothEnableStatusDto);
        }
    }

    private HeavyDutyConfigVO buildDefaultHeavyDutyConfigVo() {
        return HeavyDutyConfigVO.builder()
                .heavyDutyOne(BigDecimal.ZERO)
                .hdVoltageOne(BigDecimal.ZERO)
                .heavyDutyTwo(BigDecimal.ZERO)
                .hdVoltageTwo(BigDecimal.ZERO).build();
    }

}
