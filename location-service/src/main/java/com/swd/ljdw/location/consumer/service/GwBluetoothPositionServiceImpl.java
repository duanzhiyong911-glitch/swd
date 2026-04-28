package com.swd.ljdw.location.consumer.service;

import cn.hutool.core.text.CharSequenceUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.swd.ljdw.api.feign.device.RemoteCarBluetoothService;
import com.swd.ljdw.commons.constant.CarAlarmSwitchConstant;
import com.swd.ljdw.commons.constant.GeneralConstant;
import com.swd.ljdw.commons.constant.PositionEumDef;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.constant.RocketMQConstant;
import com.swd.ljdw.commons.enums.BluetoothBizType;
import com.swd.ljdw.commons.enums.BluetoothStatusType;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.RedisUtil;
import com.swd.ljdw.location.consumer.util.PositionUtil;
import com.swd.ljdw.location.entity.dto.comsumer.GwPosition;
import com.swd.ljdw.location.entity.dto.third.HeavyDutyConfig;
import com.swd.ljdw.location.entity.vo.BluetoothInfoVo;
import com.swd.ljdw.location.entity.vo.CarInfoVo;
import com.swd.ljdw.location.feign.dto.CarOilDto;
import com.swd.ljdw.location.service.RedisService;
import com.swd.ljdw.location.service.mq.MQProducer;
import com.swd.ljdw.location.util.LogUtil;
import com.swd.ljdw.location.util.StringUtil;
import com.swd.ljdw.location.util.WeightCalculator;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service("gwBluetoothPositionService")
public class GwBluetoothPositionServiceImpl implements GwBluetoothPositionService {

    @Autowired
    private RemoteCarBluetoothService remoteCarBluetoothService;
    @Autowired
    private TerminalCacheService terminalCacheService;
    @Autowired
    private RedisService redisService;
    @Autowired
    private MQProducer mqProducer;
    @Autowired
    private WeightCalculator weightCalculator;

    /**
     * 蓝牙数据转换策略
     */
    private interface BluetoothConverter {
        GwPosition convert(GwPosition pos, String macAddress, Map<String, String> macInfoMap);
    }

    private static final Map<Integer, BluetoothConverter> BLUETOOTH_CONVERTERS = new HashMap<>();

