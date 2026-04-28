package com.swd.ljdw.alarm.service.impl;

import cn.hutool.core.util.StrUtil;
import com.swd.ljdw.alarm.convertor.CarAlarmSwitchConvertor;
import com.swd.ljdw.alarm.entity.dto.res.CarVo;
import com.swd.ljdw.alarm.mapper.core.CarAlarmSwitchMapper;
import com.swd.ljdw.alarm.service.CarAlarmSwitchService;
import com.swd.ljdw.alarm.service.DeviceService;
import com.swd.ljdw.alarm.util.*;
import com.swd.ljdw.api.feign.device.RemoteCarFunctionService;
import com.swd.ljdw.api.feign.device.RemoteDelayAlarmService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.alarm.CarAlarmSwitchDto;
import com.swd.ljdw.api.pojo.alarm.CarAlarmSwitchEditBatchByCarIdsDto;
import com.swd.ljdw.api.pojo.alarm.CarAlarmSwitchEditBatchDto;
import com.swd.ljdw.api.pojo.alarm.CarAlarmSwitchVo;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionReqDto;
import com.swd.ljdw.api.pojo.device.RemoteValidCarVersionRespDto;
import com.swd.ljdw.api.pojo.user.userdto.InformationCard;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.base.core.util.UserContextHolder;
import com.swd.ljdw.base.core.util.ValidatorUtils;
import com.swd.ljdw.commons.constant.*;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.RedisUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * @author LSY
 * @since 2023/8/3
 */
@Slf4j
@Service
public class CarAlarmSwitchServiceImpl implements CarAlarmSwitchService {
    @Autowired
    private DeviceService deviceService;
    @Autowired
    private AlarmValidatorRegistry alarmValidatorRegistry;
    @Autowired
    private CarAlarmSwitchMapper carAlarmSwitchMapper;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private RemoteCarFunctionService remoteCarFunctionService;
    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;
    @Autowired
    private RemoteDelayAlarmService remoteDelayAlarmService;
    @Autowired
    private ThreadPoolTaskExecutor editBatchThreadPool;

