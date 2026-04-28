package com.swd.ljdw.alarm.service.impl;

import cn.hutool.core.lang.Pair;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.swd.ljdw.commons.constant.FuelTankTypeEnum;
import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.alarm.service.PlatformAlarmProducer;
import com.swd.ljdw.alarm.service.RedisService;
import com.swd.ljdw.alarm.service.StealIntervalsService;
import com.swd.ljdw.alarm.service.TerminalCacheService;
import com.swd.ljdw.alarm.util.StringUtil;
import com.swd.ljdw.commons.constant.AlarmTypeConstant;
import com.swd.ljdw.commons.constant.MachineAlarmSwitch;
import com.swd.ljdw.commons.constant.PositionEumDef;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.RedisUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 *
 * @author LSY
 * @since 2023/7/14
 */
@Service
@Slf4j
public class Oil1ChangePlatformAlarmProducer extends AbstractPlatformAlarmProducer {

    private static final Integer MACHINE_ALARM_SWITCH = MachineAlarmSwitch.ALARM_SWITCH_OIL_CHANGE;
    private static final Integer ALARM_TYPE_OIL_CHANGE = AlarmTypeConstant.ALARM_TYPE_AUXILIARY_OIL_CHANGE;
    private static final String EX_DATA_KEY_MAIN= PositionEumDef.Ext_Oil_Volum;
    private static final String EX_DATA_KEY_AUXILIARY = PositionEumDef.Ext_Oil_Volum1;

    /** 波动阈值 L */
    private static final BigDecimal WAVE_OIL_THRESHOLD = BigDecimal.valueOf(6L);
    /** 偷油时间跨度阈值 s */
    private static final long STEAL_TIME_THRESHOLD = 60L;
    /** 分秒转换 */
    private static final BigDecimal S_TO_MIN = BigDecimal.valueOf(60L);
    private static final int SCALE = 2;
    /** 电容式探测 偷油速度阈值上限 km/h */
    private static final int STEAL_SPEED_RESISTANCE = 10;
    /** 电容式探测 偷油速率最大值  L/min */
    private static final BigDecimal STEAL_MAX_RATE_RESISTANCE = BigDecimal.valueOf(300L);
    /** 超声波式探测 偷油速度阈值上限 km/h */
    private static final int STEAL_SPEED_ULTRASOUND = 10;
    /** 超声波式探测 偷油速率最大值  L/min */
    private static final BigDecimal STEAL_MAX_RATE_ULTRASOUND = BigDecimal.valueOf(30000L);

    @Autowired
    private TerminalCacheService terminalCacheService;

    @Autowired
    private StealIntervalsService stealIntervalsService;

    @Autowired
    private RedisService redisService;

    @Override
    public boolean shouldProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        String imei = position.getImei();
        Integer fuelTankType = FuelTankTypeEnum.DROP_TANKS.getType();
        // 副油箱开关
        boolean auxiliaryTankSwitch = auxiliaryTankSwitch(imei);

        if (!auxiliaryTankSwitch){
            Pair<BigDecimal, LocalDateTime> stealPoint = terminalCacheService.getStealPoint(imei, fuelTankType);
            if (Objects.nonNull(stealPoint)){
                terminalCacheService.clearStealPoint(imei, fuelTankType);
                stealIntervalsService.deleteStartSteelRecord(stealPoint, imei, fuelTankType);
                log.warn("【副油箱】{} 副油箱关闭，删除上一次未结束偷油信息，原首个偷油点:{}",imei,  JSON.toJSONString(stealPoint));
            }
        }

        Map<String, String> exDataMap = position.getExDataMap();
        String ov = exDataMap.get(EX_DATA_KEY_AUXILIARY);