    static {
        // 主油箱
        BLUETOOTH_CONVERTERS.put(BluetoothBizType.MAIN_FUEL_TANK.getType(), (pos, mac, info) -> {
            GwPosition gw = new GwPosition();
            BeanUtils.copyProperties(pos, gw);
            Map<String, String> ex = new HashMap<>();
            ex.put(PositionEumDef.EXT_BLUETOOTH_VOLTAGE, info.get(PositionEumDef.EXT_BLUETOOTH_VOLTAGE));
            ex.put(PositionEumDef.EXT_BLUETOOTH_TEMPERATURE, info.get(PositionEumDef.EXT_BLUETOOTH_TEMPERATURE));
            ex.put(PositionEumDef.EXT_BLUETOOTH_RES, info.get(PositionEumDef.EXT_BLUETOOTH_RES));
            ex.put(PositionEumDef.EXT_BLUETOOTH_MAC, mac);
            gw.setExDataMap(ex);
            return gw;
        });

        // 副油箱
        BLUETOOTH_CONVERTERS.put(BluetoothBizType.AUXILIARY_FUEL_TANK.getType(), (pos, mac, info) -> {
            GwPosition gw = new GwPosition();
            BeanUtils.copyProperties(pos, gw);
            Map<String, String> ex = new HashMap<>();
            ex.put(PositionEumDef.EXT_BLUETOOTH_VOLTAGE, info.get(PositionEumDef.EXT_BLUETOOTH_VOLTAGE));
            ex.put(PositionEumDef.EXT_BLUETOOTH_TEMPERATURE, info.get(PositionEumDef.EXT_BLUETOOTH_TEMPERATURE));
            ex.put(PositionEumDef.Ext_BLUETOOTH_RES_EX, info.get(PositionEumDef.EXT_BLUETOOTH_RES));
            ex.put(PositionEumDef.EXT_BLUETOOTH_MAC, mac);
            gw.setExDataMap(ex);
            return gw;
        });

        // 载重
        BLUETOOTH_CONVERTERS.put(BluetoothBizType.HEAVY_DUTY.getType(), (pos, mac, info) -> {
            GwPosition gw = new GwPosition();
            BeanUtils.copyProperties(pos, gw);
            Map<String, String> ex = new HashMap<>();
            ex.put(PositionEumDef.HEAVY_DUTY_VOLTAGE, info.get(PositionEumDef.HEAVY_DUTY_VOLTAGE));
            ex.put(PositionEumDef.HEAVY_DUTY_VALUE, info.get(PositionEumDef.HEAVY_DUTY_VALUE));
            ex.put(PositionEumDef.EXT_BLUETOOTH_VOLTAGE, info.get(PositionEumDef.EXT_BLUETOOTH_VOLTAGE));
            ex.put(PositionEumDef.EXT_BLUETOOTH_MAC, mac);
            gw.setExDataMap(ex);
            return gw;
        });

        // 门磁1
        BLUETOOTH_CONVERTERS.put(BluetoothBizType.DOOR_CONTACT_1.getType(), (pos, mac, info) -> {
            GwPosition gw = new GwPosition();
            BeanUtils.copyProperties(pos, gw);
            Map<String, String> ex = new HashMap<>();
            ex.put(PositionEumDef.DOOR_CONTACT_1_STATE, info.get(PositionEumDef.DOOR_CONTACT_STATE));
            ex.put(PositionEumDef.EXT_BLUETOOTH_VOLTAGE, info.get(PositionEumDef.EXT_BLUETOOTH_VOLTAGE));
            ex.put(PositionEumDef.EXT_BLUETOOTH_MAC, mac);
            ex.put(PositionEumDef.BLUETOOTH_BIZ_TYPE, String.valueOf(BluetoothBizType.DOOR_CONTACT_1.getType()));
            gw.setExDataMap(ex);
            return gw;
        });

        // 门磁2
        BLUETOOTH_CONVERTERS.put(BluetoothBizType.DOOR_CONTACT_2.getType(), (pos, mac, info) -> {
            GwPosition gw = new GwPosition();
            BeanUtils.copyProperties(pos, gw);
            Map<String, String> ex = new HashMap<>();
            ex.put(PositionEumDef.DOOR_CONTACT_2_STATE, info.get(PositionEumDef.DOOR_CONTACT_STATE));
            ex.put(PositionEumDef.EXT_BLUETOOTH_VOLTAGE, info.get(PositionEumDef.EXT_BLUETOOTH_VOLTAGE));
            ex.put(PositionEumDef.EXT_BLUETOOTH_MAC, mac);
            ex.put(PositionEumDef.BLUETOOTH_BIZ_TYPE, String.valueOf(BluetoothBizType.DOOR_CONTACT_2.getType()));
            gw.setExDataMap(ex);
            return gw;
        });
    }

    // 同一设备,避免数据的并发处理产生异常
    @Override
    public void positionHandle(GwPosition position) {
        String imei = position.getImei();
        if (CharSequenceUtil.isBlank(imei)) {
            log.error("imei为空，数据{}", position);
            return;
        }
        try {
            // 主设备信息
            CarInfoVo carInfoVo = loadCarInfoVo(imei);

            // 蓝牙设备信息
            BluetoothInfoVo carBluetoothInfoVo = loadCarBluetoothInfoVo(imei);

            // 处理当前数据
            positionHandleProcess(position, carInfoVo, carBluetoothInfoVo);
        } catch (Exception e) {
            log.error("positionHandle异常={}", e);
        }
    }

    private BluetoothInfoVo loadCarBluetoothInfoVo(String imei) {
        List<String> fields = Arrays.asList(RedisConstant.REDIS_TER_BLUETOOTH_MODULE);
        String terHashId = RedisConstant.getBluetoothTerKey(imei);
        Map<String, String> hmget = redisService.hmget(terHashId, fields);
        BluetoothInfoVo bluetoothInfoVo = new BluetoothInfoVo();
        if (MapUtils.isEmpty(hmget)) {
            log.error("redis中蓝牙信息，imei={}", imei);
            return bluetoothInfoVo;
        }
        String moduleStr = hmget.get(RedisConstant.REDIS_TER_BLUETOOTH_MODULE);
        HashMap<String, String> moduleMap = JSON.parseObject(moduleStr, new TypeReference<HashMap<String, String>>() {
        });
        bluetoothInfoVo.setModule(moduleMap);
        return bluetoothInfoVo;
    }