    @Override
    public List<CarAlarmSwitchVo> getByCarId(Long carId) {
        CarVo carVo = deviceService.getByCarId(carId);
        if (Objects.isNull(carVo)) {
            throw new BaseException(DetailedErrorType.DATA_NOT_EXISTS);
        }

        List<CarAlarmSwitch> carAlarmSwitchList = carAlarmSwitchMapper.getByCarId(carId);
        Map<Integer, CarAlarmSwitch> carAlarmSwitchMap = CarAlarmSwitchConstant.getDefaultMap(carVo.getMachineType(), carId);
        //用户自定义值
        for(CarAlarmSwitch carAlarmSwitch:carAlarmSwitchList) {
            carAlarmSwitchMap.put(carAlarmSwitch.getType(), carAlarmSwitch);
            if(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_FATIGUE_DRIVING.equals(carAlarmSwitch.getType())
                    && StringUtils.isNotBlank(carAlarmSwitch.getValue())){
                carAlarmSwitch.setValue(Integer.parseInt(carAlarmSwitch.getValue()) / 3600 + "");
            }
        }
        return CarAlarmSwitchConvertor.INSTANCE.toVoList(new ArrayList<>(carAlarmSwitchMap.values()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertOrUpdate(CarAlarmSwitchDto carAlarmSwitchDto, String lang){
        TokenUser tokenUser = UserContextHolder.getCurrentUser().get();

        /* 校验 */
        Assert.notNull(carAlarmSwitchDto.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(carAlarmSwitchDto.getType(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(carAlarmSwitchDto.getIsOpen(), DetailedErrorType.PARAM_IS_NULL);

        // 版本校验
        List<RemoteValidCarVersionRespDto> invalidCars = remoteCarFunctionService.validCarVersion(
                new RemoteValidCarVersionReqDto(Collections.singletonList(carAlarmSwitchDto.getCarId()),
                        SaasFunctionIdConstant.SAAS_FUNCTION_ALARM_SETTING)).getData();

        if (!invalidCars.isEmpty() && invalidCars.get(0).getCarId().equals(carAlarmSwitchDto.getCarId())) {
            InformationCard informationCard = remoteEnterpriseService.getServiceInformation(
                    tokenUser.getEntId(),
                    ErrorTranslateCode.VERSION_CONTRL_NOT_OR_EXPIRED_APP.getTransCode(),
                    ErrorTranslateCode.VERSION_CONTRL_NOT_SUPPORT_PC.getTransCode()
            ).getData();
            throw new BaseException("10070", "40005", "版本管控", informationCard);
        }

        if (carAlarmSwitchDto.getType().equals(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OVERSPEED)) {
            Assert.hasLength(carAlarmSwitchDto.getValue(), DetailedErrorType.PARAM_IS_NULL);
            Double overSpeedValue = Double.valueOf(carAlarmSwitchDto.getValue());
            if (overSpeedValue.compareTo(0.0) <= 0) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
        } else if (CarAlarmConstant.CAR_ALARM_LOW_TEMPERATURE.intValue() == carAlarmSwitchDto.getType()) {
            Assert.hasLength(carAlarmSwitchDto.getValue(), DetailedErrorType.PARAM_IS_NULL);
            double temperature = Double.parseDouble(carAlarmSwitchDto.getValue());
            if (temperature < -123.0 || temperature > 127.0) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
            // 校验低温报警值是否高于高温报警值
            CarAlarmSwitch carAlarmSwitchDB = getByCarIdAndType(carAlarmSwitchDto.getCarId(), CarAlarmConstant.CAR_ALARM_HIGH_TEMPERATURE);
            if (carAlarmSwitchDB != null && carAlarmSwitchDB.getIsOpen() && temperature >= Double.parseDouble(carAlarmSwitchDB.getValue())) {
                throw new BaseException(ErrorTranslateCode.LOW_TEMPERATURE_GT_HIGH_TEMPERATURE);
            }

        } else if (CarAlarmConstant.CAR_ALARM_HIGH_TEMPERATURE.intValue() == carAlarmSwitchDto.getType()) {
            Assert.hasLength(carAlarmSwitchDto.getValue(), DetailedErrorType.PARAM_IS_NULL);
            double temperature = Double.parseDouble(carAlarmSwitchDto.getValue());
            if (temperature < -123.0 || temperature > 127.0) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
            // 校验低温报警值是否高于高温报警值
            CarAlarmSwitch carAlarmSwitchDB = getByCarIdAndType(carAlarmSwitchDto.getCarId(), CarAlarmConstant.CAR_ALARM_LOW_TEMPERATURE);
            if (carAlarmSwitchDB != null && carAlarmSwitchDB.getIsOpen() && temperature < Double.parseDouble(carAlarmSwitchDB.getValue())) {
                throw new BaseException(ErrorTranslateCode.LOW_TEMPERATURE_GT_HIGH_TEMPERATURE);
            }
        }  else if (CarAlarmSwitchConstant.CAR_ALARM_SWITCH_STATIC_SPEED_VALVE.intValue() == carAlarmSwitchDto.getType()) {
            Assert.hasLength(carAlarmSwitchDto.getValue(), DetailedErrorType.PARAM_IS_NULL);
            double staticSpeedValue = Double.parseDouble(carAlarmSwitchDto.getValue());
            if (staticSpeedValue < 0.0 || staticSpeedValue > 10.0) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
        } else if (CarAlarmSwitchConstant.CAR_ALARM_SWITCH_FATIGUE_DRIVING.intValue() == carAlarmSwitchDto.getType()){
            Assert.hasLength(carAlarmSwitchDto.getValue(), DetailedErrorType.PARAM_IS_NULL);
            int value = Integer.parseInt(carAlarmSwitchDto.getValue());
            if (value <= 0) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
            // 疲劳驾驶时间：小时 -> 秒
            carAlarmSwitchDto.setValue(String.valueOf(value * 3600));
        }else if (CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OFFLINE_JUDGMENT.intValue() == carAlarmSwitchDto.getType()){
            Assert.hasLength(carAlarmSwitchDto.getValue(), DetailedErrorType.PARAM_IS_NULL);
            int value = Integer.parseInt(carAlarmSwitchDto.getValue());
            if (value < 3 || value > 60) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
        }else if (CarAlarmSwitchConstant.CAR_ALARM_SWITCH_IDLE_SHOW_OPEN.intValue() == carAlarmSwitchDto.getType()) {
            if (StringUtil.isBlank(carAlarmSwitchDto.getValue())){
                carAlarmSwitchDto.setValue("3");
            }
            int value = Integer.parseInt(carAlarmSwitchDto.getValue());
            if (value < 1 || value > 60) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
        }else if (CarAlarmSwitchConstant.CAR_ALARM_SWITCH_DRIVE_LIMITATION.intValue() == carAlarmSwitchDto.getType() && carAlarmSwitchDto.getIsOpen()) {
            this.checkValueIsTimeList(carAlarmSwitchDto.getValue(), lang);
        } else if (CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OIL_CHANGE.intValue() == carAlarmSwitchDto.getType()) {
            Assert.hasLength(carAlarmSwitchDto.getValue(), DetailedErrorType.PARAM_IS_NULL);
            Double overSpeedValue = Double.valueOf(carAlarmSwitchDto.getValue());
            if (overSpeedValue <= 0.0) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
        } else if (CarAlarmSwitchConstant.CAR_ALARM_SWITCH_INSUFFICIENT_FUEL_ALERT.intValue() == carAlarmSwitchDto.getType()) {
            Assert.hasLength(carAlarmSwitchDto.getValue(), DetailedErrorType.PARAM_IS_NULL);
            Integer overOilValue = Integer.valueOf(carAlarmSwitchDto.getValue());
            if (overOilValue <= 0) {
                throw new BaseException(DetailedErrorType.PARAM_IS_NULL);
            }
        } else if (CarAlarmSwitchConstant.CAR_ALARM_SWITCH_LOW_VOLTAGE.intValue() == carAlarmSwitchDto.getType()) {
            alarmValidatorRegistry.getValidator(carAlarmSwitchDto.getType()).validate(carAlarmSwitchDto);
        }  else if (CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OFFLINE.intValue() == carAlarmSwitchDto.getType()) {
            int value=0;
            if (!StringUtil.isBlank(carAlarmSwitchDto.getValue())){
                value = Integer.parseInt(carAlarmSwitchDto.getValue());
            }
            if (value < 0) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
            //更新
            try {
                remoteDelayAlarmService.updateCarAlarmSwitchConfig(carAlarmSwitchDto);
            } catch (Exception e) {
                log.error("更新设备配置失败", e);
            }
        }
        else if (CarAlarmSwitchConstant.ALARM_SWITCH_PARKING_OVERTIME.intValue() == carAlarmSwitchDto.getType()) {
            Assert.hasLength(carAlarmSwitchDto.getValue(), DetailedErrorType.PARAM_IS_NULL);
            int value = Integer.parseInt(carAlarmSwitchDto.getValue());
            if (value <= 0) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
            //更新
            try {
                remoteDelayAlarmService.updateCarAlarmSwitchConfig(carAlarmSwitchDto);
            } catch (Exception e) {
                log.error("更新设备配置失败", e);
            }
        }else {
            carAlarmSwitchDto.setValue("");
        }
        //合并报警类型，不需要合并的话就是自己本身
        List<Integer> alarmTypes = mergeAlarmTypes(carAlarmSwitchDto.getType());
        for(Integer alarmType:alarmTypes){
            // 判断是否已经存在
            CarAlarmSwitch carAlarmSwitchDB = getByCarIdAndType(carAlarmSwitchDto.getCarId(), alarmType);
            if (carAlarmSwitchDB != null) {
                carAlarmSwitchDB.setIsOpen(carAlarmSwitchDto.getIsOpen());
                carAlarmSwitchDB.setValue(carAlarmSwitchDto.getValue());
                update(carAlarmSwitchDB);
            } else {
                carAlarmSwitchDto.setType(alarmType);
                insert(CarAlarmSwitchConvertor.INSTANCE.fromDto(carAlarmSwitchDto));
            }
        }
        CarVo car = deviceService.getByCarId(carAlarmSwitchDto.getCarId());
        if (car == null) {
            return;
        }
        String imei = car.getImei();
        if (carAlarmSwitchDto.getType().equals(CarAlarmConstant.CAR_ALARM_LOW_TEMPERATURE) && !carAlarmSwitchDto.getIsOpen()) {
            redisUtils.del(RedisConstant.LABEL_ALARM_HEAD + imei + "#" + AlarmTypeConstant.ALARM_TYPE_TEMPERATURE_LOW);
        }
        if (carAlarmSwitchDto.getType().equals(CarAlarmConstant.CAR_ALARM_HIGH_TEMPERATURE) && !carAlarmSwitchDto.getIsOpen()) {
            redisUtils.del(RedisConstant.LABEL_ALARM_HEAD + imei + "#" + AlarmTypeConstant.ALARM_TYPE_TEMPERATURE_HIGH);
        }
        //添加怠速设置的redis
        if (CarAlarmConstant.CAR_IDLE_SHOW_OPEN.intValue() == carAlarmSwitchDto.getType()){
            redisUtils.hset(RedisConstant.getTerHashId(imei),RedisConstant.IDLE_TIME, carAlarmSwitchDto.getValue());
        }
        setOverspeedCloseMark(CarAlarmSwitchConvertor.INSTANCE.fromDto(carAlarmSwitchDto));
    }

    /**
     * 合并报警类型
     * @param type 告警类型
     * @return alarmTypes
     */
    private List<Integer> mergeAlarmTypes(Integer type) {
        List<Integer> alarmTypes = new ArrayList<>();
        alarmTypes.add(type);
        if (AlarmTypeConstant.ALARM_TYPE_FENCE_IN.equals(type)) {
            //入围栏告警合并
            alarmTypes.add(AlarmTypeConstant.ALARM_TYPE_GEO_IN);
            alarmTypes.add(AlarmTypeConstant.ALARM_TYPE_MACHINE_IN);
            alarmTypes.add(AlarmTypeConstant.ALARM_TYPE_USERFENCE_IN);
            alarmTypes.add(AlarmTypeConstant.ALARM_TYPE_CARRFENCE_IN);
        } else if (AlarmTypeConstant.ALARM_TYPE_FENCE_OUT.equals(type)) {
            //出围栏告警合并
            alarmTypes.add(AlarmTypeConstant.ALARM_TYPE_GEO_OUT);
            alarmTypes.add(AlarmTypeConstant.ALARM_TYPE_MACHINE_OUT);
            alarmTypes.add(AlarmTypeConstant.ALARM_TYPE_USERFENCE_OUT);
            alarmTypes.add(AlarmTypeConstant.ALARM_TYPE_CARRFENCE_OUT);
        }
        return alarmTypes;
    }

    @Override
    public CarAlarmSwitch getByCarIdAndType(Long carId, Integer type) {
        Map<String,Object> params=new HashMap<>();
        params.put("carId", carId);
        params.put("type", type);
        return carAlarmSwitchMapper.getByCarIdAndType(params);
    }

    @Override
    public void update(CarAlarmSwitch carAlarmSwitch) {
        carAlarmSwitchMapper.update(carAlarmSwitch);
        setOverspeedCloseMark(carAlarmSwitch);
        synToRedisAndGateway(carAlarmSwitch.getCarId());
    }

    @Override
    @Transactional
    public void insert(CarAlarmSwitch carAlarmSwitch) {
        carAlarmSwitchMapper.insert(carAlarmSwitch);
        setOverspeedCloseMark(carAlarmSwitch);
        synToRedisAndGateway(carAlarmSwitch.getCarId());
    }

    /**
     * 同步数据到redis和网关
     * @param carId 车辆id
     */
    private void synToRedisAndGateway(Long carId){
        // 加载车辆所有开关
        List<CarAlarmSwitch> carAlarmSwitchList=carAlarmSwitchMapper.getByCarId(carId);
        String updateTime = DateTimeUtil.getUTCNowTime();
        carAlarmSwitchList.forEach(carAlarmSwitch -> carAlarmSwitch.setUpdateTime(updateTime));
        // 同步到redis
        String imei = deviceService.getImeiByCarId(carId);
        String carAlarmSwitchListStr = JacksonUtils.getBeanToJson(carAlarmSwitchList);
        redisUtils.hset(RedisConstant.getTerHashId(imei), RedisConstant.REDIS_TER_ALARM, carAlarmSwitchListStr);

        log.info("同步开关数据：IMEI={},data={}", imei, carAlarmSwitchListStr);
    }

    @Override
    public void edit(CarAlarmSwitchDto carAlarmSwitchDto) {
        CarAlarmSwitch carAlarmSwitch = CarAlarmSwitchConvertor.INSTANCE.fromDto(carAlarmSwitchDto);
        CarAlarmSwitch carAlarmSwitchDB = getByCarIdAndType(carAlarmSwitch.getCarId(), carAlarmSwitch.getType());
        if(carAlarmSwitchDB==null) {
            carAlarmSwitchMapper.insert(carAlarmSwitch);
            synToRedisAndGateway(carAlarmSwitch.getCarId());
        } else {
            carAlarmSwitchMapper.update(carAlarmSwitch);
            synToRedisAndGateway(carAlarmSwitch.getCarId());
        }
        setOverspeedCloseMark(carAlarmSwitch);
    }

    @Override
    @Transactional
    public void editBatch(CarAlarmSwitchEditBatchDto carAlarmSwitchEditBatchDto) {
        for (CarAlarmSwitchDto carAlarmSwitchDto : carAlarmSwitchEditBatchDto.getSwitches()) {
            CarAlarmSwitch carAlarmSwitch = CarAlarmSwitchConvertor.INSTANCE.fromDto(carAlarmSwitchDto);
            CarAlarmSwitch carAlarmSwitchDB = getByCarIdAndType(carAlarmSwitch.getCarId(), carAlarmSwitch.getType());
            if(carAlarmSwitchDB==null) {
                carAlarmSwitchMapper.insert(carAlarmSwitch);
            }else{
                carAlarmSwitchMapper.update(carAlarmSwitch);
            }
            setOverspeedCloseMark(carAlarmSwitch);
        }

        synToRedisAndGateway(carAlarmSwitchEditBatchDto.getCarId());
    }

    @Override
    public void editBatchByCarIds(CarAlarmSwitchEditBatchByCarIdsDto carAlarmSwitchEditBatchByCarIdsDto) {
        List<CompletableFuture<Void>> completableFutureList = new ArrayList<>();
        for (Long carId : carAlarmSwitchEditBatchByCarIdsDto.getCarIds()) {
            completableFutureList.add(
                CompletableFuture.runAsync(() -> {
                    for(CarAlarmSwitchDto carAlarmSwitchDto: carAlarmSwitchEditBatchByCarIdsDto.getSwitches()) {
                        CarAlarmSwitch carAlarmSwitch = CarAlarmSwitchConvertor.INSTANCE.fromDto(carAlarmSwitchDto);
                        //受限驾驶报警 辨别跨天还是非跨天，处理跨天时段数据
                        if (CarAlarmConstant.AlarmEnum.ALARM_101.getAlarmType().equals(carAlarmSwitch.getType()) && StringUtils.isNotBlank(carAlarmSwitch.getValue())) {
                            String timeSegments = TimeSubtractUtil.splitTimeSegments(carAlarmSwitch.getValue());
                            carAlarmSwitch.setValue(timeSegments);
                        }
                        CarAlarmSwitch carAlarmSwitchDB = getByCarIdAndType(carId, carAlarmSwitch.getType());
                        carAlarmSwitch.setCarId(carId);
                        if(carAlarmSwitchDB==null) {
                            carAlarmSwitchMapper.insert(carAlarmSwitch);
                        }else{
                            carAlarmSwitchMapper.update(carAlarmSwitch);
                        }
                        setOverspeedCloseMark(carAlarmSwitch);
                    }
                    synToRedisAndGateway(carId);
                }, editBatchThreadPool)
            );
        }
        CompletableFuture.allOf(completableFutureList.toArray(new CompletableFuture[0])).join();
    }

    /**
     * 修正受限驾驶开关 报警时段数据
     * 统计按照减8小时转换处理
     */
    @Override
    public void modifyDriverSwitch (Long carId) {

        Map<String, Object> params = new HashMap<>();
        params.put("carId", carId);
        params.put("type", CarAlarmConstant.AlarmEnum.ALARM_101.getAlarmType());

        List<CarAlarmSwitch> carAlarmSwitchList = carAlarmSwitchMapper.listCarAlarmSwitch(params);
        List<CompletableFuture<Void>> completableFutureList = new ArrayList<>();

        log.info("修改受限驾驶开关 报警时段数据 {}条", carAlarmSwitchList.size());
        for (CarAlarmSwitch carAlarmSwitch : carAlarmSwitchList) {
            if (StringUtils.isBlank(carAlarmSwitch.getValue())) {
                continue;
            }
            try {
                carAlarmSwitch.setValue(TimeSubtractUtil.processTimePeriods(carAlarmSwitch.getValue()));
                completableFutureList.add(CompletableFuture.runAsync(() -> {
                    //时间段统一减8小时处理
                    carAlarmSwitchMapper.update(carAlarmSwitch);
                }, editBatchThreadPool));
            }catch (Exception e){
                log.error("修改受限驾驶开关 报警时段数据 失败，carId:{}，type:{}，value:{}，异常信息：{}", carAlarmSwitch.getCarId(), carAlarmSwitch.getType(), carAlarmSwitch.getValue(), e.getMessage());
            }
        }
        //等待数据库同步完毕
        CompletableFuture.allOf(completableFutureList.toArray(new CompletableFuture[0])).join();

        for (CarAlarmSwitch carAlarmSwitch : carAlarmSwitchList) {
            try {
                //从数据库同步至缓存中
                CompletableFuture.runAsync(() -> synToRedisAndGateway(carAlarmSwitch.getCarId()), editBatchThreadPool);
            }
            catch (Exception e) {
                log.error("修改受限驾驶开关 数据同步至redis失败，carId:{}，type:{}，value:{}，异常信息：{}", carAlarmSwitch.getCarId(), carAlarmSwitch.getType(), carAlarmSwitch.getValue(), e.getMessage());
            }
        }
    }


    /**
     * 设置超速报警关闭标识
     *
     * @param carAlarmSwitch
     */
    private void setOverspeedCloseMark(CarAlarmSwitch carAlarmSwitch) {
        if (Objects.nonNull(carAlarmSwitch) && CarAlarmConstant.CAR_ALARM_PUSH_OVERSPEED.equals(carAlarmSwitch.getType())) {
            CarVo car = deviceService.getByCarId(carAlarmSwitch.getCarId());
            if (Objects.isNull(car)) {
                log.error("设备id:{},设置超速报警关闭时间标识失败，失败原因：设备不存在！！！！", carAlarmSwitch.getCarId());
                return;
            }
            if (!carAlarmSwitch.getIsOpen()) {
                Date utcDate = DateTimeUtil.getUTCDate();
                long closeMarkTime = utcDate.getTime();
                redisUtils.hset(RedisUtil.getTerHashId(car.getImei()), RedisConstant.OVERSPEED_ALARM_SWITCH_OFF_TIME, String.valueOf(closeMarkTime));
                log.info("设备：{}，关闭超速报警开关，设置超速报警关闭时间标识，时间戳：{},utcDate:{}", car.getImei(), closeMarkTime, utcDate);
            }
            if (carAlarmSwitch.getIsOpen()) {
                redisUtils.hdel(RedisUtil.getTerHashId(car.getImei()), RedisConstant.OVERSPEED_ALARM_SWITCH_OFF_TIME);
                log.info("设备：{}，开启超速报警开关，设置超速报警关闭时间标识", car.getImei());
            }
        }
    }

    @Override
    public List<CarAlarmSwitchVo> getByTypeAndCarIds(List<Long> carIds, Integer type) {
        if (CollectionUtils.isEmpty(carIds)) {
            return Collections.emptyList();
        }
        Map<String,Object> params= new HashMap<>();
        params.put("carIds", StringUtil.getLongListString(carIds));
        params.put("type", type);
        return carAlarmSwitchMapper.getByTypeAndCarIds(params);
    }


    /**
     * 验证报警开关值是否是日期集合
     *
     * @param value 前端传回的报警开关值
     * @return 是否合法
     */
    @Override
    public boolean checkValueIsTimeList(String value, String lang) {
        Assert.isNotBank(value, DetailedErrorType.PARAM_IS_NULL);
        // 转换为String数组，并逐个校验是否是时间格式
        String[] times = value.split(";");
        List<Map<String, LocalTime>> timeMapList = new ArrayList<>(); // 用于储存重叠时间段
        for (String timeSplit : times) {
            String[] time = timeSplit.split("-");
            if (Arrays.asList(time).size() != 2) {
                throw new BaseException(DetailedErrorType.PARAM_FORMAT_ERROR);
            }
            String startTimeStr = time[0];
            String endTimeStr = time[1];
            // 校验是否符合 HH:mm
            ValidatorUtils.checkTimeFormat(startTimeStr, endTimeStr, lang);

            // 合规的时间，加入到map集合
            final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
            LocalTime startTime = LocalTime.parse(startTimeStr, TIME_FORMATTER);
            LocalTime endTime = LocalTime.parse(endTimeStr, TIME_FORMATTER);

            // 判断时间是否跨午夜，如果跨午夜，则切割成两个时间段存入集合
            if (startTime.isBefore(endTime)) {
                timeMapList.add(new HashMap<String, LocalTime>() {{
                    put("startTime", startTime);
                    put("endTime", endTime.minusNanos(1L));
                }});
            } else if (endTime.equals(LocalTime.MIN)) {
                timeMapList.add(new HashMap<String, LocalTime>() {{
                    put("startTime", startTime);
                    put("endTime", LocalTime.MAX);
                }});
            } else {
                timeMapList.add(new HashMap<String, LocalTime>() {{
                    put("startTime", startTime);
                    put("endTime", LocalTime.MAX);
                }});
                timeMapList.add(new HashMap<String, LocalTime>() {{
                    put("startTime", LocalTime.MIN);
                    put("endTime", endTime.minusNanos(1L));
                }});
            }
        }

        // 遍历集合
        for (int i = 0; i < timeMapList.size(); i++) {
            Map<String, LocalTime> timeMap1 = timeMapList.get(i);
            LocalTime startTime1 = timeMap1.get("startTime");
            LocalTime endTime1 = timeMap1.get("endTime");
            for (int j = i + 1; j < timeMapList.size(); j++) {
                Map<String, LocalTime> timeMap2 = timeMapList.get(j);
                LocalTime startTime2 = timeMap2.get("startTime");
                LocalTime endTime2 = timeMap2.get("endTime");
                // 判断时间是否重叠
                if (startTime1.isBefore(endTime2) && endTime1.isAfter(startTime2)) {
                    throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
                }
            }
        }
        return true;
    }


}
