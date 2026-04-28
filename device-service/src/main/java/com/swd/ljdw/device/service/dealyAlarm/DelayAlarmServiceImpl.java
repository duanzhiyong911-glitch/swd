package com.swd.ljdw.device.service.dealyAlarm;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.CarAlarmSwitchConstant;
import com.swd.ljdw.commons.constant.PositionRunStatusConstant;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.util.CarUtils;
import com.swd.ljdw.device.entity.dto.CarDto;
import com.swd.ljdw.device.entity.dto.mid.CarAlarmSwitchDto;
import com.swd.ljdw.device.entity.dto.req.MachineTypeReqDto;
import com.swd.ljdw.device.entity.dto.res.MachineFunctionResDto;
import com.swd.ljdw.device.entity.pojo.Position;
import com.swd.ljdw.device.entity.pojo.delayAlarm.DelayAlarmCarConfig;
import com.swd.ljdw.device.entity.pojo.delayAlarm.DelayAlarmInfo;
import com.swd.ljdw.device.entity.pojo.delayAlarm.DelayAlarmTypeConfig;
import com.swd.ljdw.device.entity.pojo.monitor.MonitorStatusVo;
import com.swd.ljdw.device.entity.pojo.vo.CarAlarmSwitchVo;
import com.swd.ljdw.device.mapper.core.DelayAlarmCarConfigMapper;
import com.swd.ljdw.device.mapper.core.DelayAlarmTypeConfigMapper;
import com.swd.ljdw.device.service.CarService;
import com.swd.ljdw.device.service.CarStatusService;
import com.swd.ljdw.device.service.MachineFunctionService;
import com.swd.ljdw.device.service.RedisService;
import com.swd.ljdw.device.service.mq.MQProducer;
import com.swd.ljdw.device.util.BeanUtil;
import com.swd.ljdw.device.util.RedisUtil;
import com.swd.ljdw.device.util.StringUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 延迟告警服务实现类
 * 可以作为延迟告警的基础实现类，根据需求进行扩展和修改
 * 使用场景是 例如：延迟10分钟发送报警信息/延迟10分钟检查是否满足条件。（比如：车辆处于离线时开启离线报警，10分钟后检查这个区间是否均处于离线）
 * @author xJh
 * @date 2025/7/1
 **/
@Slf4j
@Service
@RequiredArgsConstructor
public class DelayAlarmServiceImpl implements DelayAlarmService {

    private final DelayAlarmTypeConfigMapper typeConfigMapper;
    private final DelayAlarmCarConfigMapper delayAlarmCarConfigMapper;
    private final RedisService redisService;
    private final MachineFunctionService machineFunctionService;
    private final MQProducer mQProducer;
    private final CarService carService;
    private final CarStatusService carStatusService;
    private final DelayAlarmTypeConfigMapper delayAlarmTypeConfigMapper;

    // Redis延迟队列key前缀（保留队列功能）
    private static final String QUEUE_KEY_PREFIX = "delay_alarm:";

    private static final String OFFLINE_ALARM_CHINA = "离线报警";
    private static final String PARKING_ALARM_CHINA = "停车超时报警";