    private CarInfoVo loadCarInfoVo(String imei) {
        List<String> fields = Arrays.asList(RedisConstant.REDIS_TER_ID,
                RedisConstant.IDLE_TIME,
                RedisConstant.REDIS_TER_LAST_POS,
                RedisConstant.REDIS_TER_TYPE,
                RedisConstant.AUXILIARY_TANK_SWITCH,
                RedisConstant.REDIS_TER_HEAVY_DUTY_CONFIG);
        String terHashId = RedisConstant.getTerHashId(imei);
        Map<String, String> hmget = redisService.hmget(terHashId, fields);
        CarInfoVo carInfoVo = new CarInfoVo();
        if (MapUtils.isEmpty(hmget)) {
            log.error("redis中无车辆信息，imei={}", imei);
            return carInfoVo;
        }
        carInfoVo.setCarId(hmget.get(RedisConstant.REDIS_TER_ID));
        carInfoVo.setIdleTime(hmget.get(RedisConstant.IDLE_TIME));
        if (StringUtils.isNotBlank(hmget.get(RedisConstant.REDIS_TER_TYPE))) {
            String[] typeArr = hmget.get(RedisConstant.REDIS_TER_TYPE).split(",");
            carInfoVo.setMachineTypeId(Integer.valueOf(typeArr[0]));
            carInfoVo.setWireless(Integer.valueOf(typeArr[1]).equals(1)? true : false);
        }
        carInfoVo.setAuxiliaryTankSwitch(hmget.get(RedisConstant.AUXILIARY_TANK_SWITCH));
        carInfoVo.setHeavyDutyConfig(hmget.get(RedisConstant.REDIS_TER_HEAVY_DUTY_CONFIG));
        return carInfoVo;
    }

    @Override
    public void positionHandleProcess(GwPosition positions, CarInfoVo carInfoVo, BluetoothInfoVo carBluetoothInfoVo) {
        setDefaultValueForNull(positions);
        setDefaultValue(positions);
        // 蓝牙数据转换
        List<GwPosition> gwPosition = bluetoothDataConversion(positions, carBluetoothInfoVo);
        for (GwPosition position : gwPosition) {
            // 计算油量
            parseOilMessage(position);
            // 载重计算
            machineLoadHandle(position, carInfoVo);
            position.setExData(PositionUtil.exDataMap2String(position.getExDataMap()));
            log.info("发送告警判定数据，position：{}", JSON.toJSONString(position));
            // 定位信息推送到告警进行告警判定
            mqProducer.sendOrder(RocketMQConstant.TOPIC_ALARM_DETERMINATION_BLUETOOTH, JSON.toJSONString(position),
                    position.getImei());
        }
    }

    private List<GwPosition> bluetoothDataConversion(GwPosition pos, BluetoothInfoVo carBluetoothInfoVo) {
        ArrayList<GwPosition> listPos = new ArrayList<>();
        String bluetoothInfo = pos.getExDataMap().get(PositionEumDef.EXT_BLUETOOTH);
        if (StringUtils.isBlank(bluetoothInfo)) {
            log.warn("蓝牙信息为空，数据{}", pos);
            return listPos;
        }
        Map<String, String> bluetoothInfoMap = JSON.parseObject(bluetoothInfo,
                new TypeReference<HashMap<String, String>>() {
                });

        Map<String, String> moduleMap = carBluetoothInfoVo.getModule();
        if (MapUtils.isEmpty(moduleMap)) {
            log.warn("蓝牙模块配置为空，数据{}", pos);
            return listPos;
        }

        Map<String, String> reverseModuleMap = moduleMap.entrySet().stream()
                .collect(Collectors.toMap(Entry::getValue, Entry::getKey, (a, b) -> a));
        bluetoothInfoMap.forEach((macVal, macInfo) -> {
            if (StringUtils.isBlank(macInfo)) {
                return;
            }

            updateBluetoothStatus(pos.getImei(), macVal, macInfo, reverseModuleMap);

            String bizTypeStr = moduleMap.get(macVal);
            if (StringUtils.isBlank(bizTypeStr)) {
                log.warn("未找到蓝牙业务绑定关系，mac:{},数据{}", macVal, pos);
                return;
            }
            try {
                Integer bizType = Integer.valueOf(bizTypeStr);
                BluetoothConverter converter = BLUETOOTH_CONVERTERS.get(bizType);
                if (converter == null) {
                    log.warn("未找到该蓝牙业务类型的蓝牙数据转换规则:mac:{},pos:{}", macVal, pos);
                    return;
                }
                Map<String, String> macInfoMap = JSON.parseObject(macInfo,
                        new TypeReference<HashMap<String, String>>() {
                        });
                GwPosition gwPosition = converter.convert(pos, macVal, macInfoMap);
                if (gwPosition != null) {
                    listPos.add(gwPosition);
                }
            } catch (NumberFormatException e) {
                log.warn("蓝牙业务类型格式错误，mac:{},bizType:{},数据{}", macVal, bizTypeStr, pos);
            }
        });
        return listPos;
    }