        return StringUtils.isNotBlank(ov) && notSupportOldData(position)
                && alarmSwitchShouldBeOpen(MACHINE_ALARM_SWITCH, carAlarmSwitchMap) && auxiliaryTankSwitch;
    }

    @Override
    public String doProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        Integer fuelTankType = FuelTankTypeEnum.DROP_TANKS.getType();
        return oilAlarmHandler(prePosition, position, carAlarmSwitchMap, fuelTankType);
    }

    @Nullable
    private String oilAlarmHandler(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, Integer fuelTankType) {
        BigDecimal preOil = getOil(prePosition, fuelTankType);
        LocalDateTime preTime = LocalDateTime.parse(prePosition.getPointDt(), DateTimeUtil.FULL_DATE_TIME_FORMATTER);
        BigDecimal curOil = getOil(position, fuelTankType);
        LocalDateTime curTime = LocalDateTime.parse(position.getPointDt(), DateTimeUtil.FULL_DATE_TIME_FORMATTER);

        String imei = position.getImei();
        if (curOil == null || preOil == null) {
            log.info("【副油箱】{}当前油量或上一个油量 为 null ,不进入偷油报警判断,prePosition:{},position:{}",imei,
                    JSONObject.toJSONString(prePosition),JSONObject.toJSONString(position));
            return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
        }

        BigDecimal diffOil = getDiffOil(preOil, curOil);

        Pair<BigDecimal, LocalDateTime> stealPoint = terminalCacheService.getStealPoint(imei, fuelTankType);
        boolean isStealing = Objects.nonNull(stealPoint);

        log.info("【副油箱】{}开始判定油量变化, preOil={}, curOil={}, preTime={}, curTime={}, 油量报警设置为:{}", imei, preOil, curOil, preTime, curTime, carAlarmSwitchMap.get(MACHINE_ALARM_SWITCH));

        BigDecimal stealMinRate = getConfigValue(carAlarmSwitchMap);
        // 构造不同探测类型上下文
        Integer oilDetectMethod = terminalCacheService.getOilDetectMethod(imei);
        Context context = oilDetectMethod == 0 ?
                new Context(STEAL_SPEED_RESISTANCE, stealMinRate, STEAL_MAX_RATE_RESISTANCE) :
                new Context(STEAL_SPEED_ULTRASOUND, stealMinRate, STEAL_MAX_RATE_ULTRASOUND);

        // 开始判定
        if (diffOil.compareTo(BigDecimal.ZERO) > 0) {
            if (isStealing) {
                terminalCacheService.clearStealPoint(imei, fuelTankType);
                if (isWaveMotion(stealPoint.getKey(), curOil)) {
                    // 当前状态在偷油中，但油量相对上个点上涨，且相对偷油起始点油量变化大于-6L，则清除偷油起始点缓存和偷油记录
                    log.warn("【副油箱】{}判定为油量波动, 原首个偷油点{}", imei, JSON.toJSONString(stealPoint));
                    stealIntervalsService.deleteStartSteelRecord(stealPoint, imei, fuelTankType);
                }
            }
            return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
        }

        // 是否触发偷油阈值标记
        boolean isEffectiveRangeOnly = context.isEffectiveRangeOnly(preOil, preTime, curOil, curTime,imei);
        if (!isStealing) {
            // 未偷油中
            if (!context.isFirstStealPos(diffOil, position.getSpeed())) {
                // 当前状态未在偷油中，且当前速度大于等于设定值
                return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
            }

            if (isEffectiveRangeOnly) {
                // 减油速率大于等于用户设置速率，偷油生效
                // 缓存首次偷油点
                terminalCacheService.setStealPoint(imei, preOil, preTime, fuelTankType);
                stealIntervalsService.saveStartSteelRecord(prePosition, preOil, fuelTankType);
                log.info("【副油箱】{}首次判定为偷油点", imei);
            }
            return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
        }

        // 当前偷油中
        // 是否可触发报警标记： 持续时间是否>60s 且 油量变化大于6L
        boolean effectiveRange = context.isEffectiveRange(stealPoint.getKey(), stealPoint.getValue(), preOil, preTime,imei);
        String stealAlarm = terminalCacheService.getStealAlarm(imei, fuelTankType);
        boolean alreadySave = false;

        if (!isEffectiveRangeOnly) {
            // 偷油速率已经低于用户设置，且相对上个点油量变化6L以内，则清除偷油起始点缓存
            log.info("【副油箱】{}偷油速率已低于设定值, 清除偷油起始点标记, 原首个偷油点{}", imei, JSON.toJSONString(stealPoint));
            terminalCacheService.clearStealPoint(imei, fuelTankType);
            if (!effectiveRange) {
                log.warn("【副油箱】{}告警间隔不满足条件,删除偷油记录, 首个偷油点{}, 当前判断点时间：{}", imei, JSON.toJSONString(stealPoint), preTime);
                stealIntervalsService.deleteStartSteelRecord(stealPoint, imei, fuelTankType);
                return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
            }
            // 整体偷油速率大于用户设置、油量变化大于6L、总时间超过1分钟，则满足偷油条件，储存至数据库
            log.info("【副油箱】{}偷油结束, 储存至数据库",imei);
            stealIntervalsService.saveEndSteelRecord(stealPoint, prePosition, preOil, preTime,fuelTankType);
            alreadySave = true;
        }

        // 判断是否可以报警
        if (effectiveRange && stealAlarm == null) {
            // 整体偷油速率大于用户设置、油量变化大于6L、总时间超过1分钟，本次未有告警，则触发告警
            log.info("【副油箱】{}触发偷油告警, 首个偷油点{}", imei, JSON.toJSONString(stealPoint));
            if (terminalCacheService.getStealPoint(imei, fuelTankType) != null) {
                // 如果在偷油中，则保存报警标记
                terminalCacheService.setStealAlarm(imei, fuelTankType);
            }
            if (!alreadySave) {
                // 避免重复保存
                stealIntervalsService.saveEndSteelRecord(stealPoint, prePosition, preOil, preTime,fuelTankType);
            }
            return getAlarm(ALARM_TYPE_OIL_CHANGE, getDiffOil(stealPoint.getKey(), curOil));
        }
        log.warn("【副油箱】{}生成的偷油区间/告警间隔不满足条件, 首个偷油点{}", imei, JSON.toJSONString(stealPoint));
        return PlatformAlarmProducer.WITHOUT_ALARM_PRODUCE;
    }

    private BigDecimal getDiffOil(BigDecimal oldOil, BigDecimal curOil) {
        return curOil.subtract(oldOil);
    }

    private boolean isWaveMotion(BigDecimal oldOil, BigDecimal curOil) {
        BigDecimal totalDiff = oldOil.subtract(curOil);
        return totalDiff.compareTo(WAVE_OIL_THRESHOLD) < 0;
    }

    private BigDecimal getOil(PositionDto pos, Integer fuelTankType) {
        // 1. 检查输入参数
        if (pos == null || pos.getExDataMap() == null) {
            return null;
        }
        BigDecimal curOil = null;
        if (Objects.equals(fuelTankType, FuelTankTypeEnum.MAIN_FUEL_TANK.getType())){
            curOil =  Optional.ofNullable(pos)
                    .map(PositionDto::getExDataMap)
                    .map(map -> map.get(EX_DATA_KEY_MAIN))
                    .map(BigDecimal::new)
                    .orElse(BigDecimal.ZERO);
        } else {
            curOil =  Optional.ofNullable(pos)
                    .map(PositionDto::getExDataMap)
                    .map(map -> map.get(EX_DATA_KEY_AUXILIARY))
                    .map(BigDecimal::new)
                    .orElse(null);
        }
        return curOil;
    }

    private BigDecimal getConfigValue(Map<Integer, CarAlarmSwitch> carAlarmSwitchMap) {
        String value = Optional.ofNullable(carAlarmSwitchMap)
                .map(map -> map.get(MACHINE_ALARM_SWITCH))
                .map(CarAlarmSwitch::getValue)
                .orElse(null);
        if (StringUtil.isBlank(value)) {
            return null;
        }
        BigDecimal configValue  = new BigDecimal(value);
        return BigDecimal.ZERO.compareTo(configValue) <= 0
                ? configValue : BigDecimal.ZERO;
    }

    @AllArgsConstructor
    static class Context {
        // 车辆速度阈值
        private int speedThreshold;
        // 用户设置的偷油速率阈值
        private BigDecimal stealRateMin;
        // 油量变化率最大值
        private BigDecimal stealRateMax;

        private boolean isFirstStealPos(BigDecimal diffOil, Integer curSpeed) {
            return diffOil.compareTo(BigDecimal.ZERO) < 0
                    && curSpeed < speedThreshold;
        }

        public boolean isEffectiveRangeOnly(BigDecimal preOil, LocalDateTime preTime, BigDecimal curOil, LocalDateTime curTime,String imei) {
            if (preTime.isEqual(curTime)) {
                return false;
            }
            BigDecimal totalDiff = preOil.subtract(curOil);
            long duration = Duration.between(preTime, curTime).getSeconds();
            BigDecimal rate = totalDiff.multiply(S_TO_MIN).divide(new BigDecimal(duration), SCALE, RoundingMode.HALF_UP);
            boolean res  = rate.compareTo(stealRateMin) >= 0 && rate.compareTo(stealRateMax) <= 0;
            log.info("【副油箱】设备：{}，是否满足偷油条件：{} 偷油总量：{}，偷油持续时间：{}，每分钟偷油速率：{} ，最小偷油速率：{}，最大偷油速率：{}",
                    imei, res, totalDiff, duration, rate, stealRateMin, stealRateMax);
            return res;
        }

        private boolean isEffectiveRange(BigDecimal oldOil, LocalDateTime oldTime, BigDecimal curOil, LocalDateTime curTime,String imei) {
            if (oldTime.isEqual(curTime)) {
                return false;
            }
            BigDecimal totalDiff = oldOil.subtract(curOil);
            long duration = Duration.between(oldTime, curTime).getSeconds();
            // 偷油总量 / 偷油总时间 * 60s = 每分钟偷油速率
            BigDecimal rate = totalDiff.multiply(S_TO_MIN).divide(new BigDecimal(duration), SCALE, RoundingMode.HALF_UP);
            boolean res = totalDiff.abs().compareTo(WAVE_OIL_THRESHOLD) > 0 // aka !isWaveMotion(oldOil, curOil)
                    && duration > STEAL_TIME_THRESHOLD
                    && rate.compareTo(stealRateMin) >= 0
                    && rate.compareTo(stealRateMax) <= 0;
            log.info("【副油箱】设备：{}，首个偷油点油量/时间：{}/{}，当前判断点油量/时间：{}/{}",imei,oldOil,oldTime,curOil,curTime);
            log.info("【副油箱】设备：{}，(持续时间是否 > 60s 且 偷油总量是否大于6L)：{}，偷油总量：{}，偷油持续时间：{}，每分钟偷油速率：{} ，最小偷油速率：{}，最大偷油速率：{}",
                    imei, res, totalDiff, duration, rate, stealRateMin, stealRateMax);
            return res;
        }
    }

    /**
     * 获取副油箱开关状态
     * @param imei
     * @return
     */
    private boolean auxiliaryTankSwitch(String imei){
        String auxiliaryTankSwitch = redisService.get(RedisUtil.getTerHashId(imei), RedisConstant.AUXILIARY_TANK_SWITCH);
        if(StringUtil.isNotBlank(auxiliaryTankSwitch)){
            if(auxiliaryTankSwitch.equals(PositionEumDef.EXT_AUXILIARY_TANK_SWITCH_ON_VAL.toString())){
                return true;
            }
        }
        return false;
    }
}