    // 时间格式化器
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    public List<Integer> getEnabledMachineTypes(Integer alarmId) {
        try {
            return typeConfigMapper.selectEnabledTypes(alarmId);
        } catch (Exception e) {
            log.error("获取告警{}启用型号列表失败", alarmId, e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<DelayAlarmCarConfig> getAllCarConfigs() {
        try {
            return delayAlarmCarConfigMapper.selectList(null);
        } catch (Exception e) {
            log.error("获取所有车辆延迟告警配置失败", e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<DelayAlarmCarConfig> getCarConfigsByAlarmId(Integer alarmId) {
        try {
            // 获取指定告警类型的所有配置
            List<DelayAlarmTypeConfig> typeConfigs = typeConfigMapper.selectList(
                new LambdaQueryWrapper<DelayAlarmTypeConfig>()
                    .eq(DelayAlarmTypeConfig::getAlarmId, alarmId)
            );
            
            if (typeConfigs.isEmpty()) {
                return new ArrayList<>();
            }
            
            // 获取所有配置ID
            List<Long> configIds = typeConfigs.stream()
                    .map(DelayAlarmTypeConfig::getId)
                    .collect(Collectors.toList());
            
            // 批量查询所有车辆配置
            return delayAlarmCarConfigMapper.selectByConfigIds(configIds);
        } catch (Exception e) {
            log.error("获取告警{}的车辆延迟告警配置失败", alarmId, e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<DelayAlarmCarConfig> getCarConfigsByCarId(Long carId) {
        try {
            return delayAlarmCarConfigMapper.selectList(
                new LambdaQueryWrapper<DelayAlarmCarConfig>()
                    .eq(DelayAlarmCarConfig::getCarId, carId)
            );
        } catch (Exception e) {
            log.error("获取车辆{}的延迟告警配置失败", carId, e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<DelayAlarmCarConfig> getCarConfigsByTypeConfigId(Long typeConfigId) {
        try {
            return delayAlarmCarConfigMapper.selectByDelayAlarmTypeConfigId(typeConfigId);
        } catch (Exception e) {
            log.error("获取延迟告警类型配置{}的车辆配置失败", typeConfigId, e);
            return new ArrayList<>();
        }
    }

    @Override
    public List<DelayAlarmCarConfig> getCarConfigsByTypeConfigIdWithPage(Long typeConfigId, int offset, int limit) {
        try {
            return delayAlarmCarConfigMapper.selectByDelayAlarmTypeConfigIdWithPage(typeConfigId, offset, limit);
        } catch (Exception e) {
            log.error("分页获取延迟告警类型配置{}的车辆配置失败，offset={}, limit={}", typeConfigId, offset, limit, e);
            return new ArrayList<>();
        }
    }

    @Override
    public void handleDelayAlarm(DelayAlarmInfo alarmInfo) {
        // 处理推送时间
        alarmInfo.calculateAlarmTime();
        try {
            // 如果延迟分钟数未设置，从配置中获取
            if (alarmInfo.getDelayMinutes() == null) {
                // 应该不做处理，由调用方设置延迟时间
                log.warn("延迟告警信息未设置延迟分钟数，alarmInfo: {}", alarmInfo);
            }

            if (alarmInfo.getDelayMinutes() == null || alarmInfo.getDelayMinutes() <= 0) {
                sendAlarmImmediately(alarmInfo);
            } else {
                addToDelayAlarmQueue(alarmInfo);
            }
        } catch (Exception e) {
            log.error("处理延迟告警失败，降级为立即告警：{}", alarmInfo, e);
            sendAlarmImmediately(alarmInfo);
        }
    }

    @Override
    public void sendAlarmImmediately(DelayAlarmInfo alarmInfo) {
        try {
            // 直接用状态statusVo构建
            String prePosStr = redisService.get(RedisUtil.getTerHashId(alarmInfo.getImei()), RedisConstant.REDIS_TER_LAST_POS);
            if (StringUtil.isNotBlank(prePosStr)) {
                alarmInfo.calculateAlarmTime();
                Position pos = JSONObject.parseObject(prePosStr, Position.class);
                pos.setAlarmTime(alarmInfo.getAlarmTime());
                pos.setAlarm(alarmInfo.getAlarmId() + "");
                pos.setFilterValidAlarm(":" + alarmInfo.getAlarmId());
                mQProducer.sendDataToAlarmQueue(RocketMQConstant.TOPIC_ALARM, pos);
                log.info("设备{}告警{}立即发送完成", alarmInfo.getImei(), alarmInfo.getAlarmId());
            } else {
                log.warn("设备{}没有位置信息，无法发送告警{}", alarmInfo.getImei(), alarmInfo.getAlarmId());
            }
        } catch (Exception e) {
            log.error("设备{}告警{}立即发送失败", alarmInfo.getImei(), alarmInfo.getAlarmId(), e);
        }
    }

    @Override
    public void addToDelayAlarmQueue(DelayAlarmInfo alarmInfo) {
        try {
            long triggerTime = System.currentTimeMillis() + alarmInfo.getDelayMinutes() * 60000L;
            String queueKey = QUEUE_KEY_PREFIX + alarmInfo.getAlarmId() + ":" + alarmInfo.getMachineType();
            String alarmInfoJson = JSON.toJSONString(alarmInfo);
            redisService.zadd(queueKey, alarmInfoJson, triggerTime);

            log.info("设备{}告警{}(型号{})加入延迟队列成功，延迟{}分钟",
                    alarmInfo.getImei(), alarmInfo.getAlarmId(), alarmInfo.getMachineType(), alarmInfo.getDelayMinutes());
        } catch (Exception e) {
            log.error("设备{}告警{}(型号{})加入延迟队列失败", alarmInfo.getImei(), alarmInfo.getAlarmId(), alarmInfo.getMachineType(), e);
            throw e;
        }
    }

    @Override
    public void removeFromDelayAlarmQueue(Long carId, Integer alarmId, Integer machineType) {
        try {
            String queueKey = QUEUE_KEY_PREFIX + alarmId + ":" + machineType;
            Set<String> members = redisService.zrange(queueKey, 0, -1);

            for (String member : members) {
                try {
                    DelayAlarmInfo alarmInfo = JSON.parseObject(member, DelayAlarmInfo.class);
                    if (carId.equals(alarmInfo.getCarId())) {
                        redisService.zrem(queueKey, member);
                        log.info("车辆{}告警{}(型号{})从延迟队列移除", carId, alarmId, machineType);
                        break;
                    }
                } catch (Exception e) {
                    log.warn("解析延迟队列成员失败：{}", member, e);
                }
            }
        } catch (Exception e) {
            log.error("车辆{}告警{}(型号{})从延迟队列移除失败", carId, alarmId, machineType, e);
        }
    }

    @Override
    public List<Long> getConfiguredCarIds(Integer alarmId) {
        try {
            // 获取指定告警类型的所有配置
            List<DelayAlarmTypeConfig> typeConfigs = typeConfigMapper.selectList(
                new LambdaQueryWrapper<DelayAlarmTypeConfig>()
                    .eq(DelayAlarmTypeConfig::getAlarmId, alarmId)
            );
            
            if (typeConfigs.isEmpty()) {
                return new ArrayList<>();
            }
            
            // 获取所有配置ID
            List<Long> configIds = typeConfigs.stream()
                    .map(DelayAlarmTypeConfig::getId)
                    .collect(Collectors.toList());
            
            // 批量查询所有车辆
            List<DelayAlarmCarConfig> carConfigs = delayAlarmCarConfigMapper.selectByConfigIds(configIds);
            
            return carConfigs.stream()
                    .map(DelayAlarmCarConfig::getCarId)
                    .distinct()
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("获取配置了延迟告警的车辆ID列表失败", e);
            return new ArrayList<>();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateCarAlarmSwitchConfig(CarAlarmSwitchVo config) {
        // 兼容原先离线报警 无需在自定义型号配置的情况 （直接设置，如果型号配置表没有这个配置需要新增）
        List<CarAlarmSwitchDto> switches = config.getSwitches();
        List<String> imeis = config.getImeis();
        //批量新增的
        List<DelayAlarmCarConfig> carConfigs = new ArrayList<>();
        //批量删除的
        List<Long> deleteConfigs = new ArrayList<>();
        //默认激活
        Integer carActiveStatus =1 ;
        // 获取车辆状态
        Map<String, MonitorStatusVo> monitorStatus = carStatusService.getCarStatusVoMap(imeis, 0);
        for (String imei : imeis) {
            MonitorStatusVo monitorStatusVo = monitorStatus.get(imei);
            if (monitorStatusVo == null) {
                CarDto carDto = carService.getBasebyImei(imei);
                monitorStatusVo = BeanUtil.copyToEntity(carDto, MonitorStatusVo.class);
                carActiveStatus = CarUtils.getCarActiveStatus(carDto.getActiveTime());;
            }
            for (CarAlarmSwitchDto aSwitch : switches) {
                try {
                    // 匹配告警开关ID
                    if (aSwitch.getType().equals(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OFFLINE)) {
                          handleOfflineAlarmSwitch(monitorStatusVo, aSwitch, carConfigs, deleteConfigs,carActiveStatus);
                    }
                    // 如果是停车超时告警
                    else if (aSwitch.getType().equals(CarAlarmSwitchConstant.ALARM_SWITCH_PARKING_OVERTIME)) {
                          handleParkingAlarmSwitch(monitorStatusVo, aSwitch, carConfigs, deleteConfigs,carActiveStatus);
                    }
                } catch (Exception e) {
                    log.error("处理车辆{}告警开关配置失败：{}", imei, aSwitch, e);
                }
            }
        }
        
        // 批量删除和插入
        if (!deleteConfigs.isEmpty()) {
            delayAlarmCarConfigMapper.deleteBatchIds(deleteConfigs);
        }
        if (!carConfigs.isEmpty()) {
            delayAlarmCarConfigMapper.insertBatchSomeColumn(carConfigs);
        }
    }

    /**
     * 处理离线告警开关配置
     * @param monitorStatusVo 车辆状态
     * @param aSwitch 告警开关
     * @param carConfigs 车辆配置列表
     * @param deleteConfigs 待删除配置ID列表
     * @return 延迟告警类型配置
     */
    private DelayAlarmTypeConfig handleOfflineAlarmSwitch(MonitorStatusVo monitorStatusVo, CarAlarmSwitchDto aSwitch,
                                                          List<DelayAlarmCarConfig> carConfigs, List<Long> deleteConfigs,
                                                          Integer carActiveStatus) {
        DelayAlarmTypeConfig delayAlarmTypeConfig = delayAlarmTypeConfigMapper.selectOne(
            new LambdaQueryWrapper<DelayAlarmTypeConfig>()
                .eq(DelayAlarmTypeConfig::getType, monitorStatusVo.getMachineType())
                .eq(DelayAlarmTypeConfig::getAlarmId, AlarmTypeConstant.ALARM_TYPE_OFFLINE)
        );
        
        // 离线告警配置不存在，则新增默认离线报警配置
        if (delayAlarmTypeConfig == null) {
            delayAlarmTypeConfig = new DelayAlarmTypeConfig();
            delayAlarmTypeConfig.setIsOpen(true);
            delayAlarmTypeConfig.setAlarmId(AlarmTypeConstant.ALARM_TYPE_OFFLINE);
            delayAlarmTypeConfig.setType(monitorStatusVo.getMachineType());
            delayAlarmTypeConfigMapper.insert(delayAlarmTypeConfig);
        }
        
        // 单车如果是关闭
        if (aSwitch.getIsOpen().equals(false)) {
            delayAlarmCarConfigMapper.delete(new LambdaQueryWrapper<DelayAlarmCarConfig>()
                .eq(DelayAlarmCarConfig::getDelayAlarmTypeConfigId, delayAlarmTypeConfig.getId()));
        } else {
            DelayAlarmCarConfig delayAlarmCarConfig = handleCarAlarmSwitchOffline(monitorStatusVo, 
                delayAlarmTypeConfig.getId(), aSwitch, deleteConfigs,carActiveStatus);
            if (delayAlarmCarConfig != null){
                carConfigs.add(delayAlarmCarConfig);
            }
        }
        
        return delayAlarmTypeConfig;
    }

    /**
     * 处理停车告警开关配置
     * @param monitorStatusVo 车辆状态
     * @param aSwitch 告警开关
     * @param carConfigs 车辆配置列表
     * @param deleteConfigs 待删除配置ID列表
     * @return 延迟告警类型配置
     */
    private DelayAlarmTypeConfig handleParkingAlarmSwitch(MonitorStatusVo monitorStatusVo, CarAlarmSwitchDto aSwitch,
                                                          List<DelayAlarmCarConfig> carConfigs, List<Long> deleteConfigs,
    Integer carActiveStatus) {
        DelayAlarmTypeConfig delayAlarmTypeConfig = delayAlarmTypeConfigMapper.selectOne(
            new LambdaQueryWrapper<DelayAlarmTypeConfig>()
                .eq(DelayAlarmTypeConfig::getType, monitorStatusVo.getMachineType())
                .eq(DelayAlarmTypeConfig::getAlarmId, AlarmTypeConstant.ALARM_TYPE_PARKING_OVERTIME)
        );
        
        // 告警型号配置不存在，则新增
        if (delayAlarmTypeConfig == null) {
            delayAlarmTypeConfig = new DelayAlarmTypeConfig();
            delayAlarmTypeConfig.setIsOpen(true);
            delayAlarmTypeConfig.setAlarmId(AlarmTypeConstant.ALARM_TYPE_PARKING_OVERTIME);
            delayAlarmTypeConfig.setType(monitorStatusVo.getMachineType());
            delayAlarmTypeConfigMapper.insert(delayAlarmTypeConfig);
        }
        
        // 单车如果是关闭
        if (aSwitch.getIsOpen().equals(false)) {
            delayAlarmCarConfigMapper.delete(new LambdaQueryWrapper<DelayAlarmCarConfig>()
                .eq(DelayAlarmCarConfig::getDelayAlarmTypeConfigId, delayAlarmTypeConfig.getId()));
        } else {
            DelayAlarmCarConfig delayAlarmCarConfig = handleCarAlarmSwitchParking(monitorStatusVo, 
                delayAlarmTypeConfig.getId(), aSwitch, deleteConfigs,carActiveStatus);
            if (delayAlarmCarConfig != null){
                carConfigs.add(delayAlarmCarConfig);
            }
        }
        
        return delayAlarmTypeConfig;
    }

    /**
     * 处理车辆离线告警开关配置
     * @param carStatusDto 车辆状态
     * @param delayAlarmTypeConfigId 延迟告警类型配置ID
     * @param aSwitch 告警开关
     * @param delayAlarmCarConfigs 待删除配置ID列表
     * @param carActiveStatus 车辆激活状态
     * @return 延迟告警车辆配置
     */
    private DelayAlarmCarConfig handleCarAlarmSwitchOffline(MonitorStatusVo carStatusDto, Long delayAlarmTypeConfigId, 
                                                            CarAlarmSwitchDto aSwitch, List<Long> delayAlarmCarConfigs,
                                                            Integer carActiveStatus) {
        // 先获取配置
        DelayAlarmCarConfig delayAlarmCarConfig = delayAlarmCarConfigMapper.selectOne(
            new LambdaQueryWrapper<DelayAlarmCarConfig>()
                .eq(DelayAlarmCarConfig::getCarId, carStatusDto.getCarId())
                .eq(DelayAlarmCarConfig::getDelayAlarmTypeConfigId, delayAlarmTypeConfigId)
        );

        boolean isNewConfig = false;
        //如果存在配置，不管开关开不开都直接删除掉原来的配置
        if (delayAlarmCarConfig != null ) {
            // 删除原有配置
            delayAlarmCarConfigs.add(delayAlarmCarConfig.getId());
            if (aSwitch.getIsOpen().equals(false)){
                //无需新增配置
                return null;
            }
        } else {
            delayAlarmCarConfig = new DelayAlarmCarConfig();
            isNewConfig = true;
        }

        delayAlarmCarConfig.setImei(carStatusDto.getImei());
        delayAlarmCarConfig.setCarId(carStatusDto.getCarId());
        delayAlarmCarConfig.setIsPushed(false);
        
        if (StringUtil.isBlank(aSwitch.getValue())) {
            delayAlarmCarConfig.setValue(0);
        } else {
            delayAlarmCarConfig.setValue(Integer.parseInt(aSwitch.getValue()));
        }
        delayAlarmCarConfig.setDelayAlarmTypeConfigId(delayAlarmTypeConfigId);

        // 设置时间戳
        String currentTime = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        if (isNewConfig) {
            delayAlarmCarConfig.setCreateTime(currentTime);
        }
        delayAlarmCarConfig.setUpdateTime(currentTime);

        // 如果设备未激活
        if (carActiveStatus == 0) {
            delayAlarmCarConfig.setPushDelayStatus(-1);
            return delayAlarmCarConfig;
        }
        
        // 检查车辆是否离线
        if (carStatusDto.getOnline() == 0) {
            // 如果离线，需要延迟推送配置
            // 如果配置值为0，不需要延迟推送
            if ("0".equals(aSwitch.getValue())) {
                delayAlarmCarConfig.setPushDelayStatus(-1);
            } else {
                delayAlarmCarConfig.setPushDelayStatus(0);
            }
        } else {
            // 如果设备在线，不需要延迟推送配置
            delayAlarmCarConfig.setPushDelayStatus(-1);
        }
        return delayAlarmCarConfig;
    }

    /**
     * 处理车辆停车告警开关配置
     * @param carStatusDto 车辆状态
     * @param delayAlarmTypeConfigId 延迟告警类型配置ID
     * @param aSwitch 告警开关
     * @param delayAlarmCarConfigs 待删除配置ID列表
     * @param carActiveStatus 车辆激活状态
     * @return 延迟告警车辆配置
     */
    private DelayAlarmCarConfig handleCarAlarmSwitchParking(MonitorStatusVo carStatusDto, Long delayAlarmTypeConfigId, 
                                                            CarAlarmSwitchDto aSwitch, List<Long> delayAlarmCarConfigs,
                                                            Integer carActiveStatus) {
        // 先获取配置
        DelayAlarmCarConfig delayAlarmCarConfig = delayAlarmCarConfigMapper.selectOne(
            new LambdaQueryWrapper<DelayAlarmCarConfig>()
                .eq(DelayAlarmCarConfig::getCarId, carStatusDto.getCarId())
                .eq(DelayAlarmCarConfig::getDelayAlarmTypeConfigId, delayAlarmTypeConfigId)
        );

        boolean isNewConfig = false;
        //如果存在配置，不管开关开不开都直接删除掉原来的配置
        if (delayAlarmCarConfig != null ) {
            // 删除原有配置
            delayAlarmCarConfigs.add(delayAlarmCarConfig.getId());
            if (aSwitch.getIsOpen().equals(false)){
                //无需新增配置
                return null;
            }
        } else {
            delayAlarmCarConfig = new DelayAlarmCarConfig();
            isNewConfig = true;
        }
        
        delayAlarmCarConfig.setImei(carStatusDto.getImei());
        delayAlarmCarConfig.setCarId(carStatusDto.getCarId());
        delayAlarmCarConfig.setIsPushed(false);
        //重置推送时候状态
//        delayAlarmCarConfig.setPushStatus(-1);
        
        if (StringUtil.isBlank(aSwitch.getValue())) {
            delayAlarmCarConfig.setValue(0);
        } else {
            delayAlarmCarConfig.setValue(Integer.parseInt(aSwitch.getValue()));
        }
        delayAlarmCarConfig.setDelayAlarmTypeConfigId(delayAlarmTypeConfigId);

        // 设置时间戳
        String currentTime = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        if (isNewConfig) {
            delayAlarmCarConfig.setCreateTime(currentTime);
        }
        delayAlarmCarConfig.setUpdateTime(currentTime);

        // 如果设备未激活
        if (carActiveStatus == 0) {
            delayAlarmCarConfig.setPushDelayStatus(-1);
            return delayAlarmCarConfig;
        }
        //如果离线,这里要加判断，因为离线时的停车状态 他也算静止状态
        if (carStatusDto.getOnline() == 0) {
            delayAlarmCarConfig.setPushDelayStatus(-1);
            return delayAlarmCarConfig;
        }
        // 检查车辆是否怠速还是静止 同时 在线
        if (Objects.equals(carStatusDto.getRunStatus(), PositionRunStatusConstant.STATIC)
            || Objects.equals(carStatusDto.getRunStatus(), PositionRunStatusConstant.IDLE)) {
            // 如果当前静止或者怠速，需要延迟推送配置
            if ("0".equals(aSwitch.getValue())) {
                delayAlarmCarConfig.setPushDelayStatus(-1);
            } else {
                delayAlarmCarConfig.setPushDelayStatus(0);
            }
        } else {
            // 不需要延迟推送配置
            delayAlarmCarConfig.setPushDelayStatus(-1);
        }
        return delayAlarmCarConfig;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMachineTypeAlarmConfig(MachineTypeReqDto config) {
        Integer machineType = config.getMachineTypeId();

        try {
            List<MachineFunctionResDto> machineFunction = machineFunctionService.getMachineFunction(machineType);
            boolean hasOfflineAlarm = false;
            boolean hasParkingAlarm = false;
            
            for (MachineFunctionResDto function : machineFunction) {
                if (Objects.equals(function.getFunctionName(), OFFLINE_ALARM_CHINA)) {
                    // 创建基础配置记录（仅记录型号和告警类型）
                    saveOrUpdateTypeConfig(machineType, AlarmTypeConstant.ALARM_TYPE_OFFLINE);
                    hasOfflineAlarm = true;
                }
                if (Objects.equals(function.getFunctionName(), PARKING_ALARM_CHINA)) {
                    // 创建基础配置记录（仅记录型号和告警类型）
                    saveOrUpdateTypeConfig(machineType, AlarmTypeConstant.ALARM_TYPE_PARKING_OVERTIME);
                    hasParkingAlarm = true;
                }
            }
            if (!hasOfflineAlarm) {
                // 关闭离线报警总开关
                deleteTypeConfig(machineType, AlarmTypeConstant.ALARM_TYPE_OFFLINE);
            }
            if (!hasParkingAlarm) {
                // 关闭停车报警总开关
                deleteTypeConfig(machineType, AlarmTypeConstant.ALARM_TYPE_PARKING_OVERTIME);
            }
        } catch (Exception e) {
            log.error("更新型号{}延迟告警配置失败", machineType, e);
            throw e;
        }
    }

    /**
     * 绑定车辆到延迟告警配置
     * @param carId 车辆ID
     * @param machineTypeId 设备型号ID
     * @param alarmId 告警ID
     * @param delayMinutes 延迟分钟数
     */
    private void bindCarToDelayAlarm(Long carId, Integer machineTypeId, Integer alarmId, Integer delayMinutes) {
        // 查找或创建基础配置（仅记录型号和告警类型）
        CarDto car = carService.getByCarId(carId);
        DelayAlarmTypeConfig typeConfig = typeConfigMapper.selectByAlarmIdAndType(alarmId, machineTypeId);
        if (typeConfig == null) {
            // 创建新的基础配置
            typeConfig = new DelayAlarmTypeConfig();
            typeConfig.setType(machineTypeId);
            typeConfig.setAlarmId(alarmId);
            typeConfigMapper.insert(typeConfig);
        }

        // 绑定车辆到配置（不再存储延迟时间）
        DelayAlarmCarConfig carConfig = new DelayAlarmCarConfig();
        carConfig.setCarId(carId);
        carConfig.setImei(car.getImei());
        carConfig.setDelayAlarmTypeConfigId(typeConfig.getId());

        // 设置时间戳
        String currentTime = LocalDateTime.now().format(DATE_TIME_FORMATTER);

        // 检查是否已存在绑定
        DelayAlarmCarConfig existing = delayAlarmCarConfigMapper.selectByCarIdAndConfigId(carId, typeConfig.getId());
        if (existing == null) {
            carConfig.setCreateTime(currentTime);
            carConfig.setUpdateTime(currentTime);
            delayAlarmCarConfigMapper.insert(carConfig);
        } else {
            // 更新IMEI和更新时间
            existing.setImei(car.getImei());
            existing.setUpdateTime(currentTime);
            delayAlarmCarConfigMapper.updateById(existing);
        }
        log.info("车辆{}绑定到延迟告警配置{}成功", carId, typeConfig.getId());
    }

    /**
     * 解绑车辆的延迟告警配置
     * @param carId 车辆ID
     * @param alarmId 告警ID
     */
    private void unbindCarFromDelayAlarm(Long carId, Integer alarmId) {
        CarDto car = carService.getByCarId(carId);

        // 查找配置
        DelayAlarmTypeConfig typeConfig = typeConfigMapper.selectByAlarmIdAndType(alarmId, car.getMachineType());
        if (typeConfig != null) {
            // 删除车辆绑定
            delayAlarmCarConfigMapper.delete(
                new LambdaQueryWrapper<DelayAlarmCarConfig>()
                    .eq(DelayAlarmCarConfig::getCarId, carId)
                    .eq(DelayAlarmCarConfig::getDelayAlarmTypeConfigId, typeConfig.getId().intValue())
            );
            // 从延迟队列移除
            removeFromDelayAlarmQueue(carId, alarmId, car.getMachineType());

            log.info("车辆{}从延迟告警配置{}解绑成功", carId, typeConfig.getId());
        }
    }

    @Override
    public void saveOrUpdateCarConfig(DelayAlarmCarConfig carConfig) {
        try {
            DelayAlarmCarConfig existing = delayAlarmCarConfigMapper.selectByCarIdAndConfigId(
                carConfig.getCarId(), carConfig.getDelayAlarmTypeConfigId());
            
            String currentTime = LocalDateTime.now().format(DATE_TIME_FORMATTER);
            
            if (existing != null) {
                // 更新IMEI和更新时间
                existing.setImei(carConfig.getImei());
                existing.setUpdateTime(currentTime);
                delayAlarmCarConfigMapper.updateById(existing);
            } else {
                carConfig.setCreateTime(currentTime);
                carConfig.setUpdateTime(currentTime);
                delayAlarmCarConfigMapper.insert(carConfig);
            }
            
            log.info("保存车辆延迟告警配置成功：carId={}, configId={}", 
                    carConfig.getCarId(), carConfig.getDelayAlarmTypeConfigId());
        } catch (Exception e) {
            log.error("保存车辆延迟告警配置失败", e);
            throw e;
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveOrUpdateTypeConfig(DelayAlarmTypeConfig typeConfig) {
        try {
            DelayAlarmTypeConfig existing = typeConfigMapper.selectByAlarmIdAndType(
                typeConfig.getAlarmId(), typeConfig.getType());
            
            if (existing != null) {
                typeConfig.setId(existing.getId());
                typeConfigMapper.updateById(typeConfig);
            } else {
                typeConfigMapper.insert(typeConfig);
            }
            // 开启型号总开关，需要检查配置下所有车辆的状态，然后去更新配置
            updateCarConfigByType(typeConfig.getId(), typeConfig.getAlarmId());
            log.info("保存型号延迟告警配置成功：type={}, alarmId={}", 
                    typeConfig.getType(), typeConfig.getAlarmId());
        } catch (Exception e) {
            log.error("保存型号延迟告警配置失败", e);
            throw e;
        }
    }

    /**
     * 根据型号配置更新车辆配置
     * @param delayAlarmTypeConfigId 延迟告警类型配置ID
     * @param alarmId 告警ID
     */
    private void updateCarConfigByType(Long delayAlarmTypeConfigId, Integer alarmId) {
        // 如果这里太多，应该分批异步去处理
        List<DelayAlarmCarConfig> delayAlarmCarConfigs = delayAlarmCarConfigMapper.selectByDelayAlarmTypeConfigId(delayAlarmTypeConfigId);
        
        // 获取车辆IMEI列表
        List<String> imeis = delayAlarmCarConfigs.stream()
                .map(DelayAlarmCarConfig::getImei)
                .distinct()
                .collect(Collectors.toList());
        
        List<DelayAlarmCarConfig> updateConfigs = new ArrayList<>();
        Map<String, MonitorStatusVo> monitorStatus = carStatusService.getCarStatusVoMap(imeis, 0);
        
        if (alarmId.equals(AlarmTypeConstant.ALARM_TYPE_OFFLINE)) {
            updateOfflineAlarmCarConfigs(delayAlarmCarConfigs, monitorStatus, updateConfigs);
        } else if (alarmId.equals(AlarmTypeConstant.ALARM_TYPE_PARKING_OVERTIME)) {
            updateParkingAlarmCarConfigs(delayAlarmCarConfigs, monitorStatus, updateConfigs);
        }

        if (!updateConfigs.isEmpty()) {
            delayAlarmCarConfigMapper.updateBatchSomeColumnById(updateConfigs);
        }
    }

    /**
     * 更新离线告警车辆配置
     * @param delayAlarmCarConfigs 延迟告警车辆配置列表
     * @param monitorStatus 监控状态Map
     * @param updateConfigs 待更新配置列表
     */
    private void updateOfflineAlarmCarConfigs(List<DelayAlarmCarConfig> delayAlarmCarConfigs,
                                              Map<String, MonitorStatusVo> monitorStatus,
                                              List<DelayAlarmCarConfig> updateConfigs) {
        String currentTime = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        
        for (DelayAlarmCarConfig delayAlarmCarConfig : delayAlarmCarConfigs) {
            MonitorStatusVo monitorStatusVo = monitorStatus.get(delayAlarmCarConfig.getImei());
            if (monitorStatusVo == null) {
                continue;
            }
            
            // 更新配置
            if (monitorStatusVo.getOnline() == 1) {
                // 如果在线，更新配置
                delayAlarmCarConfig.setPushDelayStatus(-1);
                delayAlarmCarConfig.setIsPushed(false);
                delayAlarmCarConfig.setPushStatus(-1);
            } else {
                // 如果离线
                delayAlarmCarConfig.setPushDelayStatus(0);
                delayAlarmCarConfig.setIsPushed(false);
                delayAlarmCarConfig.setPushStatus(-1);
            }
            delayAlarmCarConfig.setUpdateTime(currentTime);
            updateConfigs.add(delayAlarmCarConfig);
        }
    }

    /**
     * 更新停车告警车辆配置
     * @param delayAlarmCarConfigs 延迟告警车辆配置列表
     * @param monitorStatus 监控状态Map
     * @param updateConfigs 待更新配置列表
     */
    private void updateParkingAlarmCarConfigs(List<DelayAlarmCarConfig> delayAlarmCarConfigs,
                                              Map<String, MonitorStatusVo> monitorStatus,
                                              List<DelayAlarmCarConfig> updateConfigs) {
        String currentTime = LocalDateTime.now().format(DATE_TIME_FORMATTER);
        
        for (DelayAlarmCarConfig delayAlarmCarConfig : delayAlarmCarConfigs) {
            MonitorStatusVo monitorStatusVo = monitorStatus.get(delayAlarmCarConfig.getImei());
            if (monitorStatusVo == null) {
                continue;
            }
            
            // 更新配置
            if (PositionRunStatusConstant.STATIC.equals(monitorStatusVo.getRunStatus()) ||
                PositionRunStatusConstant.IDLE.equals(monitorStatusVo.getRunStatus())) {
                // 如果是静止或者怠速，需要延迟推送
                delayAlarmCarConfig.setPushDelayStatus(0);
                delayAlarmCarConfig.setIsPushed(false);
                delayAlarmCarConfig.setPushStatus(-1);
            } else {
                // 非静止和怠速，无需延迟检查
                delayAlarmCarConfig.setPushDelayStatus(-1);
                delayAlarmCarConfig.setIsPushed(false);
                delayAlarmCarConfig.setPushStatus(-1);
            }
            delayAlarmCarConfig.setUpdateTime(currentTime);
            updateConfigs.add(delayAlarmCarConfig);
        }
    }

    /**
     * 保存或更新指定设备型号的延迟告警配置
     * @param machineType 设备型号
     * @param alarmId 告警ID
     */
    private void saveOrUpdateTypeConfig(Integer machineType, Integer alarmId) {
        DelayAlarmTypeConfig typeConfig = new DelayAlarmTypeConfig();
        typeConfig.setType(machineType);
        typeConfig.setAlarmId(alarmId);
        typeConfig.setIsOpen(true);
        saveOrUpdateTypeConfig(typeConfig);
    }

    @Override
    public void deleteCarConfig(Long carId, Integer alarmId) {
        try {
            // 查找所有相关配置并解绑
            List<DelayAlarmTypeConfig> typeConfigs = typeConfigMapper.selectList(
                new LambdaQueryWrapper<DelayAlarmTypeConfig>()
                    .eq(DelayAlarmTypeConfig::getAlarmId, alarmId)
            );
            
            for (DelayAlarmTypeConfig typeConfig : typeConfigs) {
                delayAlarmCarConfigMapper.delete(
                    new LambdaQueryWrapper<DelayAlarmCarConfig>()
                        .eq(DelayAlarmCarConfig::getCarId, carId)
                        .eq(DelayAlarmCarConfig::getDelayAlarmTypeConfigId, typeConfig.getId().intValue())
                );
            }
            
            log.info("删除车辆延迟告警配置成功：carId={}, alarmId={}", carId, alarmId);
        } catch (Exception e) {
            log.error("删除车辆延迟告警配置失败", e);
            throw e;
        }
    }

    @Override
    public void deleteCarConfigByCarId(Long carId) {
        delayAlarmCarConfigMapper.delete(
                new LambdaQueryWrapper<DelayAlarmCarConfig>()
                        .eq(DelayAlarmCarConfig::getCarId, carId)
        );
    }

    @Override
    public void deleteCarConfigByCarIds(List<Long> carIds) {
        delayAlarmCarConfigMapper.delete(
                new LambdaQueryWrapper<DelayAlarmCarConfig>()
                        .in(DelayAlarmCarConfig::getCarId, carIds)
        );
    }

    @Override
    public void deleteTypeConfig(Integer type, Integer alarmId) {
        try {
            DelayAlarmTypeConfig typeConfig = typeConfigMapper.selectByAlarmIdAndType(alarmId, type);
            if (typeConfig != null) {
                typeConfig.setIsOpen(false);
                typeConfigMapper.updateById(typeConfig);
                
                // 删除这个告警配置下的所有车辆的延迟队列
                Long id = typeConfig.getId();
                List<DelayAlarmCarConfig> delayAlarmCarConfigs = delayAlarmCarConfigMapper.selectByConfigIds(Collections.singletonList(id));
                
                // 直接删除这个型号、告警的队列
                for (DelayAlarmCarConfig delayAlarmCarConfig : delayAlarmCarConfigs) {
                    removeFromDelayAlarmQueue(delayAlarmCarConfig.getCarId(), alarmId, type);
                }
                
                log.info("删除型号延迟告警配置成功：type={}, alarmId={}", type, alarmId);
            }
        } catch (Exception e) {
            log.error("删除型号延迟告警配置失败：type={}, alarmId={}", type, alarmId, e);
            throw e;
        }
    }

    @Override
    public void batchUpdateCarConfigs(List<DelayAlarmCarConfig> configs) {
        if (CollectionUtils.isEmpty(configs)) {
            return;
        }
        try {
            delayAlarmCarConfigMapper.updateBatchSomeColumnById(configs);
            log.debug("批量更新车辆配置成功，数量：{}", configs.size());
        } catch (Exception e) {
            log.error("批量更新车辆配置失败：{}", e.getMessage(), e);
            throw e;
        }
    }
}