    /**
     * 通过比对蓝牙包的MAC等信息，来更新蓝牙模块是否匹配成功（有上数据即成功）
     */
    private void updateBluetoothStatus(String imei, String mac, String macInfo, Map<String, String> reverseModuleMap) {
        // todo 产品设计蓝牙配对有失败状态，为了维护这个状态需要好多redis请求，如果后面加3路、4路，会越来越复杂和多io
        // 载重
        if (StringUtils.contains(macInfo, GeneralConstant.HEAVY_DUTY_VOLTAGE)) {
            String configMac = reverseModuleMap.get(BluetoothBizType.HEAVY_DUTY.getType().toString());
            if (StringUtils.isBlank(configMac)) {
                return;
            }
            redisService.set(RedisConstant.getBluetoothTerKey(imei),
                    RedisConstant.getRedisTerBluetoothStatus(BluetoothBizType.HEAVY_DUTY),
                    StringUtils.equals(mac, configMac) ? BluetoothStatusType.MATCH_SUCCEED.getType().toString() :
                            BluetoothStatusType.MATCH_FAILED.getType().toString());
        } else if (StringUtils.contains(macInfo, PositionEumDef.DOOR_CONTACT_STATE)) {
            // 门磁
            String doorContact1Status = redisService.get(RedisConstant.getBluetoothTerKey(imei),
                    RedisConstant.getRedisTerBluetoothStatus(BluetoothBizType.DOOR_CONTACT_1));
            String doorContact2Status = redisService.get(RedisConstant.getBluetoothTerKey(imei),
                    RedisConstant.getRedisTerBluetoothStatus(BluetoothBizType.DOOR_CONTACT_2));
            if (StringUtils.isNotBlank(doorContact1Status) && !StringUtils.equals(BluetoothStatusType.MATCH_SUCCEED.getType().toString(), doorContact1Status)) {
                String configMac = reverseModuleMap.get(BluetoothBizType.DOOR_CONTACT_1.getType().toString());
                if (StringUtils.isBlank(configMac)) {
                    return;
                }
                redisService.set(RedisConstant.getBluetoothTerKey(imei),
                        RedisConstant.getRedisTerBluetoothStatus(BluetoothBizType.DOOR_CONTACT_1),
                        StringUtils.equals(mac, configMac) ? BluetoothStatusType.MATCH_SUCCEED.getType().toString() :
                                BluetoothStatusType.MATCH_FAILED.getType().toString());
            }
            if (StringUtils.isNotBlank(doorContact2Status) && !StringUtils.equals(BluetoothStatusType.MATCH_SUCCEED.getType().toString(), doorContact2Status)) {
                String configMac = reverseModuleMap.get(BluetoothBizType.DOOR_CONTACT_2.getType().toString());
                if (StringUtils.isBlank(configMac)) {
                    return;
                }
                redisService.set(RedisConstant.getBluetoothTerKey(imei),
                        RedisConstant.getRedisTerBluetoothStatus(BluetoothBizType.DOOR_CONTACT_2),
                        StringUtils.equals(mac, configMac) ? BluetoothStatusType.MATCH_SUCCEED.getType().toString() :
                                BluetoothStatusType.MATCH_FAILED.getType().toString());
            }
        } else {
            // 油感
            String mainFuelTankStatus = redisService.get(RedisConstant.getBluetoothTerKey(imei),
                    RedisConstant.getRedisTerBluetoothStatus(BluetoothBizType.MAIN_FUEL_TANK));
            String auxiliaryFuelTankStatus = redisService.get(RedisConstant.getBluetoothTerKey(imei),
                    RedisConstant.getRedisTerBluetoothStatus(BluetoothBizType.AUXILIARY_FUEL_TANK));
            if (StringUtils.isNotBlank(mainFuelTankStatus) && !StringUtils.equals(BluetoothStatusType.MATCH_SUCCEED.getType().toString(), mainFuelTankStatus)) {
                String configMac = reverseModuleMap.get(BluetoothBizType.MAIN_FUEL_TANK.getType().toString());
                if (StringUtils.isBlank(configMac)) {
                    return;
                }
                redisService.set(RedisConstant.getBluetoothTerKey(imei),
                        RedisConstant.getRedisTerBluetoothStatus(BluetoothBizType.MAIN_FUEL_TANK),
                        StringUtils.equals(mac, configMac) ? BluetoothStatusType.MATCH_SUCCEED.getType().toString() :
                                BluetoothStatusType.MATCH_FAILED.getType().toString());
            }
            if (StringUtils.isNotBlank(auxiliaryFuelTankStatus) && !StringUtils.equals(BluetoothStatusType.MATCH_SUCCEED.getType().toString(), auxiliaryFuelTankStatus)) {
                String configMac = reverseModuleMap.get(BluetoothBizType.AUXILIARY_FUEL_TANK.getType().toString());
                if (StringUtils.isBlank(configMac)) {
                    return;
                }
                redisService.set(RedisConstant.getBluetoothTerKey(imei),
                        RedisConstant.getRedisTerBluetoothStatus(BluetoothBizType.AUXILIARY_FUEL_TANK),
                        StringUtils.equals(mac, configMac) ? BluetoothStatusType.MATCH_SUCCEED.getType().toString() :
                                BluetoothStatusType.MATCH_FAILED.getType().toString());
            }
        }
    }

