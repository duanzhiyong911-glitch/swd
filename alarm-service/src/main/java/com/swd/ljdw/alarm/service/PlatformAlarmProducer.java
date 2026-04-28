package com.swd.ljdw.alarm.service;

import com.swd.ljdw.alarm.entity.dto.mq.PositionDto;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * 不强制校验告警间隔，但处理复杂的告警判定最好提前判定，减少运算
 * @author LSY
 * @since 2023/3/24
 */
public interface PlatformAlarmProducer {
    String WITHOUT_ALARM_PRODUCE = null;

    /**
     * 处理方法，无需处理或没有生成告警返回null
     * @param prePosition 上次定位
     * @param position 当前定位
     * @param carAlarmSwitchMap 设备告警开关
     * @param alarmTime 告警时间
     * @param lastAlarmsTime 上次告警时间集合
     * @return 告警
     */
    default String produce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime){
        return shouldProduce(prePosition, position, carAlarmSwitchMap, alarmTime, lastAlarmsTime)
                ? doProduce(prePosition, position, carAlarmSwitchMap, alarmTime, lastAlarmsTime)
                : WITHOUT_ALARM_PRODUCE;
    }

    /**
     * 是否处理
     * @param prePosition 上次定位
     * @param position 当前定位
     * @param carAlarmSwitchMap 设备告警开关
     * @param alarmTime 告警时间
     * @param lastAlarmsTime 上次告警时间集合
     * @return 是否需要处理
     */
    default boolean shouldProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime) {
        return true;
    }

    /**
     * 不支持状态信息 -- 可用于拓展{@link PlatformAlarmProducer#shouldProduce(PositionDto, PositionDto, Map, String, Map)}
     * @param position 定位信息
     * @return 是否要处理
     */
    default boolean notSupportStatus(PositionDto position) {
        return !position.getTerStatusFlag();
    }

    /**
     * 不支持补传信息 -- 可用于拓展{@link PlatformAlarmProducer#shouldProduce(PositionDto, PositionDto, Map, String, Map)}
     * @param position 定位信息
     * @return 是否要处理
     */
    default boolean notSupportOldData(PositionDto position) {
        return !position.getOldDataFlag();
    }

    /**
     * 指定告警开关需要开启 -- 可用于拓展{@link PlatformAlarmProducer#shouldProduce(PositionDto, PositionDto, Map, String, Map)}
     * @param alarmSwitchId 告警开关id
     * @param carAlarmSwitchMap 告警开关集合
     * @return 是否开启
     */
    default boolean alarmSwitchShouldBeOpen(Integer alarmSwitchId, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap) {
        return Optional.ofNullable(carAlarmSwitchMap)
                .map(map -> map.get(alarmSwitchId))
                .map(CarAlarmSwitch::getIsOpen)
                .orElse(Boolean.FALSE);
    }

    /**
     * 满足一般告警间隔 -- 可用于拓展{@link PlatformAlarmProducer#shouldProduce(PositionDto, PositionDto, Map, String, Map)}
     * @param alarmTypeId 告警类型id
     * @param alarmTime 告警时间
     * @param lastAlarmsTime 上次告警时间集合
     * @return 是否满足
     */
    default boolean satisfyTheAlarmInterval(Integer alarmTypeId, String alarmTime, Map<String, String> lastAlarmsTime) {
        return true;
    }

    /**
     * 处理方法，无需处理或没有生成告警返回null
     * @param prePosition 上次定位
     * @param position 当前定位
     * @param carAlarmSwitchMap 设备告警开关
     * @param alarmTime 告警时间
     * @param lastAlarmsTime 上次告警时间集合
     * @return 告警
     */
    String doProduce(PositionDto prePosition, PositionDto position, Map<Integer, CarAlarmSwitch> carAlarmSwitchMap, String alarmTime, Map<String, String> lastAlarmsTime);

    /**
     * 获取告警字符串
     * @param alarmId 告警id
     * @return 告警字符串
     */
    default String getAlarm(Integer alarmId) {
        return Objects.toString(alarmId);
    }

    /**
     * 获取告警字符串
     * @param alarmId 告警id
     * @param value 告警业务值
     * @return 告警字符串
     */
    default String getAlarm(Integer alarmId, Object value) {
        return alarmId + "," + value;
    }
    
    /**
     * 获取指标值
     * @param position 定位信息
     * @return 指标值
     */
    default String getExDataValue(PositionDto position, String exDataKey) {
        return Optional.of(position)
                .map(PositionDto::getExDataMap)
                .map(map -> map.get(exDataKey))
                .orElse(null);
    }
}