    /**
     * 为null的属性设置默认值
     *
     * @param position 位置信息
     */
    private void setDefaultValueForNull(GwPosition position) {
        if (Objects.isNull(position.getAltitude())) {
            position.setAltitude(0);
        }
        if (Objects.isNull(position.getStatus())) {
            position.setStatus("");
        }
        if (Objects.isNull(position.getRemark())) {
            position.setRemark("");
        }
        if (Objects.isNull(position.getPointType())) {
            position.setPointType(PositionEumDef.POINT_TYPE_UNKNOWN);
        }
        if (Objects.isNull(position.getAlarmSet())) {
            position.setAlarmSet(new HashSet<>(0));
        }
        if (Objects.isNull(position.getAlarm())) {
            position.setAlarm("");
        }
        if (Objects.isNull(position.getExDataMap())) {
            position.setExDataMap(new HashMap<>(0));
        }
        if (Objects.isNull(position.getTerStatusFlag())) {
            position.setTerStatusFlag(false);
        }
    }

    /**
     * 为属性设置默认值
     *
     * @param position 位置信息
     */
    private void setDefaultValue(GwPosition position) {
        position.setLongTime(DateTimeUtil.UTCStringToDateTime(position.getPointDt()).getTime());
        position.setOldDataFlag(false);// 与最新数据比较
        position.setInvalidDelayFlag(false);// 与当前时间比较
        position.setRemark("dt=" + DateTimeUtil.getUTCNowTime() + ";" + position.getRemark());
    }

    private boolean positionExDataUpdate(GwPosition prePosition, GwPosition position) {
        if (position.getOldDataFlag() || prePosition == null) {
            return true;
        }
        String imei = position.getImei();
        boolean exDataChangeFlag = true;// 默认数据有变化，跟之前数据不同
        // 新建一个Map，避免下面逻辑修改了缓存中上次定位信息的exData，导致数据丢失。
        // 例如：判定为exData没有更新，但后续没入库，导致缓存中的exData被删除部分需要复用的信息。
        Map<String, String> preExDataMap = new HashMap<>(prePosition.getExDataMap());
        if (preExDataMap != null && preExDataMap.size() > 0) {
            Map<String, String> map = position.getExDataMap();
            if (map != null && preExDataMap.size() == map.size()) {
                int i = 0;
                for (Entry<String, String> entry : map.entrySet()) {
                    if (entry.getValue().equals(preExDataMap.get(entry.getKey()))) {
                        // pre有相同的key value则所有值相同
                        i++;
                    }
                }
                if (i == map.size()) {
                    exDataChangeFlag = false;
                }
            }
            // 更新传感数据，增量更新前一个点的数据
            preExDataMap.remove(PositionEumDef.Ext_UTCTime);

            // 副油箱开光状态不复用
            preExDataMap.remove(PositionEumDef.EXT_AUXILIARY_TANK_SWITCH);
            // 载重值不复用
            preExDataMap.remove(PositionEumDef.HEAVY_DUTY_VALUE);

            // 怠速报警不复用
            preExDataMap.remove(RedisConstant.IDLE_ALARM_POS);

            Map<String, String> preExDataMapCopy = PositionUtil.exDataMapCopy(preExDataMap);
            preExDataMapCopy.putAll(position.getExDataMap());
            position.setExDataMap(preExDataMapCopy);
        }
        return exDataChangeFlag;
    }

    private void parseOilMessage(GwPosition position) {
        String imei = position.getImei();
        String resistance = position.getExDataMap().get(PositionEumDef.Ext_Resistance);
        String resistance_EX = position.getExDataMap().get(PositionEumDef.Ext_Resistance_EX);
        List<Integer> oilList = new ArrayList<>();
        CarOilDto carOil = terminalCacheService.getCarOilByGrade(imei, 0);
        if (CharSequenceUtil.isNotBlank(resistance)) {
            int res = Integer.parseInt(resistance);
            if (res != PositionEumDef.OIL_VALUE && res != PositionEumDef.OIL_VALUE_EX) {
                if (carOil != null) {
                    oilList = parseResistance(res, carOil);
                    if (oilList.size() == 2) {
                        position.getExDataMap().put(PositionEumDef.Ext_Oil_Volum, oilList.get(0) + "");
                        position.getExDataMap().put(PositionEumDef.Ext_Oil_Percent, oilList.get(1) + "");
                    } else {
                        log.error("解析油量出错 imei={}", position.getImei());
                    }
                } else {
                    log.warn("获取主油箱油量设置参数错误,imei={}", imei);
                }
            }
        }

        // 获取副油箱开关
        boolean auxiliaryTankSwitch = auxiliaryTankSwitch(imei);
        if (auxiliaryTankSwitch) {
            CarOilDto carOil_EX = terminalCacheService.getCarOilByGrade(imei, 1);
            if (CharSequenceUtil.isNotBlank(resistance_EX)) {
                int res = Integer.parseInt(resistance_EX);
                if (res != PositionEumDef.OIL_VALUE && res != PositionEumDef.OIL_VALUE_EX) {
                    if (carOil_EX != null) {
                        oilList = parseResistance(res, carOil_EX);
                        if (oilList.size() == 2) {
                            position.getExDataMap().put(PositionEumDef.Ext_Oil_Volum1, oilList.get(0) + "");
                            position.getExDataMap().put(PositionEumDef.Ext_Oil_Percent1, oilList.get(1) + "");
                        } else {
                            log.error("解析油量出错 imei={}", position.getImei());
                        }
                    } else {
                        log.warn("获取副油箱油量参数错误，imei={}", imei);
                    }
                }
            }
        }
        // 添加副油箱开关状态
        if (!auxiliaryTankSwitch && StringUtil.isNotBlank(resistance_EX)) {
            position.getExDataMap().put(PositionEumDef.EXT_AUXILIARY_TANK_SWITCH,
                    PositionEumDef.EXT_AUXILIARY_TANK_SWITCH_OFF_VAL.toString());
            position.getExDataMap().put(PositionEumDef.Ext_Oil_Volum1, 0 + "");
            position.getExDataMap().put(PositionEumDef.Ext_Oil_Percent1, 0 + "");
            log.info("设备：{},副油箱关闭，设置默认值为0", imei);
        }
    }

    private List<Integer> parseResistance(int res, CarOilDto carOil) {
        BigDecimal oilBfb = new BigDecimal(0);
        BigDecimal oilV = new BigDecimal(0);
        List<Integer> oiList = new ArrayList<>();
        if (carOil != null && carOil.getMaxResistance() != carOil.getMinResistance()) {
            // 满箱最大值计算方式
            // 电阻值占比 = （当前电阻值-最小电阻值）/ (满箱最大电阻值-最小电阻值) * 100
            oilBfb = new BigDecimal(res - carOil.getMinResistance())
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(carOil.getMaxResistance() - carOil.getMinResistance()), 2,
                            RoundingMode.HALF_UP);
            if (oilBfb.compareTo(BigDecimal.ZERO) >= 0) {
                oilBfb = BigDecimal.valueOf(Math.min(100, oilBfb.doubleValue()));
                // 电阻值占比 * 满油箱油量 / 100
                oilV = oilBfb.multiply(BigDecimal.valueOf(carOil.getFullCapacity())).divide(BigDecimal.valueOf(100), 2,
                        RoundingMode.HALF_UP);
            }
        }
        oiList.add(oilV.intValue());
        oiList.add(oilBfb.intValue());
        return oiList;
    }

    /**
     * 获取副油箱开关状态
     *
     * @param imei
     * @return
     */
    private boolean auxiliaryTankSwitch(String imei) {
        String auxiliaryTankSwitch = redisService.get(RedisUtil.getTerHashId(imei),
                RedisConstant.AUXILIARY_TANK_SWITCH);
        if (StringUtil.isNotBlank(auxiliaryTankSwitch)) {
            if (auxiliaryTankSwitch.equals(PositionEumDef.EXT_AUXILIARY_TANK_SWITCH_ON_VAL.toString())) {
                LogUtil.info("设备：{},副油箱开关已开，状态：{}", imei, PositionEumDef.EXT_AUXILIARY_TANK_SWITCH_ON_VAL.toString());
                return true;
            }
        }
        return false;
    }

    /**
     * 载重计算
     *
     * @param position
     */
    private void machineLoadHandle(GwPosition position, CarInfoVo carInfoVo) {
        String imei = position.getImei();
        // 判断是否上传载重电流
        String heavyDutyVoltageStr = position.getExDataMap().get(PositionEumDef.HEAVY_DUTY_VOLTAGE);
        if (StringUtil.isBlank(heavyDutyVoltageStr)) {
            return;
        }

        // 判断开关
        Map<Integer, CarAlarmSwitch> carAlarmSwitchMap = terminalCacheService.getCarAlarmSwitch(imei);
        CarAlarmSwitch carAlarmSwitch = carAlarmSwitchMap.get(CarAlarmSwitchConstant.LOAD_MAIN_SWITCH);
        if (!carAlarmSwitch.getIsOpen()) {
            return;
        }
        // 判断是否配置标定参数
        String heavyDutyConfigStr = carInfoVo.getHeavyDutyConfig();

        if (StringUtil.isBlank(heavyDutyConfigStr)) {
            return;
        }

        String heavyDutyValueStr = position.getExDataMap().get(PositionEumDef.HEAVY_DUTY_VALUE);
        if (StringUtil.isNotBlank(heavyDutyValueStr)) {
            log.info("设备：{},载重值设备已上传，忽略载重计算", imei);
            return;
        }

        // 校验配置信息
        HeavyDutyConfig config = JSON.parseObject(heavyDutyConfigStr, HeavyDutyConfig.class);
        Double heavyDutyVoltage = Double.valueOf(heavyDutyVoltageStr);
        Double heavyDutyValue = weightCalculator.calculateWeight(config.getHdVoltageOne(), config.getHeavyDutyOne(),
                config.getHdVoltageTwo(), config.getHeavyDutyTwo(), heavyDutyVoltage, imei);

        Map<String, String> exDataMap = position.getExDataMap();
        exDataMap.put(PositionEumDef.HEAVY_DUTY_VALUE, String.valueOf(heavyDutyValue));
    }
}
